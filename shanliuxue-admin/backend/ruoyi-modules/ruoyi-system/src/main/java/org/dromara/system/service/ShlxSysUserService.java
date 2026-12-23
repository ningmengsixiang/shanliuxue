package org.dromara.system.service;

import cn.dev33.satoken.stp.StpUtil;
import cn.hutool.crypto.digest.BCrypt;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.dromara.common.core.constant.SystemConstants;
import org.dromara.common.core.enums.UserType;
import org.dromara.common.core.exception.ServiceException;
import org.dromara.common.core.utils.StringUtils;
import org.dromara.common.log.context.AuditLogContext;
import org.dromara.common.mybatis.core.page.TableDataInfo;
import org.dromara.common.mybatis.helper.DataPermissionHelper;
import org.dromara.common.satoken.utils.LoginHelper;
import org.dromara.system.domain.SysRole;
import org.dromara.system.domain.SysUser;
import org.dromara.system.domain.SysUserRole;
import org.dromara.system.domain.bo.ShlxSysUserCreateBo;
import org.dromara.system.domain.bo.ShlxSysUserDisableBo;
import org.dromara.system.domain.bo.ShlxSysUserResetPasswordBo;
import org.dromara.system.domain.bo.ShlxSysUserUpdateBo;
import org.dromara.system.domain.vo.ShlxRoleBriefVo;
import org.dromara.system.domain.vo.ShlxSysUserDetailVo;
import org.dromara.system.domain.vo.ShlxSysUserDisableVo;
import org.dromara.system.domain.vo.ShlxSysUserItemVo;
import org.dromara.system.domain.vo.ShlxSysUserResetPasswordVo;
import org.dromara.system.mapper.SysRoleMapper;
import org.dromara.system.mapper.SysUserMapper;
import org.dromara.system.mapper.SysUserRoleMapper;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/**
 * 闪留学后台账号服务（REQ-ADM-074 / SC-046 / API-SYS-USER-*）。
 *
 * <p>复用模板 sys_user / sys_user_role / sys_role 表；不修改 /system/user 模板接口。
 * 对外字段见 API-001-FIELDS-002 §2.12-2.14 / §4.1-4.6。</p>
 *
 * <p>口径：模板 status '0'↔enabled、'1'↔disabled；mfa_enabled/session_version 存量 NULL
 * 分别读作 false / 0。停用与重置密码均自增 session_version 并通过 Sa-Token 注销该账号
 * 全部会话（旧令牌下一次请求返回 40101，见 SC-046）。</p>
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ShlxSysUserService {

    public static final String STATUS_ENABLED = "enabled";
    public static final String STATUS_DISABLED = "disabled";

    private static final int DEFAULT_PAGE_SIZE = 20;
    private static final int MAX_PAGE_SIZE = 100;
    private static final DateTimeFormatter LOCAL_TIME_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static final String PASSWORD_ALPHABET = "ABCDEFGHJKLMNPQRSTUVWXYZabcdefghijkmnopqrstuvwxyz23456789";
    private static final int GENERATED_PASSWORD_LENGTH = 16;
    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    private final SysUserMapper userMapper;
    private final SysUserRoleMapper userRoleMapper;
    private final SysRoleMapper roleMapper;
    private final ShlxPhoneCrypto phoneCrypto;

    // ------------------------------------------------------------------ 查询

    /**
     * GET /shlx/sys/users：keyword 对账号/姓名模糊；status、roleId、mfaEnabled、createdAtFrom/To 过滤。
     * 分页参数按 API-001 的 page/pageSize/sortBy/sortOrder。
     */
    public TableDataInfo<ShlxSysUserItemVo> list(String keyword, String status, String roleId, Boolean mfaEnabled,
                                                 String createdAtFrom, String createdAtTo,
                                                 Integer page, Integer pageSize, String sortBy, String sortOrder) {
        int pageNum = page == null ? 1 : page;
        if (pageNum < 1) {
            throw new ServiceException("page 必须 >= 1", 40001);
        }
        int size = pageSize == null ? DEFAULT_PAGE_SIZE : pageSize;
        if (size < 1 || size > MAX_PAGE_SIZE) {
            throw new ServiceException("pageSize 必须在 1-100 之间", 40001);
        }
        checkStatus(status);

        LambdaQueryWrapper<SysUser> lqw = Wrappers.lambdaQuery();
        if (StringUtils.isNotBlank(keyword)) {
            lqw.and(w -> w.like(SysUser::getUserName, keyword)
                .or().like(SysUser::getNickName, keyword));
        }
        applyStatusFilter(lqw, status);
        if (StringUtils.isNotBlank(roleId)) {
            Long rid = parseId(roleId, "roleId");
            lqw.inSql(SysUser::getUserId, "select user_id from sys_user_role where role_id = " + rid);
        }
        if (mfaEnabled != null) {
            if (mfaEnabled) {
                lqw.eq(SysUser::getMfaEnabled, 1);
            } else {
                lqw.and(w -> w.eq(SysUser::getMfaEnabled, 0).or().isNull(SysUser::getMfaEnabled));
            }
        }
        if (StringUtils.isNotBlank(createdAtFrom)) {
            lqw.ge(SysUser::getCreateTime, parseDateTime(createdAtFrom, "createdAtFrom"));
        }
        if (StringUtils.isNotBlank(createdAtTo)) {
            lqw.le(SysUser::getCreateTime, parseDateTime(createdAtTo, "createdAtTo"));
        }
        applySort(lqw, sortBy, sortOrder);

        Page<SysUser> pageResult = DataPermissionHelper.ignore(() -> userMapper.selectPage(new Page<>(pageNum, size), lqw));
        List<Long> userIds = pageResult.getRecords().stream().map(SysUser::getUserId).toList();
        Map<Long, List<ShlxRoleBriefVo>> roleMap = loadRoles(userIds);
        List<ShlxSysUserItemVo> rows = pageResult.getRecords().stream()
            .map(u -> fillItem(new ShlxSysUserItemVo(), u, roleMap.getOrDefault(u.getUserId(), List.of())))
            .toList();
        return new TableDataInfo<>(rows, pageResult.getTotal());
    }

    /** GET /shlx/sys/users/{id}：SysUserDetail（roleIds/sessionVersion 等）。 */
    public ShlxSysUserDetailVo getDetail(Long id) {
        SysUser user = requireUser(id);
        List<ShlxRoleBriefVo> roles = loadRoles(List.of(id)).getOrDefault(id, List.of());
        ShlxSysUserDetailVo vo = fillItem(new ShlxSysUserDetailVo(), user, roles);
        vo.setRoleIds(roles.stream().map(ShlxRoleBriefVo::getRoleId).toList());
        vo.setSessionVersion(user.getSessionVersion() == null ? 0 : user.getSessionVersion());
        // 完整手机号仅有效 X-Sensitive-Token 时返回（设计建议）；二次验证/敏感令牌属 I1 后续切片，暂返回 null。
        vo.setPhone(null);
        return vo;
    }

    // ------------------------------------------------------------------ 写操作

    /** POST /shlx/sys/users：username 唯一，roleIds 至少 1 个且须存在，默认 enabled/mfa=false。 */
    @Transactional(rollbackFor = Exception.class)
    public ShlxSysUserDetailVo create(ShlxSysUserCreateBo bo) {
        if (bo == null) {
            throw new ServiceException("请求体不能为空", 40001);
        }
        String username = requireText(bo.getUsername(), "username", 50).trim();
        String realName = requireText(bo.getRealName(), "realName", 50).trim();
        checkLength(bo.getPhone(), "phone", 20);
        checkLength(bo.getEmail(), "email", 100);
        checkStatus(bo.getStatus());
        if (StringUtils.isNotBlank(bo.getInitialPassword())) {
            checkPassword(bo.getInitialPassword());
        }
        List<Long> roleIds = parseRoleIds(bo.getRoleIds(), true);
        validateRolesExist(roleIds);
        if (DataPermissionHelper.ignore(() -> userMapper.exists(Wrappers.<SysUser>lambdaQuery().eq(SysUser::getUserName, username)))) {
            throw new ServiceException("username 已存在：" + username, 40002);
        }

        SysUser entity = new SysUser();
        entity.setUserName(username);
        entity.setNickName(realName);
        entity.setUserType(UserType.SYS_USER.getUserType());
        entity.setEmail(bo.getEmail());
        entity.setPhonenumber("");
        applyPhone(entity, trimToNull(bo.getPhone()));
        entity.setMfaEnabled(Boolean.TRUE.equals(bo.getMfaEnabled()) ? 1 : 0);
        entity.setStatus(toDbStatus(StringUtils.isBlank(bo.getStatus()) ? STATUS_ENABLED : bo.getStatus()));
        String rawPassword = StringUtils.isBlank(bo.getInitialPassword())
            ? generatePassword() : bo.getInitialPassword();
        entity.setPassword(BCrypt.hashpw(rawPassword));
        entity.setSessionVersion(0);
        DataPermissionHelper.ignore(() -> {
            try {
                userMapper.insert(entity);
            } catch (DuplicateKeyException e) {
                throw new ServiceException("username 已存在：" + username, 40002);
            }
        });
        replaceRoles(entity.getUserId(), roleIds);
        ShlxSysUserDetailVo afterVo = getDetail(entity.getUserId());
        // I1-05：创建审计快照（before=null）；密码/明文手机号不进入快照（仅掩码值）。
        AuditLogContext.record("sys_user", entity.getUserId(), null, userAuditSnapshot(afterVo));
        return afterVo;
    }

    /** PUT /shlx/sys/users/{id}：realName 必传；其余 null=不变；roleIds 传则全量覆盖（空数组=清空）。 */
    @Transactional(rollbackFor = Exception.class)
    public ShlxSysUserDetailVo update(Long id, ShlxSysUserUpdateBo bo) {
        if (bo == null) {
            throw new ServiceException("请求体不能为空", 40001);
        }
        SysUser existing = requireUser(id);
        String realName = requireText(bo.getRealName(), "realName", 50).trim();
        checkLength(bo.getUsername(), "username", 50);
        checkLength(bo.getPhone(), "phone", 20);
        checkLength(bo.getEmail(), "email", 100);
        checkStatus(bo.getStatus());
        boolean disabling = STATUS_DISABLED.equals(bo.getStatus());
        if (disabling) {
            guardDisable(existing);
        }

        String username = bo.getUsername() == null ? null : bo.getUsername().trim();
        if (username != null) {
            if (username.isEmpty()) {
                throw new ServiceException("username 不能为空", 40001);
            }
            if (!username.equals(existing.getUserName())
                && DataPermissionHelper.ignore(() -> userMapper.exists(Wrappers.<SysUser>lambdaQuery()
                .eq(SysUser::getUserName, username)
                .ne(SysUser::getUserId, id)))) {
                throw new ServiceException("username 已存在：" + username, 40002);
            }
        }
        List<Long> roleIds = null;
        if (bo.getRoleIds() != null) {
            roleIds = parseRoleIds(bo.getRoleIds(), false);
            validateRolesExist(roleIds);
        }

        // I1-05：变更前快照（含角色，保证 diff 字段对齐）。
        ShlxSysUserDetailVo beforeVo = getDetail(id);

        LambdaUpdateWrapper<SysUser> uw = Wrappers.lambdaUpdate();
        uw.eq(SysUser::getUserId, id);
        uw.set(SysUser::getNickName, realName);
        if (username != null) {
            uw.set(SysUser::getUserName, username);
        }
        if (bo.getEmail() != null) {
            uw.set(SysUser::getEmail, bo.getEmail());
        }
        if (bo.getMfaEnabled() != null) {
            uw.set(SysUser::getMfaEnabled, bo.getMfaEnabled() ? 1 : 0);
        }
        if (bo.getStatus() != null) {
            uw.set(SysUser::getStatus, toDbStatus(bo.getStatus()));
            if (disabling) {
                // 经由 PUT 置为 disabled 时与 /disable 同口径：版本 +1 并注销会话。
                uw.setSql("session_version = coalesce(session_version, 0) + 1");
            }
        }
        if (bo.getPhone() != null) {
            String phone = bo.getPhone().trim();
            if (phone.isEmpty()) {
                uw.set(SysUser::getPhoneCipher, null);
                uw.set(SysUser::getPhoneHash, null);
                uw.set(SysUser::getPhoneMask, null);
                uw.set(SysUser::getPhonenumber, "");
            } else {
                uw.set(SysUser::getPhoneCipher, phoneCrypto.encrypt(phone));
                uw.set(SysUser::getPhoneHash, phoneCrypto.hmac(phone));
                uw.set(SysUser::getPhoneMask, phoneCrypto.mask(phone));
                uw.set(SysUser::getPhonenumber, "");
            }
        }
        uw.set(SysUser::getUpdateTime, new Date());
        DataPermissionHelper.ignore(() -> {
            try {
                userMapper.update(null, uw);
            } catch (DuplicateKeyException e) {
                throw new ServiceException("username 已存在：" + username, 40002);
            }
        });
        if (roleIds != null) {
            replaceRoles(id, roleIds);
        }
        if (disabling) {
            invalidateSessions(id);
        }
        ShlxSysUserDetailVo afterVo = getDetail(id);
        AuditLogContext.record("sys_user", id, userAuditSnapshot(beforeVo), userAuditSnapshot(afterVo));
        return afterVo;
    }

    /** POST /shlx/sys/users/{id}/disable：置 disabled、session_version+1、注销全部会话。 */
    @Transactional(rollbackFor = Exception.class)
    public ShlxSysUserDisableVo disable(Long id, ShlxSysUserDisableBo bo) {
        if (bo != null) {
            checkLength(bo.getReason(), "reason", 255);
        }
        SysUser user = requireUser(id);
        guardDisable(user);
        ShlxSysUserDetailVo beforeVo = getDetail(id);
        if (SystemConstants.DISABLE.equals(user.getStatus())) {
            // 已停用：幂等返回当前状态，不重复自增版本；仍记录一次操作日志（前后一致，diff 为空）。
            AuditLogContext.record("sys_user", id, userAuditSnapshot(beforeVo), userAuditSnapshot(beforeVo));
            return new ShlxSysUserDisableVo(String.valueOf(id), STATUS_DISABLED,
                user.getSessionVersion() == null ? 0 : user.getSessionVersion(),
                isoTimestamp(user.getUpdateTime() != null ? user.getUpdateTime() : user.getCreateTime()));
        }
        Date now = new Date();
        LambdaUpdateWrapper<SysUser> uw = Wrappers.lambdaUpdate();
        uw.eq(SysUser::getUserId, id);
        uw.set(SysUser::getStatus, SystemConstants.DISABLE);
        uw.setSql("session_version = coalesce(session_version, 0) + 1");
        uw.set(SysUser::getUpdateTime, now);
        DataPermissionHelper.ignore(() -> userMapper.update(null, uw));
        invalidateSessions(id);
        SysUser after = requireUser(id);
        ShlxSysUserDetailVo afterVo = getDetail(id);
        AuditLogContext.record("sys_user", id, userAuditSnapshot(beforeVo), userAuditSnapshot(afterVo));
        return new ShlxSysUserDisableVo(String.valueOf(id), STATUS_DISABLED,
            after.getSessionVersion(), isoTimestamp(now));
    }

    /** POST /shlx/sys/users/{id}/reset-password：bcrypt 新密码、session_version+1、注销全部会话。 */
    @Transactional(rollbackFor = Exception.class)
    public ShlxSysUserResetPasswordVo resetPassword(Long id, ShlxSysUserResetPasswordBo bo) {
        if (bo == null) {
            throw new ServiceException("请求体不能为空", 40001);
        }
        requireUser(id);
        String newPassword = requireText(bo.getNewPassword(), "newPassword", 64);
        checkPassword(newPassword);
        checkLength(bo.getReason(), "reason", 255);
        ShlxSysUserDetailVo beforeVo = getDetail(id);

        Date now = new Date();
        LambdaUpdateWrapper<SysUser> uw = Wrappers.lambdaUpdate();
        uw.eq(SysUser::getUserId, id);
        uw.set(SysUser::getPassword, BCrypt.hashpw(newPassword));
        uw.setSql("session_version = coalesce(session_version, 0) + 1");
        uw.set(SysUser::getUpdateTime, now);
        DataPermissionHelper.ignore(() -> userMapper.update(null, uw));
        invalidateSessions(id);
        SysUser after = requireUser(id);
        ShlxSysUserDetailVo afterVo = getDetail(id);
        // 密码明文/密文均不进入快照；重置动作由 action=UPDATE、sessionVersion 变化与 @Log 排除参数体现。
        AuditLogContext.record("sys_user", id, userAuditSnapshot(beforeVo), userAuditSnapshot(afterVo));
        boolean forceChange = bo.getForceChangeOnNextLogin() == null || bo.getForceChangeOnNextLogin();
        return new ShlxSysUserResetPasswordVo(String.valueOf(id), isoTimestamp(now),
            after.getSessionVersion(), forceChange);
    }

    /**
     * I1-05：构造账号审计快照（仅业务可读字段；手机号取掩码列、邮箱业务侧掩码，密码不放入）。
     */
    private Map<String, Object> userAuditSnapshot(ShlxSysUserDetailVo vo) {
        Map<String, Object> snapshot = new LinkedHashMap<>();
        if (vo == null) {
            return snapshot;
        }
        snapshot.put("userId", vo.getUserId());
        snapshot.put("username", vo.getUsername());
        snapshot.put("realName", vo.getRealName());
        snapshot.put("status", vo.getStatus());
        snapshot.put("phoneMasked", vo.getPhoneMasked());
        snapshot.put("email", maskEmail(vo.getEmail()));
        snapshot.put("mfaEnabled", Boolean.TRUE.equals(vo.getMfaEnabled()));
        snapshot.put("sessionVersion", vo.getSessionVersion());
        snapshot.put("roleIds", vo.getRoleIds());
        return snapshot;
    }

    /** 邮箱业务侧掩码：保留首字符与域名，形如 z***@example.com（含 * 不会被审计脱敏器二次覆盖）。 */
    private String maskEmail(String email) {
        if (StringUtils.isBlank(email)) {
            return email;
        }
        int at = email.indexOf('@');
        if (at <= 0) {
            return "***";
        }
        return email.charAt(0) + "***" + email.substring(at);
    }

    // ------------------------------------------------------------------ 查询辅助

    private void applyStatusFilter(LambdaQueryWrapper<SysUser> lqw, String status) {
        if (StringUtils.isBlank(status)) {
            return;
        }
        if (STATUS_ENABLED.equals(status)) {
            // 模板 status '0' 正常；存量 NULL 视作 enabled。
            lqw.and(w -> w.eq(SysUser::getStatus, SystemConstants.NORMAL).or().isNull(SysUser::getStatus));
        } else {
            lqw.eq(SysUser::getStatus, SystemConstants.DISABLE);
        }
    }

    private void applySort(LambdaQueryWrapper<SysUser> lqw, String sortBy, String sortOrder) {
        if (StringUtils.isNotBlank(sortOrder)
            && !"asc".equalsIgnoreCase(sortOrder) && !"desc".equalsIgnoreCase(sortOrder)) {
            throw new ServiceException("sortOrder 只能为 asc 或 desc", 40001);
        }
        String field = StringUtils.isBlank(sortBy) ? "createdAt" : sortBy.trim();
        boolean asc = "asc".equalsIgnoreCase(sortOrder);
        switch (field) {
            case "createdAt", "created_at" -> lqw.orderBy(true, asc, SysUser::getCreateTime);
            case "updatedAt", "updated_at" -> lqw.orderBy(true, asc, SysUser::getUpdateTime);
            case "username", "userName", "user_name" -> lqw.orderBy(true, asc, SysUser::getUserName);
            case "realName", "nickName", "nick_name" -> lqw.orderBy(true, asc, SysUser::getNickName);
            case "lastLoginAt", "last_login_at" -> lqw.orderBy(true, asc, SysUser::getLoginDate);
            case "userId", "user_id" -> lqw.orderBy(true, asc, SysUser::getUserId);
            default -> throw new ServiceException("不支持的 sortBy：" + sortBy, 40001);
        }
        lqw.orderByDesc(SysUser::getUserId);
    }

    private Map<Long, List<ShlxRoleBriefVo>> loadRoles(List<Long> userIds) {
        if (userIds == null || userIds.isEmpty()) {
            return Map.of();
        }
        List<SysUserRole> links = DataPermissionHelper.ignore(() -> userRoleMapper.selectList(Wrappers.<SysUserRole>lambdaQuery()
            .in(SysUserRole::getUserId, userIds)));
        if (links.isEmpty()) {
            return Map.of();
        }
        Set<Long> roleIds = new LinkedHashSet<>();
        for (SysUserRole link : links) {
            roleIds.add(link.getRoleId());
        }
        List<SysRole> roles = DataPermissionHelper.ignore(() -> roleMapper.selectBatchIds(roleIds));
        Map<Long, SysRole> roleById = new HashMap<>();
        for (SysRole role : roles) {
            roleById.put(role.getRoleId(), role);
        }
        Map<Long, List<ShlxRoleBriefVo>> result = new HashMap<>();
        for (SysUserRole link : links) {
            SysRole role = roleById.get(link.getRoleId());
            if (role == null) {
                continue;
            }
            result.computeIfAbsent(link.getUserId(), k -> new ArrayList<>()).add(toRoleBrief(role));
        }
        for (List<ShlxRoleBriefVo> list : result.values()) {
            list.sort(Comparator.comparing(ShlxRoleBriefVo::getRoleId, Comparator.comparingLong(Long::valueOf)));
        }
        return result;
    }

    private ShlxRoleBriefVo toRoleBrief(SysRole role) {
        ShlxRoleBriefVo vo = new ShlxRoleBriefVo();
        vo.setRoleId(String.valueOf(role.getRoleId()));
        vo.setRoleCode(role.getRoleKey());
        vo.setRoleName(role.getRoleName());
        return vo;
    }

    // ------------------------------------------------------------------ 校验与写辅助

    private SysUser requireUser(Long id) {
        if (id == null) {
            throw new ServiceException("userId 不能为空", 40001);
        }
        SysUser user = DataPermissionHelper.ignore(() -> userMapper.selectById(id));
        if (user == null) {
            throw new ServiceException("后台账号不存在：" + id, 40401);
        }
        return user;
    }

    private void guardDisable(SysUser user) {
        if (user.isSuperAdmin()) {
            throw new ServiceException("不允许停用超级管理员账号", 40002);
        }
        if (LoginHelper.isLogin() && Objects.equals(LoginHelper.getUserId(), user.getUserId())) {
            throw new ServiceException("不能停用当前登录账号", 40002);
        }
    }

    private void replaceRoles(Long userId, List<Long> roleIds) {
        DataPermissionHelper.ignore(() -> {
            userRoleMapper.delete(Wrappers.<SysUserRole>lambdaQuery().eq(SysUserRole::getUserId, userId));
            for (Long roleId : roleIds) {
                SysUserRole link = new SysUserRole();
                link.setUserId(userId);
                link.setRoleId(roleId);
                userRoleMapper.insert(link);
            }
        });
    }

    private void validateRolesExist(List<Long> roleIds) {
        if (roleIds == null || roleIds.isEmpty()) {
            return;
        }
        List<SysRole> roles = DataPermissionHelper.ignore(() -> roleMapper.selectBatchIds(roleIds));
        if (roles.size() != roleIds.size()) {
            Set<Long> found = new LinkedHashSet<>();
            for (SysRole role : roles) {
                found.add(role.getRoleId());
            }
            List<Long> missing = roleIds.stream().filter(id -> !found.contains(id)).toList();
            throw new ServiceException("角色不存在：" + missing, 40002);
        }
    }

    private void applyPhone(SysUser entity, String phone) {
        if (phone == null) {
            entity.setPhoneCipher(null);
            entity.setPhoneHash(null);
            entity.setPhoneMask(null);
            return;
        }
        entity.setPhoneCipher(phoneCrypto.encrypt(phone));
        entity.setPhoneHash(phoneCrypto.hmac(phone));
        entity.setPhoneMask(phoneCrypto.mask(phone));
    }

    private void invalidateSessions(Long userId) {
        try {
            StpUtil.logout(UserType.SYS_USER.getUserType() + ":" + userId);
        } catch (Exception e) {
            log.warn("注销后台账号会话失败 userId={}, msg={}", userId, e.getMessage());
        }
    }

    private List<Long> parseRoleIds(List<String> raw, boolean required) {
        if (raw == null) {
            if (required) {
                throw new ServiceException("roleIds 至少需要 1 个角色", 40001);
            }
            return null;
        }
        if (required && raw.isEmpty()) {
            throw new ServiceException("roleIds 至少需要 1 个角色", 40001);
        }
        Set<Long> ids = new LinkedHashSet<>();
        for (String item : raw) {
            ids.add(parseId(item, "roleIds"));
        }
        return new ArrayList<>(ids);
    }

    private void checkPassword(String password) {
        if (password == null || password.length() < 8 || password.length() > 64) {
            throw new ServiceException("密码长度需在 8-64 之间", 40001);
        }
    }

    private String generatePassword() {
        StringBuilder sb = new StringBuilder(GENERATED_PASSWORD_LENGTH);
        for (int i = 0; i < GENERATED_PASSWORD_LENGTH; i++) {
            sb.append(PASSWORD_ALPHABET.charAt(SECURE_RANDOM.nextInt(PASSWORD_ALPHABET.length())));
        }
        return sb.toString();
    }

    // ------------------------------------------------------------------ DTO 映射与格式化

    private <T extends ShlxSysUserItemVo> T fillItem(T vo, SysUser user, List<ShlxRoleBriefVo> roles) {
        vo.setUserId(String.valueOf(user.getUserId()));
        vo.setUsername(user.getUserName());
        vo.setRealName(user.getNickName());
        vo.setPhoneMasked(effectivePhoneMask(user));
        vo.setEmail(user.getEmail());
        vo.setStatus(mapStatus(user.getStatus()));
        vo.setMfaEnabled(user.getMfaEnabled() != null && user.getMfaEnabled() == 1);
        vo.setRoles(new ArrayList<>(roles));
        vo.setLastLoginAt(isoTimestamp(user.getLoginDate()));
        vo.setCreatedAt(isoTimestamp(user.getCreateTime()));
        vo.setUpdatedAt(isoTimestamp(user.getUpdateTime() != null ? user.getUpdateTime() : user.getCreateTime()));
        return vo;
    }

    private String effectivePhoneMask(SysUser user) {
        if (StringUtils.isNotBlank(user.getPhoneMask())) {
            return user.getPhoneMask();
        }
        // 存量行（I1-04 前）只有明文 phonenumber：只回掩码，不回明文。
        if (StringUtils.isNotBlank(user.getPhonenumber())) {
            return phoneCrypto.mask(user.getPhonenumber());
        }
        return null;
    }

    private String mapStatus(String dbStatus) {
        return SystemConstants.DISABLE.equals(dbStatus) ? STATUS_DISABLED : STATUS_ENABLED;
    }

    private String toDbStatus(String apiStatus) {
        return STATUS_DISABLED.equals(apiStatus) ? SystemConstants.DISABLE : SystemConstants.NORMAL;
    }

    private String isoTimestamp(Date date) {
        if (date == null) {
            return null;
        }
        return date.toInstant().atZone(ZoneId.systemDefault()).toOffsetDateTime()
            .format(DateTimeFormatter.ISO_OFFSET_DATE_TIME);
    }

    private Date parseDateTime(String raw, String field) {
        String value = raw.trim();
        try {
            return Date.from(OffsetDateTime.parse(value).toInstant());
        } catch (DateTimeParseException ignored) {
            // fall through
        }
        try {
            return Date.from(LocalDateTime.parse(value).atZone(ZoneId.systemDefault()).toInstant());
        } catch (DateTimeParseException ignored) {
            // fall through
        }
        try {
            return Date.from(LocalDateTime.parse(value, LOCAL_TIME_FORMAT).atZone(ZoneId.systemDefault()).toInstant());
        } catch (DateTimeParseException ignored) {
            // fall through
        }
        try {
            return Date.from(LocalDate.parse(value).atStartOfDay(ZoneId.systemDefault()).toInstant());
        } catch (DateTimeParseException e) {
            throw new ServiceException(field + " 不是合法的日期时间", 40001);
        }
    }

    private String requireText(String value, String field, int maxLength) {
        if (StringUtils.isBlank(value)) {
            throw new ServiceException(field + " 不能为空", 40001);
        }
        checkLength(value, field, maxLength);
        return value;
    }

    private void checkLength(String value, String field, int maxLength) {
        if (value != null && value.length() > maxLength) {
            throw new ServiceException(field + " 不能超过 " + maxLength + " 个字符", 40001);
        }
    }

    private void checkStatus(String status) {
        if (status != null && !STATUS_ENABLED.equals(status) && !STATUS_DISABLED.equals(status)) {
            throw new ServiceException("status 只能为 enabled 或 disabled", 40001);
        }
    }

    private Long parseId(String raw, String field) {
        if (StringUtils.isBlank(raw)) {
            throw new ServiceException(field + " 不能为空", 40001);
        }
        String value = raw.trim();
        if (!value.matches("\\d{1,19}")) {
            throw new ServiceException(field + " 必须为数字字符串", 40001);
        }
        try {
            return Long.valueOf(value);
        } catch (NumberFormatException e) {
            throw new ServiceException(field + " 必须为数字字符串", 40001);
        }
    }

    private String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
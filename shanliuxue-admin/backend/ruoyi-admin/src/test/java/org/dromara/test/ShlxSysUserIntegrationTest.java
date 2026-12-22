package org.dromara.test;

import cn.hutool.crypto.digest.BCrypt;
import org.dromara.common.core.exception.ServiceException;
import org.dromara.common.mybatis.core.page.TableDataInfo;
import org.dromara.common.tenant.helper.TenantHelper;
import org.dromara.system.domain.bo.ShlxSysUserCreateBo;
import org.dromara.system.domain.bo.ShlxSysUserDisableBo;
import org.dromara.system.domain.bo.ShlxSysUserResetPasswordBo;
import org.dromara.system.domain.bo.ShlxSysUserUpdateBo;
import org.dromara.system.domain.vo.ShlxSysUserDetailVo;
import org.dromara.system.domain.vo.ShlxSysUserDisableVo;
import org.dromara.system.domain.vo.ShlxSysUserItemVo;
import org.dromara.system.domain.vo.ShlxSysUserResetPasswordVo;
import org.dromara.system.service.ShlxPhoneCrypto;
import org.dromara.system.service.ShlxSysUserService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * I1-04 / REQ-ADM-074 / SC-046 后台账号真实 DB 集成测试。
 * 覆盖：列表筛选/存量掩码/角色映射、创建加密手机号+唯一性+角色校验、
 * 局部更新/角色覆盖/停用版本+1、重置密码、超级管理员保护、手机号加解密。
 */
@Tag("dev")
@SpringBootTest
class ShlxSysUserIntegrationTest {

    @Autowired
    private ShlxSysUserService userService;

    @Autowired
    private ShlxPhoneCrypto phoneCrypto;

    @Autowired
    private JdbcTemplate jdbc;

    @BeforeEach
    void setTenant() {
        TenantHelper.setDynamic("000000");
    }

    @AfterEach
    void clearTenant() {
        TenantHelper.clearDynamic();
    }

    private static String newUsername(String tag) {
        return "i1_04_" + tag + "_" + (System.nanoTime() % 1_000_000_000L);
    }

    private static ShlxSysUserCreateBo createBo(String username, String realName, String phone,
                                                List<String> roleIds, String initialPassword) {
        ShlxSysUserCreateBo bo = new ShlxSysUserCreateBo();
        bo.setUsername(username);
        bo.setRealName(realName);
        bo.setPhone(phone);
        bo.setRoleIds(roleIds);
        bo.setInitialPassword(initialPassword);
        return bo;
    }

    private void cleanupUser(Long userId) {
        if (userId == null) {
            return;
        }
        jdbc.update("delete from sys_user_role where user_id = ?", userId);
        jdbc.update("delete from sys_user where user_id = ?", userId);
    }

    @Test
    void listMapsLegacyRowsAndSupportsFilters() {
        TableDataInfo<ShlxSysUserItemVo> byKeyword = userService.list(
            "cook", null, null, null, null, null, 1, 10, null, null);
        assertEquals(1, byKeyword.getTotal());
        ShlxSysUserItemVo cook = byKeyword.getRows().get(0);
        assertEquals("2", cook.getUserId());
        assertEquals("cook", cook.getUsername());
        assertEquals("库克", cook.getRealName());
        assertEquals("enabled", cook.getStatus());
        assertFalse(cook.getMfaEnabled());
        // 存量行只有明文 phonenumber：只回掩码，不回明文
        assertEquals("138****3311", cook.getPhoneMasked());
        assertEquals(1, cook.getRoles().size());
        assertEquals("9", cook.getRoles().get(0).getRoleId());
        assertEquals("gm", cook.getRoles().get(0).getRoleCode());
        assertEquals("总经理", cook.getRoles().get(0).getRoleName());
        assertNotNull(cook.getCreatedAt());
        assertNotNull(cook.getUpdatedAt());

        TableDataInfo<ShlxSysUserItemVo> byRole = userService.list(
            null, "enabled", "9", null, null, null, 1, 20, "username", "asc");
        assertTrue(byRole.getRows().stream().anyMatch(v -> "cook".equals(v.getUsername())));
        assertFalse(userService.list(null, "disabled", "9", null, null, null, 1, 20, null, null)
            .getRows().stream().anyMatch(v -> "cook".equals(v.getUsername())));
        assertFalse(userService.list(null, null, null, true, null, null, 1, 20, null, null)
            .getRows().stream().anyMatch(v -> "cook".equals(v.getUsername())));
        assertTrue(userService.list(null, null, null, false, null, null, 1, 20, null, null)
            .getRows().stream().anyMatch(v -> "cook".equals(v.getUsername())));
        assertEquals(0, userService.list(null, null, null, null,
            "2099-01-01T00:00:00+08:00", null, 1, 20, null, null).getTotal());
        assertTrue(userService.list(null, null, null, null,
            "2000-01-01 00:00:00", null, 1, 20, null, null).getTotal() >= 1);

        assertEquals(40001, assertThrows(ServiceException.class,
            () -> userService.list(null, "bogus", null, null, null, null, 1, 20, null, null)).getCode().intValue());
        assertEquals(40001, assertThrows(ServiceException.class,
            () -> userService.list(null, null, null, null, null, null, 1, 20, "bogus", null)).getCode().intValue());
        assertEquals(40001, assertThrows(ServiceException.class,
            () -> userService.list(null, null, null, null, null, null, 1, 101, null, null)).getCode().intValue());
    }

    @Test
    void createEncryptsPhoneStoresRolesAndRejectsDuplicates() {
        String username = newUsername("create");
        Long userId = null;
        try {
            ShlxSysUserCreateBo bo = createBo(username, "测试账号", "13812345678",
                List.of("102"), "InitPass#2026");
            bo.setEmail("i1_04@example.com");
            bo.setMfaEnabled(true);
            ShlxSysUserDetailVo detail = userService.create(bo);
            userId = Long.valueOf(detail.getUserId());
            assertEquals(username, detail.getUsername());
            assertEquals("测试账号", detail.getRealName());
            assertEquals("138****5678", detail.getPhoneMasked());
            assertEquals("i1_04@example.com", detail.getEmail());
            assertEquals("enabled", detail.getStatus());
            assertTrue(detail.getMfaEnabled());
            assertEquals(List.of("102"), detail.getRoleIds());
            assertEquals("content_operator", detail.getRoles().get(0).getRoleCode());
            assertEquals(0, detail.getSessionVersion());
            assertNull(detail.getPhone());

            Map<String, Object> row = jdbc.queryForMap(
                "select tenant_id, user_name, nick_name, phonenumber, phone_cipher, phone_hash, phone_mask,"
                    + " mfa_enabled, session_version, password, status from sys_user where user_id = ?", userId);
            assertEquals("000000", row.get("tenant_id"));
            assertEquals(username, row.get("user_name"));
            assertEquals("测试账号", row.get("nick_name"));
            assertEquals("", row.get("phonenumber"));
            byte[] cipher = (byte[]) row.get("phone_cipher");
            assertNotNull(cipher);
            assertTrue(cipher.length > 28);
            assertEquals("13812345678", phoneCrypto.decrypt(cipher));
            assertEquals(phoneCrypto.hmac("13812345678"), row.get("phone_hash"));
            assertEquals("138****5678", row.get("phone_mask"));
            assertEquals(1, ((Number) row.get("mfa_enabled")).intValue());
            assertEquals(0, ((Number) row.get("session_version")).intValue());
            assertEquals("0", row.get("status"));
            String hash = (String) row.get("password");
            assertTrue(hash.startsWith("$2"));
            assertTrue(BCrypt.checkpw("InitPass#2026", hash));

            ServiceException duplicate = assertThrows(ServiceException.class,
                () -> userService.create(createBo(username, "重复", null, List.of("102"), "InitPass#2026")));
            assertEquals(40002, duplicate.getCode().intValue());

            ShlxSysUserCreateBo badRole = createBo(newUsername("badrole"), "坏角色", null,
                List.of("999999"), "InitPass#2026");
            assertEquals(40002, assertThrows(ServiceException.class,
                () -> userService.create(badRole)).getCode().intValue());

            ShlxSysUserCreateBo emptyRole = createBo(newUsername("emptyrole"), "空角色", null,
                List.of(), "InitPass#2026");
            assertEquals(40001, assertThrows(ServiceException.class,
                () -> userService.create(emptyRole)).getCode().intValue());

            // initialPassword 不传：生成随机密码（>=8），且仍可正常创建
            ShlxSysUserDetailVo generated = userService.create(
                createBo(newUsername("gen"), "随机密码", null, List.of("102"), null));
            try {
                assertNotNull(generated.getUserId());
                Long genId = Long.valueOf(generated.getUserId());
                String genHash = jdbc.queryForObject("select password from sys_user where user_id = ?",
                    String.class, genId);
                assertTrue(genHash.startsWith("$2"));
            } finally {
                cleanupUser(Long.valueOf(generated.getUserId()));
            }
        } finally {
            cleanupUser(userId);
        }
    }

    @Test
    void updateAppliesPartialPatchOverwritesRolesAndDisables() {
        String username = newUsername("update");
        Long userId = null;
        try {
            ShlxSysUserDetailVo created = userService.create(createBo(username, "原名",
                "13812345678", List.of("102"), "InitPass#2026"));
            userId = Long.valueOf(created.getUserId());

            ShlxSysUserUpdateBo rename = new ShlxSysUserUpdateBo();
            rename.setRealName("新名字");
            ShlxSysUserDetailVo afterRename = userService.update(userId, rename);
            assertEquals("新名字", afterRename.getRealName());
            assertEquals(username, afterRename.getUsername());
            assertEquals("138****5678", afterRename.getPhoneMasked());
            assertEquals(List.of("102"), afterRename.getRoleIds());

            ShlxSysUserUpdateBo roles = new ShlxSysUserUpdateBo();
            roles.setRealName("新名字");
            roles.setRoleIds(List.of("103", "104"));
            roles.setPhone("");
            ShlxSysUserDetailVo afterRoles = userService.update(userId, roles);
            assertEquals(List.of("103", "104"), afterRoles.getRoleIds());
            assertEquals(2, afterRoles.getRoles().size());
            assertNull(afterRoles.getPhoneMasked());
            Map<String, Object> row = jdbc.queryForMap(
                "select phone_cipher, phone_hash, phone_mask, phonenumber from sys_user where user_id = ?", userId);
            assertNull(row.get("phone_cipher"));
            assertNull(row.get("phone_hash"));
            assertNull(row.get("phone_mask"));
            assertEquals("", row.get("phonenumber"));
            Integer linkCount = jdbc.queryForObject(
                "select count(*) from sys_user_role where user_id = ?", Integer.class, userId);
            assertEquals(2, linkCount);

            ShlxSysUserUpdateBo disable = new ShlxSysUserUpdateBo();
            disable.setRealName("新名字");
            disable.setStatus("disabled");
            ShlxSysUserDetailVo afterDisable = userService.update(userId, disable);
            assertEquals("disabled", afterDisable.getStatus());
            assertEquals(1, afterDisable.getSessionVersion());
            assertEquals("1", jdbc.queryForObject("select status from sys_user where user_id = ?",
                String.class, userId));

            ShlxSysUserUpdateBo clearRoles = new ShlxSysUserUpdateBo();
            clearRoles.setRealName("新名字");
            clearRoles.setRoleIds(List.of());
            assertEquals(List.of(), userService.update(userId, clearRoles).getRoleIds());
            assertEquals(0, jdbc.queryForObject(
                "select count(*) from sys_user_role where user_id = ?", Integer.class, userId));
        } finally {
            cleanupUser(userId);
        }
    }

    @Test
    void disableBumpsSessionVersionAndIsIdempotent() {
        String username = newUsername("disable");
        Long userId = null;
        try {
            ShlxSysUserDetailVo created = userService.create(createBo(username, "待停用",
                null, List.of("102"), "InitPass#2026"));
            userId = Long.valueOf(created.getUserId());

            ShlxSysUserDisableVo off = userService.disable(userId, new ShlxSysUserDisableBo());
            assertEquals(String.valueOf(userId), off.getUserId());
            assertEquals("disabled", off.getStatus());
            assertEquals(1, off.getSessionVersion());
            assertNotNull(off.getDisabledAt());
            Map<String, Object> row = jdbc.queryForMap(
                "select status, session_version from sys_user where user_id = ?", userId);
            assertEquals("1", row.get("status"));
            assertEquals(1, ((Number) row.get("session_version")).intValue());

            ShlxSysUserDisableVo again = userService.disable(userId, new ShlxSysUserDisableBo());
            assertEquals(1, again.getSessionVersion());
            assertEquals(1, userService.getDetail(userId).getSessionVersion());

            ServiceException superAdmin = assertThrows(ServiceException.class,
                () -> userService.disable(1L, new ShlxSysUserDisableBo()));
            assertEquals(40002, superAdmin.getCode().intValue());

            assertEquals(40401, assertThrows(ServiceException.class,
                () -> userService.getDetail(999999999999L)).getCode().intValue());
        } finally {
            cleanupUser(userId);
        }
    }

    @Test
    void resetPasswordUpdatesBcryptAndBumpsSessionVersion() {
        String username = newUsername("reset");
        Long userId = null;
        try {
            ShlxSysUserDetailVo created = userService.create(createBo(username, "重置密码",
                null, List.of("102"), "InitPass#2026"));
            userId = Long.valueOf(created.getUserId());

            ShlxSysUserResetPasswordBo bo = new ShlxSysUserResetPasswordBo();
            bo.setNewPassword("NewPass#2026");
            ShlxSysUserResetPasswordVo vo = userService.resetPassword(userId, bo);
            assertEquals(String.valueOf(userId), vo.getUserId());
            assertNotNull(vo.getResetAt());
            assertEquals(1, vo.getSessionVersion());
            assertTrue(vo.getForceChangeOnNextLogin());
            String hash = jdbc.queryForObject("select password from sys_user where user_id = ?",
                String.class, userId);
            assertTrue(BCrypt.checkpw("NewPass#2026", hash));
            assertFalse(BCrypt.checkpw("InitPass#2026", hash));
            assertEquals(1, jdbc.queryForObject("select session_version from sys_user where user_id = ?",
                Integer.class, userId));

            ShlxSysUserResetPasswordBo second = new ShlxSysUserResetPasswordBo();
            second.setNewPassword("Another#2026");
            second.setForceChangeOnNextLogin(false);
            ShlxSysUserResetPasswordVo vo2 = userService.resetPassword(userId, second);
            assertEquals(2, vo2.getSessionVersion());
            assertFalse(vo2.getForceChangeOnNextLogin());

            ShlxSysUserResetPasswordBo tooShort = new ShlxSysUserResetPasswordBo();
            tooShort.setNewPassword("1234567");
            final Long uid = userId;
            assertEquals(40001, assertThrows(ServiceException.class,
                () -> userService.resetPassword(uid, tooShort)).getCode().intValue());
        } finally {
            cleanupUser(userId);
        }
    }

    @Test
    void phoneCryptoRoundTripsAndMasks() {
        byte[] first = phoneCrypto.encrypt("13812345678");
        byte[] second = phoneCrypto.encrypt("13812345678");
        assertFalse(java.util.Arrays.equals(first, second), "随机 IV 应产生不同密文");
        assertEquals("13812345678", phoneCrypto.decrypt(first));
        assertEquals("13812345678", phoneCrypto.decrypt(second));
        String mac = phoneCrypto.hmac("13812345678");
        assertEquals(64, mac.length());
        assertTrue(mac.matches("[0-9a-f]{64}"));
        assertEquals(mac, phoneCrypto.hmac("13812345678"));
        assertEquals("138****5678", phoneCrypto.mask("13812345678"));
        assertEquals("***", phoneCrypto.mask("123"));
        assertNull(phoneCrypto.mask(" "));
    }
}
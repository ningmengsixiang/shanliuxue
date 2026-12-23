package org.dromara.system.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.dromara.common.core.exception.ServiceException;
import org.dromara.common.core.utils.StringUtils;
import org.dromara.common.json.utils.JsonUtils;
import org.dromara.common.mybatis.core.page.TableDataInfo;
import org.dromara.common.mybatis.helper.DataPermissionHelper;
import org.dromara.system.domain.SysOperLog;
import org.dromara.system.domain.vo.ShlxAuditLogItemVo;
import org.dromara.system.mapper.SysOperLogMapper;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * 操作日志（审计留痕）查询服务（I1-05 / REQ-ADM-077 / SC-044 / TC-044）。
 *
 * <p>只读：不提供任何新增/修改/删除日志的方法（DATA-001 §6.2）。查询参数与排序白名单见
 * API-001-FIELDS-002 §6.1；字段适配见 {@link ShlxAuditLogItemVo}。</p>
 *
 * <p>口径说明（冻结文档与 R-07 采纳表结构的差异，见 I1-05 报告）：
 * 操作时间取 {@code oper_time}（文档写 created_at），成功标记由模板 {@code status}
 * 映射（0=成功→true，其余→false；文档写 result），日志 ID 取 {@code oper_id}（文档写 id）。</p>
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ShlxSysAuditLogService {

    private static final int DEFAULT_PAGE_SIZE = 20;
    private static final int MAX_PAGE_SIZE = 100;

    private static final DateTimeFormatter LOCAL_TIME_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    /** 排序白名单：API 字段名 -> 实体列。 */
    private static final Map<String, String> SORT_COLUMNS = Map.ofEntries(
        Map.entry("createdat", "oper_time"),
        Map.entry("created_at", "oper_time"),
        Map.entry("operatorid", "operator_id"),
        Map.entry("operator_id", "operator_id"),
        Map.entry("module", "module"),
        Map.entry("action", "action"),
        Map.entry("biztype", "biz_type"),
        Map.entry("biz_type", "biz_type"),
        Map.entry("bizid", "biz_id"),
        Map.entry("biz_id", "biz_id"),
        Map.entry("permissioncode", "permission_code"),
        Map.entry("permission_code", "permission_code"),
        Map.entry("requestid", "request_id"),
        Map.entry("request_id", "request_id"),
        Map.entry("durationms", "duration_ms"),
        Map.entry("duration_ms", "duration_ms"),
        Map.entry("logid", "oper_id"),
        Map.entry("log_id", "oper_id")
    );

    private final SysOperLogMapper operLogMapper;

    /**
     * 分页查询操作日志。所有非法参数统一抛 {@link ServiceException} 40001。
     */
    public TableDataInfo<ShlxAuditLogItemVo> queryPage(String operatorId, String operatorName, String module,
                                                       String action, String bizType, String bizId,
                                                       String permissionCode, String requestId, String success,
                                                       String createdAtFrom, String createdAtTo, String keyword,
                                                       String page, String pageSize, String sortBy, String sortOrder) {
        int pageNum = parsePage(page);
        int size = parsePageSize(pageSize);
        boolean asc = parseSortOrder(sortOrder);
        String orderColumn = resolveSortColumn(sortBy);

        LambdaQueryWrapper<SysOperLog> lqw = Wrappers.lambdaQuery();

        Long operatorIdVal = parseLongOrNull(operatorId, "operatorId");
        if (operatorIdVal != null) {
            lqw.eq(SysOperLog::getOperatorId, operatorIdVal);
        }
        if (StringUtils.isNotBlank(operatorName)) {
            lqw.like(SysOperLog::getOperName, operatorName.trim());
        }
        if (StringUtils.isNotBlank(module)) {
            lqw.eq(SysOperLog::getModule, module.trim());
        }
        if (StringUtils.isNotBlank(action)) {
            lqw.eq(SysOperLog::getAction, action.trim());
        }
        if (StringUtils.isNotBlank(bizType)) {
            lqw.eq(SysOperLog::getBizType, bizType.trim());
        }
        Long bizIdVal = parseLongOrNull(bizId, "bizId");
        if (bizIdVal != null) {
            lqw.eq(SysOperLog::getBizId, bizIdVal);
        }
        if (StringUtils.isNotBlank(permissionCode)) {
            lqw.eq(SysOperLog::getPermissionCode, permissionCode.trim());
        }
        if (StringUtils.isNotBlank(requestId)) {
            lqw.eq(SysOperLog::getRequestId, requestId.trim());
        }
        Boolean successVal = parseSuccess(success);
        if (successVal != null) {
            // 模板口径：status=0 成功，1 失败。
            lqw.eq(SysOperLog::getStatus, Boolean.TRUE.equals(successVal) ? 0 : 1);
        }
        if (StringUtils.isNotBlank(createdAtFrom)) {
            lqw.ge(SysOperLog::getOperTime, parseDateTime(createdAtFrom, "createdAtFrom"));
        }
        if (StringUtils.isNotBlank(createdAtTo)) {
            lqw.le(SysOperLog::getOperTime, parseDateTime(createdAtTo, "createdAtTo"));
        }
        if (StringUtils.isNotBlank(keyword)) {
            String kw = keyword.trim();
            // 文档口径：操作人 / 对象（业务类型、业务 ID）/ 请求 ID 模糊；oper_url 作为请求路径补充。
            lqw.and(w -> w.like(SysOperLog::getOperName, kw)
                .or().like(SysOperLog::getRequestId, kw)
                .or().like(SysOperLog::getBizType, kw)
                .or().like(SysOperLog::getOperUrl, kw)
                .or().apply("CAST(biz_id AS CHAR) LIKE {0}", "%" + kw + "%"));
        }

        // 动态排序列（白名单映射，避免 SQL 注入）；默认操作时间倒序、oper_id 倒序兜底。
        if (orderColumn != null) {
            applyOrder(lqw, orderColumn, asc);
        } else {
            lqw.orderByDesc(SysOperLog::getOperTime).orderByDesc(SysOperLog::getOperId);
        }

        Page<SysOperLog> result = DataPermissionHelper.ignore(() ->
            operLogMapper.selectPage(new Page<>(pageNum, size), lqw));
        List<ShlxAuditLogItemVo> rows = result.getRecords().stream()
            .map(this::toItem)
            .toList();
        return new TableDataInfo<>(rows, result.getTotal());
    }

    private void applyOrder(LambdaQueryWrapper<SysOperLog> lqw, String column, boolean asc) {
        switch (column) {
            case "oper_time" -> lqw.orderBy(true, asc, SysOperLog::getOperTime);
            case "operator_id" -> lqw.orderBy(true, asc, SysOperLog::getOperatorId);
            case "module" -> lqw.orderBy(true, asc, SysOperLog::getModule);
            case "action" -> lqw.orderBy(true, asc, SysOperLog::getAction);
            case "biz_type" -> lqw.orderBy(true, asc, SysOperLog::getBizType);
            case "biz_id" -> lqw.orderBy(true, asc, SysOperLog::getBizId);
            case "permission_code" -> lqw.orderBy(true, asc, SysOperLog::getPermissionCode);
            case "request_id" -> lqw.orderBy(true, asc, SysOperLog::getRequestId);
            case "duration_ms" -> lqw.orderBy(true, asc, SysOperLog::getDurationMs);
            case "oper_id" -> lqw.orderBy(true, asc, SysOperLog::getOperId);
            default -> throw new ServiceException("不支持的排序字段", 40001);
        }
        // 同值时以日志 ID 稳定排序。
        if (asc) {
            lqw.orderByAsc(SysOperLog::getOperId);
        } else {
            lqw.orderByDesc(SysOperLog::getOperId);
        }
    }

    private ShlxAuditLogItemVo toItem(SysOperLog oper) {
        ShlxAuditLogItemVo item = new ShlxAuditLogItemVo();
        item.setLogId(oper.getOperId() == null ? null : String.valueOf(oper.getOperId()));
        item.setOperatorId(oper.getOperatorId() == null ? null : String.valueOf(oper.getOperatorId()));
        item.setOperatorName(oper.getOperName());
        item.setModule(oper.getModule());
        item.setAction(oper.getAction());
        item.setBizType(oper.getBizType());
        item.setBizId(oper.getBizId() == null ? null : String.valueOf(oper.getBizId()));
        item.setPermissionCode(oper.getPermissionCode());
        item.setRequestMethod(oper.getRequestMethod());
        item.setRequestPath(oper.getOperUrl());
        item.setRequestId(oper.getRequestId());
        item.setBeforeJson(parseJson(oper.getBeforeJson()));
        item.setAfterJson(parseJson(oper.getAfterJson()));
        item.setDiffJson(parseJson(oper.getDiffJson()));
        item.setIp(oper.getOperIp());
        item.setUserAgent(oper.getUserAgent());
        item.setSuccess(oper.getStatus() != null && oper.getStatus() == 0);
        item.setErrorMsg(oper.getErrorMsg());
        Long duration = oper.getDurationMs() != null ? oper.getDurationMs() : oper.getCostTime();
        item.setDurationMs(duration != null ? duration : 0L);
        item.setCreatedAt(isoTimestamp(oper.getOperTime()));
        return item;
    }

    private Map<String, Object> parseJson(String raw) {
        if (StringUtils.isBlank(raw)) {
            return null;
        }
        try {
            return JsonUtils.parseMap(raw);
        } catch (Exception e) {
            // 历史/异常写入的非法 JSON 不导致整页失败。
            log.warn("操作日志快照 JSON 解析失败，已置空: {}", e.getMessage());
            return null;
        }
    }

    private int parsePage(String page) {
        if (StringUtils.isBlank(page)) {
            return 1;
        }
        try {
            int value = Integer.parseInt(page.trim());
            if (value < 1) {
                throw new ServiceException("page 必须 >= 1", 40001);
            }
            return value;
        } catch (NumberFormatException e) {
            throw new ServiceException("page 必须为正整数", 40001);
        }
    }

    private int parsePageSize(String pageSize) {
        if (StringUtils.isBlank(pageSize)) {
            return DEFAULT_PAGE_SIZE;
        }
        try {
            int value = Integer.parseInt(pageSize.trim());
            if (value < 1 || value > MAX_PAGE_SIZE) {
                throw new ServiceException("pageSize 必须在 1-100 之间", 40001);
            }
            return value;
        } catch (NumberFormatException e) {
            throw new ServiceException("pageSize 必须为 1-100 的整数", 40001);
        }
    }

    private boolean parseSortOrder(String sortOrder) {
        if (StringUtils.isBlank(sortOrder)) {
            return false;
        }
        String value = sortOrder.trim().toLowerCase();
        if ("asc".equals(value)) {
            return true;
        }
        if ("desc".equals(value)) {
            return false;
        }
        throw new ServiceException("sortOrder 只能为 asc 或 desc", 40001);
    }

    private String resolveSortColumn(String sortBy) {
        if (StringUtils.isBlank(sortBy)) {
            return null;
        }
        String key = sortBy.trim().toLowerCase();
        String column = SORT_COLUMNS.get(key);
        if (column == null) {
            throw new ServiceException("不支持的排序字段：" + sortBy, 40001);
        }
        return column;
    }

    private Long parseLongOrNull(String value, String field) {
        if (StringUtils.isBlank(value)) {
            return null;
        }
        try {
            return Long.valueOf(value.trim());
        } catch (NumberFormatException e) {
            throw new ServiceException(field + " 必须为数字", 40001);
        }
    }

    private Boolean parseSuccess(String success) {
        if (StringUtils.isBlank(success)) {
            return null;
        }
        String value = success.trim().toLowerCase();
        if ("true".equals(value) || "1".equals(value)) {
            return Boolean.TRUE;
        }
        if ("false".equals(value) || "0".equals(value)) {
            return Boolean.FALSE;
        }
        throw new ServiceException("success 只能为 true/false", 40001);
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

    private String isoTimestamp(Date date) {
        if (date == null) {
            return null;
        }
        return date.toInstant().atZone(ZoneId.systemDefault()).toOffsetDateTime()
            .format(DateTimeFormatter.ISO_OFFSET_DATE_TIME);
    }
}

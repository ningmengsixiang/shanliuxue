package org.dromara.test;

import cn.dev33.satoken.SaManager;
import cn.dev33.satoken.context.SaTokenContext;
import cn.dev33.satoken.context.SaTokenContextForThreadLocal;
import cn.dev33.satoken.context.SaTokenContextForThreadLocalStaff;
import cn.dev33.satoken.servlet.model.SaRequestForServlet;
import cn.dev33.satoken.servlet.model.SaResponseForServlet;
import cn.dev33.satoken.servlet.model.SaStorageForServlet;
import cn.dev33.satoken.stp.StpUtil;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.dromara.common.core.domain.model.LoginUser;
import org.dromara.common.core.enums.UserType;
import org.dromara.common.core.exception.ServiceException;
import org.dromara.common.mybatis.core.page.TableDataInfo;
import org.dromara.common.satoken.utils.LoginHelper;
import org.dromara.common.tenant.helper.TenantHelper;
import org.dromara.system.controller.system.ShlxSysUserController;
import org.dromara.system.domain.bo.ShlxSysUserCreateBo;
import org.dromara.system.domain.bo.ShlxSysUserUpdateBo;
import org.dromara.system.domain.vo.ShlxAuditLogItemVo;
import org.dromara.system.domain.vo.ShlxSysUserDetailVo;
import org.dromara.system.service.ShlxSysAuditLogService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.sql.Timestamp;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * I1-05 操作日志（审计留痕）真实 MySQL 集成测试（REQ-ADM-077 / SC-044 / TC-044）。
 *
 * <p>覆盖：条件过滤、分页、排序白名单、success 由 status 映射、JSON 快照解析、非法参数 40001；
 * 以及经真实 Controller 代理 + {@code @Log} 切面的采集链路（request_id/UA/权限码/operator_id/
 * biz 信息/前后快照脱敏/异步落库）。测试数据按 request_id 前缀清理，不触碰既有日志。</p>
 */
@Tag("dev")
@SpringBootTest
class ShlxSysAuditLogIntegrationTest {

    private static final String PREFIX = "IT-I105-";
    private static final AtomicLong ID_GEN = new AtomicLong(9_100_000_000_000_000_000L);

    @Autowired
    private ShlxSysAuditLogService auditService;

    @Autowired
    private ShlxSysUserController userController;

    @Autowired
    private JdbcTemplate jdbc;

    @Autowired
    private ObjectMapper objectMapper;

    private Long createdUserId;

    private SaTokenContext originalSaContext;

    @BeforeEach
    void setUp() {
        TenantHelper.setDynamic("000000");
    }

    @AfterEach
    void tearDown() {
        try {
            jdbc.update("delete from sys_oper_log where request_id like ?", PREFIX + "%");
        } finally {
            if (createdUserId != null) {
                jdbc.update("delete from sys_user_role where user_id = ?", createdUserId);
                jdbc.update("delete from sys_user where user_id = ?", createdUserId);
                createdUserId = null;
            }
            TenantHelper.clearDynamic();
            RequestContextHolder.resetRequestAttributes();
            SaTokenContextForThreadLocalStaff.clearModelBox();
            if (originalSaContext != null) {
                SaManager.setSaTokenContext(originalSaContext);
            }
            try {
                StpUtil.logout();
            } catch (Exception ignored) {
                // 未登录或上下文已清理时忽略
            }
        }
    }

    /**
     * 测试线程没有真实 Servlet 请求，显式绑定 Sa-Token ThreadLocal 上下文，
     * 使 {@code StpUtil.login}/{@code @SaCheckPermission}/{@code LoginHelper} 可用。
     */
    private void bindSaContext(MockHttpServletRequest request, MockHttpServletResponse response) {
        if (originalSaContext == null) {
            originalSaContext = SaManager.getSaTokenContext();
        }
        SaTokenContextForThreadLocal context = new SaTokenContextForThreadLocal();
        context.setContext(
            new SaRequestForServlet(request),
            new SaResponseForServlet(response),
            new SaStorageForServlet(request));
        SaManager.setSaTokenContext(context);
    }

    // ------------------------------------------------------------------ 查询能力

    @Test
    void filtersPaginationSortSuccessMappingAndJsonSnapshots() throws Exception {
        String tag = PREFIX + "Q" + (System.nanoTime() % 1_000_000_000L);
        // 对齐到整秒，避免 MySQL datetime 秒精度截断与毫秒边界造成的计数抖动
        long base = (System.currentTimeMillis() / 1000L) * 1000L;
        // 6 行：不同模块/动作/业务对象/状态/时间/耗时；oper_name 统一带 tag 供 keyword 精确收敛。
        insertRow(tag + "-1", "审计测试员", 1001L, "后台账号", "INSERT", "sys_user", 1001L,
            "sys:user:edit", 0, base - 6_000L, 120L,
            null, Map.of("username", "u1", "phoneMasked", "138****5678"), null);
        insertRow(tag + "-2", "审计测试员", 1002L, "后台账号", "UPDATE", "sys_user", 1001L,
            "sys:user:edit", 0, base - 5_000L, 80L,
            Map.of("realName", "旧名字"), Map.of("realName", "新名字"),
            Map.of("realName", Map.of("before", "旧名字", "after", "新名字")));
        insertRow(tag + "-3", "审计测试员", 1003L, "后台账号", "UPDATE", "sys_user", 1002L,
            "sys:user:edit", 1, base - 4_000L, 200L, null, null, null);
        insertRow(tag + "-4", "审计测试员", 1004L, "系统参数", "UPDATE", "sys_config", null,
            "sys:param:edit", 0, base - 3_000L, 45L,
            Map.of("order_pay_timeout_minutes", "30"),
            Map.of("order_pay_timeout_minutes", "45"), null);
        insertRow(tag + "-5", "审计测试员", 1005L, "数据字典", "INSERT", "sys_dict_type", 2001L,
            "sys:dict:edit", 0, base - 2_000L, 60L, null, null, null);
        insertRow(tag + "-6", "审计测试员", 1006L, "数据字典", "UPDATE", "sys_dict_data", 2002L,
            "sys:dict:edit", 1, base - 1_000L, 300L, null, null, null);

        // keyword（oper_name 模糊）+ 分页
        TableDataInfo<ShlxAuditLogItemVo> page1 = auditService.queryPage(
            null, null, null, null, null, null, null, null, null, null, null,
            tag, "1", "2", null, null);
        assertEquals(6, page1.getTotal());
        assertEquals(2, page1.getRows().size());
        // 默认按操作时间倒序：最新的是 -6
        assertEquals(tag + "-6", page1.getRows().get(0).getRequestId());

        TableDataInfo<ShlxAuditLogItemVo> page3 = auditService.queryPage(
            null, null, null, null, null, null, null, null, null, null, null,
            tag, "3", "2", null, null);
        assertEquals(2, page3.getRows().size());

        // 精确过滤
        assertEquals(1, auditService.queryPage("1001", null, null, null, null, null, null,
            null, null, null, null, tag, "1", "20", null, null).getTotal());
        assertEquals(3, auditService.queryPage(null, null, "后台账号", null, null, null, null,
            null, null, null, null, tag, "1", "20", null, null).getTotal());
        // UPDATE 共 4 行：-2/-3/-4/-6
        assertEquals(4, auditService.queryPage(null, null, null, "UPDATE", null, null, null,
            null, null, null, null, tag, "1", "20", null, null).getTotal());
        assertEquals(1, auditService.queryPage(null, null, null, null, "sys_config", null, null,
            null, null, null, null, tag, "1", "20", null, null).getTotal());
        assertEquals(1, auditService.queryPage(null, null, null, null, null, "2002", null,
            null, null, null, null, tag, "1", "20", null, null).getTotal());
        // sys:dict:edit 命中 -5/-6 两行
        assertEquals(2, auditService.queryPage(null, null, null, null, null, null, "sys:dict:edit",
            null, null, null, null, tag, "1", "20", null, null).getTotal());
        assertEquals(1, auditService.queryPage(null, null, null, null, null, null, null,
            tag + "-4", null, null, null, null, "1", "20", null, null).getTotal());

        // 操作人姓名模糊
        TableDataInfo<ShlxAuditLogItemVo> byName = auditService.queryPage(
            null, "审计测试", null, null, null, null, null, null, null, null, null,
            tag, "1", "20", null, null);
        assertEquals(6, byName.getTotal());

        // success 映射：status=0 -> true（4 行），status=1 -> false（2 行）
        assertEquals(4, auditService.queryPage(null, null, null, null, null, null, null,
            null, "true", null, null, tag, "1", "20", null, null).getTotal());
        assertEquals(2, auditService.queryPage(null, null, null, null, null, null, null,
            null, "false", null, null, tag, "1", "20", null, null).getTotal());

        // 时间范围（含边界）：base-5.5s ~ base-2.5s，落在 -5s/-4s/-3s 三行
        long from = base - 5_500L;
        long to = base - 2_500L;
        assertEquals(3, auditService.queryPage(null, null, null, null, null, null, null,
            null, null, new Timestamp(from).toInstant().toString(),
            new Timestamp(to).toInstant().toString(),
            tag, "1", "20", null, null).getTotal());

        // 排序白名单：durationMs 升序，首行应为 45ms 的 -4
        TableDataInfo<ShlxAuditLogItemVo> byDuration = auditService.queryPage(
            null, null, null, null, null, null, null, null, null, null, null,
            tag, "1", "20", "durationMs", "asc");
        assertEquals(tag + "-4", byDuration.getRows().get(0).getRequestId());
        // 按 bizId 倒序
        TableDataInfo<ShlxAuditLogItemVo> byBiz = auditService.queryPage(
            null, null, null, null, null, null, null, null, null, null, null,
            tag, "1", "20", "bizId", "desc");
        assertEquals(tag + "-6", byBiz.getRows().get(0).getRequestId());

        // 字段适配与 JSON 解析
        ShlxAuditLogItemVo first = auditService.queryPage(
            null, null, null, null, null, null, null, tag + "-2", null, null, null,
            null, "1", "1", null, null).getRows().get(0);
        assertEquals("1002", first.getOperatorId());
        assertEquals("1001", first.getBizId());
        assertEquals("审计测试员", first.getOperatorName());
        assertEquals("后台账号", first.getModule());
        assertEquals("UPDATE", first.getAction());
        assertEquals("sys:user:edit", first.getPermissionCode());
        assertTrue(first.getSuccess());
        assertNotNull(first.getCreatedAt());
        assertNotNull(first.getDiffJson());
        assertEquals("旧名字", first.getDiffJson().get("realName") instanceof Map<?, ?> m
            ? m.get("before") : null);
        assertEquals("新名字", first.getDiffJson().get("realName") instanceof Map<?, ?> m
            ? m.get("after") : null);
        // 脱敏快照：手机号只以掩码出现
        ShlxAuditLogItemVo create = auditService.queryPage(
            null, null, null, null, null, null, null, tag + "-1", null, null, null,
            null, "1", "1", null, null).getRows().get(0);
        assertEquals("138****5678", create.getAfterJson().get("phoneMasked"));
        assertNull(create.getBeforeJson());
    }

    @Test
    void invalidParametersThrow40001() {
        assertCode(() -> auditService.queryPage(null, null, null, null, null, null, null,
            null, null, null, null, null, "0", "20", null, null), "page<1");
        assertCode(() -> auditService.queryPage(null, null, null, null, null, null, null,
            null, null, null, null, null, "1", "101", null, null), "pageSize>100");
        assertCode(() -> auditService.queryPage(null, null, null, null, null, null, null,
            null, null, null, null, null, "1", "abc", null, null), "pageSize 非数字");
        assertCode(() -> auditService.queryPage(null, null, null, null, null, null, null,
            null, null, null, null, null, "1", "20", "hackerCol", "asc"), "非法排序字段");
        assertCode(() -> auditService.queryPage(null, null, null, null, null, null, null,
            null, null, null, null, null, "1", "20", "createdAt", "sideways"), "非法排序方向");
        assertCode(() -> auditService.queryPage("not-a-number", null, null, null, null, null, null,
            null, null, null, null, null, "1", "20", null, null), "operatorId 非数字");
        assertCode(() -> auditService.queryPage(null, null, null, null, null, "xyz", null,
            null, null, null, null, null, "1", "20", null, null), "bizId 非数字");
        assertCode(() -> auditService.queryPage(null, null, null, null, null, null, null,
            null, "maybe", null, null, null, "1", "20", null, null), "success 非法");
        assertCode(() -> auditService.queryPage(null, null, null, null, null, null, null,
            null, null, "not-a-date", null, null, "1", "20", null, null), "日期非法");
    }

    @Test
    void logAspectCapturesRequestPermissionSnapshotAndMasks() throws Exception {
        String createReqId = PREFIX + "CREATE-" + (System.nanoTime() % 1_000_000_000L);
        String updateReqId = PREFIX + "UPDATE-" + (System.nanoTime() % 1_000_000_000L);
        String longUa = "Mozilla/5.0 " + "x".repeat(300);

        MockHttpServletRequest request = new MockHttpServletRequest("POST", "/shlx/sys/users");
        request.addHeader("X-Request-Id", createReqId);
        request.addHeader("User-Agent", longUa);
        MockHttpServletResponse response = new MockHttpServletResponse();
        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(request, response));
        bindSaContext(request, response);
        loginAsAdmin();
        // 后续更新复用同一请求/会话，并显式携带登录 token，避免新 mock 请求丢失 Sa-Token 登录态
        request.addHeader("Authorization", StpUtil.getTokenValue());

        ShlxSysUserCreateBo bo = new ShlxSysUserCreateBo();
        String username = "i1_05_asp_" + (System.nanoTime() % 1_000_000_000L);
        bo.setUsername(username);
        bo.setRealName("切面测试");
        bo.setPhone("13912345678");
        bo.setRoleIds(List.of("102"));
        bo.setInitialPassword("InitPass#2026");

        ShlxSysUserDetailVo created = userController.create(bo).getData();
        assertNotNull(created);
        createdUserId = Long.valueOf(created.getUserId());

        Map<String, Object> createLog = awaitRowByRequestId(createReqId);
        assertNotNull(createLog, "创建操作日志应异步落库");
        assertEquals("后台账号", createLog.get("module"));
        assertEquals("INSERT", createLog.get("action"));
        assertEquals("sys:user:edit", createLog.get("permission_code"));
        assertEquals(createReqId, createLog.get("request_id"));
        assertEquals(255, ((String) createLog.get("user_agent")).length());
        assertEquals(1L, ((Number) createLog.get("operator_id")).longValue());
        assertEquals("sys_user", createLog.get("biz_type"));
        assertEquals(createdUserId, ((Number) createLog.get("biz_id")).longValue());
        assertEquals(0, ((Number) createLog.get("status")).intValue());
        assertNotNull(createLog.get("duration_ms"));
        String afterJson = String.valueOf(createLog.get("after_json"));
        assertTrue(afterJson.contains(username), "after_json 应含用户名");
        assertTrue(afterJson.contains("139****5678"), "手机号必须掩码");
        assertFalse(afterJson.contains("13912345678"), "不得出现明文手机号");
        assertFalse(afterJson.contains("InitPass#2026"), "不得出现明文初始密码");
        assertNull(createLog.get("before_json"), "创建场景 before 为空");

        // 更新：before/after/diff 真实反映变更。复用同一 mock 请求与会话，仅改方法/URI/请求头，
        // 保证 Sa-Token 登录态、RequestContextHolder 与 X-Request-Id 均可用。
        request.setMethod("PUT");
        request.setRequestURI("/shlx/sys/users/" + createdUserId);
        request.removeHeader("X-Request-Id");
        request.removeHeader("User-Agent");
        request.addHeader("X-Request-Id", updateReqId);
        request.addHeader("User-Agent", "JUnit");
        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(request, response));
        bindSaContext(request, response);

        ShlxSysUserUpdateBo updateBo = new ShlxSysUserUpdateBo();
        updateBo.setRealName("切面改名");
        userController.update(String.valueOf(createdUserId), updateBo);

        Map<String, Object> updateLog = awaitRowByRequestId(updateReqId);
        assertNotNull(updateLog, "更新操作日志应异步落库");
        assertEquals("UPDATE", updateLog.get("action"));
        assertEquals("sys:user:edit", updateLog.get("permission_code"));
        assertEquals("sys_user", updateLog.get("biz_type"));
        assertEquals(createdUserId, ((Number) updateLog.get("biz_id")).longValue());
        String before = String.valueOf(updateLog.get("before_json"));
        String after = String.valueOf(updateLog.get("after_json"));
        String diff = String.valueOf(updateLog.get("diff_json"));
        assertTrue(before.contains("切面测试"), "before 应含旧姓名");
        assertTrue(after.contains("切面改名"), "after 应含新姓名");
        assertTrue(diff.contains("切面测试") && diff.contains("切面改名"),
            "diff 应同时包含旧值与新值");
        assertFalse(before.contains("InitPass#2026") || after.contains("InitPass#2026"),
            "快照不得含明文密码");
    }

    // ------------------------------------------------------------------ helpers

    private void loginAsAdmin() {
        LoginUser loginUser = new LoginUser();
        loginUser.setUserId(1L);
        loginUser.setUsername("admin");
        loginUser.setUserType(UserType.SYS_USER.getUserType());
        loginUser.setTenantId("000000");
        loginUser.setMenuPermission(Set.of("*"));
        LoginHelper.login(loginUser, null);
    }

    private Map<String, Object> awaitRowByRequestId(String requestId) throws InterruptedException {
        long deadline = System.currentTimeMillis() + 15_000L;
        while (System.currentTimeMillis() < deadline) {
            List<Map<String, Object>> rows = jdbc.queryForList(
                "select * from sys_oper_log where request_id = ? order by oper_id desc limit 1",
                requestId);
            if (!rows.isEmpty()) {
                return rows.get(0);
            }
            Thread.sleep(200L);
        }
        return null;
    }

    private void insertRow(String requestId, String operName, Long operatorId, String module,
                           String action, String bizType, Long bizId, String permissionCode, int status,
                           long operTimeMs, long durationMs,
                           Object before, Object after, Object diff) throws Exception {
        jdbc.update("""
            insert into sys_oper_log
              (oper_id, tenant_id, title, business_type, status, oper_name, oper_time, cost_time,
               operator_id, module, action, biz_type, biz_id, permission_code, request_id,
               before_json, after_json, diff_json, user_agent, duration_ms)
            values (?, '000000', ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
            """,
            ID_GEN.incrementAndGet(), module,
            "INSERT".equals(action) ? 1 : 2, status, operName,
            new Timestamp(operTimeMs), durationMs, operatorId,
            module, action, bizType, bizId, permissionCode, requestId,
            toJson(before), toJson(after), toJson(diff), "JUnit-Agent", durationMs);
    }

    private String toJson(Object value) throws Exception {
        return value == null ? null : objectMapper.writeValueAsString(value);
    }

    private void assertCode(Runnable runnable, String desc) {
        ServiceException ex = assertThrows(ServiceException.class, runnable::run, desc);
        assertEquals(40001, ex.getCode(), desc + " 应为 40001");
    }
}

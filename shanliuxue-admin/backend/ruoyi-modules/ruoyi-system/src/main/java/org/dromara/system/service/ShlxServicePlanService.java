package org.dromara.system.service;

import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.exception.ServiceException;
import org.dromara.common.mybatis.core.page.TableDataInfo;
import org.dromara.common.satoken.utils.LoginHelper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import static org.dromara.system.service.ShlxContentSupport.*;

/**
 * 闪留学管理端-服务方案运营（API-001-FIELDS-004 §2.7 / §3.19–3.24：
 * API-SERVICE-PLAN-LIST / CREATE / GET / UPDATE / PUBLISH / OFFLINE）。
 *
 * <p>状态：新建 draft；发布生成 content_version 并置 published；下线置 offline 且 is_current=0。
 * 发布前校验：方案名非空、费用区间上限 ≥ 下限（不满足 40002）。</p>
 */
@Service
@RequiredArgsConstructor
public class ShlxServicePlanService {

    private static final String BIZ_TYPE = "service_plan";
    private static final Set<String> STATUSES = Set.of("draft", "published", "offline");

    private final JdbcTemplate jdbc;

    /** API-SERVICE-PLAN-LIST 服务方案列表。 */
    public TableDataInfo<Map<String, Object>> list(String keyword, String countryCode, String applyStage, String status,
                                                    String sortBy, String sortOrder, Integer page, Integer pageSize) {
        String tenant = currentTenant();
        int pageNum = pageNum(page);
        int size = pageSize(pageSize);
        StringBuilder where = new StringBuilder(" where tenant_id = ? ");
        List<Object> args = new ArrayList<>();
        args.add(tenant);
        if (keyword != null && !keyword.isBlank()) {
            where.append(" and name like ? ");
            args.add(like(keyword));
        }
        if (countryCode != null && !countryCode.isBlank()) {
            where.append(" and country_code = ? ");
            args.add(countryCode.trim());
        }
        if (applyStage != null && !applyStage.isBlank()) {
            where.append(" and apply_stage = ? ");
            args.add(applyStage.trim());
        }
        if (status != null && !status.isBlank()) {
            String s = status.trim().toLowerCase(Locale.ROOT);
            if (!STATUSES.contains(s)) {
                throw new ServiceException("status 必须为 draft/published/offline", 40001);
            }
            where.append(" and status = ? ");
            args.add(s);
        }
        String col;
        String defOrder;
        String sb = sortBy == null || sortBy.isBlank() ? "sort" : sortBy.trim();
        switch (sb) {
            case "sort" -> { col = "sort"; defOrder = "asc"; }
            case "createdAt" -> { col = "create_time"; defOrder = "desc"; }
            case "updatedAt" -> { col = "update_time"; defOrder = "desc"; }
            default -> throw new ServiceException("sortBy 仅支持 sort/createdAt/updatedAt", 40001);
        }
        String ord = order(sortOrder, defOrder);
        Integer total = jdbc.queryForObject("select count(*) from slx_service_plan " + where, Integer.class, args.toArray());
        List<Object> qargs = new ArrayList<>(args);
        qargs.add(size);
        qargs.add((pageNum - 1) * size);
        List<Map<String, Object>> rows = jdbc.queryForList(
            "select * from slx_service_plan " + where + " order by " + col + " " + ord + ", id desc limit ? offset ?", qargs.toArray());
        List<Map<String, Object>> items = new ArrayList<>();
        for (Map<String, Object> row : rows) {
            items.add(view(row));
        }
        return new TableDataInfo<>(items, total == null ? 0 : total);
    }

    /** API-SERVICE-PLAN-CREATE 新建服务方案（status=draft）。 */
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> create(Map<String, Object> body) {
        String tenant = currentTenant();
        Map<String, Object> v = validateSave(body);
        long id = IdWorker.getId();
        LocalDateTime now = now();
        long uid = LoginHelper.getUserId();
        jdbc.update("""
                insert into slx_service_plan (id, tenant_id, name, country_code, apply_stage, target_audience, included_services,
                    price_min, price_max, price_unit, intro_rich, status, sort, create_by, create_time, update_by, update_time)
                values (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, 'draft', ?, ?, ?, ?, ?)
                """, id, tenant, v.get("name"), v.get("countryCode"), v.get("applyStage"), v.get("targetAudience"),
            v.get("includedServices"), v.get("priceMin"), v.get("priceMax"), v.get("priceUnit"), v.get("introRich"),
            v.get("sort"), uid, now, uid, now);
        return writeResult(id, "draft", now);
    }

    /** API-SERVICE-PLAN-GET 服务方案详情。 */
    public Map<String, Object> get(String idRaw) {
        return view(findRow(currentTenant(), parseId(idRaw, "服务方案 id")));
    }

    /** API-SERVICE-PLAN-UPDATE 编辑服务方案（保留原状态）。 */
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> update(String idRaw, Map<String, Object> body) {
        String tenant = currentTenant();
        long id = parseId(idRaw, "服务方案 id");
        Map<String, Object> row = findRow(tenant, id);
        Map<String, Object> v = validateSave(body);
        LocalDateTime now = now();
        jdbc.update("""
                update slx_service_plan set name = ?, country_code = ?, apply_stage = ?, target_audience = ?, included_services = ?,
                    price_min = ?, price_max = ?, price_unit = ?, intro_rich = ?, sort = ?, update_by = ?, update_time = ?
                where tenant_id = ? and id = ?
                """, v.get("name"), v.get("countryCode"), v.get("applyStage"), v.get("targetAudience"),
            v.get("includedServices"), v.get("priceMin"), v.get("priceMax"), v.get("priceUnit"), v.get("introRich"),
            v.get("sort"), LoginHelper.getUserId(), now, tenant, id);
        return writeResult(id, String.valueOf(row.get("status")), now);
    }

    /** API-SERVICE-PLAN-PUBLISH 发布服务方案（校验必填项与费用区间，写 content_version）。 */
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> publish(String idRaw, Map<String, Object> body) {
        String tenant = currentTenant();
        long id = parseId(idRaw, "服务方案 id");
        Map<String, Object> row = findRow(tenant, id);
        checkExpectedUpdatedAt(body.get("expectedUpdatedAt"), toLdt(row.get("update_time")));
        String remark = optStr(body, "remark", "remark", 255);
        String name = row.get("name") == null ? "" : String.valueOf(row.get("name")).trim();
        if (name.isEmpty()) {
            throw new ServiceException("发布校验失败：方案名不能为空", 40002);
        }
        if (name.length() > 200) {
            throw new ServiceException("发布校验失败：方案名不能超过 200 个字符", 40002);
        }
        BigDecimal min = toDecimal(row.get("price_min"));
        BigDecimal max = toDecimal(row.get("price_max"));
        if (min != null && max != null && max.compareTo(min) < 0) {
            throw new ServiceException("发布校验失败：价格区间上限不能小于下限", 40002);
        }
        LocalDateTime now = now();
        Map<String, Object> snapshot = view(row);
        snapshot.put("status", "published");
        long[] ver = publishVersion(jdbc, tenant, BIZ_TYPE, id, snapshot, remark);
        jdbc.update("update slx_service_plan set status = 'published', update_by = ?, update_time = ? where tenant_id = ? and id = ?",
            LoginHelper.getUserId(), now, tenant, id);
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("id", String.valueOf(id));
        out.put("status", "published");
        out.put("versionId", String.valueOf(ver[0]));
        out.put("versionNo", (int) ver[1]);
        out.put("updatedAt", iso(now));
        return out;
    }

    /** API-SERVICE-PLAN-OFFLINE 下线服务方案（is_current=0，status=offline）。 */
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> offline(String idRaw, Map<String, Object> body) {
        String tenant = currentTenant();
        long id = parseId(idRaw, "服务方案 id");
        Map<String, Object> row = findRow(tenant, id);
        checkExpectedUpdatedAt(body.get("expectedUpdatedAt"), toLdt(row.get("update_time")));
        optStr(body, "remark", "remark", 255);
        String status = String.valueOf(row.get("status")).toLowerCase(Locale.ROOT);
        if (!"published".equals(status)) {
            throw new ServiceException("仅已发布的服务方案可下线", 40901);
        }
        LocalDateTime now = now();
        offlineVersion(jdbc, tenant, BIZ_TYPE, id);
        jdbc.update("update slx_service_plan set status = 'offline', update_by = ?, update_time = ? where tenant_id = ? and id = ?",
            LoginHelper.getUserId(), now, tenant, id);
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("id", String.valueOf(id));
        out.put("status", "offline");
        out.put("updatedAt", iso(now));
        return out;
    }

    // ---------------------------------------------------------------- 内部

    private Map<String, Object> validateSave(Map<String, Object> body) {
        Map<String, Object> v = new LinkedHashMap<>();
        v.put("name", reqStr(body, "name", "方案名", 200));
        v.put("countryCode", optStr(body, "countryCode", "国家/地区代码", 10));
        v.put("applyStage", optStr(body, "applyStage", "申请阶段", 20));
        v.put("targetAudience", optStr(body, "targetAudience", "适用人群", 255));
        List<String> included = optStrList(body, "includedServices", "包含服务");
        for (String s : included) {
            if (s.length() > 200) {
                throw new ServiceException("包含服务单项不能超过 200 个字符", 40001);
            }
        }
        v.put("includedServices", json(included));
        BigDecimal min = optDecimal(body, "priceMin", "价格区间下限");
        BigDecimal max = optDecimal(body, "priceMax", "价格区间上限");
        if (min != null && max != null && max.compareTo(min) < 0) {
            throw new ServiceException("价格区间上限不能小于下限", 40002);
        }
        v.put("priceMin", min);
        v.put("priceMax", max);
        v.put("priceUnit", optStr(body, "priceUnit", "价格单位", 20));
        v.put("introRich", optStr(body, "introRich", "方案简介", 60000));
        Integer sort = optInt(body, "sort", "sort", 0);
        v.put("sort", sort == null ? 0 : sort);
        return v;
    }

    private Map<String, Object> findRow(String tenant, long id) {
        List<Map<String, Object>> rows = jdbc.queryForList(
            "select * from slx_service_plan where tenant_id = ? and id = ?", tenant, id);
        if (rows.isEmpty()) {
            throw new ServiceException("服务方案不存在", 40401);
        }
        return rows.get(0);
    }

    private Map<String, Object> view(Map<String, Object> row) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", strVal(row.get("id")));
        m.put("name", row.get("name"));
        m.put("countryCode", row.get("country_code"));
        m.put("applyStage", row.get("apply_stage"));
        m.put("targetAudience", row.get("target_audience"));
        m.put("includedServices", jsonStrList(row.get("included_services")));
        m.put("priceMin", decimalStr(row.get("price_min")));
        m.put("priceMax", decimalStr(row.get("price_max")));
        m.put("priceUnit", row.get("price_unit"));
        m.put("introRich", row.get("intro_rich"));
        m.put("status", row.get("status") == null ? null : String.valueOf(row.get("status")).toLowerCase(Locale.ROOT));
        m.put("sort", intVal(row.get("sort")) == null ? 0 : intVal(row.get("sort")));
        m.put("createdAt", isoRow(row.get("create_time")));
        m.put("updatedAt", isoRow(row.get("update_time")));
        return m;
    }

    private Map<String, Object> writeResult(long id, String status, LocalDateTime updatedAt) {
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("id", String.valueOf(id));
        out.put("status", status);
        out.put("updatedAt", iso(updatedAt));
        return out;
    }
}

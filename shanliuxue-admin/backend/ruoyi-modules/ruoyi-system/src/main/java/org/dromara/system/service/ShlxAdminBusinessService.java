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
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

import static org.dromara.system.service.ShlxContentSupport.*;

/** 管理端业务域：预约/线索/商品/订单/售后/优惠券/积分/汇款（API-001 crm-*、trade-*、growth-*、finance-*）。 */
@Service
@RequiredArgsConstructor
public class ShlxAdminBusinessService {

    private final ShlxAdminCrudSupport crud;
    private final JdbcTemplate jdbc;

    private static final Set<String> GOODS = Set.of("name", "tagCodes", "coverFileId", "detailRich", "pointsPrice", "cashPrice", "virtualGoods", "deliveryType", "deliveryPayload", "stock", "limitPerUser", "sortWeight");
    private static final Set<String> AFTER_SALE = Set.of("status", "handlerId", "result", "closedAt");
    private static final Set<String> COUPON_TPL = Set.of("name", "faceValue", "threshold", "validType", "validStart", "validEnd", "validDays", "totalQty", "perUserLimit", "applicableScope", "applicableIds", "acquireChannel", "pointsCost", "startAt", "endAt");
    private static final Set<String> ACCOUNT = Set.of("payeeName", "bankName", "bankAccount", "bankAccountCipher", "currency", "remarkRequired", "confirmFileId", "isDefault", "status", "sort");

    // ============================================================ 预约
    public TableDataInfo<Map<String, Object>> appointmentList(Map<String, String> q, Integer page, Integer pageSize) {
        return crud.list("slx_appointment", q, List.of(), "create_time", q.get("createdAtFrom"), q.get("createdAtTo"), null, null, page, pageSize, null, null);
    }
    public Map<String, Object> appointmentGet(String id) {
        Map<String, Object> a = crud.get("slx_appointment", id);
        a.put("logs", jdbc.queryForList("select * from slx_appointment_log where tenant_id=? and appointment_id=? order by id asc", currentTenant(), parseId(id, "id")).stream().map(crud::camelRow).toList());
        return a;
    }
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> appointmentReassign(String id, Map<String, Object> body) {
        long aid = parseId(id, "id"); Map<String, Object> a = crud.get("slx_appointment", id);
        if (body == null || body.get("teacherId") == null) throw new ServiceException("teacherId 必填", 40001);
        long teacherId = parseId(String.valueOf(body.get("teacherId")), "teacherId");
        Map<String, Object> fields = new LinkedHashMap<>();
        fields.put("teacherId", teacherId); fields.put("status", "pending_response");
        fields.put("reassignCount", ((Number) a.getOrDefault("reassignCount", 0)).intValue() + 1);
        crud.setFields("slx_appointment", aid, fields);
        addAppointmentLog(aid, "reassign", body.get("reason") != null ? String.valueOf(body.get("reason")) : "改派老师");
        return appointmentGet(id);
    }
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> appointmentClose(String id, Map<String, Object> body) {
        long aid = parseId(id, "id"); crud.get("slx_appointment", id);
        crud.setFields("slx_appointment", aid, Map.of("status", "closed", "reason", body != null && body.get("reason") != null ? String.valueOf(body.get("reason")) : "管理端关闭"));
        addAppointmentLog(aid, "close", body != null && body.get("reason") != null ? String.valueOf(body.get("reason")) : "管理端关闭");
        return appointmentGet(id);
    }
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> appointmentRemind(String id, Map<String, Object> body) {
        long aid = parseId(id, "id"); crud.get("slx_appointment", id);
        addAppointmentLog(aid, "remind", "管理端发送提醒");
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("appointmentId", String.valueOf(aid)); out.put("reminded", true); out.put("remindedAt", iso(now()));
        return out;
    }
    private void addAppointmentLog(long aid, String action, String remark) {
        jdbc.update("insert into slx_appointment_log (id, tenant_id, appointment_id, action, operator_type, operator_id, remark, create_time, update_time) values (?,?,?,?,?,?,?,?,?)",
            IdWorker.getId(), currentTenant(), aid, action, "admin", LoginHelper.getUserId(), remark, now(), now());
    }

    // ============================================================ 线索
    public TableDataInfo<Map<String, Object>> leadList(Map<String, String> q, Integer page, Integer pageSize) {
        return crud.list("slx_lead", q, List.of("name", "phone_mask"), "create_time", q.get("createdAtFrom"), q.get("createdAtTo"), null, null, page, pageSize, null, null);
    }
    public Map<String, Object> leadGet(String id) {
        Map<String, Object> l = crud.get("slx_lead", id);
        l.put("follows", jdbc.queryForList("select * from slx_lead_follow where tenant_id=? and lead_id=? order by id asc", currentTenant(), parseId(id, "id")).stream().map(crud::camelRow).toList());
        return l;
    }
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> leadAssign(String id, Map<String, Object> body) {
        long lid = parseId(id, "id"); crud.get("slx_lead", id);
        if (body == null || body.get("assigneeId") == null) throw new ServiceException("assigneeId 必填", 40001);
        crud.setFields("slx_lead", lid, Map.of("assigneeId", body.get("assigneeId"), "status", "assigned"));
        return leadGet(id);
    }
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> leadFollow(String id, Map<String, Object> body) {
        long lid = parseId(id, "id"); crud.get("slx_lead", id);
        if (body == null || body.get("content") == null || String.valueOf(body.get("content")).isBlank()) throw new ServiceException("content 必填", 40001);
        LocalDateTime next = parseDateTime(body.get("nextFollowAt") == null ? null : String.valueOf(body.get("nextFollowAt")), "nextFollowAt");
        jdbc.update("insert into slx_lead_follow (id, tenant_id, lead_id, operator_id, content, next_follow_at, create_time, update_time) values (?,?,?,?,?,?,?,?)",
            IdWorker.getId(), currentTenant(), lid, LoginHelper.getUserId(), body.get("content"), next, now(), now());
        crud.setFields("slx_lead", lid, Map.of("contactedAt", now()));
        return leadGet(id);
    }
    public Map<String, Object> leadStatus(String id, Map<String, Object> body) {
        long lid = parseId(id, "id"); crud.get("slx_lead", id);
        String status = body == null || body.get("status") == null ? "" : String.valueOf(body.get("status"));
        if (!List.of("new", "assigned", "contacted", "converted", "lost", "invalid").contains(status)) throw new ServiceException("status 非法", 40001);
        Map<String, Object> f = new LinkedHashMap<>(); f.put("status", status);
        if ("converted".equals(status)) f.put("convertedAt", now());
        crud.setFields("slx_lead", lid, f);
        return leadGet(id);
    }

    // ============================================================ 商品
    public TableDataInfo<Map<String, Object>> goodsList(Map<String, String> q, Integer page, Integer pageSize) {
        return crud.list("slx_goods", q, List.of("name"), "create_time", null, null, q.get("sortBy") != null ? q.get("sortBy") : "sort_weight", q.get("sortOrder") != null ? q.get("sortOrder") : "desc", page, pageSize, null, null);
    }
    public Map<String, Object> goodsCreate(Map<String, Object> body) {
        if (body == null || body.get("name") == null) throw new ServiceException("name 必填", 40001);
        return crud.create("slx_goods", body, GOODS, Map.of("status", "draft", "sortWeight", 0, "stock", 0, "soldCount", 0));
    }
    public Map<String, Object> goodsGet(String id) { return crud.get("slx_goods", id); }
    public Map<String, Object> goodsUpdate(String id, Map<String, Object> body) { return crud.update("slx_goods", id, body, GOODS); }
    public Map<String, Object> goodsDelete(String id) { crud.get("slx_goods", id); return crud.delete("slx_goods", id); }
    public Map<String, Object> goodsPublish(String id) {
        long gid = parseId(id, "id"); crud.get("slx_goods", id);
        crud.setFields("slx_goods", gid, Map.of("status", "published", "publishAt", now()));
        return crud.get("slx_goods", id);
    }
    public Map<String, Object> goodsOffline(String id) { long gid = parseId(id, "id"); crud.get("slx_goods", id); crud.setFields("slx_goods", gid, Map.of("status", "offline")); return crud.get("slx_goods", id); }
    public Map<String, Object> goodsSort(String id, Map<String, Object> body) {
        long gid = parseId(id, "id"); crud.get("slx_goods", id);
        Object sw = body == null ? null : (body.get("sortWeight") != null ? body.get("sortWeight") : body.get("sort"));
        if (sw == null) throw new ServiceException("sortWeight 必填", 40001);
        crud.setFields("slx_goods", gid, Map.of("sortWeight", sw));
        return crud.get("slx_goods", id);
    }

    // ============================================================ 订单
    public TableDataInfo<Map<String, Object>> orderList(Map<String, String> q, Integer page, Integer pageSize) {
        return crud.list("slx_order", q, List.of("order_no"), "create_time", q.get("createdAtFrom"), q.get("createdAtTo"), null, null, page, pageSize, null, null);
    }
    public Map<String, Object> orderGet(String id) {
        Map<String, Object> o = crud.get("slx_order", id);
        long oid = parseId(id, "id");
        o.put("items", jdbc.queryForList("select * from slx_order_item where tenant_id=? and order_id=?", currentTenant(), oid).stream().map(crud::camelRow).toList());
        o.put("deliveries", jdbc.queryForList("select * from slx_order_delivery where tenant_id=? and order_id=? order by id asc", currentTenant(), oid).stream().map(crud::camelRow).toList());
        o.put("logs", jdbc.queryForList("select * from slx_order_status_log where tenant_id=? and order_id=? order by id asc", currentTenant(), oid).stream().map(crud::camelRow).toList());
        return o;
    }
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> orderShip(String id, Map<String, Object> body) {
        long oid = parseId(id, "id"); Map<String, Object> o = crud.get("slx_order", id);
        String st = String.valueOf(o.get("status"));
        if (!List.of("paid", "pending_ship", "pending_delivery").contains(st)) throw new ServiceException("当前订单状态不可发货: " + st, 40901);
        if (body == null || body.get("deliveryType") == null) throw new ServiceException("deliveryType 必填", 40001);
        jdbc.update("insert into slx_order_delivery (id, tenant_id, order_id, delivery_type, delivery_payload_snapshot, status, operator_type, operator_id, create_time, update_time) values (?,?,?,?,?,?,?,?,?,?)",
            IdWorker.getId(), currentTenant(), oid, body.get("deliveryType"), body.get("deliveryPayload") == null ? null : json(body.get("deliveryPayload")), "success", "admin", LoginHelper.getUserId(), now(), now());
        crud.setFields("slx_order", oid, Map.of("status", "delivered", "deliveredAt", now()));
        addOrderLog(oid, st, "delivered", "ship", body.get("remark") == null ? null : String.valueOf(body.get("remark")));
        return orderGet(id);
    }
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> orderClose(String id, Map<String, Object> body) {
        long oid = parseId(id, "id"); Map<String, Object> o = crud.get("slx_order", id);
        String st = String.valueOf(o.get("status"));
        if (List.of("completed", "cancelled", "closed", "refunded").contains(st)) throw new ServiceException("当前订单状态不可关闭", 40901);
        String reason = body != null && body.get("reason") != null ? String.valueOf(body.get("reason")) : "管理端关闭";
        crud.setFields("slx_order", oid, Map.of("status", "cancelled", "cancelReason", reason));
        addOrderLog(oid, st, "cancelled", "close", reason);
        return orderGet(id);
    }
    public Map<String, Object> orderRemark(String id, Map<String, Object> body) {
        long oid = parseId(id, "id"); crud.get("slx_order", id);
        crud.setFields("slx_order", oid, Map.of("remark", body != null && body.get("remark") != null ? String.valueOf(body.get("remark")) : ""));
        return orderGet(id);
    }
    public Map<String, Object> orderReconciliation(Map<String, String> q) {
        String from = q.get("dateFrom") != null ? q.get("dateFrom") : q.get("createdAtFrom");
        String to = q.get("dateTo") != null ? q.get("dateTo") : q.get("createdAtTo");
        StringBuilder w = new StringBuilder(" where tenant_id=? "); List<Object> args = new ArrayList<>(); args.add(currentTenant());
        LocalDateTime df = parseDateTime(from, "dateFrom"), dt = parseDateTime(to, "dateTo");
        if (df != null) { w.append(" and create_time>=? "); args.add(df); }
        if (dt != null) { w.append(" and create_time<=? "); args.add(dt); }
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("totalOrders", jdbc.queryForObject("select count(*) from slx_order" + w, Long.class, args.toArray()));
        out.put("paidOrders", jdbc.queryForObject("select count(*) from slx_order" + w + " and paid_at is not null", Long.class, args.toArray()));
        out.put("paidAmount", jdbc.queryForObject("select coalesce(sum(paid_amount),0) from slx_order" + w + " and paid_at is not null", BigDecimal.class, args.toArray()));
        out.put("refundCount", jdbc.queryForObject("select count(*) from slx_order" + w + " and status='refunded'", Long.class, args.toArray()));
        List<Map<String, Object>> channels = new ArrayList<>();
        for (Map<String, Object> r : jdbc.queryForList("select coalesce(pay_channel,'unknown') pay_channel, count(*) cnt, coalesce(sum(paid_amount),0) amount from slx_order" + w + " and paid_at is not null group by pay_channel", args.toArray())) {
            channels.add(crud.camelRow(r));
        }
        out.put("channels", channels);
        return out;
    }
    private void addOrderLog(long oid, String from, String to, String action, String remark) {
        jdbc.update("insert into slx_order_status_log (id, tenant_id, order_id, from_status, to_status, action, operator_type, operator_id, remark, create_time, update_time) values (?,?,?,?,?,?,?,?,?,?,?)",
            IdWorker.getId(), currentTenant(), oid, from, to, action, "admin", LoginHelper.getUserId(), remark, now(), now());
    }

    // ============================================================ 售后
    public TableDataInfo<Map<String, Object>> afterSaleList(Map<String, String> q, Integer page, Integer pageSize) {
        return crud.list("slx_after_sale_ticket", q, List.of("ticket_no"), "create_time", null, null, null, null, page, pageSize, null, null);
    }
    public Map<String, Object> afterSaleCreate(Map<String, Object> body) {
        if (body == null || body.get("orderId") == null || body.get("type") == null) throw new ServiceException("orderId 与 type 必填", 40001);
        Map<String, Object> b = new HashMap<>(body);
        b.put("ticketNo", "AS" + LocalDate.now().format(DateTimeFormatter.BASIC_ISO_DATE) + String.format("%06d", IdWorker.getId() % 1000000));
        return crud.create("slx_after_sale_ticket", b, Set.of("ticketNo", "orderId", "type", "description", "status", "handlerId", "result"), Map.of("status", "pending"));
    }
    public Map<String, Object> afterSaleGet(String id) { return crud.get("slx_after_sale_ticket", id); }
    public Map<String, Object> afterSaleUpdate(String id, Map<String, Object> body) {
        crud.get("slx_after_sale_ticket", id);
        Map<String, Object> out = crud.update("slx_after_sale_ticket", id, body, AFTER_SALE);
        crud.setFields("slx_after_sale_ticket", parseId(id, "id"), Map.of("handlerId", LoginHelper.getUserId()));
        return out;
    }

    // ============================================================ 优惠券模板与发放
    public TableDataInfo<Map<String, Object>> couponTplList(Map<String, String> q, Integer page, Integer pageSize) {
        return crud.list("slx_coupon_template", q, List.of("name"), "create_time", q.get("createdAtFrom"), q.get("createdAtTo"), null, null, page, pageSize, null, null);
    }
    public Map<String, Object> couponTplCreate(Map<String, Object> body) {
        if (body == null || body.get("name") == null || body.get("faceValue") == null) throw new ServiceException("name 与 faceValue 必填", 40001);
        return crud.create("slx_coupon_template", body, COUPON_TPL, Map.of("status", "draft", "issuedQty", 0));
    }
    public Map<String, Object> couponTplGet(String id) { return crud.get("slx_coupon_template", id); }
    public Map<String, Object> couponTplUpdate(String id, Map<String, Object> body) {
        Map<String, Object> t = crud.get("slx_coupon_template", id);
        if (!"draft".equals(String.valueOf(t.get("status")))) throw new ServiceException("仅草稿模板可编辑", 40901);
        return crud.update("slx_coupon_template", id, body, COUPON_TPL);
    }
    public Map<String, Object> couponTplPublish(String id, Map<String, Object> body) {
        long tid = parseId(id, "id"); Map<String, Object> t = crud.get("slx_coupon_template", id);
        if (!"draft".equals(String.valueOf(t.get("status")))) throw new ServiceException("仅草稿模板可发布", 40901);
        crud.setFields("slx_coupon_template", tid, Map.of("status", "active"));
        return crud.get("slx_coupon_template", id);
    }
    public Map<String, Object> couponTplStop(String id, Map<String, Object> body) {
        long tid = parseId(id, "id"); crud.get("slx_coupon_template", id);
        crud.setFields("slx_coupon_template", tid, Map.of("status", "stopped"));
        return crud.get("slx_coupon_template", id);
    }
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> couponGrant(Map<String, Object> body) {
        if (body == null || body.get("templateId") == null) throw new ServiceException("templateId 必填", 40001);
        Map<String, Object> tpl = crud.get("slx_coupon_template", String.valueOf(body.get("templateId")));
        if (!"active".equals(String.valueOf(tpl.get("status")))) throw new ServiceException("优惠券模板未启用", 40901);
        if (!(body.get("recipients") instanceof List<?> list) || list.isEmpty()) throw new ServiceException("recipients 必填且非空", 40001);
        int quantity = body.get("quantity") == null ? 1 : Integer.parseInt(String.valueOf(body.get("quantity")));
        if (quantity < 1) throw new ServiceException("quantity 必须 >= 1", 40001);
        int totalQty = ((Number) tpl.getOrDefault("totalQty", 0)).intValue();
        Set<String> seen = new HashSet<>();
        List<Map<String, Object>> results = new ArrayList<>();
        int success = 0, failure = 0;
        for (Object o : list) {
            String key = o instanceof Map<?,?> m ? String.valueOf(m.get("userId") != null ? m.get("userId") : m.get("phone")) : String.valueOf(o);
            if (!seen.add(key)) continue;
            Map<String, Object> r = new LinkedHashMap<>();
            r.put("recipient", key);
            try {
                Long uid = null;
                if (o instanceof Map<?,?> m && m.get("userId") != null) uid = parseId(String.valueOf(m.get("userId")), "userId");
                if (uid == null) throw new ServiceException("用户不存在", 40001);
                if (jdbc.queryForList("select id from slx_app_user where tenant_id=? and id=?", currentTenant(), uid).isEmpty()) throw new ServiceException("用户不存在", 40001);
                int issued = ((Number) tpl.getOrDefault("issuedQty", 0)).intValue();
                if (totalQty > 0 && issued + quantity > totalQty) throw new ServiceException("优惠券库存不足", 40901);
                List<String> ids = new ArrayList<>();
                for (int i = 0; i < quantity; i++) {
                    long cid = IdWorker.getId();
                    jdbc.update("insert into slx_coupon_instance (id, tenant_id, template_id, user_id, status, valid_start, valid_end, source, create_time, update_time) values (?,?,?,?,?,?,?,?,?,?)",
                        cid, currentTenant(), parseId(String.valueOf(tpl.get("id")), "templateId"), uid, "unused",
                        tpl.get("startAt") != null ? tpl.get("startAt") : now(), tpl.get("endAt"), "admin_grant", now(), now());
                    ids.add(String.valueOf(cid));
                }
                jdbc.update("update slx_coupon_template set issued_qty=issued_qty+?, update_time=? where tenant_id=? and id=?", quantity, now(), currentTenant(), parseId(String.valueOf(tpl.get("id")), "templateId"));
                tpl = crud.get("slx_coupon_template", String.valueOf(tpl.get("id")));
                r.put("success", true); r.put("couponInstanceIds", ids); r.put("reason", null);
                success++;
            } catch (Exception e) {
                r.put("success", false); r.put("reason", e.getMessage()); failure++;
            }
            results.add(r);
        }
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("total", results.size()); out.put("successCount", success); out.put("failureCount", failure); out.put("results", results);
        return out;
    }
    public Map<String, Object> couponRevoke(String id, Map<String, Object> body) {
        long cid = parseId(id, "id"); Map<String, Object> c = crud.get("slx_coupon_instance", id);
        if (body == null || body.get("reason") == null || String.valueOf(body.get("reason")).isBlank()) throw new ServiceException("reason 必填", 40001);
        if (!"unused".equals(String.valueOf(c.get("status")))) throw new ServiceException("仅未使用优惠券可回收", 40901);
        crud.setFields("slx_coupon_instance", cid, Map.of("status", "revoked"));
        Map<String, Object> out = new LinkedHashMap<>(); out.put("couponInstanceId", String.valueOf(cid)); out.put("status", "revoked");
        return out;
    }

    // ============================================================ 积分规则/流水/调整
    public Map<String, Object> pointsRulesGet() {
        List<Map<String, Object>> items = jdbc.queryForList("select * from slx_points_rule where tenant_id=? order by id asc", currentTenant()).stream().map(crud::camelRow).toList();
        Map<String, Object> out = new LinkedHashMap<>(); out.put("items", items); out.put("updatedAt", items.isEmpty() ? null : items.get(0).get("updateTime"));
        return out;
    }
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> pointsRulesUpdate(Map<String, Object> body) {
        if (body == null || !(body.get("items") instanceof List<?> list)) throw new ServiceException("items 必填且为数组", 40001);
        jdbc.update("delete from slx_points_rule where tenant_id=?", currentTenant());
        for (Object o : list) if (o instanceof Map<?,?> m) {
            if (m.get("ruleKey") == null) throw new ServiceException("ruleKey 必填", 40001);
            jdbc.update("insert into slx_points_rule (id, tenant_id, rule_type, rule_key, name, reward_points, daily_limit, config_json, status, create_time, update_time) values (?,?,?,?,?,?,?,?,?,?,?)",
                IdWorker.getId(), currentTenant(), m.get("ruleType") != null ? m.get("ruleType") : "sign_in", m.get("ruleKey"), m.get("name"), m.get("rewardPoints") != null ? m.get("rewardPoints") : m.get("reward"), m.get("dailyLimit"), m.get("config") == null ? null : json(m.get("config")), m.get("status") != null ? m.get("status") : "active", now(), now());
        }
        return pointsRulesGet();
    }
    public TableDataInfo<Map<String, Object>> pointsLedger(Map<String, String> q, Integer page, Integer pageSize) {
        return crud.list("slx_points_ledger", q, List.of(), "create_time", q.get("createdAtFrom"), q.get("createdAtTo"), null, null, page, pageSize, null, null);
    }
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> pointsAdjustCreate(Map<String, Object> body) {
        if (body == null || body.get("userId") == null || body.get("amount") == null || body.get("reason") == null) throw new ServiceException("userId、amount、reason 必填", 40001);
        long uid = parseId(String.valueOf(body.get("userId")), "userId");
        long amount = Long.parseLong(String.valueOf(body.get("amount")));
        if (amount == 0) throw new ServiceException("amount 不可为 0", 40001);
        if (jdbc.queryForList("select id from slx_app_user where tenant_id=? and id=?", currentTenant(), uid).isEmpty()) throw new ServiceException("用户不存在", 40401);
        long me = LoginHelper.getUserId();
        boolean needApproval = Math.abs(amount) >= 1000;
        String status = needApproval ? "pending" : "approved";
        Map<String, Object> b = new LinkedHashMap<>();
        b.put("userId", String.valueOf(uid)); b.put("amount", amount); b.put("reason", body.get("reason")); b.put("status", status); b.put("applicantId", String.valueOf(me));
        Map<String, Object> row = crud.create("slx_points_adjustment", b, Set.of("userId", "amount", "reason", "status", "applicantId"), null);
        if (!needApproval) applyAdjustment(row);
        return crud.get("slx_points_adjustment", String.valueOf(row.get("id")));
    }
    public TableDataInfo<Map<String, Object>> pointsAdjustList(Map<String, String> q, Integer page, Integer pageSize) {
        return crud.list("slx_points_adjustment", q, List.of(), "create_time", q.get("createdAtFrom"), q.get("createdAtTo"), null, null, page, pageSize, null, null);
    }
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> pointsAdjustDecision(String id, Map<String, Object> body) {
        long aid = parseId(id, "id"); Map<String, Object> adj = crud.get("slx_points_adjustment", id);
        if (!"pending".equals(String.valueOf(adj.get("status")))) throw new ServiceException("仅待审批调整单可处理", 40901);
        String action = body == null || body.get("action") == null ? "" : String.valueOf(body.get("action"));
        boolean approve = List.of("approve", "approved", "pass").contains(action);
        if (!approve && !List.of("reject", "rejected").contains(action)) throw new ServiceException("action 仅支持 approve/reject", 40001);
        long me = LoginHelper.getUserId();
        if (String.valueOf(me).equals(String.valueOf(adj.get("applicantId")))) throw new ServiceException("申请人与审批人不得相同", 40901);
        if (approve) {
            crud.setFields("slx_points_adjustment", aid, Map.of("status", "approved", "approverId", me, "approvedAt", now()));
            applyAdjustment(adj);
        } else {
            crud.setFields("slx_points_adjustment", aid, Map.of("status", "rejected", "approverId", me, "approvedAt", now(), "rejectReason", body != null && body.get("reason") != null ? String.valueOf(body.get("reason")) : null));
        }
        return crud.get("slx_points_adjustment", id);
    }
    private void applyAdjustment(Map<String, Object> adj) {
        long uid = parseId(String.valueOf(adj.get("userId")), "userId");
        long amount = Long.parseLong(String.valueOf(adj.get("amount")));
        List<Map<String, Object>> users = jdbc.queryForList("select points_balance from slx_app_user where tenant_id=? and id=? for update", currentTenant(), uid);
        if (users.isEmpty()) throw new ServiceException("用户不存在", 40401);
        long balance = ((Number) users.get(0).getOrDefault("points_balance", 0)).longValue();
        long after = balance + amount;
        if (after < 0) throw new ServiceException("积分余额不足", 40901);
        jdbc.update("update slx_app_user set points_balance=?, update_time=? where tenant_id=? and id=?", after, now(), currentTenant(), uid);
        jdbc.update("insert into slx_points_ledger (id, tenant_id, user_id, change_type, change_amount, balance_after, biz_type, biz_id, remark, operator_id, create_time, update_time) values (?,?,?,?,?,?,?,?,?,?,?,?)",
            IdWorker.getId(), currentTenant(), uid, "adjust", amount, after, "points_adjustment", adj.get("id"), adj.get("reason"), adj.get("applicantId"), now(), now());
    }

    // ============================================================ 汇款账户
    public TableDataInfo<Map<String, Object>> accountList(Map<String, String> q, Integer page, Integer pageSize) {
        return crud.list("slx_remittance_account", q, List.of("payee_name", "bank_name"), null, null, null, "sort", "asc", page, pageSize, null, null);
    }
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> accountCreate(Map<String, Object> body) {
        if (body == null || body.get("payeeName") == null || body.get("bankName") == null || (body.get("bankAccount") == null && body.get("bankAccountCipher") == null)) throw new ServiceException("payeeName、bankName、bankAccount 必填", 40001);
        Map<String, Object> b = new HashMap<>(body);
        String acct = String.valueOf(body.get("bankAccount") != null ? body.get("bankAccount") : body.get("bankAccountCipher"));
        b.put("bankAccountCipher", acct); b.put("bankAccountMask", mask(acct)); b.put("bankAccountHash", sha256(acct));
        if (Integer.valueOf(1).equals(toInt(b.get("isDefault")))) jdbc.update("update slx_remittance_account set is_default=0 where tenant_id=?", currentTenant());
        return crud.create("slx_remittance_account", b, ACCOUNT, Map.of("status", "active", "sort", 0, "currency", "CNY"));
    }
    public Map<String, Object> accountGet(String id) { return crud.get("slx_remittance_account", id); }
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> accountUpdate(String id, Map<String, Object> body) {
        crud.get("slx_remittance_account", id);
        Map<String, Object> b = body == null ? new HashMap<>() : new HashMap<>(body);
        if (b.get("bankAccount") != null) {
            String acct = String.valueOf(b.get("bankAccount"));
            b.put("bankAccountCipher", acct); b.put("bankAccountMask", mask(acct)); b.put("bankAccountHash", sha256(acct));
        }
        if (Integer.valueOf(1).equals(toInt(b.get("isDefault")))) jdbc.update("update slx_remittance_account set is_default=0 where tenant_id=? and id<>?", currentTenant(), parseId(id, "id"));
        return crud.update("slx_remittance_account", id, b, ACCOUNT);
    }
    public Map<String, Object> accountAppConfig() {
        List<Map<String, Object>> rows = jdbc.queryForList("select * from slx_remittance_account where tenant_id=? and status='active' order by is_default desc, sort asc limit 1", currentTenant());
        if (rows.isEmpty()) throw new ServiceException("汇款账户未配置", 40401);
        Map<String, Object> r = crud.camelRow(rows.get(0));
        r.remove("bankAccountCipher"); r.remove("bankAccountHash");
        return r;
    }

    // ============================================================ 汇款记录审核
    public TableDataInfo<Map<String, Object>> remittanceList(Map<String, String> q, Integer page, Integer pageSize) {
        return crud.list("slx_remittance_record", q, List.of(), "create_time", q.get("createdAtFrom"), q.get("createdAtTo"), null, null, page, pageSize, null, null);
    }
    public Map<String, Object> remittanceGet(String id) {
        Map<String, Object> r = crud.get("slx_remittance_record", id);
        r.put("logs", jdbc.queryForList("select * from slx_remittance_review_log where tenant_id=? and record_id=? order by id asc", currentTenant(), parseId(id, "id")).stream().map(crud::camelRow).toList());
        return r;
    }
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> remittanceReview(String id, Map<String, Object> body) {
        long rid = parseId(id, "id"); Map<String, Object> rec = crud.get("slx_remittance_record", id);
        String status = String.valueOf(rec.get("status"));
        if (!List.of("pending", "pending_review", "submitted").contains(status)) throw new ServiceException("当前状态不可初审: " + status, 40901);
        String action = body == null || body.get("action") == null ? "" : String.valueOf(body.get("action"));
        String remark = body != null && body.get("remark") != null ? String.valueOf(body.get("remark")) : null;
        long me = LoginHelper.getUserId();
        Map<String, Object> f = new LinkedHashMap<>(); f.put("firstReviewerId", me); f.put("firstReviewedAt", now());
        String to;
        if (List.of("approve", "approved", "pass").contains(action)) {
            boolean recheck = toInt(rec.get("recheckRequired")) == 1;
            to = recheck ? "pending_recheck" : "approved";
            if (!recheck) { f.put("reviewerId", me); f.put("reviewedAt", now()); }
        } else if (List.of("reject", "rejected").contains(action)) {
            to = "rejected"; f.put("rejectReason", remark);
        } else throw new ServiceException("action 仅支持 approve/reject", 40001);
        f.put("status", to);
        crud.setFields("slx_remittance_record", rid, f);
        addRemitLog(rid, "review_" + action, remark);
        return remittanceGet(id);
    }
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> remittanceRecheck(String id, Map<String, Object> body) {
        long rid = parseId(id, "id"); Map<String, Object> rec = crud.get("slx_remittance_record", id);
        if (!"pending_recheck".equals(String.valueOf(rec.get("status")))) throw new ServiceException("当前状态不可复核", 40901);
        String action = body == null || body.get("action") == null ? "" : String.valueOf(body.get("action"));
        String remark = body != null && body.get("remark") != null ? String.valueOf(body.get("remark")) : null;
        long me = LoginHelper.getUserId();
        Map<String, Object> f = new LinkedHashMap<>(); f.put("reviewerId", me); f.put("reviewedAt", now());
        String to;
        if (List.of("approve", "approved", "pass").contains(action)) to = "approved";
        else if (List.of("reject", "rejected").contains(action)) { to = "rejected"; f.put("rejectReason", remark); }
        else throw new ServiceException("action 仅支持 approve/reject", 40001);
        f.put("status", to);
        int round = ((Number) rec.getOrDefault("reviewRound", 0)).intValue() + 1;
        f.put("reviewRound", round);
        crud.setFields("slx_remittance_record", rid, f);
        addRemitLog(rid, "recheck_" + action, remark);
        return remittanceGet(id);
    }
    public Map<String, Object> remittanceStatistics(Map<String, String> q) {
        StringBuilder w = new StringBuilder(" where tenant_id=? "); List<Object> args = new ArrayList<>(); args.add(currentTenant());
        LocalDateTime df = parseDateTime(q.get("dateFrom") != null ? q.get("dateFrom") : q.get("createdAtFrom"), "dateFrom");
        LocalDateTime dt = parseDateTime(q.get("dateTo") != null ? q.get("dateTo") : q.get("createdAtTo"), "dateTo");
        if (df != null) { w.append(" and create_time>=? "); args.add(df); }
        if (dt != null) { w.append(" and create_time<=? "); args.add(dt); }
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("totalCount", jdbc.queryForObject("select count(*) from slx_remittance_record" + w, Long.class, args.toArray()));
        out.put("totalAmount", jdbc.queryForObject("select coalesce(sum(amount),0) from slx_remittance_record" + w, BigDecimal.class, args.toArray()));
        List<Map<String, Object>> byStatus = new ArrayList<>();
        for (Map<String, Object> r : jdbc.queryForList("select status, count(*) cnt, coalesce(sum(amount),0) amount from slx_remittance_record" + w + " group by status", args.toArray())) byStatus.add(crud.camelRow(r));
        out.put("byStatus", byStatus);
        return out;
    }
    private void addRemitLog(long rid, String action, String remark) {
        jdbc.update("insert into slx_remittance_review_log (id, tenant_id, record_id, action, remark, operator_id, create_time, update_time) values (?,?,?,?,?,?,?,?)",
            IdWorker.getId(), currentTenant(), rid, action, remark, LoginHelper.getUserId(), now(), now());
    }

    private int toInt(Object v) { if (v == null) return 0; if (v instanceof Boolean b) return b ? 1 : 0; try { return Integer.parseInt(String.valueOf(v)); } catch (Exception e) { return 0; } }
    private String mask(String acct) { String s = acct.replaceAll("\\s+", ""); return s.length() <= 4 ? "****" : "****" + s.substring(s.length() - 4); }
    private String sha256(String s) { try { byte[] d = MessageDigest.getInstance("SHA-256").digest(s.getBytes(StandardCharsets.UTF_8)); StringBuilder b = new StringBuilder(); for (byte x : d) b.append(String.format("%02x", x)); return b.toString(); } catch (Exception e) { return s; } }
}

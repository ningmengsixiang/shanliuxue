package org.dromara.shlxapp.service;

import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.exception.ServiceException;
import org.dromara.common.redis.utils.RedisUtils;
import org.dromara.shlxapp.support.AppView;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

/**
 * App 订单服务（API-APP-ORDER-001..008）。
 *
 * <p>金额均由服务端计算：实付 = 商品总价 + 运费 − 优惠券抵扣；积分兑换扣减积分余额并写 slx_points_ledger，
 * 积分不足返回 42213 且不生成订单。待付款订单 15 分钟倒计时（pay_expire_at）。
 * 状态机：PENDING_PAYMENT → PENDING_SHIPMENT（实物）/ PENDING_RECEIPT（虚拟）→ PENDING_REVIEW → COMPLETED；
 * 待付款可取消（回滚库存与优惠券）。</p>
 */
@Service
@RequiredArgsConstructor
public class AppOrderService {

    private static final String TENANT = "000000";
    private static final String IDEM_PREFIX = "shlx:app:order:idem:";
    private static final String IDEM_PAY_PREFIX = "shlx:app:order:pay:idem:";
    private static final DateTimeFormatter NO_FMT = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");

    private final JdbcTemplate jdbc;
    private final AppFileUrlResolver fileUrlResolver;

    // ================================================================ ORDER-001 preview

    /** API-APP-ORDER-001：确认订单预览（金额服务端计算，不生成订单）。 */
    public Map<String, Object> preview(long userId, Map<String, Object> body) {
        Quote q = quote(userId, body);
        Map<String, Object> out = new LinkedHashMap<>();
        List<Map<String, Object>> items = new ArrayList<>();
        for (Line l : q.lines) {
            items.add(goodsSummary(l.goods));
        }
        out.put("items", items);
        out.put("goodsTotal", money(q.goodsTotal));
        out.put("shippingFee", money(q.shippingFee));
        out.put("couponDiscount", money(q.couponDiscount));
        out.put("payable", money(q.payable));
        out.put("pointsTotal", q.pointsTotal);
        out.put("availablePoints", q.availablePoints);
        out.put("payablePoints", "POINTS".equals(q.payChannel) ? q.pointsTotal : null);
        out.put("paymentOptions", q.paymentOptions);
        out.put("nonReturnableNotice", "虚拟商品一经兑换不支持退换；积分兑换后不可撤销。");
        if (q.couponInstanceId != null) {
            out.put("couponInstanceId", String.valueOf(q.couponInstanceId));
        }
        return out;
    }

    // ================================================================ ORDER-002 create

    /** API-APP-ORDER-002：创建订单（现金支付或积分兑换；Idempotency-Key 24h 幂等）。 */
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> create(long userId, String idempotencyKey, Map<String, Object> body) {
        if (idempotencyKey == null || idempotencyKey.isBlank() || idempotencyKey.trim().length() > 128) {
            throw new ServiceException("缺少幂等键 Idempotency-Key", 400);
        }
        String cacheKey = IDEM_PREFIX + userId + ":" + idempotencyKey.trim();
        Object cached = RedisUtils.getCacheObject(cacheKey);
        if (cached != null) {
            Long hitId = AppView.longVal(cached);
            if (hitId != null) {
                return detail(userId, String.valueOf(hitId));
            }
        }
        Quote q = quote(userId, body);
        boolean pointsPay = "POINTS".equals(q.payChannel);
        if (pointsPay) {
            if (q.couponDiscount.signum() > 0 || q.couponInstanceId != null) {
                throw new ServiceException("积分兑换不支持使用优惠券", 400);
            }
            if (q.pointsTotal == null || q.pointsTotal <= 0) {
                throw new ServiceException("该商品不支持积分兑换", 400);
            }
            if (q.availablePoints < q.pointsTotal) {
                throw new ServiceException("积分不足", 42213);
            }
        }
        for (Line l : q.lines) {
            Integer stock = AppView.intVal(l.goods.get("stock"));
            if (stock != null && l.quantity > stock) {
                throw new ServiceException("库存不足", 400);
            }
        }
        long orderId = IdWorker.getId();
        String orderNo = "SLX" + LocalDateTime.now().format(NO_FMT) + String.format("%04d", ThreadLocalRandom.current().nextInt(10000));
        LocalDateTime now = LocalDateTime.now();
        String status;
        LocalDateTime payExpireAt = null;
        if (pointsPay) {
            boolean allVirtual = true;
            for (Line l : q.lines) {
                Integer vg = AppView.intVal(l.goods.get("virtual_goods"));
                if (vg == null || vg != 1) {
                    allVirtual = false;
                }
            }
            status = allVirtual ? "pending_receipt" : "pending_shipment";
        } else {
            status = "pending_payment";
            payExpireAt = now.plusMinutes(15);
        }
        BigDecimal goodsTotal = q.goodsTotal.setScale(2, RoundingMode.HALF_UP);
        BigDecimal shipping = q.shippingFee.setScale(2, RoundingMode.HALF_UP);
        BigDecimal discount = q.couponDiscount.setScale(2, RoundingMode.HALF_UP);
        BigDecimal payable = q.payable.setScale(2, RoundingMode.HALF_UP);
        BigDecimal paidAmount = pointsPay ? BigDecimal.ZERO : BigDecimal.ZERO;

        // 库存扣减（有库存限制的商品）
        for (Line l : q.lines) {
            Integer stock = AppView.intVal(l.goods.get("stock"));
            if (stock != null) {
                int updated = jdbc.update("update slx_goods set stock = stock - ?, update_time = now(3) "
                    + "where tenant_id = ? and id = ? and stock >= ?", l.quantity, TENANT, l.goods.get("id"), l.quantity);
                if (updated == 0) {
                    throw new ServiceException("库存不足", 400);
                }
            }
        }
        // 优惠券核销（须为未使用且未过期）
        if (q.couponInstanceId != null) {
            int updated = jdbc.update("update slx_coupon_instance set status = 'used', used_order_id = ?, used_at = now(3), update_time = now(3) "
                + "where tenant_id = ? and id = ? and user_id = ? and status = 'unused' and valid_end >= now(3)",
                orderId, TENANT, q.couponInstanceId, userId);
            if (updated == 0) {
                throw new ServiceException("优惠券不可用", 400);
            }
        }
        // 积分扣减（不足 42213，事务回滚不生成订单）
        int balanceAfter = 0;
        if (pointsPay) {
            int updated = jdbc.update("update slx_app_user set points_balance = points_balance - ?, update_time = now(3) "
                + "where tenant_id = ? and id = ? and points_balance >= ?", q.pointsTotal, TENANT, userId, q.pointsTotal);
            if (updated == 0) {
                throw new ServiceException("积分不足", 42213);
            }
            Integer bal = jdbc.queryForObject("select points_balance from slx_app_user where tenant_id = ? and id = ?", Integer.class, TENANT, userId);
            balanceAfter = bal == null ? 0 : bal;
        }
        jdbc.update("""
                insert into slx_order (id, tenant_id, order_no, user_id, goods_amount, freight_amount, coupon_discount,
                    payable_amount, paid_amount, pay_channel, coupon_id, points_amount, status, pay_expire_at, paid_at,
                    create_time, update_time)
                values (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, now(3), now(3))
                """, orderId, TENANT, orderNo, userId, goodsTotal, shipping, discount, payable, paidAmount,
            q.payChannel, q.couponInstanceId, pointsPay ? q.pointsTotal : null, status, payExpireAt, pointsPay ? now : null);
        for (Line l : q.lines) {
            BigDecimal unit = l.cashPrice == null ? BigDecimal.ZERO : l.cashPrice;
            BigDecimal amount = unit.multiply(BigDecimal.valueOf(l.quantity)).setScale(2, RoundingMode.HALF_UP);
            jdbc.update("""
                    insert into slx_order_item (id, tenant_id, order_id, goods_id, goods_name, cover_file_id, unit_price,
                        points_price, quantity, amount, create_time, update_time)
                    values (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, now(3), now(3))
                    """, IdWorker.getId(), TENANT, orderId, l.goods.get("id"), l.goods.get("name"), l.goods.get("cover_file_id"),
                unit, AppView.intVal(l.goods.get("points_price")), l.quantity, amount);
        }
        if (pointsPay) {
            // 积分兑换：立即扣减积分、确认支付、增加销量、写支付流水与积分台账
            Integer pointsTotal = q.pointsTotal;
            jdbc.update("insert into slx_points_ledger (id, tenant_id, user_id, change_type, change_amount, balance_after, "
                    + "biz_type, biz_id, remark, operator_id, create_time, update_time) values (?, ?, ?, 'exchange', ?, ?, 'order', ?, ?, ?, now(3), now(3))",
                IdWorker.getId(), TENANT, userId, -pointsTotal, balanceAfter, orderId, "积分兑换订单 " + orderNo, userId);
            jdbc.update("insert into slx_payment_record (id, tenant_id, order_id, channel, transaction_no, amount, points, status, paid_at, raw_json, create_time, update_time) "
                    + "values (?, ?, ?, 'POINTS', ?, 0.00, ?, 'success', now(3), '{\"mock\":true}', now(3), now(3))",
                IdWorker.getId(), TENANT, orderId, "PTS" + orderId, pointsTotal);
            incrementSold(q.lines);
            logStatus(orderId, null, status, "create", userId, "积分兑换下单");
            logStatus(orderId, "pending_payment", status, "pay", userId, "积分兑换自动支付");
        } else {
            logStatus(orderId, null, status, "create", userId, "创建订单");
        }
        if ("CART".equals(q.source) && !q.cartItemIds.isEmpty()) {
            for (Long cid : q.cartItemIds) {
                jdbc.update("delete from slx_cart_item where tenant_id = ? and user_id = ? and id = ?", TENANT, userId, cid);
            }
        }
        RedisUtils.setCacheObject(cacheKey, String.valueOf(orderId), Duration.ofHours(24));
        return detail(userId, String.valueOf(orderId));
    }

    // ================================================================ ORDER-004 list

    /** API-APP-ORDER-004：我的订单列表（状态 Tab + 游标分页）。 */
    public Map<String, Object> list(long userId, String statusRaw, String cursor, String limitRaw) {
        int offset = AppMallService.parseOffset(cursor);
        int limit = AppMallService.parseLimit(limitRaw);
        String status = normalizeStatusFilter(statusRaw);
        StringBuilder where = new StringBuilder(" from slx_order where tenant_id = ? and user_id = ?");
        List<Object> args = new ArrayList<>();
        args.add(TENANT);
        args.add(userId);
        if (status != null) {
            where.append(" and status = ?");
            args.add(status);
        }
        Integer total = jdbc.queryForObject("select count(*)" + where, Integer.class, args.toArray());
        List<Object> pageArgs = new ArrayList<>(args);
        pageArgs.add(limit + 1);
        pageArgs.add(offset);
        List<Map<String, Object>> rows = jdbc.queryForList(
            "select *" + where + " order by create_time desc, id desc limit ? offset ?", pageArgs.toArray());
        boolean hasMore = rows.size() > limit;
        if (hasMore) {
            rows = rows.subList(0, limit);
        }
        List<Map<String, Object>> items = new ArrayList<>();
        for (Map<String, Object> o : rows) {
            items.add(summary(o));
        }
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("items", items);
        out.put("nextCursor", hasMore ? String.valueOf(offset + limit) : null);
        out.put("hasMore", hasMore);
        out.put("total", total == null ? 0 : total);
        return out;
    }

    // ================================================================ ORDER-005 detail

    /** API-APP-ORDER-005：订单详情（状态机/倒计时/操作）。 */
    public Map<String, Object> detail(long userId, String orderIdRaw) {
        long orderId = AppMallService.requireId(orderIdRaw, "订单不存在");
        Map<String, Object> o = loadOwned(userId, orderId);
        if (o == null) {
            throw new ServiceException("订单不存在", 404);
        }
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("orderId", String.valueOf(o.get("id")));
        out.put("orderNo", AppView.str(o.get("order_no")));
        String status = AppView.upper(o.get("status"));
        out.put("status", status);
        List<Map<String, Object>> itemRows = jdbc.queryForList(
            "select * from slx_order_item where tenant_id = ? and order_id = ? order by id asc", TENANT, orderId);
        List<Map<String, Object>> preview = new ArrayList<>();
        List<Map<String, Object>> items = new ArrayList<>();
        int itemCount = 0;
        for (Map<String, Object> it : itemRows) {
            Integer qty = AppView.intVal(it.get("quantity"));
            int q = qty == null ? 0 : qty;
            itemCount += q;
            Integer pointsPrice = AppView.intVal(it.get("points_price"));
            BigDecimal unit = AppMallService.decimal(it.get("unit_price"));
            Map<String, Object> gs = new LinkedHashMap<>();
            gs.put("goodsId", String.valueOf(it.get("goods_id")));
            gs.put("name", AppView.str(it.get("goods_name")));
            gs.put("coverUrl", fileUrlResolver.url(it.get("cover_file_id"), false));
            gs.put("tags", new ArrayList<>());
            gs.put("pointsPrice", pointsPrice);
            gs.put("cashPrice", unit == null ? null : money(unit));
            gs.put("exchangedCount", 0);
            gs.put("inStock", true);
            preview.add(gs);

            Map<String, Object> line = new LinkedHashMap<>();
            line.put("goodsId", String.valueOf(it.get("goods_id")));
            line.put("name", AppView.str(it.get("goods_name")));
            line.put("coverUrl", fileUrlResolver.url(it.get("cover_file_id"), false));
            line.put("unitPrice", unit == null ? null : money(unit));
            line.put("pointsPrice", pointsPrice);
            line.put("quantity", q);
            items.add(line);
        }
        out.put("goodsPreview", preview);
        out.put("itemCount", itemCount);
        out.put("payable", money(AppMallService.decimal(o.get("payable_amount"))));
        out.put("createdAt", AppView.iso(o.get("create_time")));
        out.put("payDeadlineAt", AppView.iso(o.get("pay_expire_at")));
        out.put("items", items);
        out.put("goodsTotal", money(AppMallService.decimal(o.get("goods_amount"))));
        out.put("shippingFee", money(AppMallService.decimal(o.get("freight_amount"))));
        out.put("couponDiscount", money(AppMallService.decimal(o.get("coupon_discount"))));
        out.put("couponInstanceId", o.get("coupon_id") == null ? null : String.valueOf(o.get("coupon_id")));
        out.put("payChannel", AppView.upper(o.get("pay_channel")));
        LocalDateTime expire = AppMallService.toLdt(o.get("pay_expire_at"));
        boolean pendingPayment = "pending_payment".equalsIgnoreCase(AppView.str(o.get("status")));
        boolean expired = expire != null && expire.isBefore(LocalDateTime.now());
        out.put("canCancel", pendingPayment);
        out.put("canPay", pendingPayment && !expired);
        out.put("canConfirm", "pending_receipt".equalsIgnoreCase(AppView.str(o.get("status"))));
        boolean reviewed = o.get("reviewed_at") != null;
        out.put("canEvaluate", "pending_review".equalsIgnoreCase(AppView.str(o.get("status"))) && !reviewed);
        out.put("reviewed", reviewed);
        return out;
    }

    // ================================================================ ORDER-003 pay

    /** API-APP-ORDER-003：发起/确认支付（微信/支付宝模拟支付成功；积分兑换已在创建时支付）。 */
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> pay(long userId, String orderIdRaw, String idempotencyKey) {
        if (idempotencyKey == null || idempotencyKey.isBlank() || idempotencyKey.trim().length() > 128) {
            throw new ServiceException("缺少幂等键 Idempotency-Key", 400);
        }
        long orderId = AppMallService.requireId(orderIdRaw, "订单不存在");
        Map<String, Object> o = loadOwned(userId, orderId);
        if (o == null) {
            throw new ServiceException("订单不存在", 404);
        }
        String cacheKey = IDEM_PAY_PREFIX + userId + ":" + idempotencyKey.trim();
        Object cached = RedisUtils.getCacheObject(cacheKey);
        if (cached != null && orderId == (AppView.longVal(cached) == null ? -1 : AppView.longVal(cached))) {
            return payResult(userId, orderId, "支付成功（幂等返回）", null);
        }
        String status = AppView.str(o.get("status"));
        if (!"pending_payment".equalsIgnoreCase(status)) {
            throw new ServiceException("订单状态不允许支付", 400);
        }
        LocalDateTime expire = AppMallService.toLdt(o.get("pay_expire_at"));
        if (expire != null && expire.isBefore(LocalDateTime.now())) {
            throw new ServiceException("订单已超时，请重新下单", 400);
        }
        String channel = AppView.upper(o.get("pay_channel"));
        if ("POINTS".equals(channel)) {
            throw new ServiceException("积分订单无需再次支付", 400);
        }
        List<Map<String, Object>> items = jdbc.queryForList(
            "select oi.goods_id, oi.quantity, g.virtual_goods from slx_order_item oi join slx_goods g on g.id = oi.goods_id "
                + "where oi.tenant_id = ? and oi.order_id = ?", TENANT, orderId);
        boolean allVirtual = !items.isEmpty();
        List<Line> lines = new ArrayList<>();
        for (Map<String, Object> it : items) {
            if (AppView.intVal(it.get("virtual_goods")) == null || AppView.intVal(it.get("virtual_goods")) != 1) {
                allVirtual = false;
            }
            Map<String, Object> g = new LinkedHashMap<>();
            g.put("id", it.get("goods_id"));
            int qty = AppView.intVal(it.get("quantity")) == null ? 0 : AppView.intVal(it.get("quantity"));
            lines.add(new Line(g, qty));
        }
        String next = allVirtual ? "pending_receipt" : "pending_shipment";
        BigDecimal payable = AppMallService.decimal(o.get("payable_amount"));
        jdbc.update("update slx_order set status = ?, paid_amount = ?, paid_at = now(3), update_time = now(3) where id = ?",
            next, payable, orderId);
        String tradeNo = "MOCK" + orderId + String.format("%03d", ThreadLocalRandom.current().nextInt(1000));
        jdbc.update("insert into slx_payment_record (id, tenant_id, order_id, channel, transaction_no, amount, points, status, paid_at, raw_json, create_time, update_time) "
                + "values (?, ?, ?, ?, ?, ?, null, 'success', now(3), '{\"mock\":true}', now(3), now(3))",
            IdWorker.getId(), TENANT, orderId, channel, tradeNo, payable);
        incrementSold(lines);
        logStatus(orderId, status, next, "pay", userId, "模拟支付成功");
        RedisUtils.setCacheObject(cacheKey, String.valueOf(orderId), Duration.ofHours(24));
        return payResult(userId, orderId, "支付成功", Map.of("channel", channel, "mock", true, "tradeNo", tradeNo));
    }

    // ================================================================ ORDER-006 cancel

    /** API-APP-ORDER-006：取消待付款订单（回滚库存与优惠券）。 */
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> cancel(long userId, String orderIdRaw) {
        long orderId = AppMallService.requireId(orderIdRaw, "订单不存在");
        Map<String, Object> o = loadOwned(userId, orderId);
        if (o == null) {
            throw new ServiceException("订单不存在", 404);
        }
        String status = AppView.str(o.get("status"));
        if (!"pending_payment".equalsIgnoreCase(status)) {
            throw new ServiceException("仅待付款订单可取消", 400);
        }
        jdbc.update("update slx_order set status = 'cancelled', cancel_reason = '用户取消', update_time = now(3) where id = ?", orderId);
        List<Map<String, Object>> items = jdbc.queryForList(
            "select goods_id, quantity from slx_order_item where tenant_id = ? and order_id = ?", TENANT, orderId);
        for (Map<String, Object> it : items) {
            Integer qty = AppView.intVal(it.get("quantity"));
            jdbc.update("update slx_goods set stock = stock + ?, update_time = now(3) where tenant_id = ? and id = ? and stock is not null",
                qty == null ? 0 : qty, TENANT, it.get("goods_id"));
        }
        if (o.get("coupon_id") != null) {
            jdbc.update("update slx_coupon_instance set status = 'unused', used_order_id = null, used_at = null, update_time = now(3) "
                + "where tenant_id = ? and id = ? and used_order_id = ?", TENANT, o.get("coupon_id"), orderId);
        }
        logStatus(orderId, status, "cancelled", "cancel", userId, "用户取消订单");
        return ack(true, "已取消");
    }

    // ================================================================ ORDER-007 confirm

    /** API-APP-ORDER-007：确认收货（待收货 → 待评价）。 */
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> confirm(long userId, String orderIdRaw) {
        long orderId = AppMallService.requireId(orderIdRaw, "订单不存在");
        Map<String, Object> o = loadOwned(userId, orderId);
        if (o == null) {
            throw new ServiceException("订单不存在", 404);
        }
        String status = AppView.str(o.get("status"));
        if (!"pending_receipt".equalsIgnoreCase(status)) {
            throw new ServiceException("当前状态不可确认收货", 400);
        }
        jdbc.update("update slx_order set status = 'pending_review', received_at = now(3), update_time = now(3) where id = ?", orderId);
        logStatus(orderId, status, "pending_review", "confirm", userId, "确认收货");
        return ack(true, "已确认收货");
    }

    // ================================================================ ORDER-008 evaluate

    /** API-APP-ORDER-008：评价已完成订单（待评价 → 已完成）。 */
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> evaluate(long userId, String orderIdRaw, Map<String, Object> body) {
        long orderId = AppMallService.requireId(orderIdRaw, "订单不存在");
        Map<String, Object> o = loadOwned(userId, orderId);
        if (o == null) {
            throw new ServiceException("订单不存在", 404);
        }
        String status = AppView.str(o.get("status"));
        if (!"pending_review".equalsIgnoreCase(status) || o.get("reviewed_at") != null) {
            throw new ServiceException("当前状态不可评价", 400);
        }
        if (body == null) {
            throw new ServiceException("请求体不能为空", 400);
        }
        Integer rating = AppView.intVal(body.get("rating"));
        if (rating == null || rating < 1 || rating > 5) {
            throw new ServiceException("评分须为 1-5", 400);
        }
        String content = body.get("content") == null ? null : String.valueOf(body.get("content")).trim();
        if (content != null && content.length() > 500) {
            throw new ServiceException("评价内容不超过 500 字", 400);
        }
        boolean anonymous = Boolean.TRUE.equals(body.get("anonymous"));
        jdbc.update("insert into slx_order_review (id, tenant_id, order_id, user_id, rating, content, anonymous, create_time, update_time) "
            + "values (?, ?, ?, ?, ?, ?, ?, now(3), now(3))", IdWorker.getId(), TENANT, orderId, userId, rating,
            content == null || content.isEmpty() ? null : content, anonymous ? 1 : 0);
        jdbc.update("update slx_order set status = 'completed', reviewed_at = now(3), completed_at = now(3), update_time = now(3) where id = ?", orderId);
        logStatus(orderId, status, "completed", "evaluate", userId, "订单评价完成");
        return ack(true, "评价成功");
    }

    // ================================================================ quote internals

    private Quote quote(long userId, Map<String, Object> body) {
        if (body == null) {
            throw new ServiceException("请求体不能为空", 400);
        }
        String source = AppView.upper(body.get("source"));
        if (!"DIRECT".equals(source) && !"CART".equals(source)) {
            throw new ServiceException("source 仅支持 DIRECT 或 CART", 400);
        }
        String payChannel = AppView.upper(body.get("payChannel"));
        if (!"WECHAT".equals(payChannel) && !"ALIPAY".equals(payChannel) && !"POINTS".equals(payChannel)) {
            throw new ServiceException("payChannel 仅支持 WECHAT、ALIPAY 或 POINTS", 400);
        }
        if ("POINTS".equals(payChannel) && body.get("couponInstanceId") != null && !String.valueOf(body.get("couponInstanceId")).isBlank()) {
            throw new ServiceException("积分兑换不支持使用优惠券", 400);
        }
        Quote q = new Quote();
        q.source = source;
        q.payChannel = payChannel;
        if ("DIRECT".equals(source)) {
            Object rawItems = body.get("items");
            if (!(rawItems instanceof List<?> list) || list.isEmpty()) {
                throw new ServiceException("items 不能为空", 400);
            }
            for (Object item : list) {
                if (!(item instanceof Map<?, ?> m)) {
                    throw new ServiceException("items 格式不合法", 400);
                }
                Map<String, Object> mm = AppView.map(m);
                long goodsId = AppMallService.requireId(AppView.str(mm.get("goodsId")), "商品不存在");
                Integer qty = AppView.intVal(mm.get("quantity"));
                if (qty == null || qty < 1 || qty > 99) {
                    throw new ServiceException("数量不合法", 400);
                }
                Map<String, Object> g = loadGoods(goodsId);
                if (g == null || !"on_shelf".equalsIgnoreCase(AppView.str(g.get("status")))) {
                    throw new ServiceException("商品不存在或已下架", 404);
                }
                q.lines.add(new Line(g, qty));
            }
        } else {
            List<Long> cartItemIds = new ArrayList<>();
            Object rawIds = body.get("cartItemIds");
            if (rawIds instanceof List<?> list && !list.isEmpty()) {
                for (Object id : list) {
                    Long cid = AppView.longVal(id);
                    if (cid == null) {
                        throw new ServiceException("cartItemIds 不合法", 400);
                    }
                    cartItemIds.add(cid);
                }
                for (Long cid : cartItemIds) {
                    List<Map<String, Object>> rows = jdbc.queryForList(
                        "select ci.id, ci.goods_id, ci.quantity from slx_cart_item ci where ci.tenant_id = ? and ci.user_id = ? and ci.id = ? limit 1",
                        TENANT, userId, cid);
                    if (rows.isEmpty()) {
                        throw new ServiceException("购物车条目不存在", 404);
                    }
                    Map<String, Object> r = rows.get(0);
                    Map<String, Object> g = loadGoods(AppView.longVal(r.get("goods_id")));
                    if (g == null || !"on_shelf".equalsIgnoreCase(AppView.str(g.get("status")))) {
                        throw new ServiceException("商品不存在或已下架", 404);
                    }
                    int qty = AppView.intVal(r.get("quantity")) == null ? 1 : AppView.intVal(r.get("quantity"));
                    q.lines.add(new Line(g, qty));
                    q.cartItemIds.add(cid);
                }
            } else {
                List<Map<String, Object>> rows = jdbc.queryForList(
                    "select ci.id, ci.goods_id, ci.quantity from slx_cart_item ci where ci.tenant_id = ? and ci.user_id = ? and ci.selected = 1 order by ci.id asc",
                    TENANT, userId);
                for (Map<String, Object> r : rows) {
                    Map<String, Object> g = loadGoods(AppView.longVal(r.get("goods_id")));
                    if (g == null || !"on_shelf".equalsIgnoreCase(AppView.str(g.get("status")))) {
                        continue;
                    }
                    int qty = AppView.intVal(r.get("quantity")) == null ? 1 : AppView.intVal(r.get("quantity"));
                    q.lines.add(new Line(g, qty));
                    q.cartItemIds.add(AppView.longVal(r.get("id")));
                }
                if (q.lines.isEmpty()) {
                    throw new ServiceException("购物车中没有选中的商品", 400);
                }
            }
        }
        BigDecimal goodsTotal = BigDecimal.ZERO;
        Integer pointsTotal = null;
        boolean allSupportPoints = true;
        for (Line l : q.lines) {
            if (l.cashPrice != null) {
                goodsTotal = goodsTotal.add(l.cashPrice.multiply(BigDecimal.valueOf(l.quantity)));
            }
            Integer pp = AppView.intVal(l.goods.get("points_price"));
            if (pp != null) {
                pointsTotal = (pointsTotal == null ? 0 : pointsTotal) + pp * l.quantity;
            } else {
                allSupportPoints = false;
            }
            Integer stock = AppView.intVal(l.goods.get("stock"));
            if (stock != null && l.quantity > stock) {
                throw new ServiceException("库存不足", 400);
            }
        }
        goodsTotal = goodsTotal.setScale(2, RoundingMode.HALF_UP);
        q.goodsTotal = goodsTotal;
        q.pointsTotal = pointsTotal;
        q.paymentOptions = new ArrayList<>();
        q.paymentOptions.add("WECHAT");
        q.paymentOptions.add("ALIPAY");
        if (allSupportPoints && pointsTotal != null) {
            q.paymentOptions.add("POINTS");
        }
        if ("POINTS".equals(payChannel) && !q.paymentOptions.contains("POINTS")) {
            throw new ServiceException("该商品不支持积分兑换", 400);
        }
        q.availablePoints = loadPoints(userId);
        q.shippingFee = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        q.couponDiscount = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        if (!"POINTS".equals(payChannel) && body.get("couponInstanceId") != null && !String.valueOf(body.get("couponInstanceId")).isBlank()) {
            long ci = AppMallService.requireId(String.valueOf(body.get("couponInstanceId")), "优惠券不存在");
            List<Map<String, Object>> rows = jdbc.queryForList(
                "select ci.*, t.face_value, t.threshold, t.status as tpl_status from slx_coupon_instance ci "
                    + "join slx_coupon_template t on t.id = ci.template_id where ci.tenant_id = ? and ci.id = ? and ci.user_id = ? limit 1",
                TENANT, ci, userId);
            if (rows.isEmpty()) {
                throw new ServiceException("优惠券不可用", 400);
            }
            Map<String, Object> c = rows.get(0);
            LocalDateTime end = AppMallService.toLdt(c.get("valid_end"));
            LocalDateTime start = AppMallService.toLdt(c.get("valid_start"));
            if (!"unused".equalsIgnoreCase(AppView.str(c.get("status")))
                || (end != null && end.isBefore(LocalDateTime.now()))
                || (start != null && start.isAfter(LocalDateTime.now()))) {
                throw new ServiceException("优惠券不可用", 400);
            }
            BigDecimal threshold = AppMallService.decimal(c.get("threshold"));
            if (threshold == null) {
                threshold = BigDecimal.ZERO;
            }
            if (goodsTotal.compareTo(threshold) < 0) {
                throw new ServiceException("未达到优惠券使用门槛", 400);
            }
            BigDecimal face = AppMallService.decimal(c.get("face_value"));
            if (face == null) {
                face = BigDecimal.ZERO;
            }
            q.couponDiscount = face.min(goodsTotal).setScale(2, RoundingMode.HALF_UP);
            q.couponInstanceId = ci;
        }
        if ("POINTS".equals(payChannel)) {
            q.payable = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        } else {
            q.payable = goodsTotal.add(q.shippingFee).subtract(q.couponDiscount).max(BigDecimal.ZERO).setScale(2, RoundingMode.HALF_UP);
        }
        return q;
    }

    // ================================================================ helpers

    private Map<String, Object> payResult(long userId, long orderId, String message, Map<String, Object> paymentParams) {
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("success", true);
        out.put("order", detail(userId, String.valueOf(orderId)));
        out.put("paymentParams", paymentParams == null ? new LinkedHashMap<>() : paymentParams);
        out.put("message", message);
        return out;
    }

    private Map<String, Object> summary(Map<String, Object> o) {
        long orderId = AppView.longVal(o.get("id"));
        List<Map<String, Object>> itemRows = jdbc.queryForList(
            "select goods_id, goods_name, cover_file_id, unit_price, points_price, quantity from slx_order_item where tenant_id = ? and order_id = ? order by id asc",
            TENANT, orderId);
        List<Map<String, Object>> preview = new ArrayList<>();
        int itemCount = 0;
        for (Map<String, Object> it : itemRows) {
            Integer qty = AppView.intVal(it.get("quantity"));
            itemCount += qty == null ? 0 : qty;
            BigDecimal unit = AppMallService.decimal(it.get("unit_price"));
            Map<String, Object> gs = new LinkedHashMap<>();
            gs.put("goodsId", String.valueOf(it.get("goods_id")));
            gs.put("name", AppView.str(it.get("goods_name")));
            gs.put("coverUrl", fileUrlResolver.url(it.get("cover_file_id"), false));
            gs.put("tags", new ArrayList<>());
            gs.put("pointsPrice", AppView.intVal(it.get("points_price")));
            gs.put("cashPrice", unit == null ? null : money(unit));
            gs.put("exchangedCount", 0);
            gs.put("inStock", true);
            preview.add(gs);
        }
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("orderId", String.valueOf(orderId));
        out.put("orderNo", AppView.str(o.get("order_no")));
        out.put("status", AppView.upper(o.get("status")));
        out.put("goodsPreview", preview);
        out.put("itemCount", itemCount);
        out.put("payable", money(AppMallService.decimal(o.get("payable_amount"))));
        out.put("createdAt", AppView.iso(o.get("create_time")));
        out.put("payDeadlineAt", AppView.iso(o.get("pay_expire_at")));
        return out;
    }

    private Map<String, Object> loadOwned(long userId, long orderId) {
        List<Map<String, Object>> rows = jdbc.queryForList(
            "select * from slx_order where tenant_id = ? and user_id = ? and id = ? limit 1", TENANT, userId, orderId);
        return rows.isEmpty() ? null : rows.get(0);
    }

    private Map<String, Object> loadGoods(Long id) {
        if (id == null) {
            return null;
        }
        List<Map<String, Object>> rows = jdbc.queryForList(
            "select * from slx_goods where tenant_id = ? and id = ? limit 1", TENANT, id);
        return rows.isEmpty() ? null : rows.get(0);
    }

    private int loadPoints(long userId) {
        Integer p = jdbc.queryForObject("select points_balance from slx_app_user where tenant_id = ? and id = ?", Integer.class, TENANT, userId);
        return p == null ? 0 : p;
    }

    private void incrementSold(List<Line> lines) {
        for (Line l : lines) {
            jdbc.update("update slx_goods set sold_count = sold_count + ?, update_time = now(3) where tenant_id = ? and id = ?",
                l.quantity, TENANT, l.goods.get("id"));
        }
    }

    private void logStatus(long orderId, String from, String to, String action, long operatorId, String remark) {
        jdbc.update("insert into slx_order_status_log (id, tenant_id, order_id, from_status, to_status, action, operator_type, operator_id, remark, create_time, update_time) "
                + "values (?, ?, ?, ?, ?, ?, 'USER', ?, ?, now(3), now(3))",
            IdWorker.getId(), TENANT, orderId, from, to, action, operatorId, remark);
    }

    private String normalizeStatusFilter(String raw) {
        if (raw == null || raw.isBlank()) {
            return null;
        }
        String s = raw.trim();
        if ("全部".equals(s) || "all".equalsIgnoreCase(s)) {
            return null;
        }
        return switch (s) {
            case "待付款" -> "pending_payment";
            case "待发货" -> "pending_shipment";
            case "待收货" -> "pending_receipt";
            case "待评价" -> "pending_review";
            case "已完成" -> "completed";
            case "已取消" -> "cancelled";
            default -> {
                String lower = s.toLowerCase(Locale.ROOT);
                if (List.of("pending_payment", "pending_shipment", "pending_receipt", "pending_review", "completed", "cancelled").contains(lower)) {
                    yield lower;
                }
                throw new ServiceException("status 不合法", 400);
            }
        };
    }

    private Map<String, Object> goodsSummary(Map<String, Object> g) {
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("goodsId", String.valueOf(g.get("id")));
        out.put("name", AppView.str(g.get("name")));
        out.put("coverUrl", fileUrlResolver.url(g.get("cover_file_id"), false));
        out.put("tags", AppView.stringList(g.get("tag_codes")));
        out.put("pointsPrice", AppView.intVal(g.get("points_price")));
        BigDecimal cash = AppMallService.decimal(g.get("cash_price"));
        out.put("cashPrice", cash == null ? null : money(cash));
        out.put("exchangedCount", AppView.intVal(g.get("sold_count")) == null ? 0 : AppView.intVal(g.get("sold_count")));
        Integer stock = AppView.intVal(g.get("stock"));
        out.put("inStock", stock == null || stock > 0);
        return out;
    }

    private static Map<String, Object> money(BigDecimal amount) {
        return AppMallService.money(amount == null ? BigDecimal.ZERO : amount, "CNY");
    }

    private static Map<String, Object> ack(boolean success, String message) {
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("success", success);
        out.put("message", message);
        return out;
    }

    private static final class Quote {
        String source;
        String payChannel;
        List<Line> lines = new ArrayList<>();
        List<Long> cartItemIds = new ArrayList<>();
        List<String> paymentOptions;
        BigDecimal goodsTotal;
        BigDecimal shippingFee;
        BigDecimal couponDiscount;
        BigDecimal payable;
        Integer pointsTotal;
        int availablePoints;
        Long couponInstanceId;
    }

    private static final class Line {
        final Map<String, Object> goods;
        final int quantity;
        final BigDecimal cashPrice;

        Line(Map<String, Object> goods, int quantity) {
            this.goods = goods;
            this.quantity = quantity;
            this.cashPrice = AppMallService.decimal(goods.get("cash_price"));
        }
    }
}

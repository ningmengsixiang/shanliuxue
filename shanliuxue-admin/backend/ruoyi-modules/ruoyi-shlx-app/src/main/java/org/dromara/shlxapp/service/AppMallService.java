package org.dromara.shlxapp.service;

import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.exception.ServiceException;
import org.dromara.shlxapp.support.AppView;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * App 商城/购物车/优惠券服务（API-APP-MALL-001..003、CART-001..004、COUPON-001..002）。
 */
@Service
@RequiredArgsConstructor
public class AppMallService {

    private static final String TENANT = "000000";

    private final JdbcTemplate jdbc;
    private final AppFileUrlResolver fileUrlResolver;

    // ================================================================ MALL

    /** API-APP-MALL-001：商城首页。 */
    public Map<String, Object> home(long userId) {
        List<Map<String, Object>> goods = jdbc.queryForList(
            "select * from slx_goods where tenant_id = ? and status = 'on_shelf' "
                + "and (publish_at is null or publish_at <= now(3)) order by sort_weight asc, id asc limit 6", TENANT);
        List<Map<String, Object>> popular = new ArrayList<>();
        for (Map<String, Object> g : goods) {
            popular.add(goodsSummary(g));
        }
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("popularGoods", popular);
        out.put("pendingReceiptCount", count(
            "select count(*) from slx_order where tenant_id = ? and user_id = ? and status = 'pending_receipt'", TENANT, userId));
        out.put("unreadShoppingMessageCount", 0);
        out.put("couponCount", count(
            "select count(*) from slx_coupon_instance where tenant_id = ? and user_id = ? and status = 'unused' and valid_end >= now(3)",
            TENANT, userId));
        out.put("banners", new ArrayList<>());
        return out;
    }

    /** API-APP-MALL-002：商品详情（并记录足迹）。 */
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> goodsDetail(long userId, String goodsIdRaw) {
        long goodsId = requireId(goodsIdRaw, "商品不存在");
        Map<String, Object> g = loadGoods(goodsId);
        if (g == null || !"on_shelf".equalsIgnoreCase(AppView.str(g.get("status")))) {
            throw new ServiceException("商品不存在或已下架", 404);
        }
        List<Map<String, Object>> fp = jdbc.queryForList(
            "select id from slx_goods_footprint where tenant_id = ? and user_id = ? and goods_id = ? limit 1", TENANT, userId, goodsId);
        if (fp.isEmpty()) {
            jdbc.update("insert into slx_goods_footprint (id, tenant_id, user_id, goods_id, viewed_at, create_time, update_time) "
                + "values (?, ?, ?, ?, now(3), now(3), now(3))", IdWorker.getId(), TENANT, userId, goodsId);
        } else {
            jdbc.update("update slx_goods_footprint set viewed_at = now(3), update_time = now(3) where id = ?", fp.get(0).get("id"));
        }
        Map<String, Object> out = goodsSummary(g);
        out.put("detail", AppView.str(g.get("detail_rich")));
        out.put("isVirtual", AppView.intVal(g.get("virtual_goods")) != null && AppView.intVal(g.get("virtual_goods")) == 1);
        out.put("returnable", !(AppView.intVal(g.get("virtual_goods")) != null && AppView.intVal(g.get("virtual_goods")) == 1));
        out.put("stock", AppView.intVal(g.get("stock")));
        List<Map<String, Object>> gallery = new ArrayList<>();
        Long coverFileId = AppView.longVal(g.get("cover_file_id"));
        if (coverFileId != null) {
            Map<String, Object> asset = new LinkedHashMap<>();
            asset.put("fileId", String.valueOf(coverFileId));
            asset.put("url", fileUrlResolver.url(coverFileId, false));
            gallery.add(asset);
        }
        out.put("gallery", gallery);
        return out;
    }

    /** API-APP-MALL-003：我的足迹（按浏览时间倒序，游标分页）。 */
    public Map<String, Object> footprints(long userId, String cursor, String limitRaw) {
        int offset = parseOffset(cursor);
        int limit = parseLimit(limitRaw);
        List<Map<String, Object>> rows = jdbc.queryForList(
            "select g.*, f.viewed_at from slx_goods_footprint f join slx_goods g on g.id = f.goods_id and g.tenant_id = f.tenant_id "
                + "where f.tenant_id = ? and f.user_id = ? order by f.viewed_at desc, f.id desc limit ? offset ?",
            TENANT, userId, limit + 1, offset);
        boolean hasMore = rows.size() > limit;
        if (hasMore) {
            rows = rows.subList(0, limit);
        }
        List<Map<String, Object>> items = new ArrayList<>();
        for (Map<String, Object> g : rows) {
            items.add(goodsSummary(g));
        }
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("items", items);
        out.put("nextCursor", hasMore ? String.valueOf(offset + limit) : null);
        out.put("hasMore", hasMore);
        out.put("total", null);
        return out;
    }

    // ================================================================ CART

    /** API-APP-CART-001：购物车。 */
    public Map<String, Object> cart(long userId) {
        return cartView(userId);
    }

    /** API-APP-CART-002：加入购物车。 */
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> addCart(long userId, Map<String, Object> body) {
        if (body == null) {
            throw new ServiceException("请求体不能为空", 400);
        }
        long goodsId = requireId(AppView.str(body.get("goodsId")), "商品不存在");
        Integer quantity = AppView.intVal(body.get("quantity"));
        if (quantity == null || quantity < 1 || quantity > 99) {
            throw new ServiceException("数量不合法", 400);
        }
        Map<String, Object> g = loadGoods(goodsId);
        if (g == null || !"on_shelf".equalsIgnoreCase(AppView.str(g.get("status")))) {
            throw new ServiceException("商品不存在或已下架", 404);
        }
        List<Map<String, Object>> rows = jdbc.queryForList(
            "select id, quantity from slx_cart_item where tenant_id = ? and user_id = ? and goods_id = ? limit 1",
            TENANT, userId, goodsId);
        int newQty = quantity;
        if (!rows.isEmpty()) {
            Integer old = AppView.intVal(rows.get(0).get("quantity"));
            newQty = (old == null ? 0 : old) + quantity;
        }
        checkStock(g, newQty);
        if (rows.isEmpty()) {
            jdbc.update("insert into slx_cart_item (id, tenant_id, user_id, goods_id, quantity, selected, create_time, update_time) "
                + "values (?, ?, ?, ?, ?, 1, now(3), now(3))", IdWorker.getId(), TENANT, userId, goodsId, newQty);
        } else {
            jdbc.update("update slx_cart_item set quantity = ?, update_time = now(3) where id = ?", newQty, rows.get(0).get("id"));
        }
        return cartView(userId);
    }

    /** API-APP-CART-003：修改数量/选中状态。 */
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> updateCart(long userId, String itemIdRaw, Map<String, Object> body) {
        long itemId = requireId(itemIdRaw, "购物车条目不存在");
        List<Map<String, Object>> rows = jdbc.queryForList(
            "select id, goods_id, quantity from slx_cart_item where tenant_id = ? and user_id = ? and id = ? limit 1",
            TENANT, userId, itemId);
        if (rows.isEmpty()) {
            throw new ServiceException("购物车条目不存在", 404);
        }
        if (body == null || (body.get("quantity") == null && body.get("selected") == null)) {
            throw new ServiceException("至少修改数量或选中状态之一", 400);
        }
        Map<String, Object> row = rows.get(0);
        if (body.get("quantity") != null) {
            Integer quantity = AppView.intVal(body.get("quantity"));
            if (quantity == null || quantity < 1 || quantity > 99) {
                throw new ServiceException("数量不合法", 400);
            }
            Map<String, Object> g = loadGoods(AppView.longVal(row.get("goods_id")));
            checkStock(g, quantity);
            jdbc.update("update slx_cart_item set quantity = ?, update_time = now(3) where id = ?", quantity, itemId);
        }
        if (body.get("selected") != null) {
            Object sel = body.get("selected");
            if (!(sel instanceof Boolean)) {
                throw new ServiceException("selected 须为布尔值", 400);
            }
            jdbc.update("update slx_cart_item set selected = ?, update_time = now(3) where id = ?", (Boolean) sel ? 1 : 0, itemId);
        }
        return cartView(userId);
    }

    /** API-APP-CART-004：移除购物车条目。 */
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> removeCart(long userId, String itemIdRaw) {
        long itemId = requireId(itemIdRaw, "购物车条目不存在");
        int n = jdbc.update("delete from slx_cart_item where tenant_id = ? and user_id = ? and id = ?", TENANT, userId, itemId);
        if (n == 0) {
            throw new ServiceException("购物车条目不存在", 404);
        }
        return cartView(userId);
    }

    // ================================================================ COUPON

    /** API-APP-COUPON-001：我的优惠券。 */
    public Map<String, Object> coupons(long userId, String statusRaw, String cursor, String limitRaw) {
        int offset = parseOffset(cursor);
        int limit = parseLimit(limitRaw);
        String status = statusRaw == null || statusRaw.isBlank() ? null : statusRaw.trim().toUpperCase();
        StringBuilder where = new StringBuilder(" from slx_coupon_instance ci join slx_coupon_template t on t.id = ci.template_id "
            + "where ci.tenant_id = ? and ci.user_id = ?");
        List<Object> args = new ArrayList<>();
        args.add(TENANT);
        args.add(userId);
        if (status != null) {
            switch (status) {
                case "UNUSED" -> where.append(" and ci.status = 'unused' and ci.valid_end >= now(3)");
                case "USED" -> where.append(" and ci.status = 'used'");
                case "EXPIRED" -> where.append(" and (ci.status = 'expired' or (ci.status = 'unused' and ci.valid_end < now(3)))");
                default -> throw new ServiceException("status 不合法", 400);
            }
        }
        Integer total = jdbc.queryForObject("select count(*)" + where, Integer.class, args.toArray());
        List<Map<String, Object>> rows = jdbc.queryForList(
            "select ci.*, t.name, t.face_value, t.threshold, t.applicable_scope" + where
                + " order by ci.id desc limit ? offset ?", append(args, limit + 1, offset));
        boolean hasMore = rows.size() > limit;
        if (hasMore) {
            rows = rows.subList(0, limit);
        }
        List<Map<String, Object>> items = new ArrayList<>();
        for (Map<String, Object> r : rows) {
            items.add(couponView(r));
        }
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("items", items);
        out.put("nextCursor", hasMore ? String.valueOf(offset + limit) : null);
        out.put("hasMore", hasMore);
        out.put("total", total == null ? 0 : total);
        return out;
    }

    /** API-APP-COUPON-002：领取优惠券（模板 ID）。 */
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> claimCoupon(long userId, String couponIdRaw) {
        long templateId = requireId(couponIdRaw, "优惠券不存在");
        List<Map<String, Object>> rows = jdbc.queryForList(
            "select * from slx_coupon_template where tenant_id = ? and id = ? limit 1", TENANT, templateId);
        if (rows.isEmpty()) {
            throw new ServiceException("优惠券不存在", 404);
        }
        Map<String, Object> t = rows.get(0);
        if (!"active".equalsIgnoreCase(AppView.str(t.get("status")))) {
            throw new ServiceException("优惠券已停用或不可领取", 400);
        }
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime startAt = toLdt(t.get("start_at"));
        LocalDateTime endAt = toLdt(t.get("end_at"));
        if (startAt != null && now.isBefore(startAt)) {
            throw new ServiceException("优惠券尚未开始领取", 400);
        }
        if (endAt != null && now.isAfter(endAt)) {
            throw new ServiceException("优惠券领取已结束", 400);
        }
        Integer totalQty = AppView.intVal(t.get("total_qty"));
        Integer issuedQty = AppView.intVal(t.get("issued_qty"));
        if (totalQty != null && (issuedQty == null ? 0 : issuedQty) >= totalQty) {
            throw new ServiceException("优惠券已领完", 400);
        }
        Integer perUser = AppView.intVal(t.get("per_user_limit"));
        Integer owned = count("select count(*) from slx_coupon_instance where tenant_id = ? and user_id = ? and template_id = ? and status <> 'revoked'",
            TENANT, userId, templateId);
        if (perUser != null && perUser > 0 && owned >= perUser) {
            throw new ServiceException("已超过每人限领数量", 400);
        }
        LocalDateTime validStart;
        LocalDateTime validEnd;
        String validType = AppView.upper(t.get("valid_type"));
        if ("FIXED".equals(validType)) {
            validStart = toLdt(t.get("valid_start"));
            validEnd = toLdt(t.get("valid_end"));
            if (validStart == null || validEnd == null || validEnd.isBefore(now)) {
                throw new ServiceException("优惠券已过期", 400);
            }
        } else {
            Integer days = AppView.intVal(t.get("valid_days"));
            int d = days == null || days <= 0 ? 30 : days;
            validStart = now;
            validEnd = now.plusDays(d);
        }
        int updated = jdbc.update("update slx_coupon_template set issued_qty = issued_qty + 1, update_time = now(3) "
            + "where tenant_id = ? and id = ? and (total_qty is null or issued_qty < total_qty)", TENANT, templateId);
        if (updated == 0) {
            throw new ServiceException("优惠券已领完", 400);
        }
        long instanceId = IdWorker.getId();
        jdbc.update("""
                insert into slx_coupon_instance (id, tenant_id, template_id, user_id, status, valid_start, valid_end,
                    source, create_time, update_time)
                values (?, ?, ?, ?, 'unused', ?, ?, 'CLAIM', now(3), now(3))
                """, instanceId, TENANT, templateId, userId, validStart, validEnd);
        Map<String, Object> row = new LinkedHashMap<>();
        row.put("id", instanceId);
        row.put("template_id", templateId);
        row.put("status", "unused");
        row.put("valid_start", validStart);
        row.put("valid_end", validEnd);
        row.put("name", t.get("name"));
        row.put("face_value", t.get("face_value"));
        row.put("threshold", t.get("threshold"));
        row.put("applicable_scope", t.get("applicable_scope"));
        return couponView(row);
    }

    // ================================================================ shared helpers

    Map<String, Object> goodsSummary(Map<String, Object> g) {
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("goodsId", String.valueOf(g.get("id")));
        out.put("name", AppView.str(g.get("name")));
        out.put("coverUrl", fileUrlResolver.url(g.get("cover_file_id"), false));
        out.put("tags", AppView.stringList(g.get("tag_codes")));
        Integer pointsPrice = AppView.intVal(g.get("points_price"));
        out.put("pointsPrice", pointsPrice);
        BigDecimal cash = decimal(g.get("cash_price"));
        out.put("cashPrice", cash == null ? null : money(cash, "CNY"));
        Integer sold = AppView.intVal(g.get("sold_count"));
        out.put("exchangedCount", sold == null ? 0 : sold);
        Integer stock = AppView.intVal(g.get("stock"));
        out.put("inStock", stock == null || stock > 0);
        return out;
    }

    Map<String, Object> couponView(Map<String, Object> r) {
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("couponInstanceId", String.valueOf(r.get("id")));
        out.put("name", AppView.str(r.get("name")));
        BigDecimal face = decimal(r.get("face_value"));
        out.put("amount", money(face == null ? BigDecimal.ZERO : face, "CNY"));
        BigDecimal threshold = decimal(r.get("threshold"));
        out.put("threshold", threshold == null ? null : money(threshold, "CNY"));
        out.put("validFrom", AppView.iso(r.get("valid_start")));
        out.put("validUntil", AppView.iso(r.get("valid_end")));
        out.put("status", effectiveCouponStatus(r));
        out.put("applicableType", AppView.str(r.get("applicable_scope")));
        return out;
    }

    String effectiveCouponStatus(Map<String, Object> r) {
        String st = AppView.upper(r.get("status"));
        if ("UNUSED".equals(st)) {
            LocalDateTime end = toLdt(r.get("valid_end"));
            if (end != null && end.isBefore(LocalDateTime.now())) {
                return "EXPIRED";
            }
            return "UNUSED";
        }
        if ("USED".equals(st)) {
            return "USED";
        }
        return "EXPIRED";
    }

    private Map<String, Object> cartView(long userId) {
        List<Map<String, Object>> rows = jdbc.queryForList(
            "select ci.id as item_id, ci.goods_id, ci.quantity, ci.selected, g.name, g.cover_file_id, g.points_price, "
                + "g.cash_price, g.stock from slx_cart_item ci join slx_goods g on g.id = ci.goods_id and g.tenant_id = ci.tenant_id "
                + "where ci.tenant_id = ? and ci.user_id = ? order by ci.create_time asc, ci.id asc", TENANT, userId);
        List<Map<String, Object>> items = new ArrayList<>();
        BigDecimal selectedTotal = null;
        Integer selectedPoints = null;
        int selectedCount = 0;
        for (Map<String, Object> r : rows) {
            boolean selected = r.get("selected") != null && AppView.intVal(r.get("selected")) == 1;
            Integer quantity = AppView.intVal(r.get("quantity"));
            if (quantity == null || quantity < 1) {
                quantity = 1;
            }
            Integer pointsPrice = AppView.intVal(r.get("points_price"));
            BigDecimal cash = decimal(r.get("cash_price"));
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("itemId", String.valueOf(r.get("item_id")));
            item.put("goodsId", String.valueOf(r.get("goods_id")));
            item.put("name", AppView.str(r.get("name")));
            item.put("coverUrl", fileUrlResolver.url(r.get("cover_file_id"), false));
            item.put("quantity", quantity);
            item.put("pointsPrice", pointsPrice);
            item.put("cashPrice", cash == null ? null : money(cash, "CNY"));
            item.put("selected", selected);
            item.put("stock", AppView.intVal(r.get("stock")));
            items.add(item);
            if (selected) {
                selectedCount += quantity;
                if (cash != null) {
                    BigDecimal line = cash.multiply(BigDecimal.valueOf(quantity)).setScale(2, RoundingMode.HALF_UP);
                    selectedTotal = selectedTotal == null ? line : selectedTotal.add(line);
                }
                if (pointsPrice != null) {
                    int pts = pointsPrice * quantity;
                    selectedPoints = selectedPoints == null ? pts : selectedPoints + pts;
                }
            }
        }
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("items", items);
        out.put("selectedCount", selectedCount);
        out.put("selectedTotal", selectedTotal == null ? null : money(selectedTotal, "CNY"));
        out.put("selectedPoints", selectedPoints);
        return out;
    }

    private Map<String, Object> loadGoods(Long id) {
        if (id == null) {
            return null;
        }
        List<Map<String, Object>> rows = jdbc.queryForList(
            "select * from slx_goods where tenant_id = ? and id = ? limit 1", TENANT, id);
        return rows.isEmpty() ? null : rows.get(0);
    }

    private void checkStock(Map<String, Object> g, int quantity) {
        if (g == null) {
            return;
        }
        Integer stock = AppView.intVal(g.get("stock"));
        if (stock != null && quantity > stock) {
            throw new ServiceException("库存不足", 400);
        }
    }

    static long requireId(String raw, String notFoundMsg) {
        Long id = AppView.longVal(raw == null ? null : raw.trim());
        if (id == null || id <= 0) {
            throw new ServiceException(notFoundMsg, 404);
        }
        return id;
    }

    static int parseOffset(String raw) {
        if (raw == null || raw.isBlank()) {
            return 0;
        }
        Integer n = AppView.intVal(raw);
        if (n == null || n < 0) {
            throw new ServiceException("cursor 不合法", 400);
        }
        return n;
    }

    static int parseLimit(String raw) {
        if (raw == null || raw.isBlank()) {
            return 20;
        }
        Integer n = AppView.intVal(raw);
        if (n == null || n < 1) {
            throw new ServiceException("limit 不合法", 400);
        }
        return Math.min(n, 50);
    }

    static BigDecimal decimal(Object v) {
        if (v == null) {
            return null;
        }
        if (v instanceof BigDecimal b) {
            return b;
        }
        return new BigDecimal(String.valueOf(v));
    }

    static Map<String, Object> money(BigDecimal amount, String currency) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("amount", amount.setScale(2, RoundingMode.HALF_UP).toPlainString());
        m.put("currency", currency);
        return m;
    }

    static LocalDateTime toLdt(Object v) {
        if (v == null) {
            return null;
        }
        if (v instanceof LocalDateTime l) {
            return l;
        }
        if (v instanceof java.sql.Timestamp ts) {
            return ts.toLocalDateTime();
        }
        return null;
    }

    private int count(String sql, Object... args) {
        Integer n = jdbc.queryForObject(sql, Integer.class, args);
        return n == null ? 0 : n;
    }

    private static Object[] append(List<Object> args, Object... extra) {
        List<Object> all = new ArrayList<>(args);
        for (Object e : extra) {
            all.add(e);
        }
        return all.toArray();
    }
}

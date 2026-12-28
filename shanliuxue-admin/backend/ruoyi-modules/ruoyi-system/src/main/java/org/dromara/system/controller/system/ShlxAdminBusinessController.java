package org.dromara.system.controller.system;

import cn.dev33.satoken.annotation.SaCheckLogin;
import cn.dev33.satoken.annotation.SaCheckPermission;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.domain.R;
import org.dromara.common.mybatis.core.page.TableDataInfo;
import org.dromara.system.service.ShlxAdminBusinessService;
import org.dromara.system.service.ShlxContentSupport;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/** 管理端业务域接口（预约/线索/商品/订单/售后/优惠券/积分/汇款）。 */
@RestController
@RequestMapping("/shlx")
@RequiredArgsConstructor
public class ShlxAdminBusinessController {

    private final ShlxAdminBusinessService svc;

    @SaCheckPermission("crm:appointment:view")
    @GetMapping("/appointments")
    public TableDataInfo<Map<String, Object>> appointmentList(@RequestParam Map<String, String> q) { return svc.appointmentList(q, ShlxContentSupport.page(q.get("page")), ShlxContentSupport.pageSize(q.get("pageSize"))); }
    @SaCheckPermission("crm:appointment:view")
    @GetMapping("/appointments/{id}")
    public R<Map<String, Object>> appointmentGet(@PathVariable String id) { return R.ok(svc.appointmentGet(id)); }
    @SaCheckPermission("crm:appointment:update")
    @PostMapping("/appointments/{id}/reassign")
    public R<Map<String, Object>> appointmentReassign(@PathVariable String id, @RequestBody Map<String, Object> body) { return R.ok(svc.appointmentReassign(id, body)); }
    @SaCheckPermission("crm:appointment:update")
    @PostMapping("/appointments/{id}/close")
    public R<Map<String, Object>> appointmentClose(@PathVariable String id, @RequestBody(required = false) Map<String, Object> body) { return R.ok(svc.appointmentClose(id, body)); }
    @SaCheckPermission("crm:appointment:update")
    @PostMapping("/appointments/{id}/remind")
    public R<Map<String, Object>> appointmentRemind(@PathVariable String id, @RequestBody(required = false) Map<String, Object> body) { return R.ok(svc.appointmentRemind(id, body)); }

    @SaCheckPermission("crm:lead:view")
    @GetMapping("/leads")
    public TableDataInfo<Map<String, Object>> leadList(@RequestParam Map<String, String> q) { return svc.leadList(q, ShlxContentSupport.page(q.get("page")), ShlxContentSupport.pageSize(q.get("pageSize"))); }
    @SaCheckPermission("crm:lead:view")
    @GetMapping("/leads/{id}")
    public R<Map<String, Object>> leadGet(@PathVariable String id) { return R.ok(svc.leadGet(id)); }
    @SaCheckPermission("crm:lead:update")
    @PostMapping("/leads/{id}/assign")
    public R<Map<String, Object>> leadAssign(@PathVariable String id, @RequestBody Map<String, Object> body) { return R.ok(svc.leadAssign(id, body)); }
    @SaCheckPermission("crm:lead:update")
    @PostMapping("/leads/{id}/follow")
    public R<Map<String, Object>> leadFollow(@PathVariable String id, @RequestBody Map<String, Object> body) { return R.ok(svc.leadFollow(id, body)); }
    @SaCheckPermission("crm:lead:update")
    @PostMapping("/leads/{id}/status")
    public R<Map<String, Object>> leadStatus(@PathVariable String id, @RequestBody Map<String, Object> body) { return R.ok(svc.leadStatus(id, body)); }

    @SaCheckPermission("trade:goods:view")
    @GetMapping("/goods")
    public TableDataInfo<Map<String, Object>> goodsList(@RequestParam Map<String, String> q) { return svc.goodsList(q, ShlxContentSupport.page(q.get("page")), ShlxContentSupport.pageSize(q.get("pageSize"))); }
    @SaCheckPermission("trade:goods:edit")
    @PostMapping("/goods")
    public R<Map<String, Object>> goodsCreate(@RequestBody Map<String, Object> body) { return R.ok(svc.goodsCreate(body)); }
    @SaCheckPermission("trade:goods:view")
    @GetMapping("/goods/{id}")
    public R<Map<String, Object>> goodsGet(@PathVariable String id) { return R.ok(svc.goodsGet(id)); }
    @SaCheckPermission("trade:goods:edit")
    @PutMapping("/goods/{id}")
    public R<Map<String, Object>> goodsUpdate(@PathVariable String id, @RequestBody Map<String, Object> body) { return R.ok(svc.goodsUpdate(id, body)); }
    @SaCheckPermission("trade:goods:edit")
    @DeleteMapping("/goods/{id}")
    public R<Map<String, Object>> goodsDelete(@PathVariable String id) { return R.ok(svc.goodsDelete(id)); }
    @SaCheckPermission("trade:goods:publish")
    @PostMapping("/goods/{id}/publish")
    public R<Map<String, Object>> goodsPublish(@PathVariable String id) { return R.ok(svc.goodsPublish(id)); }
    @SaCheckPermission("trade:goods:publish")
    @PostMapping("/goods/{id}/offline")
    public R<Map<String, Object>> goodsOffline(@PathVariable String id) { return R.ok(svc.goodsOffline(id)); }
    @SaCheckPermission("trade:goods:publish")
    @PostMapping("/goods/{id}/sort")
    public R<Map<String, Object>> goodsSort(@PathVariable String id, @RequestBody Map<String, Object> body) { return R.ok(svc.goodsSort(id, body)); }

    @SaCheckPermission("trade:order:view")
    @GetMapping("/orders")
    public TableDataInfo<Map<String, Object>> orderList(@RequestParam Map<String, String> q) { return svc.orderList(q, ShlxContentSupport.page(q.get("page")), ShlxContentSupport.pageSize(q.get("pageSize"))); }
    @SaCheckPermission("trade:order:view")
    @GetMapping("/orders/reconciliation")
    public R<Map<String, Object>> orderReconciliation(@RequestParam Map<String, String> q) { return R.ok(svc.orderReconciliation(q)); }
    @SaCheckPermission("trade:order:view")
    @GetMapping("/orders/{id}")
    public R<Map<String, Object>> orderGet(@PathVariable String id) { return R.ok(svc.orderGet(id)); }
    @SaCheckPermission("trade:order:ship")
    @PostMapping("/orders/{id}/ship")
    public R<Map<String, Object>> orderShip(@PathVariable String id, @RequestBody Map<String, Object> body) { return R.ok(svc.orderShip(id, body)); }
    @SaCheckPermission("trade:order:update")
    @PostMapping("/orders/{id}/close")
    public R<Map<String, Object>> orderClose(@PathVariable String id, @RequestBody(required = false) Map<String, Object> body) { return R.ok(svc.orderClose(id, body)); }
    @SaCheckPermission("trade:order:update")
    @PostMapping("/orders/{id}/remark")
    public R<Map<String, Object>> orderRemark(@PathVariable String id, @RequestBody Map<String, Object> body) { return R.ok(svc.orderRemark(id, body)); }

    @SaCheckPermission("trade:aftersale:view")
    @GetMapping("/after-sales")
    public TableDataInfo<Map<String, Object>> afterSaleList(@RequestParam Map<String, String> q) { return svc.afterSaleList(q, ShlxContentSupport.page(q.get("page")), ShlxContentSupport.pageSize(q.get("pageSize"))); }
    @SaCheckPermission("trade:aftersale:edit")
    @PostMapping("/after-sales")
    public R<Map<String, Object>> afterSaleCreate(@RequestBody Map<String, Object> body) { return R.ok(svc.afterSaleCreate(body)); }
    @SaCheckPermission("trade:aftersale:view")
    @GetMapping("/after-sales/{id}")
    public R<Map<String, Object>> afterSaleGet(@PathVariable String id) { return R.ok(svc.afterSaleGet(id)); }
    @SaCheckPermission("trade:aftersale:edit")
    @PutMapping("/after-sales/{id}")
    public R<Map<String, Object>> afterSaleUpdate(@PathVariable String id, @RequestBody Map<String, Object> body) { return R.ok(svc.afterSaleUpdate(id, body)); }

    @SaCheckPermission("growth:coupon:view")
    @GetMapping("/coupon-templates")
    public TableDataInfo<Map<String, Object>> couponTplList(@RequestParam Map<String, String> q) { return svc.couponTplList(q, ShlxContentSupport.page(q.get("page")), ShlxContentSupport.pageSize(q.get("pageSize"))); }
    @SaCheckPermission("growth:coupon:edit")
    @PostMapping("/coupon-templates")
    public R<Map<String, Object>> couponTplCreate(@RequestBody Map<String, Object> body) { return R.ok(svc.couponTplCreate(body)); }
    @SaCheckPermission("growth:coupon:view")
    @GetMapping("/coupon-templates/{id}")
    public R<Map<String, Object>> couponTplGet(@PathVariable String id) { return R.ok(svc.couponTplGet(id)); }
    @SaCheckPermission("growth:coupon:edit")
    @PutMapping("/coupon-templates/{id}")
    public R<Map<String, Object>> couponTplUpdate(@PathVariable String id, @RequestBody Map<String, Object> body) { return R.ok(svc.couponTplUpdate(id, body)); }
    @SaCheckPermission("growth:coupon:publish")
    @PostMapping("/coupon-templates/{id}/publish")
    public R<Map<String, Object>> couponTplPublish(@PathVariable String id, @RequestBody(required = false) Map<String, Object> body) { return R.ok(svc.couponTplPublish(id, body)); }
    @SaCheckPermission("growth:coupon:publish")
    @PostMapping("/coupon-templates/{id}/stop")
    public R<Map<String, Object>> couponTplStop(@PathVariable String id, @RequestBody(required = false) Map<String, Object> body) { return R.ok(svc.couponTplStop(id, body)); }
    @SaCheckPermission("growth:coupon:grant")
    @PostMapping("/coupons/grant")
    public R<Map<String, Object>> couponGrant(@RequestBody Map<String, Object> body) { return R.ok(svc.couponGrant(body)); }
    @SaCheckPermission("growth:coupon:grant")
    @PostMapping("/coupons/{id}/revoke")
    public R<Map<String, Object>> couponRevoke(@PathVariable String id, @RequestBody Map<String, Object> body) { return R.ok(svc.couponRevoke(id, body)); }

    @SaCheckPermission("growth:points:view")
    @GetMapping("/points/rules")
    public R<Map<String, Object>> pointsRulesGet() { return R.ok(svc.pointsRulesGet()); }
    @SaCheckPermission("growth:points:edit")
    @PutMapping("/points/rules")
    public R<Map<String, Object>> pointsRulesUpdate(@RequestBody Map<String, Object> body) { return R.ok(svc.pointsRulesUpdate(body)); }
    @SaCheckPermission("growth:points:view")
    @GetMapping("/points/ledger")
    public TableDataInfo<Map<String, Object>> pointsLedger(@RequestParam Map<String, String> q) { return svc.pointsLedger(q, ShlxContentSupport.page(q.get("page")), ShlxContentSupport.pageSize(q.get("pageSize"))); }
    @SaCheckPermission("growth:points:adjust")
    @PostMapping("/points/adjustments")
    public R<Map<String, Object>> pointsAdjustCreate(@RequestBody Map<String, Object> body) { return R.ok(svc.pointsAdjustCreate(body)); }
    @SaCheckPermission("growth:points:view")
    @GetMapping("/points/adjustments")
    public TableDataInfo<Map<String, Object>> pointsAdjustList(@RequestParam Map<String, String> q) { return svc.pointsAdjustList(q, ShlxContentSupport.page(q.get("page")), ShlxContentSupport.pageSize(q.get("pageSize"))); }
    @SaCheckPermission("growth:points:approve")
    @PostMapping("/points/adjustments/{id}/decision")
    public R<Map<String, Object>> pointsAdjustDecision(@PathVariable String id, @RequestBody Map<String, Object> body) { return R.ok(svc.pointsAdjustDecision(id, body)); }

    @SaCheckPermission("finance:account:view")
    @GetMapping("/remittance-accounts")
    public TableDataInfo<Map<String, Object>> accountList(@RequestParam Map<String, String> q) { return svc.accountList(q, ShlxContentSupport.page(q.get("page")), ShlxContentSupport.pageSize(q.get("pageSize"))); }
    @SaCheckPermission("finance:account:edit")
    @PostMapping("/remittance-accounts")
    public R<Map<String, Object>> accountCreate(@RequestBody Map<String, Object> body) { return R.ok(svc.accountCreate(body)); }
    @SaCheckLogin
    @GetMapping("/remittance-accounts/app-config")
    public R<Map<String, Object>> accountAppConfig() { return R.ok(svc.accountAppConfig()); }
    @SaCheckPermission("finance:account:view")
    @GetMapping("/remittance-accounts/{id}")
    public R<Map<String, Object>> accountGet(@PathVariable String id) { return R.ok(svc.accountGet(id)); }
    @SaCheckPermission("finance:account:edit")
    @PutMapping("/remittance-accounts/{id}")
    public R<Map<String, Object>> accountUpdate(@PathVariable String id, @RequestBody Map<String, Object> body) { return R.ok(svc.accountUpdate(id, body)); }

    @SaCheckPermission("finance:remittance:view")
    @GetMapping("/remittances")
    public TableDataInfo<Map<String, Object>> remittanceList(@RequestParam Map<String, String> q) { return svc.remittanceList(q, ShlxContentSupport.page(q.get("page")), ShlxContentSupport.pageSize(q.get("pageSize"))); }
    @SaCheckPermission("finance:remittance:view")
    @GetMapping("/remittances/statistics")
    public R<Map<String, Object>> remittanceStatistics(@RequestParam Map<String, String> q) { return R.ok(svc.remittanceStatistics(q)); }
    @SaCheckPermission("finance:remittance:view")
    @GetMapping("/remittances/{id}")
    public R<Map<String, Object>> remittanceGet(@PathVariable String id) { return R.ok(svc.remittanceGet(id)); }
    @SaCheckPermission("finance:remittance:review")
    @PostMapping("/remittances/{id}/review")
    public R<Map<String, Object>> remittanceReview(@PathVariable String id, @RequestBody Map<String, Object> body) { return R.ok(svc.remittanceReview(id, body)); }
    @SaCheckPermission("finance:remittance:recheck")
    @PostMapping("/remittances/{id}/recheck")
    public R<Map<String, Object>> remittanceRecheck(@PathVariable String id, @RequestBody Map<String, Object> body) { return R.ok(svc.remittanceRecheck(id, body)); }
}

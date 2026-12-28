package org.dromara.shlxapp.controller;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.domain.R;
import org.dromara.shlxapp.auth.AppAuth;
import org.dromara.shlxapp.service.AppMallService;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * App 商城/购物车/优惠券接口（API-APP-MALL-001..003、CART-001..004、COUPON-001..002）。
 */
@RestController
@RequiredArgsConstructor
public class AppMallController {

    private final AppMallService mallService;

    // ------------------------------------------------ MALL
    @GetMapping("/app/mall/home")
    public R<Map<String, Object>> home(HttpServletRequest request) {
        return R.ok(mallService.home(AppAuth.requireUserId(request)));
    }

    @GetMapping("/app/mall/goods/{goodsId}")
    public R<Map<String, Object>> goodsDetail(@PathVariable String goodsId, HttpServletRequest request) {
        return R.ok(mallService.goodsDetail(AppAuth.requireUserId(request), goodsId));
    }

    @GetMapping("/app/mall/footprints")
    public R<Map<String, Object>> footprints(@RequestParam(required = false) String cursor,
                                             @RequestParam(required = false) String limit,
                                             HttpServletRequest request) {
        return R.ok(mallService.footprints(AppAuth.requireUserId(request), cursor, limit));
    }

    // ------------------------------------------------ CART
    @GetMapping("/app/cart")
    public R<Map<String, Object>> cart(HttpServletRequest request) {
        return R.ok(mallService.cart(AppAuth.requireUserId(request)));
    }

    @PostMapping("/app/cart/items")
    public R<Map<String, Object>> addItem(@RequestBody(required = false) Map<String, Object> body, HttpServletRequest request) {
        return R.ok(mallService.addCart(AppAuth.requireUserId(request), body));
    }

    @PatchMapping("/app/cart/items/{itemId}")
    public R<Map<String, Object>> updateItem(@PathVariable String itemId,
                                             @RequestBody(required = false) Map<String, Object> body,
                                             HttpServletRequest request) {
        return R.ok(mallService.updateCart(AppAuth.requireUserId(request), itemId, body));
    }

    @DeleteMapping("/app/cart/items/{itemId}")
    public R<Map<String, Object>> removeItem(@PathVariable String itemId, HttpServletRequest request) {
        return R.ok(mallService.removeCart(AppAuth.requireUserId(request), itemId));
    }

    // ------------------------------------------------ COUPON
    @GetMapping("/app/coupons")
    public R<Map<String, Object>> coupons(@RequestParam(required = false) String status,
                                          @RequestParam(required = false) String cursor,
                                          @RequestParam(required = false) String limit,
                                          HttpServletRequest request) {
        return R.ok(mallService.coupons(AppAuth.requireUserId(request), status, cursor, limit));
    }

    @PostMapping("/app/coupons/{couponId}/claim")
    public R<Map<String, Object>> claim(@PathVariable String couponId, HttpServletRequest request) {
        return R.ok(mallService.claimCoupon(AppAuth.requireUserId(request), couponId));
    }
}

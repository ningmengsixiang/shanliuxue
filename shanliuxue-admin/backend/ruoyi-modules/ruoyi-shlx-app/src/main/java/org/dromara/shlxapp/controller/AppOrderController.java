package org.dromara.shlxapp.controller;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.domain.R;
import org.dromara.shlxapp.auth.AppAuth;
import org.dromara.shlxapp.service.AppOrderService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * App 订单接口（API-APP-ORDER-001..008）。
 */
@RestController
@RequiredArgsConstructor
public class AppOrderController {

    private final AppOrderService orderService;

    @PostMapping("/app/orders/preview")
    public R<Map<String, Object>> preview(@RequestBody(required = false) Map<String, Object> body, HttpServletRequest request) {
        return R.ok(orderService.preview(AppAuth.requireUserId(request), body));
    }

    @PostMapping("/app/orders")
    public R<Map<String, Object>> create(@RequestBody(required = false) Map<String, Object> body, HttpServletRequest request) {
        return R.ok(orderService.create(AppAuth.requireUserId(request), request.getHeader("Idempotency-Key"), body));
    }

    @GetMapping("/app/orders")
    public R<Map<String, Object>> list(@RequestParam(required = false) String status,
                                       @RequestParam(required = false) String cursor,
                                       @RequestParam(required = false) String limit,
                                       HttpServletRequest request) {
        return R.ok(orderService.list(AppAuth.requireUserId(request), status, cursor, limit));
    }

    @GetMapping("/app/orders/{orderId}")
    public R<Map<String, Object>> detail(@PathVariable String orderId, HttpServletRequest request) {
        return R.ok(orderService.detail(AppAuth.requireUserId(request), orderId));
    }

    @PostMapping("/app/orders/{orderId}/pay")
    public R<Map<String, Object>> pay(@PathVariable String orderId, HttpServletRequest request) {
        return R.ok(orderService.pay(AppAuth.requireUserId(request), orderId, request.getHeader("Idempotency-Key")));
    }

    @PostMapping("/app/orders/{orderId}/cancel")
    public R<Map<String, Object>> cancel(@PathVariable String orderId, HttpServletRequest request) {
        return R.ok(orderService.cancel(AppAuth.requireUserId(request), orderId));
    }

    @PostMapping("/app/orders/{orderId}/confirm")
    public R<Map<String, Object>> confirm(@PathVariable String orderId, HttpServletRequest request) {
        return R.ok(orderService.confirm(AppAuth.requireUserId(request), orderId));
    }

    @PostMapping("/app/orders/{orderId}/evaluate")
    public R<Map<String, Object>> evaluate(@PathVariable String orderId,
                                           @RequestBody(required = false) Map<String, Object> body,
                                           HttpServletRequest request) {
        return R.ok(orderService.evaluate(AppAuth.requireUserId(request), orderId, body));
    }
}

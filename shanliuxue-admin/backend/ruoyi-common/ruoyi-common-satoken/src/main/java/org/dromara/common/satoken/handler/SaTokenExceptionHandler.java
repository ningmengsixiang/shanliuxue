package org.dromara.common.satoken.handler;

import cn.dev33.satoken.exception.NotLoginException;
import cn.dev33.satoken.exception.NotPermissionException;
import cn.dev33.satoken.exception.NotRoleException;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.dromara.common.core.domain.R;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * SaToken异常处理器
 *
 * <p>错误码按 API-001 info.x-error-codes：40101 未登录或令牌无效、40102 令牌过期、
 * 40301 无权限（I1-04 对齐；此前沿用模板 401/403）。</p>
 *
 * @author Lion Li
 */
@Slf4j
@RestControllerAdvice
public class SaTokenExceptionHandler {

    /** 未登录或令牌无效（API-001 x-error-codes） */
    private static final int CODE_UNAUTHORIZED = 40101;
    /** 令牌过期（API-001 x-error-codes） */
    private static final int CODE_TOKEN_EXPIRED = 40102;
    /** 无权限（API-001 x-error-codes） */
    private static final int CODE_FORBIDDEN = 40301;

    /**
     * 权限码异常
     */
    @ExceptionHandler(NotPermissionException.class)
    public R<Void> handleNotPermissionException(NotPermissionException e, HttpServletRequest request) {
        String requestURI = request.getRequestURI();
        log.error("请求地址'{}',权限码校验失败'{}'", requestURI, e.getMessage());
        return R.fail(CODE_FORBIDDEN, "没有访问权限，请联系管理员授权");
    }

    /**
     * 角色权限异常
     */
    @ExceptionHandler(NotRoleException.class)
    public R<Void> handleNotRoleException(NotRoleException e, HttpServletRequest request) {
        String requestURI = request.getRequestURI();
        log.error("请求地址'{}',角色权限校验失败'{}'", requestURI, e.getMessage());
        return R.fail(CODE_FORBIDDEN, "没有访问权限，请联系管理员授权");
    }

    /**
     * 认证失败
     */
    @ExceptionHandler(NotLoginException.class)
    public R<Void> handleNotLoginException(NotLoginException e, HttpServletRequest request) {
        String requestURI = request.getRequestURI();
        log.error("请求地址'{}',认证失败'{}',无法访问系统资源", requestURI, e.getMessage());
        if (NotLoginException.TOKEN_TIMEOUT.equals(e.getType())) {
            return R.fail(CODE_TOKEN_EXPIRED, "令牌已过期，请重新登录");
        }
        return R.fail(CODE_UNAUTHORIZED, "未登录或令牌无效");
    }

}
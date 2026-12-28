package org.dromara.shlxapp.auth;

import cn.dev33.satoken.jwt.StpLogicJwtForSimple;
import cn.dev33.satoken.stp.SaLoginModel;
import cn.dev33.satoken.stp.StpLogic;
import jakarta.servlet.http.HttpServletRequest;
import org.dromara.common.core.exception.ServiceException;

/**
 * 闪留学 App 端令牌工具（B2）。
 *
 * <p>App 用户使用独立的 Sa-Token 账号体系（loginType = {@code app}），与管理端
 * {@code StpUtil}（JWT）完全隔离，避免 App 令牌访问管理端接口或反之。
 * 契约要求 App 请求头为 {@code Authorization: Bearer <accessToken>}（API-002 2.0.0），
 * 因此这里手工从 Authorization 头取 token 再用 App 的 StpLogic 校验。</p>
 */
public final class AppAuth {

    public static final String LOGIN_TYPE = "app";
    private static final StpLogic STP = new StpLogicJwtForSimple(LOGIN_TYPE);

    private AppAuth() {
    }

    public static StpLogic stp() {
        return STP;
    }

    /** 从 {@code Authorization: Bearer <token>} 头读取 token；无则返回 null。 */
    public static String bearerToken(HttpServletRequest request) {
        if (request == null) {
            return null;
        }
        String header = request.getHeader("Authorization");
        if (header == null) {
            header = request.getHeader("authorization");
        }
        if (header == null) {
            return null;
        }
        header = header.trim();
        if (header.length() > 7 && header.regionMatches(true, 0, "Bearer ", 0, 7)) {
            header = header.substring(7).trim();
        }
        return header.isBlank() ? null : header;
    }

    /** 取当前 App 用户 ID；未登录/令牌失效返回 null。 */
    public static Long userIdOrNull(HttpServletRequest request) {
        String token = bearerToken(request);
        if (token == null) {
            return null;
        }
        Object loginId = STP.getLoginIdByToken(token);
        if (loginId == null) {
            return null;
        }
        try {
            return Long.valueOf(String.valueOf(loginId));
        } catch (NumberFormatException e) {
            return null;
        }
    }

    /** 必须登录：未登录抛 401。 */
    public static Long requireUserId(HttpServletRequest request) {
        Long userId = userIdOrNull(request);
        if (userId == null) {
            throw new ServiceException("未登录或登录已失效", 401);
        }
        return userId;
    }

    /** 为 App 用户签发 accessToken（独立 loginType=app），返回 token 字符串。 */
    public static String login(Long userId, long timeoutSeconds) {
        SaLoginModel model = new SaLoginModel();
        model.setTimeout(timeoutSeconds);
        STP.login(userId, model);
        return STP.getTokenValue();
    }

    /**
     * 退出登录：直接清理 App 令牌对应的 token 映射与登录会话。
     *
     * <p>不使用 {@code logoutByTokenValue}：该方法会触发全局 SaTokenEventCenter logout 事件，
     * 而管理端的 UserActionListener 按 loginType=login 解析 JWT，解析 App（loginType=app）令牌会抛
     * SaJwtException，导致 500。这里只删除 App 侧 token/session 键即可让令牌立即失效。</p>
     */
    public static void logout(String token) {
        if (token == null || token.isBlank()) {
            return;
        }
        String loginId = String.valueOf(STP.getLoginIdByToken(token));
        STP.getSaTokenDao().delete(STP.splicingKeyTokenValue(token));
        STP.getSaTokenDao().delete(STP.splicingKeySession(loginId));
        STP.getSaTokenDao().delete(STP.splicingKeyLastActiveTime(loginId));
    }
}
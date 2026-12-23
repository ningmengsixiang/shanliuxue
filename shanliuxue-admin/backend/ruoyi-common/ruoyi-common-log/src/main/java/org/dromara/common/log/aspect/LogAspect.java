package org.dromara.common.log.aspect;

import cn.dev33.satoken.annotation.SaCheckPermission;
import cn.hutool.core.lang.Dict;
import cn.hutool.core.map.MapUtil;
import cn.hutool.core.util.ArrayUtil;
import cn.hutool.core.util.ObjectUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.time.StopWatch;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.AfterThrowing;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.reflect.MethodSignature;
import org.dromara.common.core.constant.SystemConstants;
import org.dromara.common.core.domain.model.LoginUser;
import org.dromara.common.core.utils.ServletUtils;
import org.dromara.common.core.utils.SpringUtils;
import org.dromara.common.core.utils.StringUtils;
import org.dromara.common.json.utils.JsonUtils;
import org.dromara.common.log.annotation.Log;
import org.dromara.common.log.context.AuditLogContext;
import org.dromara.common.log.enums.BusinessStatus;
import org.dromara.common.log.event.OperLogEvent;
import org.dromara.common.satoken.utils.LoginHelper;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.http.HttpMethod;
import org.springframework.validation.BindingResult;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.HandlerMapping;

import java.lang.reflect.Method;
import java.util.*;

/**
 * 操作日志记录处理
 *
 * @author Lion Li
 */
@Slf4j
@Aspect
@AutoConfiguration
public class LogAspect {

    /**
     * 计时 key
     */
    private static final ThreadLocal<StopWatch> KEY_CACHE = new ThreadLocal<>();

    /**
     * 处理请求前执行
     */
    @Before(value = "@annotation(controllerLog)")
    public void doBefore(JoinPoint joinPoint, Log controllerLog) {
        StopWatch stopWatch = new StopWatch();
        KEY_CACHE.set(stopWatch);
        stopWatch.start();
    }

    /**
     * 处理完请求后执行
     *
     * @param joinPoint 切点
     */
    @AfterReturning(pointcut = "@annotation(controllerLog)", returning = "jsonResult")
    public void doAfterReturning(JoinPoint joinPoint, Log controllerLog, Object jsonResult) {
        handleLog(joinPoint, controllerLog, null, jsonResult);
    }

    /**
     * 拦截异常操作
     *
     * @param joinPoint 切点
     * @param e         异常
     */
    @AfterThrowing(value = "@annotation(controllerLog)", throwing = "e")
    public void doAfterThrowing(JoinPoint joinPoint, Log controllerLog, Exception e) {
        handleLog(joinPoint, controllerLog, e, null);
    }

    protected void handleLog(final JoinPoint joinPoint, Log controllerLog, final Exception e, Object jsonResult) {
        try {

            // *========数据库日志=========*//
            OperLogEvent operLog = new OperLogEvent();
            operLog.setTenantId(LoginHelper.getTenantId());
            operLog.setStatus(BusinessStatus.SUCCESS.ordinal());
            // 请求的地址
            String ip = ServletUtils.getClientIP();
            operLog.setOperIp(ip);
            operLog.setOperUrl(StringUtils.substring(ServletUtils.getRequest().getRequestURI(), 0, 255));
            LoginUser loginUser = LoginHelper.getLoginUser();
            operLog.setOperName(loginUser.getUsername());
            operLog.setDeptName(loginUser.getDeptName());

            if (e != null) {
                operLog.setStatus(BusinessStatus.FAIL.ordinal());
                operLog.setErrorMsg(StringUtils.substring(e.getMessage(), 0, 3800));
            }
            // 设置方法名称
            String className = joinPoint.getTarget().getClass().getName();
            String methodName = joinPoint.getSignature().getName();
            operLog.setMethod(className + "." + methodName + "()");
            // 设置请求方式
            operLog.setRequestMethod(ServletUtils.getRequest().getMethod());
            // 处理设置注解上的参数
            getControllerMethodDescription(joinPoint, controllerLog, operLog, jsonResult);
            // 设置消耗时间
            StopWatch stopWatch = KEY_CACHE.get();
            stopWatch.stop();
            long durationMs = stopWatch.getDuration().toMillis();
            operLog.setCostTime(durationMs);
            // I1-05 审计留痕扩展字段（operator_id/module/action/permission_code/request_id/UA/快照等）
            fillAuditExtension(joinPoint, controllerLog, operLog, durationMs);
            // 发布事件保存数据库
            SpringUtils.context().publishEvent(operLog);
        } catch (Exception exp) {
            // 记录本地异常日志
            log.error("异常信息:{}", exp.getMessage());
        } finally {
            KEY_CACHE.remove();
            // 审计上下文仅在当前请求线程有效，无论成功失败都清理，避免线程池复用串号
            AuditLogContext.clear();
        }
    }

    /**
     * I1-05：采集审计扩展字段。
     *
     * <p>module/action 来自 {@code @Log}；permission_code 来自目标方法 {@code @SaCheckPermission}；
     * request_id/user_agent 来自请求头；operator_id 来自登录态；biz 信息与前后快照来自
     * {@link AuditLogContext}（业务服务写入），bizId 缺省时回退解析路径变量 {@code id}。</p>
     */
    private void fillAuditExtension(JoinPoint joinPoint, Log controllerLog, OperLogEvent operLog, long durationMs) {
        try {
            operLog.setOperatorId(LoginHelper.getUserId());
        } catch (Exception ignored) {
            // 未登录或登录态不可用时留空（模板既有行为：operName 也可能为空）
        }
        operLog.setModule(controllerLog.title());
        operLog.setAction(controllerLog.businessType() == null ? null : controllerLog.businessType().name());
        operLog.setDurationMs(durationMs);

        Method method = ((MethodSignature) joinPoint.getSignature()).getMethod();
        SaCheckPermission saCheckPermission = method.getAnnotation(SaCheckPermission.class);
        if (saCheckPermission != null && saCheckPermission.value().length > 0) {
            operLog.setPermissionCode(StringUtils.substring(saCheckPermission.value()[0], 0, 80));
        }

        HttpServletRequest request = ServletUtils.getRequest();
        if (request != null) {
            operLog.setRequestId(StringUtils.substring(request.getHeader("X-Request-Id"), 0, 64));
            operLog.setUserAgent(StringUtils.substring(request.getHeader("User-Agent"), 0, 255));
        }

        AuditLogContext.AuditSnapshot snapshot = AuditLogContext.get();
        if (snapshot != null) {
            operLog.setBizType(StringUtils.substring(snapshot.getBizType(), 0, 50));
            operLog.setBizId(snapshot.getBizId());
            if (snapshot.getBefore() != null) {
                operLog.setBeforeJson(JsonUtils.toJsonString(snapshot.getBefore()));
            }
            if (snapshot.getAfter() != null) {
                operLog.setAfterJson(JsonUtils.toJsonString(snapshot.getAfter()));
            }
            if (snapshot.getDiff() != null) {
                operLog.setDiffJson(JsonUtils.toJsonString(snapshot.getDiff()));
            }
        }
        // 业务上下文未给 bizId（如参数校验失败、404 前异常）时，回退路径变量 id。
        if (operLog.getBizId() == null && request != null) {
            operLog.setBizId(resolvePathId(request));
        }
    }

    /**
     * 从 Spring MVC 路径变量中解析 {@code id}（或首个纯数字变量）作为业务对象 ID。
     */
    private Long resolvePathId(HttpServletRequest request) {
        try {
            Object attribute = request.getAttribute(HandlerMapping.URI_TEMPLATE_VARIABLES_ATTRIBUTE);
            if (!(attribute instanceof Map<?, ?> variables) || variables.isEmpty()) {
                return null;
            }
            Object id = variables.get("id");
            if (id == null) {
                for (Object value : variables.values()) {
                    if (value != null && value.toString().matches("\\d{1,19}")) {
                        id = value;
                        break;
                    }
                }
            }
            if (id != null && id.toString().matches("\\d{1,19}")) {
                return Long.valueOf(id.toString());
            }
        } catch (Exception ignored) {
            // 路径变量解析失败不影响日志主流程
        }
        return null;
    }

    /**
     * 获取注解中对方法的描述信息 用于Controller层注解
     *
     * @param log     日志
     * @param operLog 操作日志
     * @throws Exception
     */
    public void getControllerMethodDescription(JoinPoint joinPoint, Log log, OperLogEvent operLog, Object jsonResult) throws Exception {
        // 设置action动作
        operLog.setBusinessType(log.businessType().ordinal());
        // 设置标题
        operLog.setTitle(log.title());
        // 设置操作人类别
        operLog.setOperatorType(log.operatorType().ordinal());
        // 是否需要保存request，参数和值
        if (log.isSaveRequestData()) {
            // 获取参数的信息，传入到数据库中。
            setRequestValue(joinPoint, operLog, log.excludeParamNames());
        }
        // 是否需要保存response，参数和值
        if (log.isSaveResponseData() && ObjectUtil.isNotNull(jsonResult)) {
            operLog.setJsonResult(StringUtils.substring(JsonUtils.toJsonString(jsonResult), 0, 3800));
        }
    }

    /**
     * 获取请求的参数，放到log中
     *
     * @param operLog 操作日志
     * @throws Exception 异常
     */
    private void setRequestValue(JoinPoint joinPoint, OperLogEvent operLog, String[] excludeParamNames) throws Exception {
        Map<String, String> paramsMap = ServletUtils.getParamMap(ServletUtils.getRequest());
        String requestMethod = operLog.getRequestMethod();
        if (MapUtil.isEmpty(paramsMap) && StringUtils.equalsAny(requestMethod, HttpMethod.PUT.name(), HttpMethod.POST.name(), HttpMethod.DELETE.name())) {
            String params = argsArrayToString(joinPoint.getArgs(), excludeParamNames);
            operLog.setOperParam(StringUtils.substring(params, 0, 3800));
        } else {
            MapUtil.removeAny(paramsMap, SystemConstants.EXCLUDE_PROPERTIES);
            MapUtil.removeAny(paramsMap, excludeParamNames);
            operLog.setOperParam(StringUtils.substring(JsonUtils.toJsonString(paramsMap), 0, 3800));
        }
    }

    /**
     * 参数拼装
     */
    private String argsArrayToString(Object[] paramsArray, String[] excludeParamNames) {
        StringJoiner params = new StringJoiner(" ");
        if (ArrayUtil.isEmpty(paramsArray)) {
            return params.toString();
        }
        String[] exclude = ArrayUtil.addAll(excludeParamNames, SystemConstants.EXCLUDE_PROPERTIES);
        for (Object o : paramsArray) {
            if (ObjectUtil.isNotNull(o) && !isFilterObject(o)) {
                String str = "";
                if (o instanceof List<?> list) {
                    List<Dict> list1 = new ArrayList<>();
                    for (Object obj : list) {
                        String str1 = JsonUtils.toJsonString(obj);
                        Dict dict = JsonUtils.parseMap(str1);
                        if (MapUtil.isNotEmpty(dict)) {
                            MapUtil.removeAny(dict, exclude);
                            list1.add(dict);
                        }
                    }
                    str = JsonUtils.toJsonString(list1);
                } else {
                    str = JsonUtils.toJsonString(o);
                    Dict dict = JsonUtils.parseMap(str);
                    if (MapUtil.isNotEmpty(dict)) {
                        MapUtil.removeAny(dict, exclude);
                        str = JsonUtils.toJsonString(dict);
                    }
                }
                params.add(str);
            }
        }
        return params.toString();
    }

    /**
     * 判断是否需要过滤的对象。
     *
     * @param o 对象信息。
     * @return 如果是需要过滤的对象，则返回true；否则返回false。
     */
    @SuppressWarnings("rawtypes")
    public boolean isFilterObject(final Object o) {
        Class<?> clazz = o.getClass();
        if (clazz.isArray()) {
            return MultipartFile.class.isAssignableFrom(clazz.getComponentType());
        } else if (Collection.class.isAssignableFrom(clazz)) {
            Collection collection = (Collection) o;
            for (Object value : collection) {
                return value instanceof MultipartFile;
            }
        } else if (Map.class.isAssignableFrom(clazz)) {
            Map map = (Map) o;
            for (Object value : map.values()) {
                return value instanceof MultipartFile;
            }
        }
        return o instanceof MultipartFile || o instanceof HttpServletRequest || o instanceof HttpServletResponse
               || o instanceof BindingResult;
    }
}

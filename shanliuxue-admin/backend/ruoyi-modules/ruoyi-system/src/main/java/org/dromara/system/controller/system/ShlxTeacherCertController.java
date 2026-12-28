package org.dromara.system.controller.system;

import cn.dev33.satoken.annotation.SaCheckPermission;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.domain.R;
import org.dromara.common.core.exception.ServiceException;
import org.dromara.common.idempotent.annotation.RepeatSubmit;
import org.dromara.common.log.annotation.Log;
import org.dromara.common.log.enums.BusinessType;
import org.dromara.common.mybatis.core.page.TableDataInfo;
import org.dromara.system.service.ShlxTeacherCertService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * 闪留学管理端-教师入驻审核与资料变更审核接口（API-001-FIELDS-002 §7.4–§7.8）。
 *
 * <p>5 个 operation：API-TEACHER-CERT-LIST / GET / REVIEW（cert:teacher:*）、
 * API-TEACHER-CHANGE-LIST / REVIEW（cert:change:*）。</p>
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/shlx/certifications")
public class ShlxTeacherCertController {

    private final ShlxTeacherCertService certService;

    /** API-TEACHER-CERT-LIST 教师入驻审核列表。 */
    @SaCheckPermission("cert:teacher:view")
    @GetMapping("/teachers")
    public TableDataInfo<Map<String, Object>> list(
        @RequestParam(required = false) String status,
        @RequestParam(required = false) String realnameStatus,
        @RequestParam(required = false) String educationStatus,
        @RequestParam(required = false) String userId,
        @RequestParam(required = false) String keyword,
        @RequestParam(required = false) String submittedAtFrom,
        @RequestParam(required = false) String submittedAtTo,
        @RequestParam(required = false) Integer page,
        @RequestParam(required = false) Integer pageSize) {
        return certService.list(status, realnameStatus, educationStatus, userId, keyword,
            submittedAtFrom, submittedAtTo, page, pageSize);
    }

    /** API-TEACHER-CERT-GET 教师入驻详情（未携带敏感令牌时仅返回掩码）。 */
    @SaCheckPermission("cert:teacher:view")
    @GetMapping("/teachers/{id}")
    public R<Map<String, Object>> get(@PathVariable String id) {
        return R.ok(certService.detail(parseId(id, "教师认证")));
    }

    /** API-TEACHER-CERT-REVIEW 教师入驻通过或驳回。 */
    @SaCheckPermission("cert:teacher:review")
    @Log(title = "教师入驻审核", businessType = BusinessType.UPDATE)
    @RepeatSubmit
    @PostMapping("/teachers/{id}/review")
    public R<Map<String, Object>> review(@PathVariable String id,
                                         @RequestBody(required = false) Map<String, Object> body) {
        return R.ok(certService.review(parseId(id, "教师认证"), body == null ? Map.of() : body));
    }

    /** API-TEACHER-CHANGE-LIST 教师资料变更列表。 */
    @SaCheckPermission("cert:change:view")
    @GetMapping("/teacher-changes")
    public TableDataInfo<Map<String, Object>> changeList(
        @RequestParam(required = false) String status,
        @RequestParam(required = false) String teacherId,
        @RequestParam(required = false) String keyword,
        @RequestParam(required = false) String createdAtFrom,
        @RequestParam(required = false) String createdAtTo,
        @RequestParam(required = false) Integer page,
        @RequestParam(required = false) Integer pageSize) {
        return certService.changeList(status, teacherId, keyword, createdAtFrom, createdAtTo, page, pageSize);
    }

    /** API-TEACHER-CHANGE-REVIEW 教师资料变更通过或驳回。 */
    @SaCheckPermission("cert:change:review")
    @Log(title = "教师资料变更审核", businessType = BusinessType.UPDATE)
    @RepeatSubmit
    @PostMapping("/teacher-changes/{id}/review")
    public R<Map<String, Object>> reviewChange(@PathVariable String id,
                                               @RequestBody(required = false) Map<String, Object> body) {
        return R.ok(certService.reviewChange(parseId(id, "资料变更单"), body == null ? Map.of() : body));
    }

    private Long parseId(String id, String label) {
        if (id == null || !id.matches("\\d{1,19}")) {
            throw new ServiceException(label + " id 必须为数字字符串", 40001);
        }
        try {
            return Long.valueOf(id);
        } catch (NumberFormatException e) {
            throw new ServiceException(label + " id 必须为数字字符串", 40001);
        }
    }
}
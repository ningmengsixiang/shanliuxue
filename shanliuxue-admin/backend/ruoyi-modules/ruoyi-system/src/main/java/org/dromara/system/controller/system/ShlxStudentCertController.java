package org.dromara.system.controller.system;

import cn.dev33.satoken.annotation.SaCheckPermission;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.domain.R;
import org.dromara.common.core.exception.ServiceException;
import org.dromara.common.idempotent.annotation.RepeatSubmit;
import org.dromara.common.log.annotation.Log;
import org.dromara.common.log.enums.BusinessType;
import org.dromara.common.mybatis.core.page.TableDataInfo;
import org.dromara.system.service.ShlxStudentCertService;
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
 * 闪留学管理端-学生实名审核接口（API-001-FIELDS-002 §7.1/7.2/7.3）。
 *
 * <p>3 个 operation：API-STUDENT-CERT-LIST（cert:student:view）、
 * API-STUDENT-CERT-GET（cert:student:view）、API-STUDENT-CERT-REVIEW（cert:student:review）。</p>
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/shlx/certifications/students")
public class ShlxStudentCertController {

    private final ShlxStudentCertService certService;

    /** API-STUDENT-CERT-LIST 学生实名审核列表。 */
    @SaCheckPermission("cert:student:view")
    @GetMapping
    public TableDataInfo<Map<String, Object>> list(
        @RequestParam(required = false) String status,
        @RequestParam(required = false) String userId,
        @RequestParam(required = false) String keyword,
        @RequestParam(required = false) String submittedAtFrom,
        @RequestParam(required = false) String submittedAtTo,
        @RequestParam(required = false) String rejectCode,
        @RequestParam(required = false) Integer page,
        @RequestParam(required = false) Integer pageSize) {
        return certService.list(status, userId, keyword, submittedAtFrom, submittedAtTo, rejectCode, page, pageSize);
    }

    /** API-STUDENT-CERT-GET 学生实名详情（未携带敏感令牌时仅返回掩码）。 */
    @SaCheckPermission("cert:student:view")
    @GetMapping("/{id}")
    public R<Map<String, Object>> get(@PathVariable String id) {
        return R.ok(certService.detail(parseId(id)));
    }

    /** API-STUDENT-CERT-REVIEW 学生实名通过或驳回。 */
    @SaCheckPermission("cert:student:review")
    @Log(title = "学生实名审核", businessType = BusinessType.UPDATE)
    @RepeatSubmit
    @PostMapping("/{id}/review")
    public R<Map<String, Object>> review(@PathVariable String id,
                                         @RequestBody(required = false) Map<String, Object> body) {
        return R.ok(certService.review(parseId(id), body == null ? Map.of() : body));
    }

    private Long parseId(String id) {
        if (id == null || !id.matches("\\d{1,19}")) {
            throw new ServiceException("id 必须为数字字符串", 40001);
        }
        try {
            return Long.valueOf(id);
        } catch (NumberFormatException e) {
            throw new ServiceException("id 必须为数字字符串", 40001);
        }
    }
}
package org.dromara.system.controller.system;

import cn.dev33.satoken.annotation.SaCheckPermission;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.domain.R;
import org.dromara.common.core.exception.ServiceException;
import org.dromara.common.idempotent.annotation.RepeatSubmit;
import org.dromara.common.log.annotation.Log;
import org.dromara.common.log.enums.BusinessType;
import org.dromara.common.mybatis.core.page.TableDataInfo;
import org.dromara.system.service.ShlxOfferService;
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
 * 闪留学管理端-offer 墙审核接口（API-001-FIELDS-002 §8.1/8.2）：
 * API-OFFER-LIST（cert:offer:view）、API-OFFER-REVIEW（cert:offer:review）。
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/shlx/offers")
public class ShlxOfferController {

    private final ShlxOfferService offerService;

    /** API-OFFER-LIST offer 墙审核列表。 */
    @SaCheckPermission("cert:offer:view")
    @GetMapping
    public TableDataInfo<Map<String, Object>> list(
        @RequestParam(required = false) String status,
        @RequestParam(required = false) String teacherId,
        @RequestParam(required = false) String universityId,
        @RequestParam(required = false) Integer admissionYear,
        @RequestParam(required = false) String keyword,
        @RequestParam(required = false) String submittedAtFrom,
        @RequestParam(required = false) String submittedAtTo,
        @RequestParam(required = false) Integer page,
        @RequestParam(required = false) Integer pageSize) {
        return offerService.list(status, teacherId, universityId, admissionYear, keyword,
            submittedAtFrom, submittedAtTo, page, pageSize);
    }

    /** API-OFFER-REVIEW offer 墙通过、驳回或下架。 */
    @SaCheckPermission("cert:offer:review")
    @Log(title = "offer 墙审核", businessType = BusinessType.UPDATE)
    @RepeatSubmit
    @PostMapping("/{id}/review")
    public R<Map<String, Object>> review(@PathVariable String id,
                                         @RequestBody(required = false) Map<String, Object> body) {
        return R.ok(offerService.review(parseId(id), body == null ? Map.of() : body));
    }

    private Long parseId(String id) {
        if (id == null || !id.matches("\\d{1,19}")) {
            throw new ServiceException("offer 条目 id 必须为数字字符串", 40001);
        }
        try {
            return Long.valueOf(id);
        } catch (NumberFormatException e) {
            throw new ServiceException("offer 条目 id 必须为数字字符串", 40001);
        }
    }
}
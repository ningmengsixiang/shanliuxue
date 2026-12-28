package org.dromara.system.controller.system;

import cn.dev33.satoken.annotation.SaCheckPermission;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.domain.R;
import org.dromara.common.mybatis.core.page.TableDataInfo;
import org.dromara.system.service.ShlxAdminUserService;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/** 闪留学管理端用户管理接口（API-USER-LIST/GET/STATUS-UPDATE/LOGS-LIST/CANCELLATION-LIST）。 */
@RestController
@RequestMapping("/shlx/users")
@RequiredArgsConstructor
public class ShlxAdminUserController {

    private final ShlxAdminUserService service;

    @SaCheckPermission("user:view")
    @GetMapping
    public TableDataInfo<Map<String, Object>> list(@RequestParam(required = false) String userId,
                                                   @RequestParam(required = false) String nickname,
                                                   @RequestParam(required = false) String phone,
                                                   @RequestParam(required = false) String identity,
                                                   @RequestParam(required = false) String certStatus,
                                                   @RequestParam(required = false) String status,
                                                   @RequestParam(required = false) String registerChannel,
                                                   @RequestParam(required = false) String createdAtFrom,
                                                   @RequestParam(required = false) String createdAtTo,
                                                   @RequestParam(required = false) String sortBy,
                                                   @RequestParam(required = false) String sortOrder,
                                                   @RequestParam(required = false) Integer page,
                                                   @RequestParam(required = false) Integer pageSize) {
        return service.users(userId, nickname, phone, identity, certStatus, status, registerChannel,
            createdAtFrom, createdAtTo, sortBy, sortOrder, page, pageSize);
    }

    @SaCheckPermission("user:view")
    @GetMapping("/cancellations")
    public TableDataInfo<Map<String, Object>> cancellations(@RequestParam(required = false) String keyword,
                                                            @RequestParam(required = false) String deletionStatus,
                                                            @RequestParam(required = false) String appliedAtFrom,
                                                            @RequestParam(required = false) String appliedAtTo,
                                                            @RequestParam(required = false) String effectiveAtFrom,
                                                            @RequestParam(required = false) String effectiveAtTo,
                                                            @RequestParam(required = false) Integer page,
                                                            @RequestParam(required = false) Integer pageSize) {
        return service.cancellations(keyword, deletionStatus, appliedAtFrom, appliedAtTo, effectiveAtFrom, effectiveAtTo, page, pageSize);
    }

    @SaCheckPermission("user:view")
    @GetMapping("/{id}")
    public R<Map<String, Object>> detail(@PathVariable String id) {
        return R.ok(service.userDetail(id));
    }

    @SaCheckPermission("user:status")
    @PostMapping("/{id}/status")
    public R<Map<String, Object>> updateStatus(@PathVariable String id, @RequestBody(required = false) Map<String, Object> body) {
        return R.ok(service.updateUserStatus(id, body));
    }

    @SaCheckPermission("user:view")
    @GetMapping("/{id}/logs")
    public TableDataInfo<Map<String, Object>> logs(@PathVariable String id,
                                                   @RequestParam(required = false) String logType,
                                                   @RequestParam(required = false) String action,
                                                   @RequestParam(required = false) String operatorId,
                                                   @RequestParam(required = false) String createdAtFrom,
                                                   @RequestParam(required = false) String createdAtTo,
                                                   @RequestParam(required = false) Integer page,
                                                   @RequestParam(required = false) Integer pageSize) {
        return service.userLogs(id, logType, action, operatorId, createdAtFrom, createdAtTo, page, pageSize);
    }
}

package org.dromara.system.controller.system;

import cn.dev33.satoken.annotation.SaCheckPermission;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.domain.R;
import org.dromara.common.mybatis.core.page.TableDataInfo;
import org.dromara.system.service.ShlxAdminExamAiService;
import org.dromara.system.service.ShlxContentSupport;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/** 管理端测评规则/其他测试/AI/翻译接口（API-001 exam-*、ai-*、config-translation-*）。 */
@RestController
@RequestMapping("/shlx")
@RequiredArgsConstructor
public class ShlxAdminExamAiController {

    private final ShlxAdminExamAiService svc;

    @SaCheckPermission("exam:rule:view")
    @GetMapping("/rate-rules/versions")
    public TableDataInfo<Map<String, Object>> ruleList(@RequestParam Map<String, String> q) { return svc.ruleList(ShlxContentSupport.page(q.get("page")), ShlxContentSupport.pageSize(q.get("pageSize"))); }
    @SaCheckPermission("exam:rule:edit")
    @PostMapping("/rate-rules/versions")
    public R<Map<String, Object>> ruleCreate(@RequestBody Map<String, Object> body) { return R.ok(svc.ruleCreate(body)); }
    @SaCheckPermission("exam:rule:view")
    @GetMapping("/rate-rules/versions/{id}")
    public R<Map<String, Object>> ruleGet(@PathVariable String id) { return R.ok(svc.ruleGet(id)); }
    @SaCheckPermission("exam:rule:edit")
    @PutMapping("/rate-rules/versions/{id}")
    public R<Map<String, Object>> ruleUpdate(@PathVariable String id, @RequestBody Map<String, Object> body) { return R.ok(svc.ruleUpdate(id, body)); }
    @SaCheckPermission("exam:rule:edit")
    @PostMapping("/rate-rules/versions/{id}/simulate")
    public R<Map<String, Object>> ruleSimulate(@PathVariable String id, @RequestBody(required = false) Map<String, Object> body) { return R.ok(svc.ruleSimulate(id, body)); }
    @SaCheckPermission("exam:rule:edit")
    @PostMapping("/rate-rules/versions/{id}/regression")
    public R<Map<String, Object>> ruleRegression(@PathVariable String id, @RequestBody(required = false) Map<String, Object> body) { return R.ok(svc.ruleRegression(id, body)); }
    @SaCheckPermission("exam:rule:publish")
    @PostMapping("/rate-rules/versions/{id}/publish")
    public R<Map<String, Object>> rulePublish(@PathVariable String id) { return R.ok(svc.rulePublish(id)); }
    @SaCheckPermission("exam:rule:publish")
    @PostMapping("/rate-rules/versions/{id}/rollback")
    public R<Map<String, Object>> ruleRollback(@PathVariable String id) { return R.ok(svc.ruleRollback(id)); }
    @SaCheckPermission("exam:rule:view")
    @GetMapping("/rate-rules/base-config")
    public R<Map<String, Object>> ruleBaseGet() { return R.ok(svc.ruleBaseConfigGet()); }
    @SaCheckPermission("exam:rule:edit")
    @PutMapping("/rate-rules/base-config")
    public R<Map<String, Object>> ruleBaseUpdate(@RequestBody Map<String, Object> body) { return R.ok(svc.ruleBaseConfigUpdate(body)); }

    @SaCheckPermission("exam:record:view")
    @GetMapping("/rate-tests/records")
    public TableDataInfo<Map<String, Object>> rateTestList(@RequestParam Map<String, String> q) { return svc.rateTestList(q, ShlxContentSupport.page(q.get("page")), ShlxContentSupport.pageSize(q.get("pageSize"))); }
    @SaCheckPermission("exam:record:view")
    @GetMapping("/rate-tests/records/{id}")
    public R<Map<String, Object>> rateTestGet(@PathVariable String id) { return R.ok(svc.rateTestGet(id)); }

    @SaCheckPermission("exam:other:view")
    @GetMapping("/other-tests")
    public TableDataInfo<Map<String, Object>> otherTestList(@RequestParam Map<String, String> q) { return svc.otherTestList(q, ShlxContentSupport.page(q.get("page")), ShlxContentSupport.pageSize(q.get("pageSize"))); }
    @SaCheckPermission("exam:other:edit")
    @PostMapping("/other-tests")
    public R<Map<String, Object>> otherTestCreate(@RequestBody Map<String, Object> body) { return R.ok(svc.otherTestCreate(body)); }
    @SaCheckPermission("exam:other:view")
    @GetMapping("/other-tests/{id}")
    public R<Map<String, Object>> otherTestGet(@PathVariable String id) { return R.ok(svc.otherTestGet(id)); }
    @SaCheckPermission("exam:other:edit")
    @PutMapping("/other-tests/{id}")
    public R<Map<String, Object>> otherTestUpdate(@PathVariable String id, @RequestBody Map<String, Object> body) { return R.ok(svc.otherTestUpdate(id, body)); }
    @SaCheckPermission("exam:other:view")
    @GetMapping("/other-tests/{id}/questions")
    public R<List<Map<String, Object>>> otherTestQuestions(@PathVariable String id) { return R.ok(svc.otherTestQuestions(id)); }
    @SaCheckPermission("exam:other:edit")
    @PutMapping("/other-tests/{id}/questions")
    public R<Map<String, Object>> otherTestQuestionsUpdate(@PathVariable String id, @RequestBody Object body) { return R.ok(svc.otherTestQuestionsUpdate(id, body)); }
    @SaCheckPermission("exam:other:view")
    @GetMapping("/other-tests/{id}/bands")
    public R<List<Map<String, Object>>> otherTestBands(@PathVariable String id) { return R.ok(svc.otherTestBands(id)); }
    @SaCheckPermission("exam:other:edit")
    @PutMapping("/other-tests/{id}/bands")
    public R<Map<String, Object>> otherTestBandsUpdate(@PathVariable String id, @RequestBody Object body) { return R.ok(svc.otherTestBandsUpdate(id, body)); }
    @SaCheckPermission("exam:other:publish")
    @PostMapping("/other-tests/{id}/publish")
    public R<Map<String, Object>> otherTestPublish(@PathVariable String id) { return R.ok(svc.otherTestPublish(id)); }

    @SaCheckPermission("exam:ai:view")
    @GetMapping("/ai/config")
    public R<Map<String, Object>> aiConfigGet() { return R.ok(svc.aiConfigGet()); }
    @SaCheckPermission("exam:ai:edit")
    @PutMapping("/ai/config")
    public R<Map<String, Object>> aiConfigUpdate(@RequestBody Map<String, Object> body) { return R.ok(svc.aiConfigUpdate(body)); }
    @SaCheckPermission("exam:ai:view")
    @GetMapping("/ai/usage/daily")
    public TableDataInfo<Map<String, Object>> aiUsage(@RequestParam Map<String, String> q) { return svc.aiUsageDaily(q, ShlxContentSupport.page(q.get("page")), ShlxContentSupport.pageSize(q.get("pageSize"))); }
    @SaCheckPermission("exam:ai:view")
    @GetMapping("/ai/sessions")
    public TableDataInfo<Map<String, Object>> aiSessions(@RequestParam Map<String, String> q) { return svc.aiSessionList(q, ShlxContentSupport.page(q.get("page")), ShlxContentSupport.pageSize(q.get("pageSize"))); }
    @SaCheckPermission("exam:ai:view")
    @GetMapping("/ai/sessions/{id}")
    public R<Map<String, Object>> aiSessionGet(@PathVariable String id) { return R.ok(svc.aiSessionGet(id)); }

    @SaCheckPermission("exam:translation:view")
    @GetMapping("/translation/config")
    public R<Map<String, Object>> translationGet() { return R.ok(svc.translationConfigGet()); }
    @SaCheckPermission("exam:translation:edit")
    @PutMapping("/translation/config")
    public R<Map<String, Object>> translationUpdate(@RequestBody Map<String, Object> body) { return R.ok(svc.translationConfigUpdate(body)); }
}

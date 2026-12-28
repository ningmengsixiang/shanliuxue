package org.dromara.system.controller.system;

import cn.dev33.satoken.annotation.SaCheckPermission;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.domain.R;
import org.dromara.common.mybatis.core.page.TableDataInfo;
import org.dromara.system.service.ShlxAdminCatalogService;
import org.dromara.system.service.ShlxContentSupport;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/** 管理端内容/院校域接口（API-001 content-*）。 */
@RestController
@RequestMapping("/shlx")
@RequiredArgsConstructor
public class ShlxAdminCatalogController {

    private final ShlxAdminCatalogService svc;

    @SaCheckPermission("content:university:view")
    @GetMapping("/universities")
    public TableDataInfo<Map<String, Object>> universityList(@RequestParam Map<String, String> q) {
        return svc.universityList(q, q.get("dateFrom"), q.get("dateTo"), q.get("sortBy"), q.get("sortOrder"), ShlxContentSupport.page(q.get("page")), ShlxContentSupport.page(q.get("pageSize")));
    }
    @SaCheckPermission("content:university:edit")
    @PostMapping("/universities")
    public R<Map<String, Object>> universityCreate(@RequestBody Map<String, Object> body) { return R.ok(svc.universityCreate(body)); }
    @SaCheckPermission("content:university:view")
    @GetMapping("/universities/{id}")
    public R<Map<String, Object>> universityGet(@PathVariable String id) { return R.ok(svc.universityGet(id)); }
    @SaCheckPermission("content:university:edit")
    @PutMapping("/universities/{id}")
    public R<Map<String, Object>> universityUpdate(@PathVariable String id, @RequestBody Map<String, Object> body) { return R.ok(svc.universityUpdate(id, body)); }
    @SaCheckPermission("content:university:publish")
    @PostMapping("/universities/{id}/publish")
    public R<Map<String, Object>> universityPublish(@PathVariable String id) { return R.ok(svc.universityPublish(id)); }
    @SaCheckPermission("content:university:publish")
    @PostMapping("/universities/{id}/offline")
    public R<Map<String, Object>> universityOffline(@PathVariable String id) { return R.ok(svc.universityOffline(id)); }
    @SaCheckPermission("content:university:import")
    @PostMapping("/universities/import")
    public R<Map<String, Object>> universityImport(@RequestBody Map<String, Object> body) { return R.ok(svc.universityImport(body)); }
    @SaCheckPermission("content:university:export")
    @PostMapping("/universities/export")
    public R<Map<String, Object>> universityExport(@RequestBody(required = false) Map<String, Object> body) { return R.ok(svc.universityExport(body)); }
    @SaCheckPermission("content:university:edit")
    @PutMapping("/universities/{id}/rankings")
    public R<Map<String, Object>> universityRankings(@PathVariable String id, @RequestBody Map<String, Object> body) { return R.ok(svc.universityRankingSave(id, body)); }
    @SaCheckPermission("content:university:view")
    @GetMapping("/universities/{id}/admissions")
    public R<List<Map<String, Object>>> admissions(@PathVariable String id) { return R.ok(svc.admissions(id)); }
    @SaCheckPermission("content:university:edit")
    @PutMapping("/universities/{id}/admissions")
    public R<Map<String, Object>> admissionsSave(@PathVariable String id, @RequestBody Map<String, Object> body) { return R.ok(svc.admissionsSave(id, body)); }
    @SaCheckPermission("content:university:view")
    @GetMapping("/universities/{id}/admissions/{stage}")
    public R<Map<String, Object>> admissionGet(@PathVariable String id, @PathVariable String stage) { return R.ok(svc.admissionGet(id, stage)); }
    @SaCheckPermission("content:university:edit")
    @PutMapping("/universities/{id}/admissions/{stage}")
    public R<Map<String, Object>> admissionSave(@PathVariable String id, @PathVariable String stage, @RequestBody Map<String, Object> body) { return R.ok(svc.admissionSave(id, stage, body)); }
    @SaCheckPermission("content:faculty:view")
    @GetMapping("/universities/{id}/faculties")
    public R<List<Map<String, Object>>> faculties(@PathVariable String id) { return R.ok(svc.faculties(id)); }
    @SaCheckPermission("content:faculty:edit")
    @PostMapping("/universities/{id}/faculties")
    public R<Map<String, Object>> facultyCreate(@PathVariable String id, @RequestBody Map<String, Object> body) { return R.ok(svc.facultyCreate(id, body)); }
    @SaCheckPermission("content:faculty:edit")
    @PutMapping("/universities/{id}/faculties/{facultyId}")
    public R<Map<String, Object>> facultyUpdate(@PathVariable String id, @PathVariable String facultyId, @RequestBody Map<String, Object> body) { return R.ok(svc.facultyUpdate(id, facultyId, body)); }
    @SaCheckPermission("content:faculty:edit")
    @DeleteMapping("/universities/{id}/faculties/{facultyId}")
    public R<Map<String, Object>> facultyDelete(@PathVariable String id, @PathVariable String facultyId) { return R.ok(svc.facultyDelete(id, facultyId)); }

    @SaCheckPermission("content:source:view")
    @GetMapping("/content-sources")
    public TableDataInfo<Map<String, Object>> sourceList(@RequestParam Map<String, String> q) { return svc.contentSourceList(q, ShlxContentSupport.page(q.get("page")), ShlxContentSupport.page(q.get("pageSize"))); }
    @SaCheckPermission("content:source:edit")
    @PostMapping("/content-sources")
    public R<Map<String, Object>> sourceCreate(@RequestBody Map<String, Object> body) { return R.ok(svc.contentSourceCreate(body)); }
    @SaCheckPermission("content:source:view")
    @GetMapping("/content-sources/{id}")
    public R<Map<String, Object>> sourceGet(@PathVariable String id) { return R.ok(svc.contentSourceGet(id)); }
    @SaCheckPermission("content:source:edit")
    @PutMapping("/content-sources/{id}")
    public R<Map<String, Object>> sourceUpdate(@PathVariable String id, @RequestBody Map<String, Object> body) { return R.ok(svc.contentSourceUpdate(id, body)); }

    @SaCheckPermission("content:league:view")
    @GetMapping("/leagues")
    public TableDataInfo<Map<String, Object>> leagueList(@RequestParam Map<String, String> q) { return svc.leagueList(q, ShlxContentSupport.page(q.get("page")), ShlxContentSupport.page(q.get("pageSize"))); }
    @SaCheckPermission("content:league:edit")
    @PostMapping("/leagues")
    public R<Map<String, Object>> leagueCreate(@RequestBody Map<String, Object> body) { return R.ok(svc.leagueCreate(body)); }
    @SaCheckPermission("content:league:view")
    @GetMapping("/leagues/{id}")
    public R<Map<String, Object>> leagueGet(@PathVariable String id) { return R.ok(svc.leagueGet(id)); }
    @SaCheckPermission("content:league:edit")
    @PutMapping("/leagues/{id}")
    public R<Map<String, Object>> leagueUpdate(@PathVariable String id, @RequestBody Map<String, Object> body) { return R.ok(svc.leagueUpdate(id, body)); }

    @SaCheckPermission("content:major:view")
    @GetMapping("/majors")
    public TableDataInfo<Map<String, Object>> majorList(@RequestParam Map<String, String> q) { return svc.majorList(q, ShlxContentSupport.page(q.get("page")), ShlxContentSupport.page(q.get("pageSize"))); }
    @SaCheckPermission("content:major:edit")
    @PostMapping("/majors")
    public R<Map<String, Object>> majorCreate(@RequestBody Map<String, Object> body) { return R.ok(svc.majorCreate(body)); }
    @SaCheckPermission("content:major:view")
    @GetMapping("/majors/{id}")
    public R<Map<String, Object>> majorGet(@PathVariable String id) { return R.ok(svc.majorGet(id)); }
    @SaCheckPermission("content:major:edit")
    @PutMapping("/majors/{id}")
    public R<Map<String, Object>> majorUpdate(@PathVariable String id, @RequestBody Map<String, Object> body) { return R.ok(svc.majorUpdate(id, body)); }
    @SaCheckPermission("content:major:edit")
    @PutMapping("/majors/{id}/careers")
    public R<Map<String, Object>> majorCareers(@PathVariable String id, @RequestBody Map<String, Object> body) { return R.ok(svc.majorCareersSave(id, body)); }
    @SaCheckPermission("content:major:publish")
    @PostMapping("/majors/{id}/publish")
    public R<Map<String, Object>> majorPublish(@PathVariable String id) { return R.ok(svc.majorPublish(id)); }
    @SaCheckPermission("content:major:publish")
    @PostMapping("/majors/{id}/offline")
    public R<Map<String, Object>> majorOffline(@PathVariable String id) { return R.ok(svc.majorOffline(id)); }

    @SaCheckPermission("content:ranking:view")
    @GetMapping("/ranking-boards")
    public TableDataInfo<Map<String, Object>> boardList(@RequestParam Map<String, String> q) { return svc.boardList(q, ShlxContentSupport.page(q.get("page")), ShlxContentSupport.page(q.get("pageSize"))); }
    @SaCheckPermission("content:ranking:edit")
    @PostMapping("/ranking-boards")
    public R<Map<String, Object>> boardCreate(@RequestBody Map<String, Object> body) { return R.ok(svc.boardCreate(body)); }
    @SaCheckPermission("content:ranking:view")
    @GetMapping("/ranking-boards/{id}")
    public R<Map<String, Object>> boardGet(@PathVariable String id) { return R.ok(svc.boardGet(id)); }
    @SaCheckPermission("content:ranking:edit")
    @PutMapping("/ranking-boards/{id}")
    public R<Map<String, Object>> boardUpdate(@PathVariable String id, @RequestBody Map<String, Object> body) { return R.ok(svc.boardUpdate(id, body)); }
    @SaCheckPermission("content:ranking:view")
    @GetMapping("/ranking-boards/{id}/items")
    public TableDataInfo<Map<String, Object>> boardItems(@PathVariable String id, @RequestParam Map<String, String> q) { return svc.boardItems(id, ShlxContentSupport.page(q.get("page")), ShlxContentSupport.page(q.get("pageSize"))); }
    @SaCheckPermission("content:ranking:edit")
    @PostMapping("/ranking-boards/{id}/items/import")
    public R<Map<String, Object>> boardImport(@PathVariable String id, @RequestBody Map<String, Object> body) { return R.ok(svc.boardItemsImport(id, body)); }
    @SaCheckPermission("content:ranking:publish")
    @PostMapping("/ranking-boards/{id}/publish")
    public R<Map<String, Object>> boardPublish(@PathVariable String id) { return R.ok(svc.boardPublish(id)); }

    @SaCheckPermission("content:case:view")
    @GetMapping("/cases")
    public TableDataInfo<Map<String, Object>> caseList(@RequestParam Map<String, String> q) { return svc.caseList(q, ShlxContentSupport.page(q.get("page")), ShlxContentSupport.page(q.get("pageSize"))); }
    @SaCheckPermission("content:case:edit")
    @PostMapping("/cases")
    public R<Map<String, Object>> caseCreate(@RequestBody Map<String, Object> body) { return R.ok(svc.caseCreate(body)); }
    @SaCheckPermission("content:case:view")
    @GetMapping("/cases/{id}")
    public R<Map<String, Object>> caseGet(@PathVariable String id) { return R.ok(svc.caseGet(id)); }
    @SaCheckPermission("content:case:edit")
    @PutMapping("/cases/{id}")
    public R<Map<String, Object>> caseUpdate(@PathVariable String id, @RequestBody Map<String, Object> body) { return R.ok(svc.caseUpdate(id, body)); }
    @SaCheckPermission("content:case:review")
    @PostMapping("/cases/{id}/review")
    public R<Map<String, Object>> caseReview(@PathVariable String id, @RequestBody Map<String, Object> body) { return R.ok(svc.caseReview(id, body)); }

    @SaCheckPermission("content:project:view")
    @GetMapping("/enrollment-projects")
    public TableDataInfo<Map<String, Object>> enrollList(@RequestParam Map<String, String> q) { return svc.enrollList(q, ShlxContentSupport.page(q.get("page")), ShlxContentSupport.page(q.get("pageSize"))); }
    @SaCheckPermission("content:project:edit")
    @PostMapping("/enrollment-projects")
    public R<Map<String, Object>> enrollCreate(@RequestBody Map<String, Object> body) { return R.ok(svc.enrollCreate(body)); }
    @SaCheckPermission("content:project:view")
    @GetMapping("/enrollment-projects/{id}")
    public R<Map<String, Object>> enrollGet(@PathVariable String id) { return R.ok(svc.enrollGet(id)); }
    @SaCheckPermission("content:project:edit")
    @PutMapping("/enrollment-projects/{id}")
    public R<Map<String, Object>> enrollUpdate(@PathVariable String id, @RequestBody Map<String, Object> body) { return R.ok(svc.enrollUpdate(id, body)); }
    @SaCheckPermission("content:project:publish")
    @PostMapping("/enrollment-projects/{id}/publish")
    public R<Map<String, Object>> enrollPublish(@PathVariable String id) { return R.ok(svc.enrollPublish(id)); }
    @SaCheckPermission("content:project:publish")
    @PostMapping("/enrollment-projects/{id}/offline")
    public R<Map<String, Object>> enrollOffline(@PathVariable String id) { return R.ok(svc.enrollOffline(id)); }

    @SaCheckPermission("content:project:view")
    @GetMapping("/institutions")
    public TableDataInfo<Map<String, Object>> institutionList(@RequestParam Map<String, String> q) { return svc.institutionList(q, ShlxContentSupport.page(q.get("page")), ShlxContentSupport.page(q.get("pageSize"))); }
    @SaCheckPermission("content:project:edit")
    @PostMapping("/institutions")
    public R<Map<String, Object>> institutionCreate(@RequestBody Map<String, Object> body) { return R.ok(svc.institutionCreate(body)); }
    @SaCheckPermission("content:project:view")
    @GetMapping("/institutions/{id}")
    public R<Map<String, Object>> institutionGet(@PathVariable String id) { return R.ok(svc.institutionGet(id)); }
    @SaCheckPermission("content:project:edit")
    @PutMapping("/institutions/{id}")
    public R<Map<String, Object>> institutionUpdate(@PathVariable String id, @RequestBody Map<String, Object> body) { return R.ok(svc.institutionUpdate(id, body)); }

    @SaCheckPermission("content:credit:view")
    @GetMapping("/credit-projects")
    public TableDataInfo<Map<String, Object>> creditList(@RequestParam Map<String, String> q) { return svc.creditList(q, ShlxContentSupport.page(q.get("page")), ShlxContentSupport.page(q.get("pageSize"))); }
    @SaCheckPermission("content:credit:edit")
    @PostMapping("/credit-projects")
    public R<Map<String, Object>> creditCreate(@RequestBody Map<String, Object> body) { return R.ok(svc.creditCreate(body)); }
    @SaCheckPermission("content:credit:view")
    @GetMapping("/credit-projects/{id}")
    public R<Map<String, Object>> creditGet(@PathVariable String id) { return R.ok(svc.creditGet(id)); }
    @SaCheckPermission("content:credit:edit")
    @PutMapping("/credit-projects/{id}")
    public R<Map<String, Object>> creditUpdate(@PathVariable String id, @RequestBody Map<String, Object> body) { return R.ok(svc.creditUpdate(id, body)); }
    @SaCheckPermission("content:credit:publish")
    @PostMapping("/credit-projects/{id}/publish")
    public R<Map<String, Object>> creditPublish(@PathVariable String id) { return R.ok(svc.creditPublish(id)); }
    @SaCheckPermission("content:credit:publish")
    @PostMapping("/credit-projects/{id}/offline")
    public R<Map<String, Object>> creditOffline(@PathVariable String id) { return R.ok(svc.creditOffline(id)); }
    @SaCheckPermission("content:credit:view")
    @GetMapping("/credit-intro-pages/{code}")
    public R<Map<String, Object>> creditIntroGet(@PathVariable String code) { return R.ok(svc.creditIntroGet(code)); }
    @SaCheckPermission("content:credit:edit")
    @PutMapping("/credit-intro-pages/{code}")
    public R<Map<String, Object>> creditIntroUpdate(@PathVariable String code, @RequestBody Map<String, Object> body) { return R.ok(svc.creditIntroUpdate(code, body)); }

    @SaCheckPermission("content:hot:view")
    @GetMapping("/rate-hot-universities")
    public R<Map<String, Object>> rateHotGet() { return R.ok(svc.rateHotGet()); }
    @SaCheckPermission("content:hot:edit")
    @PutMapping("/rate-hot-universities")
    public R<Map<String, Object>> rateHotSave(@RequestBody Map<String, Object> body) { return R.ok(svc.rateHotSave(body)); }

    @SaCheckPermission("ugc:city:edit")
    @PutMapping("/ugc/city-config")
    public R<Map<String, Object>> cityConfigUpdate(@RequestBody Map<String, Object> body) { return R.ok(svc.cityConfigUpdate(body)); }
}

package org.dromara.shlxapp.controller;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.domain.R;
import org.dromara.shlxapp.auth.AppAuth;
import org.dromara.shlxapp.service.AppCatalogService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * App 院校 / 联盟 / 排名 / 专业 / 学分转化 / 留资接口
 * （API-APP-UNIV-003..008、API-APP-RANK-001/002、API-APP-MAJOR-001/002、API-APP-CT-001/002、API-APP-LEAD-001）。
 */
@RestController
@RequiredArgsConstructor
public class AppCatalogController {

    private final AppCatalogService catalogService;

    /** API-APP-UNIV-003 院校院系列表。 */
    @GetMapping("/app/universities/{universityId}/faculties")
    public R<Map<String, Object>> faculties(@PathVariable String universityId,
                                            @RequestParam(required = false) String stage) {
        return R.ok(catalogService.faculties(universityId, stage));
    }

    /** API-APP-UNIV-004 院系详情。 */
    @GetMapping("/app/faculties/{facultyId}")
    public R<Map<String, Object>> facultyDetail(@PathVariable String facultyId) {
        return R.ok(catalogService.facultyDetail(facultyId));
    }

    /** API-APP-UNIV-005 院校联盟列表。 */
    @GetMapping("/app/leagues")
    public R<Map<String, Object>> leagues() {
        return R.ok(catalogService.leagues());
    }

    /** API-APP-UNIV-006 联盟详情。 */
    @GetMapping("/app/leagues/{leagueId}")
    public R<Map<String, Object>> leagueDetail(@PathVariable String leagueId) {
        return R.ok(catalogService.leagueDetail(leagueId));
    }

    /** API-APP-UNIV-007 院校讨论列表。 */
    @GetMapping("/app/universities/{universityId}/discussions")
    public R<Map<String, Object>> discussions(@PathVariable String universityId,
                                              @RequestParam(required = false) String sort,
                                              @RequestParam(required = false) String cursor,
                                              @RequestParam(required = false) Integer limit,
                                              HttpServletRequest request) {
        return R.ok(catalogService.discussions(universityId, sort, cursor, limit, AppAuth.userIdOrNull(request)));
    }

    /** API-APP-UNIV-008 院校关联名师。 */
    @GetMapping("/app/universities/{universityId}/teachers")
    public R<Map<String, Object>> universityTeachers(@PathVariable String universityId,
                                                     @RequestParam(required = false) String cursor,
                                                     @RequestParam(required = false) Integer limit) {
        return R.ok(catalogService.universityTeachers(universityId, cursor, limit));
    }

    /** API-APP-RANK-001 排名榜单列表。 */
    @GetMapping("/app/ranking-boards")
    public R<Map<String, Object>> rankingBoards(@RequestParam(required = false) String keyword,
                                                @RequestParam(required = false) String type,
                                                @RequestParam(required = false) Integer year,
                                                @RequestParam(required = false) String cursor,
                                                @RequestParam(required = false) Integer limit) {
        return R.ok(catalogService.rankingBoards(keyword, type, year, cursor, limit));
    }

    /** API-APP-RANK-002 排名榜单详情。 */
    @GetMapping("/app/ranking-boards/{boardId}")
    public R<Map<String, Object>> rankingBoardDetail(@PathVariable String boardId,
                                                     @RequestParam(required = false) String cursor,
                                                     @RequestParam(required = false) Integer limit) {
        return R.ok(catalogService.rankingBoardDetail(boardId, cursor, limit));
    }

    /** API-APP-MAJOR-001 专业列表。 */
    @GetMapping("/app/majors")
    public R<Map<String, Object>> majors(@RequestParam(required = false) String keyword,
                                         @RequestParam(required = false) String category,
                                         @RequestParam(required = false) String discipline,
                                         @RequestParam(required = false) String cursor,
                                         @RequestParam(required = false) Integer limit) {
        return R.ok(catalogService.majors(keyword, category, discipline, cursor, limit));
    }

    /** API-APP-MAJOR-002 专业详情。 */
    @GetMapping("/app/majors/{majorId}")
    public R<Map<String, Object>> majorDetail(@PathVariable String majorId) {
        return R.ok(catalogService.majorDetail(majorId));
    }

    /** API-APP-CT-001 学分转化项目列表。 */
    @GetMapping("/app/credit-transfer/projects")
    public R<Map<String, Object>> creditProjects(@RequestParam(required = false) String country,
                                                 @RequestParam(required = false) String major,
                                                 @RequestParam(required = false) String sort,
                                                 @RequestParam(required = false) String cursor,
                                                 @RequestParam(required = false) Integer limit) {
        return R.ok(catalogService.creditProjects(country, major, sort, cursor, limit));
    }

    /** API-APP-CT-002 学分转化项目详情。 */
    @GetMapping("/app/credit-transfer/projects/{projectId}")
    public R<Map<String, Object>> creditProjectDetail(@PathVariable String projectId) {
        return R.ok(catalogService.creditProjectDetail(projectId));
    }

    /** API-APP-LEAD-001 提交留资（学分转化/服务方案/招生项目；Idempotency-Key 必填）。 */
    @PostMapping("/app/leads")
    public R<Map<String, Object>> createLead(@RequestHeader(value = "Idempotency-Key", required = false) String idempotencyKey,
                                             @RequestBody Map<String, Object> body,
                                             HttpServletRequest request) {
        long userId = AppAuth.requireUserId(request);
        return R.ok(catalogService.createLead(userId, idempotencyKey, body));
    }
}
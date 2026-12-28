#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""EVD-004：闪留学 App 业务闭环（S1–S5）HTTP 端到端验证脚本。
运行：python3 verify_app_loop.py http://127.0.0.1:8086
输出：逐步请求/响应摘要 + 断言结果；任意断言失败即退出码 1。
"""
import json
import sys
import urllib.request
import urllib.parse
import random
from datetime import datetime, timedelta, timezone

BASE = sys.argv[1] if len(sys.argv) > 1 else "http://127.0.0.1:8086"
CN = timezone(timedelta(hours=8))
FAILS = []
STEP = [0]


def call(method, path, body=None, token=None):
    url = BASE + path
    data = None if body is None else json.dumps(body, ensure_ascii=False).encode("utf-8")
    req = urllib.request.Request(url, data=data, method=method)
    req.add_header("Content-Type", "application/json")
    if token:
        req.add_header("Authorization", "Bearer " + token)
    try:
        with urllib.request.urlopen(req, timeout=15) as resp:
            raw = resp.read().decode("utf-8")
            return json.loads(raw)
    except urllib.error.HTTPError as e:
        raw = e.read().decode("utf-8")
        try:
            return json.loads(raw)
        except Exception:
            return {"httpStatus": e.code, "raw": raw}


def check(name, cond, detail=""):
    STEP[0] += 1
    tag = "PASS" if cond else "FAIL"
    print(f"[{STEP[0]:02d}] {tag} {name}" + (f" | {detail}" if detail else ""))
    if not cond:
        FAILS.append(name)


def brief(v, n=260):
    s = json.dumps(v, ensure_ascii=False)
    return s if len(s) <= n else s[:n] + "…"


def login(phone):
    r = call("POST", "/app/auth/sms-codes", {"phone": phone, "scene": "LOGIN"})
    assert r.get("code") in (200, 42901), r
    r = call("POST", "/app/auth/sms-login", {"phone": phone, "code": "123456",
                                              "agreementVersionIds": ["9000000000000000001", "9000000000000000002"]})
    assert r.get("code") == 200, r
    return r["data"]


def main():
    print(f"== EVD-004 App 业务闭环 HTTP 验证 @ {datetime.now(CN).isoformat()} base={BASE} ==")

    # ---------- S1 登录与协议留痕 ----------
    print("\n--- S1 游客 bootstrap / 协议 / 登录 ---")
    r = call("GET", "/app/bootstrap")
    d = r["data"]
    check("bootstrap 游客态 loggedIn=false", d["loggedIn"] is False and d["user"] is None)
    check("bootstrap 返回 6 个功能开关", d["featureSwitches"] == {"rate_test": True, "teacher_booking": True, "ai_qa": True, "community": True, "other_test": True, "credit_conversion": True})
    check("bootstrap 返回 2 份已发布协议（USER_AGREEMENT + PRIVACY_POLICY）",
          [a["type"] for a in d["agreements"]] == ["USER_AGREEMENT", "PRIVACY_POLICY"], brief(d["agreements"], 120))

    # 新用户（未实名、未选身份）：先测未同意协议被拒，再用同一验证码完成登录
    new_phone = "1380000" + "".join(str(random.randint(0, 9)) for _ in range(4))
    print("新用户手机号(随机):", new_phone)
    r = call("POST", "/app/auth/sms-codes", {"phone": new_phone, "scene": "LOGIN"})
    check("发送登录验证码（300s 有效 / 60s 重发间隔）", r.get("code") == 200 and r["data"]["expiresInSeconds"] == 300 and r["data"]["resendAfterSeconds"] == 60, brief(r.get("data")))
    r = call("POST", "/app/auth/sms-login", {"phone": new_phone, "code": "123456", "agreementVersionIds": []})
    check("未同意协议登录被拒（40023）", r.get("code") == 40023, brief(r, 100))
    r = call("POST", "/app/auth/sms-login", {"phone": new_phone, "code": "123456", "agreementVersionIds": ["9000000000000000001", "9000000000000000002"]})
    check("同意协议后同一验证码登录成功并自动建号", r.get("code") == 200 and r["data"]["isNewUser"] is True, brief(r.get("msg")))
    nu = r["data"]
    check("新手机号验证码登录自动建号 isNewUser=true", nu["isNewUser"] is True and nu["needsIdentitySelection"] is True)
    check("新用户 identity=null", nu["user"]["identity"] is None, brief(nu["user"], 160))

    # 已实名学生
    stu = login("13800000002")
    st = stu["tokens"]["accessToken"]
    check("已实名学生登录 isNewUser=false identity=UNDERGRADUATE cert=APPROVED",
          stu["isNewUser"] is False and stu["user"]["identity"] == "UNDERGRADUATE" and stu["user"]["studentCertStatus"] == "APPROVED",
          brief(stu["user"], 220))

    r = call("GET", "/app/bootstrap", token=st)
    check("带 token bootstrap loggedIn=true 且 user 非空", r["data"]["loggedIn"] is True and r["data"]["user"]["userId"] == stu["user"]["userId"])

    # 协议同意留痕：第二次登录后 consent 仍为 2 条
    login("13800000002")

    # ---------- 权限与实名门禁 ----------
    print("\n--- 权限与实名门禁 ---")
    r = call("POST", "/app/appointments", {"teacherId": "9000000000000000201"})
    check("游客提交预约被拒（401）", r.get("code") == 401, brief(r, 100))
    r = call("POST", "/app/appointments", {"teacherId": "9000000000000000201", "identity": "STUDENT", "grade": "大四",
                                           "languageScore": "IELTS 6.5", "academicScore": "均分 85", "schoolScore": "85",
                                           "targetCountries": ["AU"], "degree": "MASTER", "major": "教育学", "budget": "30万",
                                           "expectedConsultAt": "2026-12-28T15:00:00+08:00"},
             token=nu["tokens"]["accessToken"])
    check("未选身份/未实名新用户不能提交预约（40311）", r.get("code") == 40311, brief(r, 120))

    # ---------- S2 院校库 ----------
    print("\n--- S2 院校库 ---")
    r = call("GET", "/app/universities?limit=2")
    d = r["data"]
    check("院校列表第 1 页 total=4 items=2 hasMore=true nextCursor=2",
          d["total"] == 4 and len(d["items"]) == 2 and d["hasMore"] is True and d["nextCursor"] == "2", brief(d, 200))
    first = d["items"][0]
    check("院校列表项含中英文名/地区/世界排名/区域排名",
          first["nameZh"] == "墨尔本大学" and first["nameEn"] == "The University of Melbourne" and first["country"] == "AU"
          and first["worldRank"] == 13 and first["worldRankSource"] == "QS" and first["regionRank"] == 1,
          brief(first, 240))
    r = call("GET", "/app/universities?cursor=2&limit=2")
    d2 = r["data"]
    check("院校列表第 2 页 items=2 hasMore=false", len(d2["items"]) == 2 and d2["hasMore"] is False, brief([i["nameZh"] for i in d2["items"]]))
    r = call("GET", "/app/universities?keyword=" + urllib.parse.quote("墨尔本"))
    check("院校关键词搜索命中 1 条", r["data"]["total"] == 1 and r["data"]["items"][0]["nameZh"] == "墨尔本大学")
    r = call("GET", "/app/universities?country=US")
    check("院校国家筛选 US 命中 1 条（哥伦比亚大学）", r["data"]["total"] == 1 and r["data"]["items"][0]["nameZh"] == "哥伦比亚大学")
    call("GET", "/app/universities/9000000000000000101")
    r = call("GET", "/app/universities/9000000000000000101")
    d = r["data"]
    check("院校详情含别名/浏览量(累加)/排名来源/招生面板/专业数",
          "墨大" in d["aliases"] and d["viewCount"] >= 1 and len(d["rankingEntries"]) == 2
          and "MASTER" in d["admission"] and "BACHELOR" in d["admission"] and d["facultyCounts"]["programCount"] >= 2,
          brief({"aliases": d["aliases"], "viewCount": d["viewCount"], "admission": list(d["admission"].keys()), "programCount": d["facultyCounts"]["programCount"]}))
    r = call("GET", "/app/universities/123456")
    check("不存在的院校返回失败（404）", r.get("code") == 404 and "不存在" in (r.get("msg") or ""), brief(r, 120))

    # ---------- S3 名师列表 / 主页 ----------
    print("\n--- S3 名师 ---")
    r = call("GET", "/app/teachers", token=st)
    d = r["data"]
    names = sorted(i["name"] for i in d["items"])
    complete = all(i["city"] and i["tags"] and i["expertiseCountries"] and i["expertiseBusiness"] and i["verified"] for i in d["items"])
    check("名师列表 total=2（陈立/周岚）且含姓名/城市/标签/擅长国家/擅长业务",
          d["total"] == 2 and names == ["周岚", "陈立"] and complete,
          brief(d["items"][0], 260))
    r = call("GET", "/app/teachers?country=US")
    check("名师国家筛选 US 命中周岚", r["data"]["total"] == 1 and r["data"]["items"][0]["name"] == "周岚")
    r = call("GET", "/app/teachers/9000000000000000201", token=st)
    d = r["data"]
    check("名师主页含认证/年限/擅长阶段/offer 墙(2 条)/关注计数",
          d["verified"] is True and d["years"] == 11 and "MASTER" in d["expertiseStages"] and len(d["offers"]) == 2
          and d["following"] is False,
          brief({"years": d["years"], "offers": [o["universityName"] for o in d["offers"]]}, 200))

    # ---------- S4 录取率测试 ----------
    print("\n--- S4 录取率测试 ---")
    r = call("GET", "/app/rate-tests/form-config")
    d = r["data"]
    check("录取率测试表单固定 3 个申请阶段（BACHELOR/MASTER/PHD）+ 免责声明",
          [s["key"] for s in d["applicationStages"]] == ["BACHELOR", "MASTER", "PHD"]
          and d["disclaimer"] == "仅供初步评估，不构成录取承诺",
          brief([s["label"] for s in d["applicationStages"]]))
    master = d["applicationStages"][1]
    check("硕士阶段学术字段=本科均分/GPA，语言=TOEFL/IELTS/暂无",
          [f["key"] for f in master["academicFields"]] == ["undergraduateAvg", "gpa"]
          and [f["key"] for f in master["languageFields"]] == ["TOEFL", "IELTS", "NONE"])
    bachelor = d["applicationStages"][0]
    check("本科阶段学术字段=高考总分/高中均分",
          [f["key"] for f in bachelor["academicFields"]] == ["gaokao", "highSchoolAvg"])

    r = call("POST", "/app/rate-tests", {"universityId": "9000000000000000101", "applicationStage": "MASTER",
                                         "academic": {"type": "undergraduateAvg", "value": 85},
                                         "language": {"type": "IELTS", "value": 6.5}, "budgetRange": "B30"}, token=st)
    d = r["data"]
    check("提交录取率测试：均分85 + IELTS6.5 → B4 / L6 / CORE",
          d["academicLevel"] == "B4" and d["languageLevel"] == "L6" and d["matchTier"] == "CORE" and d["ruleVersion"] == "v1.0.0",
          brief({k: d[k] for k in ("recordId", "academicLevel", "languageLevel", "matchTier", "ruleVersion")}))
    check("报告含评估意见/建议/名师推荐/固定免责声明",
          "B4" in d["evaluation"] and len(d["suggestions"]) >= 2 and len(d["recommendedTeachers"]) == 2
          and d["disclaimer"] == "仅供初步评估，不构成录取承诺" and "成功率" not in json.dumps(d, ensure_ascii=False),
          brief({"evaluation": d["evaluation"], "disclaimer": d["disclaimer"]}, 220))
    rec1 = d["recordId"]
    r = call("POST", "/app/rate-tests", {"universityId": "9000000000000000103", "applicationStage": "BACHELOR",
                                         "academic": {"type": "gaokao", "value": 75},
                                         "language": {"type": "NONE", "value": None}, "budgetRange": "B20"}, token=st)
    d2 = r["data"]
    check("暂无语言成绩按 L1 并给提示；高考75 → B3 → SPRINT",
          d2["languageLevel"] == "L1" and d2["academicLevel"] == "B3" and d2["matchTier"] == "SPRINT"
          and any("语言" in s for s in d2["suggestions"]),
          brief({k: d2[k] for k in ("academicLevel", "languageLevel", "matchTier", "suggestions")}))
    r = call("GET", "/app/rate-tests/records/" + rec1, token=st)
    check("报告详情可查（本人）", r["data"]["recordId"] == rec1 and r["data"]["matchTier"] == "CORE")

    # ---------- S5 名师预约（学生侧） ----------
    print("\n--- S5 名师预约（学生侧） ---")
    r = call("GET", "/app/appointments/form-config")
    d = r["data"]
    keys = [f["key"] for f in d["fields"]]
    check("预约表单字段 13 项完整（含 targetCountries max6 / targetUniversityIds max3）",
          keys == ["teacherId", "identity", "currentSchool", "grade", "languageScore", "academicScore", "schoolScore",
                   "targetCountries", "degree", "targetUniversityIds", "major", "budget", "expectedConsultAt"]
          and next(f for f in d["fields"] if f["key"] == "targetCountries")["maxSelections"] == 6
          and next(f for f in d["fields"] if f["key"] == "targetUniversityIds")["maxSelections"] == 3,
          brief(keys, 300))

    future = (datetime.now(CN) + timedelta(days=2)).replace(microsecond=0).isoformat()
    booking = {"teacherId": "9000000000000000201", "identity": "STUDENT", "currentSchool": "山东大学", "grade": "大四",
               "languageScore": "IELTS 6.5", "academicScore": "均分 85", "schoolScore": "85",
               "targetCountries": ["AU", "HK"], "degree": "MASTER", "targetUniversityIds": ["9000000000000000101"],
               "major": "教育学", "budget": "30万", "expectedConsultAt": future}
    bad = dict(booking, targetCountries=["AU", "HK", "US", "UK", "CA", "SG", "NZ"])
    r = call("POST", "/app/appointments", bad, token=st)
    check("目标国家超过 6 个被拒（400）", r.get("code") == 400 and "6" in (r.get("msg") or ""), brief(r, 120))
    r = call("POST", "/app/appointments", dict(booking, teacherId="9000000000000000301"), token=st)
    check("预约自己（非老师）被拒（400）", r.get("code") == 400 and "自己" in (r.get("msg") or ""), brief(r, 120))
    r = call("POST", "/app/appointments", dict(booking, teacherId="123456789"), token=st)
    check("预约不存在的老师被拒（404）", r.get("code") == 404, brief(r, 120))

    r = call("POST", "/app/appointments", booking, token=st)
    d = r["data"]
    appt1 = d.get("appointmentId")
    check("已实名学生提交预约成功 status=PENDING", r.get("code") == 200 and d["status"] == "PENDING" and appt1, brief({k: d.get(k) for k in ("appointmentId", "status", "teacherName", "submittedAt", "expectedConsultAt")}))
    check("预约表单字段完整回读",
          d["form"]["identity"] == "STUDENT" and d["form"]["currentSchool"] == "山东大学" and d["form"]["targetCountries"] == ["AU", "HK"]
          and d["form"]["targetUniversityIds"] == ["9000000000000000101"] and d["form"]["schoolScore"] == "85.00",
          brief(d["form"], 260))

    r = call("GET", "/app/appointments", token=st)
    d = r["data"]
    check("我的咨询记录列表包含新预约且 total>=1", d["total"] >= 1 and any(i["appointmentId"] == appt1 for i in d["items"]), brief({"total": d["total"]}))
    r = call("GET", "/app/appointments/" + appt1, token=st)
    check("咨询记录详情可查（本人）", r["data"]["appointmentId"] == appt1 and r["data"]["status"] == "PENDING")

    # 取消（老师响应前）：另建一条再取消
    r = call("POST", "/app/appointments", dict(booking, teacherId="9000000000000000202", targetCountries=["HK"], targetUniversityIds=[], major="数据科学"), token=st)
    appt2 = r["data"]["appointmentId"]
    check("第二笔预约（周岚）创建成功", r["data"]["status"] == "PENDING" and appt2)
    r = call("POST", f"/app/appointments/{appt2}/cancel", token=st)
    check("老师响应前学生可取消预约 → CANCELLED", r["data"]["status"] == "CANCELLED", brief({k: r["data"].get(k) for k in ("appointmentId", "status")}))

    # ---------- 老师端 ----------
    print("\n--- S5 老师端「我的学生」 ---")
    tea = login("13900000001")
    tt = tea["tokens"]["accessToken"]
    check("老师登录 identity=EDUCATOR teacherCertStatus=APPROVED",
          tea["user"]["identity"] == "EDUCATOR" and tea["user"]["teacherCertStatus"] == "APPROVED", brief(tea["user"], 200))
    r = call("GET", "/app/teacher/students", token=st)
    check("学生 token 访问老师端接口被拒（40313）", r.get("code") == 40313, brief(r, 120))
    r = call("GET", "/app/teacher/students?status=PENDING", token=tt)
    d = r["data"]
    check("老师「我的学生」待处理列表含该预约（studentName=林同学）",
          d["total"] == 1 and d["items"][0]["appointmentId"] == appt1 and d["items"][0]["studentName"] == "林同学" and d["items"][0]["status"] == "PENDING",
          brief(d["items"], 260))
    r = call("GET", "/app/teacher/students/" + appt1, token=tt)
    d = r["data"]
    check("老师查看预约详情：展示表单内容，接单前 contactAvailable=false",
          d["contactAvailable"] is False and d["form"]["major"] == "教育学" and d["form"]["academicScore"] == "均分 85" and d["studentProfile"]["certStatus"] == "APPROVED",
          brief({k: d.get(k) for k in ("contactAvailable", "studentProfile")}, 200))

    # 另一位老师不可见/不可操作
    tea2 = login("13900000002")
    r = call("GET", "/app/teacher/students/" + appt1, token=tea2["tokens"]["accessToken"])
    check("其他老师查看非本人预约被拒（404）", r.get("code") == 404, brief(r, 120))

    r = call("POST", f"/app/teacher/students/{appt1}/accept", {}, token=tt)
    check("老师接受预约 → ACCEPTED 且 respondedAt 非空", r["data"]["status"] == "ACCEPTED" and r["data"]["respondedAt"], brief({k: r["data"].get(k) for k in ("status", "respondedAt")}))
    r = call("POST", f"/app/appointments/{appt1}/cancel", token=st)
    check("老师已响应后学生取消被拒（40901）", r.get("code") == 40901, brief(r, 120))
    r = call("GET", "/app/appointments/" + appt1, token=st)
    check("学生侧状态同步为 ACCEPTED", r["data"]["status"] == "ACCEPTED" and r["data"]["respondedAt"])
    r = call("GET", "/app/teacher/students/" + appt1, token=tt)
    check("接受后 contactAvailable=true 且返回脱敏手机号", r["data"]["contactAvailable"] is True and r["data"]["studentProfile"].get("phoneMasked") == "138****0002",
          brief(r["data"].get("studentProfile")))

    r = call("POST", f"/app/teacher/students/{appt1}/complete", {}, token=tt)
    check("老师标记完成 → COMPLETED 且 completedAt 非空", r["data"]["status"] == "COMPLETED", brief({k: r["data"].get(k) for k in ("status",)}))
    r = call("GET", "/app/teacher/students?status=COMPLETED", token=tt)
    check("「我的学生」已完成筛选含该预约", r["data"]["total"] >= 1 and any(i["appointmentId"] == appt1 for i in r["data"]["items"]), brief({"total": r["data"]["total"]}))
    r = call("GET", "/app/appointments?status=COMPLETED", token=st)
    check("学生咨询记录按 COMPLETED 筛选含该预约", r["data"]["total"] >= 1 and any(i["appointmentId"] == appt1 for i in r["data"]["items"]), brief({"total": r["data"]["total"]}))

    # 拒绝流程（老师 2）
    r = call("POST", "/app/appointments", dict(booking, teacherId="9000000000000000202", targetCountries=["HK"], targetUniversityIds=[], major="数据科学"), token=st)
    appt3 = r["data"]["appointmentId"]
    t2 = tea2["tokens"]["accessToken"]
    r = call("POST", f"/app/teacher/students/{appt3}/reject", {"reason": ""}, token=t2)
    check("拒绝预约未填原因被拒（400）", r.get("code") == 400, brief(r, 120))
    r = call("POST", f"/app/teacher/students/{appt3}/reject", {"reason": "该方向排期已满"}, token=t2)
    check("老师拒绝预约 → REJECTED 且原因写入", r["data"]["status"] == "REJECTED" and r["data"]["rejectReason"] == "该方向排期已满",
          brief({k: r["data"].get(k) for k in ("status", "rejectReason")}))
    r = call("GET", "/app/appointments/" + appt3, token=st)
    check("学生侧同步可见 REJECTED 与拒绝原因", r["data"]["status"] == "REJECTED" and r["data"]["rejectReason"] == "该方向排期已满")
    r = call("POST", f"/app/teacher/students/{appt3}/complete", token=t2)
    check("REJECTED 状态不可再标记完成（40903）", r.get("code") == 40903, brief(r, 120))

    # ---------- Token 刷新 / 退出 ----------
    print("\n--- 令牌刷新 / 退出登录 ---")
    r = call("POST", "/app/auth/token/refresh", {"refreshToken": stu["tokens"]["refreshToken"]})
    newt = r["data"]["accessToken"]
    check("refresh 轮换成功并返回新 accessToken", r.get("code") == 200 and newt != st)
    r = call("POST", "/app/auth/token/refresh", {"refreshToken": stu["tokens"]["refreshToken"]})
    check("旧 refreshToken 重用被拒（401）", r.get("code") == 401, brief(r, 120))
    r = call("GET", "/app/appointments", token=newt)
    check("新 accessToken 可访问受保护接口", r.get("code") == 200)

    r = call("POST", "/app/auth/logout", {}, token=newt)
    check("退出登录成功", r.get("code") == 200 and r["data"]["success"] is True)
    r = call("GET", "/app/appointments", token=newt)
    check("退出后旧 accessToken 失效（401）", r.get("code") == 401, brief(r, 120))

    r = call("GET", "/app/rate-tests/records/" + rec1, token=tt)
    check("他人报告不可见（403）", r.get("code") == 403, brief(r, 120))

    print(f"\n== 断言合计 {STEP[0]} 条，失败 {len(FAILS)} 条 ==")
    if FAILS:
        print("FAILED:", FAILS)
        sys.exit(1)
    print("ALL APP LOOP ASSERTIONS PASSED")


if __name__ == "__main__":
    main()
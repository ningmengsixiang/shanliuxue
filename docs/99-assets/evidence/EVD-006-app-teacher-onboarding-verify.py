#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""EVD-006：闪留学 App 老师端入驻—管理端审核—offer 墙—资料变更—预约 全链路 HTTP 端到端验证脚本（TCH-001..010 + 管理端 7 接口）。

运行：python3 verify_app_loop_s3.py http://127.0.0.1:8086
覆盖：
  1) 新号 → 教育从业者身份 → 老师端概览/资料/认证中心初始态；非教育者访问 40313；未认证访问 offer 墙 40313
  2) 基本资料：多选上限 8 / 邮箱格式校验；保存后 profileCompleted=true
  3) 实名认证（OCR 确认 + 活体结果，证件号密文/掩码/哈希）→ 学历认证 → 提交审核（profile/submit，attempt_no=1）→ 审核中不可改/不可重复提交
  4) 管理端：教师入驻列表/详情（掩码）/驳回（rejectCode+rejectReason）→ App 展示驳回原因 → 重提（attempt_no=2）→ 审核通过（开放名师主页 + offer 墙）
  5) offer 墙：提交（送审）→ 管理端驳回 → 重提 → 删除待审条目 → 再提交 → 管理端通过 → 名师主页展示 → 不可自删 → 管理端下架 → 主页隐藏
  6) 已认证老师资料变更：PUT → 待审变更单（对外仍旧资料）→ 管理端驳回（保留旧资料）→ 再提交 → 通过（应用 after_json）→ 重复审核 40901
  7) 认证老师可被学生预约（teacherExists 门禁）→ 老师端待处理学生数变化 → 接受
输出：逐步断言结果；任意失败退出码 1。
"""
import base64
import json
import random
import string
import subprocess
import sys
import urllib.error
import urllib.parse
import urllib.request
from datetime import datetime, timedelta, timezone

from cryptography.hazmat.primitives import padding as sympadding
from cryptography.hazmat.primitives import serialization
from cryptography.hazmat.primitives.asymmetric import padding as asympadding
from cryptography.hazmat.primitives.ciphers import Cipher, algorithms, modes

BASE = sys.argv[1] if len(sys.argv) > 1 else "http://127.0.0.1:8086"
CN = timezone(timedelta(hours=8))
FAILS = []
STEP = [0]
ADMIN = {"token": None}
REQ_PUB = ("MFwwDQYJKoZIhvcNAQEBBQADSwAwSAJBAKoR8mX0rGKLqzcWmOzbfj64K8ZIgOdHnzkXSOVOZbFu/TJhZ7rFAN"
           "+eaGkl3C4buccQd/EjEsj9ir7ijT7h96MCAwEAAQ==")
CLIENT_ID = "e5cd7e4891bf95d1d19206ce24a7b32e"
ID_NUMBER = "11010119900307751X"
ID_MASK = "110" + "*" * 11 + "751X"
SEED_STUDENT_PHONE = "13800000002"


def call(method, path, body=None, token=None, headers=None, raw_body=None):
    url = BASE + path
    if raw_body is not None:
        data = raw_body
    else:
        data = None if body is None else json.dumps(body, ensure_ascii=False).encode("utf-8")
    req = urllib.request.Request(url, data=data, method=method)
    req.add_header("Content-Type", "application/json")
    if token:
        req.add_header("Authorization", "Bearer " + token)
    for k, v in (headers or {}).items():
        req.add_header(k, v)
    try:
        with urllib.request.urlopen(req, timeout=20) as resp:
            return json.loads(resp.read().decode("utf-8"))
    except urllib.error.HTTPError as e:
        raw = e.read().decode("utf-8", "replace")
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


def brief(v, n=240):
    s = json.dumps(v, ensure_ascii=False)
    return s if len(s) <= n else s[:n] + "…"


def login(phone):
    r = call("POST", "/app/auth/sms-codes", {"phone": phone, "scene": "LOGIN"})
    assert r.get("code") in (200, 42901), r
    r = call("POST", "/app/auth/sms-login", {"phone": phone, "code": "123456",
                                              "agreementVersionIds": ["9000000000000000001", "9000000000000000002"]})
    assert r.get("code") == 200, r
    return r["data"]


# ---------------------------------------------------------------- 管理端加密登录

def _aes_encrypt(plain, key):
    padder = sympadding.PKCS7(128).padder()
    data = padder.update(plain.encode("utf-8")) + padder.finalize()
    c = Cipher(algorithms.AES(key.encode("utf-8")), modes.ECB()).encryptor()
    return base64.b64encode(c.update(data) + c.finalize()).decode()


def _rsa_encrypt(text):
    pub = serialization.load_der_public_key(base64.b64decode(REQ_PUB))
    return base64.b64encode(pub.encrypt(text.encode("utf-8"), asympadding.PKCS1v15())).decode()


def _redis_get(key):
    out = subprocess.run(["redis-cli", "-a", "ruoyi123", "-n", "2", "--no-auth-warning", "GET", key],
                         capture_output=True, text=True).stdout.strip()
    if out.startswith('"') and out.endswith('"'):
        out = out[1:-1]
    return out or None


def admin_login():
    r = call("GET", "/auth/code")
    d = r.get("data") or {}
    captcha = "0000"
    if d.get("captchaEnabled"):
        val = _redis_get("global:captcha_codes:" + str(d.get("uuid")))
        assert val, "captcha not found in redis"
        captcha = val
    aes_key = "".join(random.choice(string.ascii_letters + string.digits) for _ in range(32))
    payload = {"tenantId": "000000", "username": "admin", "password": "admin123", "code": captcha,
               "uuid": d.get("uuid"), "clientId": CLIENT_ID, "grantType": "password"}
    enc_key = _rsa_encrypt(base64.b64encode(aes_key.encode()).decode())
    body = _aes_encrypt(json.dumps(payload, ensure_ascii=False), aes_key)
    return call("POST", "/auth/login", raw_body=body.encode(),
                headers={"encrypt-key": enc_key, "clientid": CLIENT_ID})


def admin_call(method, path, body=None):
    return call(method, path, body=body, token=ADMIN["token"], headers={"clientid": CLIENT_ID})


def main():
    print(f"== EVD-006 老师端入驻→管理端审核→offer 墙→资料变更→预约 全链路验证 @ {datetime.now(CN).isoformat()} base={BASE} ==")

    # ---------------------------------------------------------------- 1. 新号 + 老师端初始态
    print("\n--- T1 新号登录 → 选择教育从业者 → 老师端概览/资料/认证初始态 ---")
    phone = "137" + "".join(str(random.randint(0, 9)) for _ in range(8))
    print("老师新用户手机号(随机):", phone)
    nu = login(phone)
    tk = nu["tokens"]["accessToken"]
    uid = nu["user"]["userId"]
    check("新号登录成功 isNewUser=true、identity=null", nu["isNewUser"] is True and nu["user"]["identity"] is None, brief(nu["user"], 160))

    r = call("GET", "/app/teacher/overview", token=tk)
    check("未选身份访问 /app/teacher/overview 被拒（40313）", r.get("code") == 40313, brief(r, 120))
    r = call("PUT", "/app/me/identity", {"identity": "EDUCATOR", "confirm": True}, token=tk)
    check("选择身份 EDUCATOR 成功", r.get("code") == 200 and r["data"]["identity"] == "EDUCATOR", brief(r.get("data"), 140))

    r = call("GET", "/app/teacher/overview", token=tk)
    d = r.get("data") or {}
    check("TCH-001 概览初始：NONE / profileCompleted=false / pendingStudentCount=0 / offerCount=0 / canUseTeacherFeatures=false / rejectReason=null",
          r.get("code") == 200 and d.get("teacherCertStatus") == "NONE" and d.get("profileCompleted") is False
          and d.get("pendingStudentCount") == 0 and d.get("offerCount") == 0
          and d.get("canUseTeacherFeatures") is False and d.get("rejectReason") is None, brief(d, 220))

    r = call("GET", "/app/teacher/profile", token=tk)
    d = r.get("data") or {}
    check("TCH-002 资料初始为空（realName=null、多选=[]）",
          r.get("code") == 200 and d.get("realName") is None and d.get("titles") == [] and d.get("expertiseStages") == []
          and d.get("yearsOfExperience") is None, brief(d, 200))
    r = call("GET", "/app/teacher/certifications", token=tk)
    d = r.get("data") or {}
    check("TCH-005 认证中心初始：realNameStatus=NONE / educationStatus=NONE / 无驳回原因",
          r.get("code") == 200 and d.get("realNameStatus") == "NONE" and d.get("educationStatus") == "NONE"
          and d.get("realNameRejectReason") is None and d.get("educationRejectReason") is None, brief(d, 180))
    r = call("GET", "/app/teacher/offers", token=tk)
    check("TCH-008 未认证老师访问 offer 墙被拒（40313）", r.get("code") == 40313, brief(r, 120))

    student = login(SEED_STUDENT_PHONE)
    ts = student["tokens"]["accessToken"]
    sid = student["user"]["userId"]
    r = call("GET", "/app/teacher/overview", token=ts)
    check("学生身份访问老师端概览被拒（40313）", r.get("code") == 40313, brief(r, 120))

    # ---------------------------------------------------------------- 2. 基本资料
    print("\n--- T2 TCH-003 基本资料校验与保存（多选上限 8） ---")
    r = call("PUT", "/app/teacher/profile", {"city": "广州"}, token=tk)
    check("缺 realName 被拒（400）", r.get("code") == 400 and "姓名" in str(r.get("msg")), brief(r, 120))
    too_many = {"realName": "王老师", "expertiseStages": ["S%d" % i for i in range(9)]}
    r = call("PUT", "/app/teacher/profile", too_many, token=tk)
    check("擅长阶段 9 个（超上限 8）被拒（400）", r.get("code") == 400 and "最多选择 8 个" in str(r.get("msg")), brief(r, 140))
    too_many_u = {"realName": "王老师", "expertiseUniversities": ["U%d" % i for i in range(9)]}
    r = call("PUT", "/app/teacher/profile", too_many_u, token=tk)
    check("擅长院校 9 个（超上限 8）被拒（400）", r.get("code") == 400 and "最多选择 8 个" in str(r.get("msg")), brief(r, 140))
    r = call("PUT", "/app/teacher/profile", {"realName": "王老师", "email": "not-an-email"}, token=tk)
    check("非法邮箱被拒（400）", r.get("code") == 400, brief(r, 120))
    r = call("PUT", "/app/teacher/profile", {"realName": "王老师", "yearsOfExperience": 99}, token=tk)
    check("从业年限 99 被拒（400）", r.get("code") == 400, brief(r, 120))

    profile_body = {
        "realName": "王老师", "education": "悉尼大学 教育学硕士", "city": "广州", "email": "wanglaoshi@example.com",
        "yearsOfExperience": 6, "titles": ["资深留学规划师"],
        "expertiseStages": ["BACHELOR", "MASTER"], "expertiseUniversities": ["悉尼大学", "墨尔本大学"],
        "expertiseBusiness": ["留学规划", "选校定位"], "intro": "6 年澳洲申请规划经验（EVD-006 自验数据）"}
    r = call("PUT", "/app/teacher/profile", profile_body, token=tk)
    d = r.get("data") or {}
    check("TCH-003 保存基本资料成功：realName/education/city/yearsOfExperience=6/titles/三组多选/intro",
          r.get("code") == 200 and d.get("realName") == "王老师" and d.get("education") == "悉尼大学 教育学硕士"
          and d.get("city") == "广州" and d.get("yearsOfExperience") == 6 and d.get("titles") == ["资深留学规划师"]
          and d.get("expertiseStages") == ["BACHELOR", "MASTER"] and d.get("expertiseUniversities") == ["悉尼大学", "墨尔本大学"]
          and d.get("expertiseBusiness") == ["留学规划", "选校定位"], brief(d, 260))
    r = call("GET", "/app/teacher/profile", token=tk)
    d = r.get("data") or {}
    check("TCH-002 重新读取与保存一致（yearsOfExperience 6 / email 回显）",
          r.get("code") == 200 and d.get("realName") == "王老师" and d.get("yearsOfExperience") == 6
          and d.get("email") == "wanglaoshi@example.com" and d.get("intro") == profile_body["intro"], brief(d, 200))
    r = call("GET", "/app/teacher/overview", token=tk)
    check("概览 profileCompleted=true，teacherCertStatus 仍 NONE", r["data"]["profileCompleted"] is True and r["data"]["teacherCertStatus"] == "NONE", brief(r["data"], 140))

    # ---------------------------------------------------------------- 3. 实名 / 学历 / 提交审核
    print("\n--- T3 TCH-004/006/007 实名认证 → 学历认证 → 提交审核 ---")
    r = call("POST", "/app/teacher/profile/submit", token=tk)
    check("未做实名/学历直接提交审核被拒（400，提示先完成实名认证与学历认证）",
          r.get("code") == 400 and "实名认证" in str(r.get("msg")), brief(r, 120))

    real_name_body = {"name": "王老师", "idNumber": ID_NUMBER, "validFrom": "2020-01-01", "validUntil": "2030-01-01",
                      "frontFileId": "9000000000000000501", "backFileId": "9000000000000000502",
                      "livenessResult": "PASS", "ocrConfirmed": True}
    r = call("POST", "/app/teacher/certifications/real-name", dict(real_name_body, ocrConfirmed=False), token=tk)
    check("TCH-006 ocrConfirmed=false 被拒（400）", r.get("code") == 400 and "OCR" in str(r.get("msg")), brief(r, 120))
    r = call("POST", "/app/teacher/certifications/real-name", dict(real_name_body, idNumber="12345"), token=tk)
    check("TCH-006 证件号格式非法被拒（400）", r.get("code") == 400, brief(r, 120))
    r = call("POST", "/app/teacher/certifications/real-name", dict(real_name_body, validUntil="2019-01-01"), token=tk)
    check("TCH-006 有效期止早于起始日被拒（400）", r.get("code") == 400, brief(r, 120))
    r = call("POST", "/app/teacher/certifications/real-name", real_name_body, token=tk)
    check("TCH-006 提交实名认证成功（success=true）", r.get("code") == 200 and (r.get("data") or {}).get("success") is True, brief(r.get("data"), 120))
    r = call("GET", "/app/teacher/certifications", token=tk)
    check("认证中心：realNameStatus=PENDING，educationStatus=NONE",
          r["data"]["realNameStatus"] == "PENDING" and r["data"]["educationStatus"] == "NONE", brief(r["data"], 160))

    edu_body = {"certificateFileId": "9000000000000000503", "certificateNumber": "SYD-EDU-2020-0001",
                "issueDate": "2020-07-01", "certificateType": "DEGREE"}
    r = call("POST", "/app/teacher/certifications/education", {"certificateFileId": "9000000000000000503", "certificateNumber": "X"}, token=tk)
    check("TCH-007 缺发证时间被拒（400）", r.get("code") == 400 and "发证时间" in str(r.get("msg")), brief(r, 120))
    r = call("POST", "/app/teacher/certifications/education", dict(edu_body, issueDate="2027-01-01"), token=tk)
    check("TCH-007 未来发证时间被拒（400）", r.get("code") == 400, brief(r, 120))
    r = call("POST", "/app/teacher/certifications/education", edu_body, token=tk)
    check("TCH-007 提交学历认证成功（success=true）", r.get("code") == 200 and (r.get("data") or {}).get("success") is True, brief(r.get("data"), 120))
    r = call("GET", "/app/teacher/certifications", token=tk)
    check("认证中心：realNameStatus=PENDING，educationStatus=PENDING",
          r["data"]["realNameStatus"] == "PENDING" and r["data"]["educationStatus"] == "PENDING", brief(r["data"], 160))

    r = call("POST", "/app/teacher/profile/submit", token=tk)
    check("TCH-004 提交老师资料审核成功（success=true，message=已提交审核）",
          r.get("code") == 200 and (r.get("data") or {}).get("success") is True and "已提交审核" in str((r.get("data") or {}).get("message")), brief(r.get("data"), 140))
    r = call("GET", "/app/teacher/overview", token=tk)
    check("概览变为 PENDING，canUseTeacherFeatures=false（审核中功能受限）",
          r["data"]["teacherCertStatus"] == "PENDING" and r["data"]["canUseTeacherFeatures"] is False, brief(r["data"], 160))

    r = call("PUT", "/app/teacher/profile", dict(profile_body, city="深圳"), token=tk)
    check("审核中修改基本资料被拒（400）", r.get("code") == 400 and "审核中" in str(r.get("msg")), brief(r, 120))
    r = call("POST", "/app/teacher/certifications/real-name", real_name_body, token=tk)
    check("审核中重复提交实名被拒（400）", r.get("code") == 400 and "审核中" in str(r.get("msg")), brief(r, 120))
    r = call("POST", "/app/teacher/certifications/education", edu_body, token=tk)
    check("审核中重复提交学历被拒（400）", r.get("code") == 400 and "审核中" in str(r.get("msg")), brief(r, 120))
    r = call("POST", "/app/teacher/profile/submit", token=tk)
    check("审核中重复提交审核被拒（400）", r.get("code") == 400 and "审核中" in str(r.get("msg")), brief(r, 120))
    r = call("POST", "/app/teacher/offers", {"universityName": "悉尼大学", "offerCount": 1, "admissionYear": 2026, "imageFileId": "9"}, token=tk)
    check("审核中老师上传 offer 被拒（40313）", r.get("code") == 40313, brief(r, 120))

    r = call("GET", "/app/messages?type=SYSTEM&limit=20", token=tk)
    items = (r.get("data") or {}).get("items") or []
    check("站内信：提交审核后生成 1 条 SYSTEM「教师认证资料已提交」（relatedType=TEACHER_CERT，未读）",
          len(items) == 1 and items[0]["title"] == "教师认证资料已提交" and items[0]["type"] == "SYSTEM"
          and items[0]["relatedType"] == "TEACHER_CERT" and items[0]["read"] is False, brief(items, 200))

    # ---------------------------------------------------------------- 4. 管理端审核
    print("\n--- T4 管理端：教师入驻列表/详情 → 驳回 → App 重提 → 审核通过 ---")
    r = admin_login()
    ADMIN["token"] = (r.get("data") or {}).get("access_token")
    check("管理端 admin 加密登录成功", r.get("code") == 200 and bool(ADMIN["token"]), brief(r.get("msg"), 60))

    r = admin_call("GET", f"/shlx/certifications/teachers?status=pending&userId={uid}")
    rows = (r.get("rows") or []) if isinstance(r, dict) else []
    cert_id = rows[0]["certId"] if rows else None
    row = rows[0] if rows else {}
    check("管理端待审核列表（userId 过滤）1 条：pending/attemptNo=1/realNameMasked=王**/idNoMasked/实名与学历均 pending",
          r.get("code") == 200 and r.get("total") == 1 and row.get("status") == "pending" and row.get("attemptNo") == 1
          and row.get("realNameMasked") == "王**" and row.get("idNoMasked") == ID_MASK
          and row.get("realnameStatus") == "pending" and row.get("educationStatus") == "pending"
          and "realName" not in row and "idNo" not in row, brief(row, 260))
    r = admin_call("GET", f"/shlx/certifications/teachers/{cert_id}")
    d = r.get("data") or {}
    prof = d.get("profile") or {}
    check("管理端详情：敏感字段只回掩码（realName/idNo/profile.email=null），含 idValidFrom/Until、idFrontFileId/liveResultJson",
          r.get("code") == 200 and d.get("certId") == str(cert_id) and d.get("realName") is None and d.get("idNo") is None
          and d.get("idNoMasked") == ID_MASK and d.get("idFrontFileId") == "9000000000000000501"
          and d.get("idBackFileId") == "9000000000000000502" and d.get("idValidFrom") == "2020-01-01"
          and d.get("idValidUntil") == "2030-01-01" and (d.get("liveResultJson") or {}).get("livenessResult") == "PASS"
          and d.get("educationCertNo") == "SYD-EDU-2020-0001" and d.get("educationFileId") == "9000000000000000503", brief(d, 300))
    check("管理端详情 profile 快照：realName=王老师 / educationExperience / workStartYear=2020 / expertStages / bookingEnabled=false / email 不回显",
          prof.get("realName") == "王老师" and prof.get("educationExperience") == "悉尼大学 教育学硕士"
          and prof.get("workStartYear") == 2020 and prof.get("expertStages") == ["BACHELOR", "MASTER"]
          and prof.get("bookingEnabled") is False and prof.get("email") is None and prof.get("city") == "广州", brief(prof, 280))

    r = admin_call("POST", f"/shlx/certifications/teachers/{cert_id}/review", {"action": "reject"})
    check("管理端驳回缺 rejectCode/rejectReason 被拒（40001）", r.get("code") == 40001, brief(r, 120))
    r = admin_call("POST", f"/shlx/certifications/teachers/{cert_id}/review",
                   {"action": "reject", "rejectCode": "EDU_PHOTO_BLUR", "rejectReason": "学历证书照片模糊"})
    d = r.get("data") or {}
    check("管理端驳回成功：status=rejected / realnameStatus=rejected / educationStatus=rejected / userCertStatus=rejected / teacherProfileId=null",
          r.get("code") == 200 and d.get("status") == "rejected" and d.get("realnameStatus") == "rejected"
          and d.get("educationStatus") == "rejected" and d.get("rejectCode") == "EDU_PHOTO_BLUR"
          and d.get("rejectReason") == "学历证书照片模糊" and d.get("teacherProfileId") is None
          and d.get("userCertStatus") == "rejected" and bool(d.get("reviewerId")) and bool(d.get("reviewedAt")), brief(d, 280))

    r = call("GET", "/app/teacher/overview", token=tk)
    check("App 概览：teacherCertStatus=REJECTED 且展示 rejectReason",
          r["data"]["teacherCertStatus"] == "REJECTED" and r["data"]["rejectReason"] == "学历证书照片模糊"
          and r["data"]["canUseTeacherFeatures"] is False, brief(r["data"], 180))
    r = call("GET", "/app/teacher/certifications", token=tk)
    d = r["data"]
    check("App 认证中心：实名/学历均 REJECTED 且均展示驳回原因",
          d["realNameStatus"] == "REJECTED" and d["educationStatus"] == "REJECTED"
          and d["realNameRejectReason"] == "学历证书照片模糊" and d["educationRejectReason"] == "学历证书照片模糊", brief(d, 200))
    r = call("GET", "/app/messages?type=SYSTEM&limit=20", token=tk)
    items = r["data"]["items"]
    titles = [m["title"] for m in items]
    check("App 收到「教师认证已驳回」站内信（含驳回原因）",
          "教师认证已驳回" in titles and "学历证书照片模糊" in next(m["body"] for m in items if m["title"] == "教师认证已驳回"), brief(titles, 140))

    # 驳回后重提
    rn2 = dict(real_name_body, frontFileId="9000000000000000511", backFileId="9000000000000000512")
    r = call("POST", "/app/teacher/certifications/real-name", rn2, token=tk)
    check("驳回后重新提交实名认证成功", r.get("code") == 200 and (r.get("data") or {}).get("success") is True, brief(r, 120))
    r = call("POST", "/app/teacher/certifications/education", dict(edu_body, certificateFileId="9000000000000000513"), token=tk)
    check("驳回后重新提交学历认证成功", r.get("code") == 200 and (r.get("data") or {}).get("success") is True, brief(r, 120))
    r = call("POST", "/app/teacher/profile/submit", token=tk)
    check("驳回后再次提交审核成功", r.get("code") == 200 and (r.get("data") or {}).get("success") is True, brief(r.get("data"), 120))
    r = admin_call("GET", f"/shlx/certifications/teachers?status=pending&userId={uid}")
    rows = r.get("rows") or []
    check("重提后仍是同一条认证（certId 不变），attemptNo 递增为 2",
          r.get("total") == 1 and rows and str(rows[0]["certId"]) == str(cert_id) and rows[0]["attemptNo"] == 2, brief(rows[:1], 200))

    r = admin_call("POST", f"/shlx/certifications/teachers/{cert_id}/review", {"action": "approve"})
    d = r.get("data") or {}
    check("管理端审核通过：status/realnameStatus/educationStatus=approved，返回 teacherProfileId 与 userCertStatus=approved",
          r.get("code") == 200 and d.get("status") == "approved" and d.get("realnameStatus") == "approved"
          and d.get("educationStatus") == "approved" and bool(d.get("teacherProfileId"))
          and d.get("userCertStatus") == "approved" and d.get("rejectCode") is None and d.get("rejectReason") is None, brief(d, 280))
    r = admin_call("POST", f"/shlx/certifications/teachers/{cert_id}/review",
                   {"action": "approve", "note": "dup-check"})
    check("同一教师认证已通过后再次审核被拒（40901）", r.get("code") == 40901, brief(r, 120))

    r = call("GET", "/app/teacher/overview", token=tk)
    d = r["data"]
    check("App 概览：teacherCertStatus=APPROVED，canUseTeacherFeatures=true，rejectReason=null，offerCount=0",
          d["teacherCertStatus"] == "APPROVED" and d["canUseTeacherFeatures"] is True and d["rejectReason"] is None
          and d["offerCount"] == 0 and d["pendingStudentCount"] == 0, brief(d, 200))
    r = call("GET", "/app/teacher/certifications", token=tk)
    d = r["data"]
    check("App 认证中心：实名/学历均 APPROVED 且无驳回原因",
          d["realNameStatus"] == "APPROVED" and d["educationStatus"] == "APPROVED"
          and d["realNameRejectReason"] is None and d["educationRejectReason"] is None, brief(d, 160))
    r = call("GET", "/app/messages?type=SYSTEM&limit=20", token=tk)
    titles = [m["title"] for m in r["data"]["items"]]
    check("App 收到「教师认证已通过」站内信（共 4 条：提交/驳回/重提/通过）",
          "教师认证已通过" in titles and len(titles) == 4 and r["data"]["total"] == 4, brief(titles, 160))

    r = call("GET", f"/app/teachers/{uid}", token=ts)
    d = r.get("data") or {}
    check("认证通过后公开名师主页可见：name=王老师 / city=广州 / title=资深留学规划师 / verified=true / offers=[]",
          r.get("code") == 200 and d.get("name") == "王老师" and d.get("city") == "广州"
          and d.get("title") == "资深留学规划师" and d.get("verified") is True and d.get("offers") == [], brief(d, 260))

    # ---------------------------------------------------------------- 5. offer 墙
    print("\n--- T5 offer 墙：提交 → 驳回 → 重提 → 删除待审 → 通过 → 上主页 → 不可自删 → 下架 ---")
    base_offer = {"universityName": "悉尼大学", "offerCount": 5, "admissionYear": 2026,
                  "imageFileId": "9000000000000000601", "universityId": "9000000000000000102"}
    r = call("POST", "/app/teacher/offers", dict(base_offer, admissionYear=1999), token=tk)
    check("TCH-009 录取年份 1999 被拒（400）", r.get("code") == 400, brief(r, 120))
    r = call("POST", "/app/teacher/offers", dict(base_offer, offerCount=0), token=tk)
    check("TCH-009 offer 数量 0 被拒（400）", r.get("code") == 400, brief(r, 120))
    r = call("POST", "/app/teacher/offers", dict(base_offer, universityId="123"), token=tk)
    check("TCH-009 不存在的院校 ID 被拒（400）", r.get("code") == 400 and "院校不存在" in str(r.get("msg")), brief(r, 120))
    r = call("POST", "/app/teacher/offers", base_offer, token=tk)
    d = r.get("data") or {}
    offer1 = d.get("offerId")
    check("TCH-009 上传 offer 成功：status=PENDING，字段回显正确",
          r.get("code") == 200 and bool(offer1) and d.get("status") == "PENDING" and d.get("universityName") == "悉尼大学"
          and d.get("universityId") == "9000000000000000102" and d.get("offerCount") == 5
          and d.get("admissionYear") == 2026 and d.get("rejectReason") is None, brief(d, 220))
    r = call("GET", "/app/teacher/offers", token=tk)
    d = r.get("data") or {}
    check("TCH-008 老师 offer 墙：1 条（PENDING）/ total=1 / hasMore=false / nextCursor=null",
          r.get("code") == 200 and len(d.get("items") or []) == 1 and d["items"][0]["offerId"] == offer1
          and d["items"][0]["status"] == "PENDING" and d.get("total") == 1 and d.get("hasMore") is False
          and d.get("nextCursor") is None, brief(d, 220))

    r = admin_call("GET", f"/shlx/offers?status=pending&teacherId={uid}")
    rows = r.get("rows") or []
    row = rows[0] if rows else {}
    check("管理端 offer 审核列表：1 条，teacherName=王老师 / universityName=悉尼大学 / proofFileId / offerCount=5 / admissionYear=2026",
          r.get("code") == 200 and r.get("total") == 1 and str(row.get("offerId")) == str(offer1)
          and row.get("teacherName") == "王老师" and row.get("universityName") == "悉尼大学"
          and row.get("proofFileId") == "9000000000000000601" and row.get("offerCount") == 5
          and row.get("admissionYear") == 2026 and row.get("status") == "pending"
          and row.get("universityId") == "9000000000000000102", brief(row, 260))
    r = admin_call("GET", f"/shlx/offers?keyword={urllib.parse.quote('悉尼大学')}&admissionYear=2026&teacherId={uid}")
    check("管理端 offer 列表 keyword+年份过滤命中 1 条", r.get("code") == 200 and r.get("total") == 1, brief(r.get("total")))
    r = admin_call("POST", f"/shlx/offers/{offer1}/review", {"action": "reject"})
    check("管理端 offer 驳回缺 rejectReason 被拒（40001）", r.get("code") == 40001, brief(r, 120))
    r = admin_call("POST", f"/shlx/offers/{offer1}/review", {"action": "reject", "rejectReason": "截图不清晰"})
    d = r.get("data") or {}
    check("管理端 offer 驳回成功：status=rejected / rejectReason=截图不清晰 / reviewerId+reviewedAt",
          r.get("code") == 200 and d.get("status") == "rejected" and d.get("rejectReason") == "截图不清晰"
          and bool(d.get("reviewerId")) and bool(d.get("reviewedAt")), brief(d, 200))
    r = call("GET", "/app/teacher/offers", token=tk)
    o1 = next((i for i in r["data"]["items"] if i["offerId"] == offer1), {})
    check("老师看到条目 1 状态 REJECTED 且驳回原因可见", o1.get("status") == "REJECTED" and o1.get("rejectReason") == "截图不清晰", brief(o1, 160))

    r = call("POST", "/app/teacher/offers", base_offer, token=tk)
    offer2 = (r.get("data") or {}).get("offerId")
    check("驳回后重新提交 offer 成功（新条目 PENDING，offerId 与原条目不同）",
          r.get("code") == 200 and bool(offer2) and offer2 != offer1 and (r.get("data") or {}).get("status") == "PENDING", brief(r.get("data"), 140))
    r = call("DELETE", f"/app/teacher/offers/{offer2}", token=tk)
    check("TCH-010 删除待审核条目成功（success=true）", r.get("code") == 200 and (r.get("data") or {}).get("success") is True, brief(r.get("data"), 120))
    r = call("GET", "/app/teacher/offers", token=tk)
    check("删除后老师 offer 墙只剩条目 1（total=1）", r["data"]["total"] == 1 and len(r["data"]["items"]) == 1 and r["data"]["items"][0]["offerId"] == offer1, brief(r["data"], 160))
    r = call("DELETE", "/app/teacher/offers/9000000000000001203", token=tk)
    check("删除不属于自己的 offer 条目返回 404（越权隔离）", r.get("code") == 404, brief(r, 100))

    r = call("POST", "/app/teacher/offers", base_offer, token=tk)
    offer3 = (r.get("data") or {}).get("offerId")
    r = admin_call("POST", f"/shlx/offers/{offer3}/review", {"action": "approve"})
    d = r.get("data") or {}
    check("管理端 offer 审核通过：status=approved", r.get("code") == 200 and d.get("status") == "approved" and d.get("rejectReason") is None, brief(d, 160))
    r = admin_call("POST", f"/shlx/offers/{offer3}/review", {"action": "approve", "note": "dup"})
    check("已通过的 offer 再次 approve 被拒（40901）", r.get("code") == 40901, brief(r, 120))
    r = call("DELETE", f"/app/teacher/offers/{offer3}", token=tk)
    check("已通过审核的 offer 条目老师不可自行删除（400）", r.get("code") == 400 and "不可自行删除" in str(r.get("msg")), brief(r, 120))
    r = call("GET", f"/app/teachers/{uid}", token=ts)
    offers = (r.get("data") or {}).get("offers") or []
    check("公开名师主页展示已通过的 offer（1 条：offerId=offer3 / 悉尼大学 / offerCount=5 / APPROVED）",
          len(offers) == 1 and offers[0]["offerId"] == offer3 and offers[0]["universityName"] == "悉尼大学"
          and offers[0]["offerCount"] == 5 and offers[0]["status"] == "APPROVED", brief(offers, 200))
    r = call("GET", "/app/teacher/overview", token=tk)
    check("老师概览 offerCount=1（仅统计已通过）", r["data"]["offerCount"] == 1, brief(r["data"], 120))

    r = admin_call("POST", f"/shlx/offers/{offer3}/review", {"action": "remove"})
    check("管理端下架缺 rejectReason 被拒（40001）", r.get("code") == 40001, brief(r, 120))
    r = admin_call("POST", f"/shlx/offers/{offer3}/review", {"action": "remove", "rejectReason": "核实截图造假"})
    d = r.get("data") or {}
    check("管理端下架成功：status=removed / rejectReason=核实截图造假", r.get("code") == 200 and d.get("status") == "removed" and d.get("rejectReason") == "核实截图造假", brief(d, 160))
    r = admin_call("POST", f"/shlx/offers/{offer3}/review", {"action": "remove", "rejectReason": "二次下架"})
    check("已下架的 offer 再次 remove 被拒（40902）", r.get("code") == 40902, brief(r, 120))
    r = call("GET", f"/app/teachers/{uid}", token=ts)
    check("下架后公开名师主页不再展示该 offer（offers=[]）", (r.get("data") or {}).get("offers") == [], brief((r.get("data") or {}).get("offers"), 120))
    r = call("GET", "/app/teacher/offers", token=tk)
    o3 = next((i for i in r["data"]["items"] if i["offerId"] == offer3), {})
    check("老师看到条目 3 状态 REMOVED 且下架原因可见", o3.get("status") == "REMOVED" and o3.get("rejectReason") == "核实截图造假", brief(o3, 160))
    r = call("GET", "/app/messages?type=SYSTEM&limit=20", token=tk)
    titles = [m["title"] for m in r["data"]["items"]]
    check("offer 审核结果站内信：已驳回 / 已通过 / 已下架 均通知老师",
          "offer 墙条目已驳回" in titles and "offer 墙条目已通过" in titles and "offer 墙条目已下架" in titles, brief(titles, 200))

    # ---------------------------------------------------------------- 6. 已认证老师资料变更
    print("\n--- T6 已认证老师资料变更：待审 → 驳回（旧资料保持）→ 重提 → 通过（生效） ---")
    r = call("PUT", "/app/teacher/profile", dict(profile_body, city="深圳", intro="修改后的介绍：专注港新澳联申"), token=tk)
    check("TCH-003 已认证老师保存资料：返回新内容（city=深圳）", r.get("code") == 200 and r["data"]["city"] == "深圳" and r["data"]["intro"] == "修改后的介绍：专注港新澳联申", brief(r.get("data"), 160))
    r = call("GET", f"/app/teachers/{uid}", token=ts)
    check("对外名师主页仍展示旧资料（city=广州），直至变更审核通过", r["data"]["city"] == "广州", brief(r["data"].get("city")))
    r = call("GET", "/app/teacher/profile", token=tk)
    check("本人 GET 资料显示待审的新内容（city=深圳）", r["data"]["city"] == "深圳", brief(r["data"].get("city")))

    r = admin_call("GET", f"/shlx/certifications/teacher-changes?status=pending&teacherId={uid}")
    rows = r.get("rows") or []
    row = rows[0] if rows else {}
    change1 = row.get("changeId")
    check("管理端待审资料变更列表：1 条，changedFields=[city,intro]，beforeJson.city=广州，afterJson.city=深圳，teacherName=王老师",
          r.get("code") == 200 and r.get("total") == 1 and set(row.get("changedFields") or []) == {"city", "intro"}
          and (row.get("beforeJson") or {}).get("city") == "广州" and (row.get("afterJson") or {}).get("city") == "深圳"
          and row.get("teacherName") == "王老师" and row.get("status") == "pending", brief(row, 260))
    r = admin_call("POST", f"/shlx/certifications/teacher-changes/{change1}/review", {"action": "reject"})
    check("资料变更驳回缺 rejectReason 被拒（40001）", r.get("code") == 40001, brief(r, 120))
    r = admin_call("POST", f"/shlx/certifications/teacher-changes/{change1}/review", {"action": "reject", "rejectReason": "请补充城市变更说明"})
    d = r.get("data") or {}
    check("资料变更驳回成功：status=rejected / appliedAt=null / rejectReason 回显",
          r.get("code") == 200 and d.get("status") == "rejected" and d.get("appliedAt") is None
          and d.get("rejectReason") == "请补充城市变更说明" and bool(d.get("reviewerId")), brief(d, 200))
    r = call("GET", "/app/teacher/profile", token=tk)
    check("驳回后本人资料回到已生效内容（city=广州）", r["data"]["city"] == "广州", brief(r["data"].get("city")))
    r = admin_call("GET", f"/shlx/certifications/teacher-changes?status=rejected&teacherId={uid}")
    check("管理端按 rejected 过滤命中该变更单", r.get("code") == 200 and r.get("total") == 1 and str((r.get("rows") or [{}])[0].get("changeId")) == str(change1), brief(r.get("total")))

    r = call("PUT", "/app/teacher/profile", dict(profile_body, city="深圳", intro="修改后的介绍：专注港新澳联申"), token=tk)
    check("再次提交资料变更成功", r.get("code") == 200 and r["data"]["city"] == "深圳", brief(r.get("msg"), 80))
    r = admin_call("GET", f"/shlx/certifications/teacher-changes?status=pending&teacherId={uid}")
    rows = r.get("rows") or []
    change2 = rows[0]["changeId"] if rows else None
    check("生成新的待审变更单（changeId 不同，total=1）", r.get("total") == 1 and change2 and str(change2) != str(change1), brief(rows[:1], 160))
    r = admin_call("POST", f"/shlx/certifications/teacher-changes/{change2}/review", {"action": "approve"})
    d = r.get("data") or {}
    check("资料变更审核通过：status=approved / appliedAt 非空 / rejectReason=null",
          r.get("code") == 200 and d.get("status") == "approved" and bool(d.get("appliedAt")) and d.get("rejectReason") is None, brief(d, 200))
    r = admin_call("POST", f"/shlx/certifications/teacher-changes/{change2}/review", {"action": "approve", "note": "dup"})
    check("已审资料变更再次审核被拒（40901）", r.get("code") == 40901, brief(r, 120))
    r = call("GET", f"/app/teachers/{uid}", token=ts)
    d = r["data"]
    check("通过后对外名师主页生效：city=深圳 / bio=修改后的介绍",
          d.get("city") == "深圳" and d.get("bio") == "修改后的介绍：专注港新澳联申", brief({k: d.get(k) for k in ["city", "bio"]}, 160))
    r = call("GET", "/app/teacher/profile", token=tk)
    d = r["data"]
    check("本人资料：city=深圳 / intro 一致 / 其余字段未丢（expertiseStages 仍 2 项）",
          d["city"] == "深圳" and d["intro"] == "修改后的介绍：专注港新澳联申" and d["expertiseStages"] == ["BACHELOR", "MASTER"], brief(d, 200))
    r = admin_call("GET", f"/shlx/certifications/teacher-changes?status=approved&teacherId={uid}")
    check("管理端按 approved 过滤命中 1 条", r.get("code") == 200 and r.get("total") == 1 and str((r.get("rows") or [{}])[0].get("changeId")) == str(change2), brief(r.get("total")))
    r = call("GET", "/app/messages?type=SYSTEM&limit=20", token=tk)
    titles = [m["title"] for m in r["data"]["items"]]
    check("资料变更站内信：「资料变更已驳回」「资料变更已通过」均已通知",
          "资料变更已驳回" in titles and "资料变更已通过" in titles, brief(titles, 200))

    # ---------------------------------------------------------------- 7. 认证老师可被预约
    print("\n--- T7 认证通过的新老师可被学生预约 → 概览待处理数 → 接受 ---")
    appt_body = {"teacherId": uid, "identity": "STUDENT", "grade": "大四", "languageScore": "IELTS 6.5",
                 "academicScore": "均分 85", "schoolScore": "85", "targetCountries": ["AU"], "degree": "MASTER",
                 "major": "教育学", "budget": "30万",
                 "expectedConsultAt": (datetime.now(CN) + timedelta(days=2)).strftime("%Y-%m-%dT15:00:00+08:00")}
    r = call("POST", "/app/appointments", appt_body, token=ts)
    d = r.get("data") or {}
    appt_id = d.get("appointmentId")
    check("学生预约新认证老师成功（pending，teacherName=王老师）",
          r.get("code") == 200 and d.get("status") == "PENDING" and d.get("teacherName") == "王老师" and bool(appt_id), brief(d, 200))
    r = call("GET", "/app/teacher/overview", token=tk)
    check("老师概览 pendingStudentCount=1", r["data"]["pendingStudentCount"] == 1, brief(r["data"], 140))
    r = call("GET", "/app/teacher/students?status=pending", token=tk)
    ids = [i["appointmentId"] for i in (r.get("data") or {}).get("items", [])]
    check("「我的学生」待处理列表包含该预约（TCH-011）", r.get("code") == 200 and appt_id in ids, brief(ids, 140))
    r = call("POST", f"/app/teacher/students/{appt_id}/accept", token=tk)
    check("老师接受预约成功（ACCEPTED）", r.get("code") == 200 and (r.get("data") or {}).get("status") == "ACCEPTED", brief(r.get("data"), 140))
    r = call("GET", "/app/teacher/overview", token=tk)
    check("老师概览 pendingStudentCount 归 0", r["data"]["pendingStudentCount"] == 0, brief(r["data"], 140))

    print("\n== 汇总：断言 %d 条，失败 %d 条 ==" % (STEP[0], len(FAILS)))
    if FAILS:
        for f in FAILS:
            print("FAILED:", f)
        sys.exit(1)
    print("ALL PASS")


if __name__ == "__main__":
    main()
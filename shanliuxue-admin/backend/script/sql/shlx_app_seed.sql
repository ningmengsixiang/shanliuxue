-- =============================================================================
-- 闪留学 App 业务闭环本地联调种子数据（S1–S5：登录 → 院校 → 录取率测试 → 名师预约 → 老师端处理）
-- 目标库：shanliuxue_admin（MySQL 8，租户 000000）
-- 说明：
--   1. 所有主键固定（9000000000000000xxx 段），使用 REPLACE 可重复执行；
--   2. 院校/排名/招生/专业/老师/榜单均为「示例数据」，仅用于本地联调与自动化验证，
--      不代表真实排名、真实录取率或真实招生口径；
--   3. 用户手机号密文（phone_cipher）与指纹（phone_hash）按 dev 环境
--      shlx.phone-crypto.key 生成：AES-256-GCM(IV 12B + ciphertext + tag) / HMAC-SHA256。
--   4. 联调账号：
--        已实名学生  13800000002 + 验证码 123456
--        未实名新学生 13800000003 + 验证码 123456（首次登录自动建号）
--        认证老师 1  13900000001 + 验证码 123456（陈立）
--        认证老师 2  13900000002 + 验证码 123456（周岚）
-- =============================================================================
SET NAMES utf8mb4;

-- ---------------------------------------------------------------- 协议版本（登录必须同意）
REPLACE INTO slx_agreement (id, tenant_id, type, version, content_rich, effective_at, status, published_by, published_at, create_time, update_time) VALUES
(9000000000000000001, '000000', 'user_agreement', '1.0', '闪留学用户服务协议（示例文本，仅用于本地联调）', NOW(), 'published', 1, NOW(), NOW(3), NOW(3)),
(9000000000000000002, '000000', 'privacy_policy', '1.0', '闪留学隐私政策（示例文本，仅用于本地联调）', NOW(), 'published', 1, NOW(), NOW(3), NOW(3));

-- ---------------------------------------------------------------- 功能开关
REPLACE INTO slx_feature_switch (id, tenant_id, switch_key, name, enabled, identity_scope, create_time, update_time) VALUES
(9000000000000000003, '000000', 'rate_test', '录取率测试', 1, NULL, NOW(3), NOW(3)),
(9000000000000000004, '000000', 'teacher_booking', '名师预约', 1, NULL, NOW(3), NOW(3)),
(9000000000000000005, '000000', 'ai_qa', 'AI 问答', 1, NULL, NOW(3), NOW(3)),
(9000000000000000006, '000000', 'community', '社区', 1, NULL, NOW(3), NOW(3));

-- ---------------------------------------------------------------- 录取率测试规则版本（published）
-- 学术档位 B1–B5（按百分制均分/高考折算分），语言档位 L1–L10（TOEFL 0–120 / IELTS 0–9）
-- 综合分 = 学术档位序号 × 2 + 语言档位序号（3–20）：< 13 冲刺，13–16 核心，≥ 17 保底
REPLACE INTO slx_rate_rule_version (id, tenant_id, version_no, status, config_json, note, published_by, published_at, create_time, update_time) VALUES
(9000000000000000010, '000000', 'v1.0.0', 'published',
 '{"academicBands":[{"level":"B1","min":0,"max":59},{"level":"B2","min":60,"max":69},{"level":"B3","min":70,"max":79},{"level":"B4","min":80,"max":89},{"level":"B5","min":90,"max":100}],"academicMax":100,"languageBands":{"TOEFL":[{"level":"L1","min":0,"max":29},{"level":"L2","min":30,"max":39},{"level":"L3","min":40,"max":49},{"level":"L4","min":50,"max":59},{"level":"L5","min":60,"max":69},{"level":"L6","min":70,"max":79},{"level":"L7","min":80,"max":89},{"level":"L8","min":90,"max":99},{"level":"L9","min":100,"max":109},{"level":"L10","min":110,"max":120}],"IELTS":[{"level":"L1","min":0,"max":4.0},{"level":"L2","min":4.5,"max":4.5},{"level":"L3","min":5.0,"max":5.0},{"level":"L4","min":5.5,"max":5.5},{"level":"L5","min":6.0,"max":6.0},{"level":"L6","min":6.5,"max":6.5},{"level":"L7","min":7.0,"max":7.0},{"level":"L8","min":7.5,"max":7.5},{"level":"L9","min":8.0,"max":8.0},{"level":"L10","min":8.5,"max":9.0}]},"coreMinScore":13,"safetyMinScore":17}',
 '录取率测试规则 v1.0.0（示例默认档位）', 1, NOW(), NOW(3), NOW(3));

-- ---------------------------------------------------------------- 院校（已发布，示例数据）
REPLACE INTO slx_university (id, tenant_id, cn_name, en_name, abbreviation, aliases, logo_file_id, cover_file_id, country_code, region_code, province, city, intro_rich, league_ids, browse_count, status, published_version_id, sort_weight, source_id, create_time, update_time) VALUES
(9000000000000000101, '000000', '墨尔本大学', 'The University of Melbourne', 'UniMelb', '墨大,Melbourne', NULL, NULL, 'AU', 'OCEANIA', 'Victoria', 'Melbourne', '墨尔本大学位于澳大利亚维多利亚州墨尔本，是一所综合性研究型大学。（示例数据，仅用于本地联调）', '[]', 0, 'published', 1, 1, NULL, NOW(3), NOW(3)),
(9000000000000000102, '000000', '悉尼大学', 'The University of Sydney', 'USYD', '悉大,Sydney', NULL, NULL, 'AU', 'OCEANIA', 'New South Wales', 'Sydney', '悉尼大学位于澳大利亚新南威尔士州悉尼，是澳大利亚历史悠久的综合性大学之一。（示例数据，仅用于本地联调）', '[]', 0, 'published', 1, 2, NULL, NOW(3), NOW(3)),
(9000000000000000103, '000000', '香港大学', 'The University of Hong Kong', 'HKU', '港大,HKU', NULL, NULL, 'HK', 'ASIA', '香港', '香港', '香港大学位于中国香港，是一所综合性研究型大学。（示例数据，仅用于本地联调）', '[]', 0, 'published', 1, 3, NULL, NOW(3), NOW(3)),
(9000000000000000104, '000000', '哥伦比亚大学', 'Columbia University', 'Columbia', '哥大', NULL, NULL, 'US', 'NORTH_AMERICA', 'New York', 'New York', '哥伦比亚大学位于美国纽约，是一所综合性研究型大学。（示例数据，仅用于本地联调）', '[]', 0, 'published', 1, 4, NULL, NOW(3), NOW(3));

-- 排名（scope: world / region；source: QS / USNEWS / TIMES；示例数据）
REPLACE INTO slx_university_ranking (id, tenant_id, university_id, source, source_id, scope, region_name, rank_no, year, create_time, update_time) VALUES
(9000000000000001011, '000000', 9000000000000000101, 'QS', NULL, 'world', NULL, 13, 2026, NOW(3), NOW(3)),
(9000000000000001012, '000000', 9000000000000000101, 'QS', NULL, 'region', 'OCEANIA', 1, 2026, NOW(3), NOW(3)),
(9000000000000001021, '000000', 9000000000000000102, 'QS', NULL, 'world', NULL, 18, 2026, NOW(3), NOW(3)),
(9000000000000001022, '000000', 9000000000000000102, 'QS', NULL, 'region', 'OCEANIA', 2, 2026, NOW(3), NOW(3)),
(9000000000000001031, '000000', 9000000000000000103, 'QS', NULL, 'world', NULL, 17, 2026, NOW(3), NOW(3)),
(9000000000000001032, '000000', 9000000000000000103, 'QS', NULL, 'region', 'ASIA', 3, 2026, NOW(3), NOW(3)),
(9000000000000001041, '000000', 9000000000000000104, 'QS', NULL, 'world', NULL, 34, 2026, NOW(3), NOW(3)),
(9000000000000001042, '000000', 9000000000000000104, 'QS', NULL, 'region', 'NORTH_AMERICA', 5, 2026, NOW(3), NOW(3));

-- 招生面板（示例数据，非官方招生口径）
REPLACE INTO slx_university_admission_profile (id, tenant_id, university_id, stage, intro_rich, admission_rate_min, admission_rate_max, deadline_text, term_text, total_cost_min_usd, total_cost_max_usd, application_fee_usd, tuition_min_usd, tuition_max_usd, accommodation_min_usd, accommodation_max_usd, living_min_usd, living_max_usd, exam_requirement_rich, materials_rich, process_rich, source_note, data_updated_at, create_time, update_time) VALUES
(9000000000000001101, '000000', 9000000000000000101, 'master', '硕士申请概况（示例数据，仅用于本地联调）', 0.10, 0.25, '滚动录取，建议提前 12 个月准备', '2 月 / 7 月入学', 60000, 80000, 100, 35000, 45000, 15000, 25000, 12000, 20000, '雅思 6.5（单项不低于 6.0）/ 托福 79 起（示例）', '成绩单、学位证明、个人陈述、推荐信', '网申 → 材料审核 → 录取', '示例数据，仅用于本地联调演示，非官方招生口径', NOW(3), NOW(3), NOW(3)),
(9000000000000001102, '000000', 9000000000000000101, 'bachelor', '本科申请概况（示例数据，仅用于本地联调）', 0.15, 0.30, '滚动录取，建议提前 12 个月准备', '2 月 / 7 月入学', 55000, 75000, 100, 30000, 40000, 15000, 25000, 12000, 20000, '雅思 6.5（单项不低于 6.0）/ 托福 79 起（示例）', '高中成绩单、毕业证明、个人陈述', '网申 → 材料审核 → 录取', '示例数据，仅用于本地联调演示，非官方招生口径', NOW(3), NOW(3), NOW(3)),
(9000000000000001103, '000000', 9000000000000000102, 'master', '硕士申请概况（示例数据，仅用于本地联调）', 0.12, 0.28, '滚动录取，建议提前 12 个月准备', '2 月 / 8 月入学', 58000, 78000, 100, 33000, 45000, 14000, 24000, 12000, 20000, '雅思 6.5（单项不低于 6.0）/ 托福 85 起（示例）', '成绩单、学位证明、个人陈述、推荐信', '网申 → 材料审核 → 录取', '示例数据，仅用于本地联调演示，非官方招生口径', NOW(3), NOW(3), NOW(3)),
(9000000000000001104, '000000', 9000000000000000103, 'master', '硕士申请概况（示例数据，仅用于本地联调）', 0.08, 0.20, '分轮录取，建议首轮提交', '9 月入学', 30000, 45000, 80, 18000, 26000, 8000, 14000, 8000, 14000, '雅思 6.0（单项不低于 5.5）/ 托福 80 起（示例）', '成绩单、学位证明、个人陈述、推荐信', '网申 → 面试（部分专业）→ 录取', '示例数据，仅用于本地联调演示，非官方招生口径', NOW(3), NOW(3), NOW(3)),
(9000000000000001105, '000000', 9000000000000000104, 'master', '硕士申请概况（示例数据，仅用于本地联调）', 0.06, 0.18, '分轮录取，建议提前 12 个月准备', '秋季入学', 70000, 95000, 85, 45000, 60000, 18000, 28000, 15000, 22000, '雅思 7.0 / 托福 100 起（示例）', '成绩单、学位证明、个人陈述、推荐信、简历', '网申 → 材料审核 → 录取', '示例数据，仅用于本地联调演示，非官方招生口径', NOW(3), NOW(3), NOW(3));

-- 专业（示例数据）
REPLACE INTO slx_university_program (id, tenant_id, university_id, faculty_id, name, degree_level, duration, tuition_text, tag_codes, intro_rich, sort, status, create_time, update_time) VALUES
(9000000000000001301, '000000', 9000000000000000101, NULL, 'Master of Education', 'master', '2 年', '约 4 万澳元/年（示例）', '["教育"]', '教育学硕士（示例）', 1, 'published', NOW(3), NOW(3)),
(9000000000000001302, '000000', 9000000000000000101, NULL, 'Master of Information Technology', 'master', '2 年', '约 4.5 万澳元/年（示例）', '["计算机"]', '信息技术硕士（示例）', 2, 'published', NOW(3), NOW(3)),
(9000000000000001303, '000000', 9000000000000000102, NULL, 'Master of Commerce', 'master', '2 年', '约 4 万澳元/年（示例）', '["商科"]', '商学硕士（示例）', 1, 'published', NOW(3), NOW(3)),
(9000000000000001304, '000000', 9000000000000000103, NULL, 'Master of Science in Computer Science', 'master', '1 年', '约 18 万港币/年（示例）', '["计算机"]', '计算机科学硕士（示例）', 1, 'published', NOW(3), NOW(3)),
(9000000000000001305, '000000', 9000000000000000104, NULL, 'Master of Science in Data Science', 'master', '1.5 年', '约 5 万美元/年（示例）', '["数据科学"]', '数据科学硕士（示例）', 1, 'published', NOW(3), NOW(3));

-- ---------------------------------------------------------------- 用户（老师 2 名 + 已实名学生 1 名）
REPLACE INTO slx_app_user (id, tenant_id, phone_cipher, phone_hash, phone_mask, nickname, avatar_file_id, email, signature, identity, status, muted_until, banned_until, cert_status, points_balance, points_frozen, ai_quota_total, ai_quota_used, payment_password_set, recommend_switch, register_channel, last_login_at, deletion_status, deletion_apply_at, deletion_effective_at, create_time, update_time) VALUES
(9000000000000000201, '000000', X'b15bc746eb152644c215d528d37b816b6cc85687c8f0d561af07cbbac31fd819927a24aec01902', 'd2a858b37cf2d66c825fbce305aff6b17b601a3f45323263484ccff133146827', '139****0001', '陈立', NULL, NULL, NULL, 'educator', 'normal', NULL, NULL, 'none', 0, 0, 0, 0, 0, 1, 'seed', NULL, 'none', NULL, NULL, NOW(3), NOW(3)),
(9000000000000000202, '000000', X'b438f8da085f07f4e64831c19a16036527449268e4d1cd71ba27fed990c9bd109d20e75a6b5772', 'f54e3a589835fbd06082057b30cc66efe6486fad12b60d4bc79d12e423ac3732', '139****0002', '周岚', NULL, NULL, NULL, 'educator', 'normal', NULL, NULL, 'none', 0, 0, 0, 0, 0, 1, 'seed', NULL, 'none', NULL, NULL, NOW(3), NOW(3)),
(9000000000000000301, '000000', X'bcc8c72063d20f1d918e9751e9903156749585ad88564ac855b9a5364ef99224d9263e65bf787a', 'f9effe7c729c03b1974615c9ddc705fa297d6f2ffee75e1e0b09644c5196381d', '138****0002', '林同学', NULL, NULL, '准备申请澳洲硕士', 'undergraduate', 'normal', NULL, NULL, 'approved', 120, 0, 0, 0, 0, 1, 'seed', NULL, 'none', NULL, NULL, NOW(3), NOW(3));
(9000000000000000302, '000000', NULL, NULL, '137****0302', '李学姐', NULL, NULL, '悉尼大学在读，分享申请与生活', 'undergraduate', 'normal', NULL, NULL, 'approved', 88, 0, 0, 0, 0, 1, 'seed', NULL, 'none', NULL, NULL, NOW(3), NOW(3)),
(9000000000000000303, '000000', NULL, NULL, '136****0303', '王同学', NULL, NULL, '正在准备 2027 英国申请', 'undergraduate', 'normal', NULL, NULL, 'approved', 66, 0, 0, 0, 0, 1, 'seed', NULL, 'none', NULL, NULL, NOW(3), NOW(3));

-- 老师档案（已认证、可预约）
REPLACE INTO slx_teacher_profile (id, tenant_id, user_id, real_name, city, email, education_experience, work_start_year, title_codes, expert_stages, expert_countries, expert_universities, expert_business, intro, tag_codes, booking_enabled, response_rate, avg_response_seconds, certified_at, create_time, update_time) VALUES
(9000000000000000211, '000000', 9000000000000000201, '陈立', '上海', NULL, '墨尔本大学 教育学硕士', 2015, '["资深留学规划师"]', '["BACHELOR","MASTER"]', '["AU","HK"]', '["墨尔本大学","悉尼大学","香港大学"]', '["留学规划","选校定位"]', '10 年澳洲与香港申请规划经验，擅长商科与教育方向选校。（示例数据）', '["澳洲留学","英联邦申请"]', 1, 0.98, 3600, NOW(3), NOW(3), NOW(3)),
(9000000000000000212, '000000', 9000000000000000202, '周岚', '北京', NULL, '哥伦比亚大学 硕士', 2016, '["高级申请顾问"]', '["MASTER","PHD"]', '["US","HK"]', '["哥伦比亚大学","香港大学"]', '["留学规划","文书指导"]', '专注美国与香港研究生申请，擅长科研背景提升与文书打磨。（示例数据）', '["美国申请","香港申请"]', 1, 0.96, 5400, NOW(3), NOW(3), NOW(3));

-- 老师认证（status=approved 才出现在名师库与「我的学生」）
REPLACE INTO slx_teacher_certification (id, tenant_id, user_id, status, real_name, id_no_cipher, id_no_mask, id_no_hash, id_files_json, live_result_json, realname_status, education_cert_no, education_file_id, school, degree, issue_date, education_status, reject_code, reject_reason, reviewer_id, reviewed_at, attempt_no, create_time, update_time) VALUES
(9000000000000000221, '000000', 9000000000000000201, 'approved', '陈立', NULL, NULL, NULL, NULL, NULL, 'approved', NULL, NULL, '墨尔本大学', '硕士', '2015-07-01', 'approved', NULL, NULL, 1, NOW(3), 1, NOW(3), NOW(3)),
(9000000000000000222, '000000', 9000000000000000202, 'approved', '周岚', NULL, NULL, NULL, NULL, NULL, 'approved', NULL, NULL, '哥伦比亚大学', '硕士', '2016-07-01', 'approved', NULL, NULL, 1, NOW(3), 1, NOW(3), NOW(3));

-- offer 墙（示例数据，老师主页展示）
REPLACE INTO slx_offer_wall_item (id, tenant_id, teacher_id, university_id, university_name, offer_count, admission_year, proof_file_id, status, reject_reason, reviewer_id, reviewed_at, create_time, update_time) VALUES
(9000000000000001201, '000000', 9000000000000000201, 9000000000000000101, '墨尔本大学', 12, 2026, NULL, 'approved', NULL, 1, NOW(3), NOW(3), NOW(3)),
(9000000000000001202, '000000', 9000000000000000201, 9000000000000000102, '悉尼大学', 8, 2026, NULL, 'approved', NULL, 1, NOW(3), NOW(3), NOW(3)),
(9000000000000001203, '000000', 9000000000000000202, 9000000000000000103, '香港大学', 6, 2026, NULL, 'approved', NULL, 1, NOW(3), NOW(3), NOW(3));
-- 已实名学生（林同学）的实名认证记录（审核通过，供管理端学生实名列表/详情联调）
REPLACE INTO slx_student_certification (id, tenant_id, user_id, real_name, id_no_cipher, id_no_mask, id_no_hash, id_front_file_id, id_back_file_id, ocr_result_json, status, reject_code, reject_reason, reviewer_id, reviewed_at, attempt_no, create_time, update_time) VALUES
(9000000000000000401, '000000', 9000000000000000301, '林同学', NULL, '330***********0011', NULL, NULL, NULL, NULL, 'approved', NULL, NULL, 1, NOW(3), 1, NOW(3), NOW(3));

-- ---------------------------------------------------------------- 首页/搜索/收藏联调种子（S11–S14：首页/搜索/收藏/关注；均为示例数据）
-- 热门搜索（scene: global / community / mall）
REPLACE INTO slx_hot_search (id, tenant_id, scene, keyword, sort, status, start_at, end_at, create_time, update_time) VALUES
(9000000000000001501, '000000', 'global', '墨尔本大学', 1, 'published', NULL, NULL, NOW(3), NOW(3)),
(9000000000000001502, '000000', 'global', '悉尼大学', 2, 'published', NULL, NULL, NOW(3), NOW(3)),
(9000000000000001503, '000000', 'global', '香港大学', 3, 'published', NULL, NULL, NOW(3), NOW(3)),
(9000000000000001504, '000000', 'global', '哥伦比亚大学', 4, 'published', NULL, NULL, NOW(3), NOW(3)),
(9000000000000001505, '000000', 'global', '教育学硕士', 5, 'published', NULL, NULL, NOW(3), NOW(3)),
(9000000000000001511, '000000', 'community', '澳洲留学', 1, 'published', NULL, NULL, NOW(3), NOW(3)),
(9000000000000001512, '000000', 'community', '申请经验', 2, 'published', NULL, NULL, NOW(3), NOW(3)),
(9000000000000001521, '000000', 'mall', '留学礼包', 1, 'published', NULL, NULL, NOW(3), NOW(3));

-- 专业库（2 条）
REPLACE INTO slx_major (id, tenant_id, cn_name, en_name, category_code, discipline_code, definition_rich, branches_json, courses_json, employment_rich, status, sort, create_time, update_time) VALUES
(9000000000000001601, '000000', '教育学', 'Education', 'EDUCATION', 'EDU', '研究教育现象与教育规律的一级学科（示例数据）', '[]', '[]', '教育管理、教育研究、教学设计等方向（示例数据）', 'published', 1, NOW(3), NOW(3)),
(9000000000000001602, '000000', '计算机科学', 'Computer Science', 'COMPUTER', 'CS', '研究计算理论、算法与软件系统的一级学科（示例数据）', '[]', '[]', '软件开发、数据科学、人工智能等方向（示例数据）', 'published', 2, NOW(3), NOW(3));

-- 全球案例（2 条）
REPLACE INTO slx_global_case (id, tenant_id, title, cover_file_id, tag_codes, author_teacher_id, source, apply_info_json, background_info_json, story_rich, analysis_rich, status, reject_reason, reviewer_id, published_at, like_count, favorite_count, create_time, update_time) VALUES
(9000000000000001651, '000000', '双非背景获录墨尔本大学教育学硕士', NULL, '["澳洲留学","教育学"]', 9000000000000000201, 'platform', NULL, NULL, '从选校定位到文书打磨的完整申请经历（示例数据）', '背景提升与时间规划要点（示例数据）', 'published', NULL, 1, NOW(3), 12, 3, NOW(3), NOW(3)),
(9000000000000001652, '000000', '跨专业申请香港大学计算机科学硕士', NULL, '["香港申请","计算机"]', 9000000000000000202, 'platform', NULL, NULL, '跨专业补充先修课与项目经历（示例数据）', '跨专业申请的关键时间节点（示例数据）', 'published', NULL, 1, NOW(3), 8, 2, NOW(3), NOW(3));

-- 话题（2 条）与帖子（2 条，作者为示例学生林同学）
REPLACE INTO slx_topic (id, tenant_id, name, description, cover_file_id, browse_count, post_count, is_official, is_recommended, sort, status, create_time, update_time) VALUES
(9000000000000001701, '000000', '澳洲留学', '澳洲院校申请、专业与生活交流圈（示例话题）', NULL, 120, 1, 1, 1, 1, 'published', NOW(3), NOW(3)),
(9000000000000001702, '000000', '申请经验', '过来人申请经验与避坑指南（示例话题）', NULL, 80, 1, 1, 1, 2, 'published', NOW(3), NOW(3)),
(9000000000000001703, '000000', '济宁同城', '济宁本地留学活动、线下沙龙与同城交流（示例话题）', NULL, 56, 1, 0, 1, 3, 'published', NOW(3), NOW(3));

REPLACE INTO slx_post (id, tenant_id, author_id, title, content, images_json, category_code, topic_ids, mention_user_ids, location_json, city_code, status, review_status, machine_score, machine_result_json, like_count, comment_count, favorite_count, browse_count, is_featured, published_at, create_time, update_time) VALUES
(9000000000000001751, '000000', 9000000000000000301, '墨尔本大学教育学硕士申请经验分享', '从语言考试到递交申请的全流程记录，希望对准备澳洲留学的同学有帮助。（示例数据）', '["2137922629489717249"]', 'PREPARE', '[9000000000000001701]', NULL, NULL, NULL, 'published', 'approved', NULL, NULL, 12, 3, 2, 56, 1, NOW(3), NOW(3), NOW(3)),
(9000000000000001752, '000000', 9000000000000000301, '悉尼大学和墨尔本大学怎么选', '两所学校在课程设置和城市生活上的对比。（示例数据）', '["2137922628831211522"]', 'MAJOR', '[9000000000000001702]', NULL, NULL, NULL, 'published', 'approved', NULL, NULL, 6, 1, 1, 30, 0, NOW(3), NOW(3), NOW(3));
REPLACE INTO slx_post (id, tenant_id, author_id, title, content, images_json, category_code, topic_ids, mention_user_ids, location_json, city_code, status, review_status, machine_score, machine_result_json, like_count, comment_count, favorite_count, browse_count, is_featured, published_at, create_time, update_time) VALUES
(9000000000000001753, '000000', 9000000000000000302, '英国 G5 选校梯度怎么拉？双非均分 82 的真实案例', '双非背景均分 82，雅思 7.0，最后拿到曼大、爱丁堡和 KCL 的 offer。我的策略是冲刺 2 所、稳妥 3 所、保底 2 所，文书重点解释专业课排名和两段实习的产出，而不是只堆砌经历。', '["2137922629410025474"]', 'PREPARE', '[9000000000000001702]', NULL, '{"name":"济宁·龙贵购物广场"}', '济宁', 'published', 'approved', NULL, NULL, 26, 0, 5, 88, 1, NOW(3) - INTERVAL 1 HOUR, NOW(3), NOW(3)),
(9000000000000001754, '000000', 9000000000000000303, '济宁万达线下留学沙龙回顾：澳洲八大申请答疑', '周末在济宁万达广场参加了澳洲八大申请沙龙，老师现场拆解了 2027 Fall 的时间线和费用预算，还和同城准备留学的同学互换了备考资料。下一场想约在任城湿地公园做户外分享。', '["2137922629808484353"]', 'HOBBY', '[9000000000000001703]', NULL, '{"name":"济宁·济宁万达广场"}', '济宁', 'published', 'approved', NULL, NULL, 14, 0, 2, 46, 0, NOW(3) - INTERVAL 2 HOUR, NOW(3), NOW(3)),
(9000000000000001755, '000000', 9000000000000000302, '大三下才开始准备留学，这份 2026 时间线请收好', '大三下启动不算晚，关键是别在选校上反复纠结。我把 3 月到 11 月的月度计划整理成了清单：语言考试、暑期实习、文书初稿、推荐信、网申递交，每一步都留了两周缓冲。', '["2137922629246447618"]', 'PREPARE', '[9000000000000001702]', NULL, '{"name":"济宁·任城湿地公园"}', '济宁', 'published', 'approved', NULL, NULL, 33, 0, 7, 102, 1, NOW(3) - INTERVAL 3 HOUR, NOW(3), NOW(3)),
(9000000000000001756, '000000', 9000000000000000303, '在济宁准备雅思的三个月：我的备考资料与模考记录', '每天早上去任城湿地公园背单词，晚上做一套剑桥真题。三个月从 6.0 提到 7.0，最有用的是错题复盘和每周一次全真模考，口语一定要开口录音回听。', '["2137922629892370434"]', 'HOBBY', '[9000000000000001703]', NULL, '{"name":"济宁·永旺佳世客购物广场"}', '济宁', 'published', 'approved', NULL, NULL, 19, 0, 3, 64, 0, NOW(3) - INTERVAL 5 HOUR, NOW(3), NOW(3)),
(9000000000000001757, '000000', 9000000000000000303, '非伦敦地区一年生活成本账单（2026 实测）', '在曼彻斯特和利兹各待了半年，房租、吃饭、交通和社交逐项记账：一年生活费比伦敦少 8-10 万人民币，选校时把城市成本一起算进去会更从容。', '["2137922629678460929"]', 'MAJOR', '[9000000000000001701]', NULL, NULL, NULL, 'published', 'approved', NULL, NULL, 41, 0, 9, 130, 1, NOW(3) - INTERVAL 8 HOUR, NOW(3), NOW(3)),
(9000000000000001758, '000000', 9000000000000000302, '墨尔本大学教育学硕士课程体验与就业方向', '教育学硕士的课程设置偏研究与实践结合，课堂讨论强度大，教授会带着做真实学校案例。就业方向主要是国际学校、教育科技和继续读博，建议早点进课题组积累研究经历。', '["2137922629565214722"]', 'MAJOR', '[9000000000000001702]', NULL, NULL, NULL, 'published', 'approved', NULL, NULL, 22, 0, 4, 75, 0, NOW(3) - INTERVAL 12 HOUR, NOW(3), NOW(3));

-- 社区关注关系（示例：林同学关注李学姐 + 澳洲留学话题，供「关注」流联调）
REPLACE INTO slx_app_follow (id, tenant_id, follower_id, target_type, target_id, create_by, create_time, update_by, update_time) VALUES
(9000000000000003201, '000000', 9000000000000000301, 'USER', 9000000000000000302, 9000000000000000301, NOW(3), 9000000000000000301, NOW(3)),
(9000000000000003202, '000000', 9000000000000000301, 'TOPIC', 9000000000000001701, 9000000000000000301, NOW(3), 9000000000000000301, NOW(3));

-- 科研讲座（1 条）
REPLACE INTO slx_lecture (id, tenant_id, title, cover_file_id, duration_seconds, play_count, published_at, intro_rich, video_file_id, university_ids, teacher_ids, status, sort, create_time, update_time) VALUES
(9000000000000001801, '000000', '澳洲八大申请全解析', NULL, 3600, 128, NOW(3), '院校特点、专业选择与申请时间线（示例数据）', NULL, '[9000000000000000101,9000000000000000102]', '[9000000000000000201]', 'published', 1, NOW(3), NOW(3)),
(9000000000000001802, '000000', '英国 G5 硕士申请规划公开课', NULL, 2700, 96, DATE_SUB(NOW(3), INTERVAL 1 DAY), 'G5 院校录取偏好、文书结构与面试准备（示例数据）', NULL, '[9000000000000000103]', '[9000000000000000202]', 'published', 2, NOW(3), NOW(3)),
(9000000000000001803, '000000', '香港新加坡联申时间线', NULL, 2400, 74, DATE_SUB(NOW(3), INTERVAL 2 DAY), '港新联申选校梯度与截止日期梳理（示例数据）', NULL, '[9000000000000000103]', '[9000000000000000201]', 'published', 3, NOW(3), NOW(3)),
(9000000000000001804, '000000', '科研背景提升与论文入门', NULL, 3300, 52, DATE_SUB(NOW(3), INTERVAL 3 DAY), '本科生如何从零参与科研项目（示例数据）', NULL, '[9000000000000000101]', '[9000000000000000202]', 'published', 4, NOW(3), NOW(3));

-- 服务方案（3 条，供 H5/App 服务方案与首页解决方案板块联调）
REPLACE INTO slx_service_plan (id, tenant_id, name, country_code, apply_stage, target_audience, included_services, price_min, price_max, price_unit, intro_rich, status, sort, create_time, update_time) VALUES
(9000000000000002101, '000000', '澳洲硕士全程申请方案', 'AU', 'MASTER', '大三/大四及毕业生', '["选校规划","文书精修","网申递交","签证指导"]', 19800.00, 39800.00, '人民币', '覆盖澳洲八大及主流院校的硕士申请全流程服务（示例数据）。', 'published', 1, NOW(3), NOW(3)),
(9000000000000002102, '000000', '英国 G5 冲刺计划', 'GB', 'MASTER', '目标英国前十院校的本科生', '["背景评估","科研/实习规划","文书精修","面试模拟"]', 29800.00, 59800.00, '人民币', '面向英国 G5 及罗素集团院校的冲刺型申请服务（示例数据）。', 'published', 2, NOW(3), NOW(3)),
(9000000000000002103, '000000', '香港新加坡联申方案', 'HK', 'MASTER', '计划港新联申的学生', '["联申选校","文书精修","网申递交","面试辅导"]', 16800.00, 32800.00, '人民币', '港新多校联申，提升录取确定性与性价比（示例数据）。', 'published', 3, NOW(3), NOW(3));

-- 排名榜（1 个榜单 + 4 条名次）
REPLACE INTO slx_ranking_board (id, tenant_id, name, publisher, publisher_logo_file_id, year, category, scope, intro_rich, source, source_id, status, sort, create_time, update_time) VALUES
(9000000000000001901, '000000', '2026 QS 世界大学排名（示例）', 'QS', NULL, 2026, 'world', 'GLOBAL', 'QS 世界大学排名（示例数据，仅用于本地联调）', NULL, NULL, 'published', 1, NOW(3), NOW(3));
REPLACE INTO slx_ranking_board_item (id, tenant_id, board_id, university_id, university_name, rank_no, match_status, create_time, update_time) VALUES
(9000000000000001911, '000000', 9000000000000001901, 9000000000000000101, '墨尔本大学', 13, NULL, NOW(3), NOW(3)),
(9000000000000001912, '000000', 9000000000000001901, 9000000000000000103, '香港大学', 17, NULL, NOW(3), NOW(3)),
(9000000000000001913, '000000', 9000000000000001901, 9000000000000000102, '悉尼大学', 18, NULL, NOW(3), NOW(3)),
(9000000000000001914, '000000', 9000000000000001901, 9000000000000000104, '哥伦比亚大学', 34, NULL, NOW(3), NOW(3));

-- 招生项目与所属机构（1 家机构 + 2 个项目；机构客服二维码 service_qr_file_id 初始为空，绑定已上传二维码文件后 App PROGRAM-003 可见）
REPLACE INTO slx_institution (id, tenant_id, name, service_qr_file_id, contact_name, status, create_time, update_time) VALUES
(9000000000000002101, '000000', '闪留学示例服务中心', NULL, '客服小闪', 'enabled', NOW(3), NOW(3));
REPLACE INTO slx_enrollment_project (id, tenant_id, name, university_id, institution_id, major_tags, duration, tuition_text, admission_rate_min, admission_rate_max, deadline_text, term_text, intro_rich, total_cost_min_usd, total_cost_max_usd, application_fee_usd, status, sort, create_time, update_time) VALUES
(9000000000000002001, '000000', '墨尔本大学教育学硕士项目', 9000000000000000101, 9000000000000002101, '["教育学","硕士"]', '2 年', '约 4 万澳元/年（示例）', 0.45, 0.60, '2026-10-31', '2026 秋季', '面向教育从业者的教育学硕士项目（示例数据）', 52000.00, 68000.00, 100.00, 'published', 1, NOW(3), NOW(3)),
(9000000000000002002, '000000', '悉尼大学信息技术硕士项目', 9000000000000000102, 9000000000000002101, '["计算机","硕士"]', '2 年', '约 4.5 万澳元/年（示例）', 0.40, 0.55, '2026-11-30', '2026 秋季', '面向计算机背景申请者的信息技术硕士项目（示例数据）', 50000.00, 65000.00, 125.00, 'published', 2, NOW(3), NOW(3));

-- ---------------------------------------------------------------- 第八切片 S8：App 账户/协议/积分/设备（示例与默认规则）
-- 实现级 schema 补充（幂等）：slx_app_user 增加登录密码/支付密码哈希列（PBKDF2-HMAC-SHA256），原表无密码列
SET @ddl = (SELECT IF(COUNT(*) = 0, 'ALTER TABLE slx_app_user ADD COLUMN login_password_hash VARCHAR(200) NULL COMMENT ''登录密码哈希（PBKDF2-HMAC-SHA256）''', 'SELECT 1') FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'slx_app_user' AND COLUMN_NAME = 'login_password_hash');
PREPARE stmt FROM @ddl; EXECUTE stmt; DEALLOCATE PREPARE stmt;
SET @ddl = (SELECT IF(COUNT(*) = 0, 'ALTER TABLE slx_app_user ADD COLUMN payment_password_hash VARCHAR(200) NULL COMMENT ''支付密码哈希（PBKDF2-HMAC-SHA256）''', 'SELECT 1') FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'slx_app_user' AND COLUMN_NAME = 'payment_password_hash');
PREPARE stmt FROM @ddl; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- 积分规则：连续 7 日签到 +1/+1/+3/+6/+8/+10/+20（REQ-APP-060）
REPLACE INTO slx_points_rule (id, tenant_id, rule_type, rule_key, name, reward_points, daily_limit, config_json, status, create_time, update_time) VALUES
(9000000000000002201, '000000', 'CHECKIN', 'day_1', '连续签到第 1 天', 1, 1, NULL, 'enabled', NOW(3), NOW(3)),
(9000000000000002202, '000000', 'CHECKIN', 'day_2', '连续签到第 2 天', 1, 1, NULL, 'enabled', NOW(3), NOW(3)),
(9000000000000002203, '000000', 'CHECKIN', 'day_3', '连续签到第 3 天', 3, 1, NULL, 'enabled', NOW(3), NOW(3)),
(9000000000000002204, '000000', 'CHECKIN', 'day_4', '连续签到第 4 天', 6, 1, NULL, 'enabled', NOW(3), NOW(3)),
(9000000000000002205, '000000', 'CHECKIN', 'day_5', '连续签到第 5 天', 8, 1, NULL, 'enabled', NOW(3), NOW(3)),
(9000000000000002206, '000000', 'CHECKIN', 'day_6', '连续签到第 6 天', 10, 1, NULL, 'enabled', NOW(3), NOW(3)),
(9000000000000002207, '000000', 'CHECKIN', 'day_7', '连续签到第 7 天', 20, 1, NULL, 'enabled', NOW(3), NOW(3));

-- 每日任务（config_json.metric 为当日实时进度口径，target 为完成目标）
REPLACE INTO slx_points_rule (id, tenant_id, rule_type, rule_key, name, reward_points, daily_limit, config_json, status, create_time, update_time) VALUES
(9000000000000002211, '000000', 'TASK', 'favorite', '收藏一所院校', 1, 1, '{"metric":"favorite","target":1}', 'enabled', NOW(3), NOW(3)),
(9000000000000002212, '000000', 'TASK', 'follow_teacher', '关注一位名师', 1, 1, '{"metric":"follow_teacher","target":1}', 'enabled', NOW(3), NOW(3)),
(9000000000000002213, '000000', 'TASK', 'school_choice', '添加选校方案', 2, 1, '{"metric":"school_choice","target":1}', 'enabled', NOW(3), NOW(3));

-- 关于我们配置（示例数据；管理端 GET/PUT /shlx/app-config/about 后续共用 slx_app_config_version.config_type='about'）
REPLACE INTO slx_app_config_version (id, tenant_id, config_type, identity_scope, version_no, status, config_json, change_summary, effective_at, published_by, published_at, create_time, update_time) VALUES
(9000000000000002311, '000000', 'about', NULL, 1, 'published', '{"appVersion":"1.0.0","servicePhone":"400-000-0000","workHours":"周一至周五 9:00-18:00","downloadUrl":"https://example.com/download","agreementVersionIds":["9000000000000000001","9000000000000000002"]}', '初始版本（示例数据）', NOW(3), 1, NOW(3), NOW(3), NOW(3));

-- ---------------------------------------------------------------- 第九切片 S9：App 院校/联盟/院系/排名/专业/学分转化/其他测试（示例数据）
-- 实现级 schema 补充（幂等）：slx_post 增加 university_id（院校讨论归属，原表无院校列）
SET @ddl = (SELECT IF(COUNT(*) = 0, 'ALTER TABLE slx_post ADD COLUMN university_id BIGINT NULL COMMENT ''所属院校（院校讨论归属）''', 'SELECT 1') FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'slx_post' AND COLUMN_NAME = 'university_id');
PREPARE stmt FROM @ddl; EXECUTE stmt; DEALLOCATE PREPARE stmt;
-- 实现级 schema 补充（幂等）：slx_lead.source 加宽至 VARCHAR(32)（容纳 enrollment_project_cs 等来源编码）
ALTER TABLE slx_lead MODIFY COLUMN source VARCHAR(32) NULL COMMENT '线索来源（credit_project/service_plan/enrollment_project_cs）';

-- 已有示例帖子归属院校（墨尔本大学 / 悉尼大学）
UPDATE slx_post SET university_id = 9000000000000000101 WHERE id = 9000000000000001751 AND tenant_id = '000000';
UPDATE slx_post SET university_id = 9000000000000000102 WHERE id = 9000000000000001752 AND tenant_id = '000000';

-- 排名榜单口径统一（category=comprehensive/university/major，scope=WORLD/REGION）+ 补充区域大学榜单
UPDATE slx_ranking_board SET category = 'comprehensive', scope = 'WORLD' WHERE id = 9000000000000001901 AND tenant_id = '000000';
REPLACE INTO slx_ranking_board (id, tenant_id, name, publisher, publisher_logo_file_id, year, category, scope, intro_rich, source, source_id, status, sort, create_time, update_time) VALUES
(9000000000000001902, '000000', '2026 QS 亚洲大学排名（示例）', 'QS', NULL, 2026, 'university', 'REGION', 'QS 亚洲大学排名（示例数据，仅用于本地联调）', NULL, NULL, 'published', 2, NOW(3), NOW(3));
REPLACE INTO slx_ranking_board_item (id, tenant_id, board_id, university_id, university_name, rank_no, match_status, create_time, update_time) VALUES
(9000000000000001921, '000000', 9000000000000001902, 9000000000000000103, '香港大学', 1, NULL, NOW(3), NOW(3)),
(9000000000000001922, '000000', 9000000000000001902, 9000000000000000102, '悉尼大学', 3, NULL, NOW(3), NOW(3));

-- 院校联盟（固定三个入口；成员关系为本地联调示例数据，不代表真实联盟成员）
REPLACE INTO slx_league (id, tenant_id, name, en_name, intro_rich, logo_file_id, sort, status, create_time, update_time) VALUES
(9000000000000001401, '000000', '常春藤联盟', 'Ivy League', '美国东北部八所私立大学组成的联盟（示例数据）', NULL, 1, 'published', NOW(3), NOW(3)),
(9000000000000001402, '000000', '罗素大学集团', 'Russell Group', '英国研究型大学集团（示例数据）', NULL, 2, 'published', NOW(3), NOW(3)),
(9000000000000001403, '000000', 'U15 大学联盟', 'U15 Group of Canadian Research Universities', '加拿大十五所研究型大学联盟（示例数据）', NULL, 3, 'published', NOW(3), NOW(3));
REPLACE INTO slx_league_university (tenant_id, league_id, university_id, sort, create_time, update_time) VALUES
('000000', 9000000000000001401, 9000000000000000104, 1, NOW(3), NOW(3)),
('000000', 9000000000000001402, 9000000000000000102, 2, NOW(3), NOW(3)),
('000000', 9000000000000001402, 9000000000000000101, 1, NOW(3), NOW(3)),
('000000', 9000000000000001403, 9000000000000000103, 1, NOW(3), NOW(3));

-- 院系（每个院校 1-2 个；status=published）
REPLACE INTO slx_faculty (id, tenant_id, university_id, name, en_name, intro_rich, sort, status, create_time, update_time) VALUES
(9000000000000001511, '000000', 9000000000000000101, '教育学院', 'Faculty of Education', '墨尔本大学教育学院（示例数据）', 1, 'published', NOW(3), NOW(3)),
(9000000000000001512, '000000', 9000000000000000101, '计算机与信息系统学院', 'School of Computing and Information Systems', '墨尔本大学计算机与信息系统学院（示例数据）', 2, 'published', NOW(3), NOW(3)),
(9000000000000001521, '000000', 9000000000000000102, '商学院', 'Business School', '悉尼大学商学院（示例数据）', 1, 'published', NOW(3), NOW(3)),
(9000000000000001531, '000000', 9000000000000000103, '计算与数据科学学院', 'School of Computing and Data Science', '香港大学计算与数据科学学院（示例数据）', 1, 'published', NOW(3), NOW(3)),
(9000000000000001541, '000000', 9000000000000000104, '数据科学学院', 'Data Science Institute', '哥伦比亚大学数据科学学院（示例数据）', 1, 'published', NOW(3), NOW(3));

-- 院系下属专业
REPLACE INTO slx_faculty_major (id, tenant_id, faculty_id, major_id, major_name, degree_level, program_names, sort, create_time, update_time) VALUES
(9000000000000001551, '000000', 9000000000000001511, 9000000000000001601, '教育学', 'master', '["Master of Education"]', 1, NOW(3), NOW(3)),
(9000000000000001552, '000000', 9000000000000001512, 9000000000000001602, '计算机科学', 'master', '["Master of Information Technology"]', 1, NOW(3), NOW(3)),
(9000000000000001553, '000000', 9000000000000001521, 9000000000000001603, '商学', 'master', '["Master of Commerce"]', 1, NOW(3), NOW(3)),
(9000000000000001554, '000000', 9000000000000001531, 9000000000000001602, '计算机科学', 'master', '["Master of Science in Computer Science"]', 1, NOW(3), NOW(3)),
(9000000000000001555, '000000', 9000000000000001541, 9000000000000001604, '数据科学', 'master', '["Master of Science in Data Science"]', 1, NOW(3), NOW(3));

-- 已有招生项目归属院系 + 补充本科学位/博士项目样本
UPDATE slx_university_program SET faculty_id = 9000000000000001511 WHERE id = 9000000000000001301 AND tenant_id = '000000';
UPDATE slx_university_program SET faculty_id = 9000000000000001512 WHERE id = 9000000000000001302 AND tenant_id = '000000';
UPDATE slx_university_program SET faculty_id = 9000000000000001521 WHERE id = 9000000000000001303 AND tenant_id = '000000';
UPDATE slx_university_program SET faculty_id = 9000000000000001531 WHERE id = 9000000000000001304 AND tenant_id = '000000';
UPDATE slx_university_program SET faculty_id = 9000000000000001541 WHERE id = 9000000000000001305 AND tenant_id = '000000';
REPLACE INTO slx_university_program (id, tenant_id, university_id, faculty_id, name, degree_level, duration, tuition_text, tag_codes, intro_rich, sort, status, create_time, update_time) VALUES
(9000000000000001311, '000000', 9000000000000000101, 9000000000000001511, 'Bachelor of Education', 'bachelor', '3 年', '约 3.6 万澳元/年（示例）', '["教育"]', '教育学学士（示例）', 3, 'published', NOW(3), NOW(3)),
(9000000000000001312, '000000', 9000000000000000101, 9000000000000001511, 'Doctor of Philosophy - Education', 'doctorate', '3-4 年', '约 3.8 万澳元/年（示例）', '["教育"]', '教育学博士（示例）', 4, 'published', NOW(3), NOW(3));

-- 专业补充（商学 / 数据科学）与岗位薪资（来源 content_source 已确认启用）
REPLACE INTO slx_major (id, tenant_id, cn_name, en_name, category_code, discipline_code, definition_rich, branches_json, courses_json, employment_rich, status, sort, create_time, update_time) VALUES
(9000000000000001601, '000000', '教育学', 'Education', 'EDUCATION', 'EDU', '研究教育现象与教育规律的一级学科（示例数据）', '["教育管理","课程与教学"]', '["教育心理学","课程设计","教育研究方法"]', '教育管理、教育研究、教学设计等方向（示例数据）', 'published', 1, NOW(3), NOW(3)),
(9000000000000001602, '000000', '计算机科学', 'Computer Science', 'COMPUTER', 'CS', '研究计算理论、算法与软件系统的一级学科（示例数据）', '["软件系统","人工智能"]', '["数据结构","操作系统","机器学习"]', '软件开发、数据科学、人工智能等方向（示例数据）', 'published', 2, NOW(3), NOW(3)),
(9000000000000001603, '000000', '商学', 'Business', 'BUSINESS', 'BIZ', '研究企业运营与商业管理的一级学科（示例数据）', '["市场营销","战略管理"]', '["管理学原理","商业统计","组织行为学"]', '咨询、市场营销、企业管理等方向（示例数据）', 'published', 3, NOW(3), NOW(3)),
(9000000000000001604, '000000', '数据科学', 'Data Science', 'COMPUTER', 'DS', '融合统计与计算机方法分析数据的一级学科（示例数据）', '["机器学习","大数据工程"]', '["统计学","数据挖掘","分布式计算"]', '数据分析师、算法工程师等方向（示例数据）', 'published', 4, NOW(3), NOW(3));
REPLACE INTO slx_content_source (id, tenant_id, name, scope, auth_status, auth_proof_file_id, update_frequency, owner_name, enabled, remark, create_time, update_time) VALUES
(9000000000000002411, '000000', 'QS 毕业生薪资报告（示例）', 'major', 'confirmed', NULL, '每年', '内容运营', 1, 'S9 示例数据源（已确认启用）', NOW(3), NOW(3));
REPLACE INTO slx_major_career (id, tenant_id, major_id, job_name, job_en_name, avg_salary_usd, salary_year, source, source_id, sort, create_time, update_time) VALUES
(9000000000000002421, '000000', 9000000000000001601, '教育管理专员', 'Education Administrator', 58000.00, 2026, 'QS 毕业生薪资报告（示例）', 9000000000000002411, 1, NOW(3), NOW(3)),
(9000000000000002422, '000000', 9000000000000001602, '软件工程师', 'Software Engineer', 98000.00, 2026, 'QS 毕业生薪资报告（示例）', 9000000000000002411, 1, NOW(3), NOW(3)),
(9000000000000002423, '000000', 9000000000000001603, '商业分析师', 'Business Analyst', 72000.00, 2026, 'QS 毕业生薪资报告（示例）', 9000000000000002411, 1, NOW(3), NOW(3)),
(9000000000000002424, '000000', 9000000000000001604, '数据科学家', 'Data Scientist', 105000.00, 2026, 'QS 毕业生薪资报告（示例）', 9000000000000002411, 1, NOW(3), NOW(3));

-- 学分转化入口说明页 + 项目（示例数据）
REPLACE INTO slx_credit_intro_page (id, tenant_id, code, title, content_rich, status, create_time, update_time) VALUES
(9000000000000002431, '000000', 'what_is', '什么是学分转化', '学分转化是把已有课程学分转化为目标院校项目学分的方式（示例数据）', 'published', NOW(3), NOW(3)),
(9000000000000002432, '000000', 'process', '转化流程', '咨询评估 → 材料准备 → 院校审核 → 学分认定（示例数据）', 'published', NOW(3), NOW(3));
REPLACE INTO slx_credit_project (id, tenant_id, name, university_id, nature, service_fee_cny, country_code, intro_rich, status, sort, create_time, update_time) VALUES
(9000000000000002441, '000000', '墨尔本大学教育学学分转化项目', 9000000000000000101, 'PUBLIC', 19800.00, 'AU', '面向教育背景申请者的学分转化服务（示例数据）', 'published', 1, NOW(3), NOW(3)),
(9000000000000002442, '000000', '悉尼大学商学学分转化项目', 9000000000000000102, 'PUBLIC', 16800.00, 'AU', '面向商科背景申请者的学分转化服务（示例数据）', 'published', 2, NOW(3), NOW(3)),
(9000000000000002443, '000000', '哥伦比亚大学数据科学学分转化项目', 9000000000000000104, 'PRIVATE', 29800.00, 'US', '面向数据科学申请者的学分转化服务（示例数据）', 'published', 3, NOW(3), NOW(3));

-- 录取率测试「大家都在测」院校配置（REQ-ADM-065）
REPLACE INTO slx_rate_hot_university (id, tenant_id, university_id, sort, status, create_time, update_time) VALUES
(9000000000000002451, '000000', 9000000000000000101, 1, 'enabled', NOW(3), NOW(3)),
(9000000000000002452, '000000', 9000000000000000103, 2, 'enabled', NOW(3), NOW(3)),
(9000000000000002453, '000000', 9000000000000000102, 3, 'enabled', NOW(3), NOW(3)),
(9000000000000002454, '000000', 9000000000000000104, 4, 'enabled', NOW(3), NOW(3));

-- 其他测试（学历提升评估 / 移民评估）：开关 + 2 套测试 + 3 题/套 + 3 个结果区间/套（示例数据）
REPLACE INTO slx_feature_switch (id, tenant_id, switch_key, name, enabled, identity_scope, create_time, update_time) VALUES
(9000000000000000007, '000000', 'other_test', '其他测试', 1, NULL, NOW(3), NOW(3)),
(9000000000000000008, '000000', 'credit_conversion', '学分转化', 1, NULL, NOW(3), NOW(3));
REPLACE INTO slx_other_test (id, tenant_id, code, name, description, status, sort, create_time, update_time) VALUES
(9000000000000002501, '000000', 'education_upgrade', '学历提升评估', '评估当前学历背景与提升路径（示例测试）', 'published', 1, NOW(3), NOW(3)),
(9000000000000002502, '000000', 'immigration', '移民评估', '评估留学移民规划适配度（示例测试）', 'published', 2, NOW(3), NOW(3));
REPLACE INTO slx_other_test_question (id, tenant_id, test_id, seq, title, options_json, create_time, update_time) VALUES
(9000000000000002511, '000000', 9000000000000002501, 1, '你目前的最高学历是？', '[{"optionId":"q1_a","label":"高中及以下","score":0},{"optionId":"q1_b","label":"大专","score":1},{"optionId":"q1_c","label":"本科","score":2},{"optionId":"q1_d","label":"硕士及以上","score":3}]', NOW(3), NOW(3)),
(9000000000000002512, '000000', 9000000000000002501, 2, '你的目标院校层次是？', '[{"optionId":"q2_a","label":"尚未确定","score":0},{"optionId":"q2_b","label":"普通院校","score":1},{"optionId":"q2_c","label":"知名院校","score":2},{"optionId":"q2_d","label":"世界顶尖院校","score":3}]', NOW(3), NOW(3)),
(9000000000000002513, '000000', 9000000000000002501, 3, '你每周可投入的学习时间是？', '[{"optionId":"q3_a","label":"少于 5 小时","score":0},{"optionId":"q3_b","label":"5-10 小时","score":1},{"optionId":"q3_c","label":"10-20 小时","score":2},{"optionId":"q3_d","label":"20 小时以上","score":3}]', NOW(3), NOW(3)),
(9000000000000002521, '000000', 9000000000000002502, 1, '你的目标留学国家是？', '[{"optionId":"q1_a","label":"尚未确定","score":0},{"optionId":"q1_b","label":"澳洲/加拿大","score":1},{"optionId":"q1_c","label":"英国/美国","score":2},{"optionId":"q1_d","label":"已有明确目标","score":3}]', NOW(3), NOW(3)),
(9000000000000002522, '000000', 9000000000000002502, 2, '你的语言成绩准备情况？', '[{"optionId":"q2_a","label":"尚未开始","score":0},{"optionId":"q2_b","label":"准备中","score":1},{"optionId":"q2_c","label":"已有基础分数","score":2},{"optionId":"q2_d","label":"已达到目标分数","score":3}]', NOW(3), NOW(3)),
(9000000000000002523, '000000', 9000000000000002502, 3, '你的预算准备情况？', '[{"optionId":"q3_a","label":"尚未规划","score":0},{"optionId":"q3_b","label":"初步了解","score":1},{"optionId":"q3_c","label":"已有部分预算","score":2},{"optionId":"q3_d","label":"预算充足","score":3}]', NOW(3), NOW(3));
REPLACE INTO slx_other_test_result_band (id, tenant_id, test_id, min_score, max_score, result_title, result_text_rich, advice_rich, sort, create_time, update_time) VALUES
(9000000000000002531, '000000', 9000000000000002501, 0.00, 2.00, '起步阶段', '当前处于规划起步阶段，建议先明确目标与基础条件（示例结果）', '了解目标院校申请要求；制定基础学习计划；咨询老师做背景评估', 1, NOW(3), NOW(3)),
(9000000000000002532, '000000', 9000000000000002501, 3.00, 5.00, '进阶阶段', '具备一定基础，可进一步聚焦目标院校与专业（示例结果）', '对照要求补齐背景材料；准备语言考试；预约老师做选校定位', 2, NOW(3), NOW(3)),
(9000000000000002533, '000000', 9000000000000002501, 6.00, 9.00, '优势明显', '综合条件较好，可冲刺更高层次目标院校（示例结果）', '梳理个人陈述与推荐信；关注申请时间节点；咨询老师完善申请方案', 3, NOW(3), NOW(3)),
(9000000000000002541, '000000', 9000000000000002502, 0.00, 2.00, '探索阶段', '留学移民规划仍处于探索阶段（示例结果）', '了解主要国家移民政策；评估留学与移民路径；咨询老师明确方向', 1, NOW(3), NOW(3)),
(9000000000000002542, '000000', 9000000000000002502, 3.00, 5.00, '准备阶段', '已有初步规划，可针对目标国家准备语言与材料（示例结果）', '准备语言考试；了解目标院校申请要求；咨询老师做路径规划', 2, NOW(3), NOW(3)),
(9000000000000002543, '000000', 9000000000000002502, 6.00, 9.00, '推进阶段', '条件较为成熟，可推进院校申请与后续规划（示例结果）', '明确申请时间线；准备申请材料；咨询老师完善整体方案', 3, NOW(3), NOW(3));

-- ---------------------------------------------------------------- 第十切片 S10：App 社区（示例热点）
REPLACE INTO slx_ugc_hot_spot (id, tenant_id, title, heat_value, topic_id, sort, status, create_time, update_time) VALUES
(9000000000000002601, '000000', '澳洲留学', '98.6万', 9000000000000001701, 1, 'published', NOW(3), NOW(3)),
(9000000000000002602, '000000', '申请经验', '76.2万', 9000000000000001702, 2, 'published', NOW(3), NOW(3)),
(9000000000000002603, '000000', '济宁同城', '52.4万', 9000000000000001703, 3, 'published', NOW(3), NOW(3));

-- ---------------------------------------------------------------- 第十一切片 S11：App 汇款（示例默认收款账户）
REPLACE INTO slx_remittance_account (id, tenant_id, payee_name, bank_name, bank_account_cipher, bank_account_mask, currency, remark_required, confirmed_at, is_default, status, sort, create_time, update_time) VALUES
(9000000000000002701, '000000', '闪留学教育咨询有限公司', '中国工商银行杭州分行', NULL, '6222 **** **** 5678', 'CNY', '请备注“学生姓名+汇款编号”', NOW(3), 1, 'active', 1, NOW(3), NOW(3));

-- ============ S12 商城（goods / coupon_template 种子）============
REPLACE INTO slx_goods (id,tenant_id,name,tag_codes,cover_file_id,detail_rich,points_price,cash_price,virtual_goods,delivery_type,delivery_payload,stock,sold_count,limit_per_user,status,publish_at,sort_weight,create_time,update_time) VALUES
(9000000000000004001,'000000','留学文书精修券','["热门","虚拟"]',NULL,'专业导师一对一文书精修与批注反馈',500,199.00,1,'VIRTUAL','{}',NULL,12,NULL,'on_shelf',DATE_SUB(NOW(), INTERVAL 10 DAY),1,NOW(3),NOW(3)),
(9000000000000004002,'000000','雅思备考词汇书（纸质）','["热销"]',NULL,'雅思高频词汇精讲，纸质包邮',800,59.90,0,'EXPRESS','{}',50,30,NULL,'on_shelf',DATE_SUB(NOW(), INTERVAL 10 DAY),2,NOW(3),NOW(3)),
(9000000000000004003,'000000','闪留学定制帆布袋','["周边"]',NULL,'闪留学品牌定制帆布袋',300,39.00,0,'EXPRESS','{}',3,5,NULL,'on_shelf',DATE_SUB(NOW(), INTERVAL 10 DAY),3,NOW(3),NOW(3)),
(9000000000000004004,'000000','已下架测试商品','[]',NULL,'下架商品测试',100,9.90,1,'VIRTUAL','{}',10,0,NULL,'off_shelf',DATE_SUB(NOW(), INTERVAL 10 DAY),4,NOW(3),NOW(3));
REPLACE INTO slx_coupon_template (id,tenant_id,name,face_value,threshold,valid_type,valid_start,valid_end,valid_days,total_qty,issued_qty,per_user_limit,applicable_scope,applicable_ids,acquire_channel,points_cost,status,start_at,end_at,create_time,update_time) VALUES
(9000000000000005001,'000000','满100减20',20.00,100.00,'RELATIVE',NULL,NULL,30,100,0,1,'ALL',NULL,'CLAIM',0,'active',DATE_SUB(NOW(), INTERVAL 1 DAY),DATE_ADD(NOW(), INTERVAL 60 DAY),NOW(3),NOW(3)),
(9000000000000005002,'000000','满200减50',50.00,200.00,'FIXED',DATE_SUB(NOW(), INTERVAL 1 DAY),DATE_ADD(NOW(), INTERVAL 30 DAY),NULL,50,0,2,'ALL',NULL,'CLAIM',0,'active',DATE_SUB(NOW(), INTERVAL 1 DAY),DATE_ADD(NOW(), INTERVAL 60 DAY),NOW(3),NOW(3)),
(9000000000000005003,'000000','立减10元券',10.00,0.00,'RELATIVE',NULL,NULL,15,200,0,5,'ALL',NULL,'CLAIM',0,'active',DATE_SUB(NOW(), INTERVAL 1 DAY),DATE_ADD(NOW(), INTERVAL 60 DAY),NOW(3),NOW(3)),
(9000000000000005004,'000000','已停用测试券',30.00,50.00,'RELATIVE',NULL,NULL,30,10,0,1,'ALL',NULL,'CLAIM',0,'stopped',DATE_SUB(NOW(), INTERVAL 1 DAY),DATE_ADD(NOW(), INTERVAL 60 DAY),NOW(3),NOW(3));

-- ============ S13 AI 小闪配置 ============
DELETE FROM slx_ai_config WHERE tenant_id='000000' AND config_key LIKE 'ai_%';
REPLACE INTO slx_ai_config (id,tenant_id,config_key,config_value,create_time,update_time) VALUES
(9000000000000006001,'000000','ai_enabled','true',NOW(3),NOW(3)),
(9000000000000006002,'000000','ai_default_quota','8000',NOW(3),NOW(3)),
(9000000000000006003,'000000','ai_quick_prompts','["英国硕士申请时间线是怎么安排的？","澳洲留学一年费用大概多少？","如何准备个人陈述（PS）？","香港和新加坡留学怎么选？"]',NOW(3),NOW(3)),
(9000000000000006004,'000000','ai_guessed_questions','["均分 80 能申请哪些英国院校？","语言成绩未达标怎么办？","留学文书需要包含哪些内容？"]',NOW(3),NOW(3)),
(9000000000000006005,'000000','ai_disclaimer','"以上内容由 AI 生成，仅供参考，不构成录取承诺或专业建议。"',NOW(3),NOW(3)),
(9000000000000006006,'000000','translation_text_max_length','2000',NOW(3),NOW(3));

-- ============ S14 翻译配置 ============
DELETE FROM slx_ai_config WHERE tenant_id='000000' AND config_key LIKE 'translation_%';
REPLACE INTO slx_ai_config (id,tenant_id,config_key,config_value,create_time,update_time) VALUES
(9000000000000006101,'000000','translation_text_max_length','2000',NOW(3),NOW(3));

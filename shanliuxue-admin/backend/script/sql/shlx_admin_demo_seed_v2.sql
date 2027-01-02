-- =====================================================================
-- 闪留学管理端演示数据 v2（可重复执行，固定 ID 区间 90000000000000084xx ~ 86xx）
-- 覆盖：指标定义、审批中心、导出任务、敏感访问日志、App 首页配置初始发布版本，
--       以及把 EVD-019 自验残留的 sys_config(shlx.*) 配置恢复为演示态。
-- 说明：不影响 App EVD 用例基线；不改 4 所院校 / 2 位名师 / 种子帖。
-- 执行：mysql -h127.0.0.1 -uruoyi -p'RuoYi@2026' --default-character-set=utf8mb4 shanliuxue_admin < shlx_admin_demo_seed_v2.sql
-- =====================================================================

SET NAMES utf8mb4;

-- ---------------------------------------------------------------------
-- 1. 指标定义（数据看板 → 指标口径）
-- ---------------------------------------------------------------------
DELETE FROM slx_metric_def WHERE id BETWEEN 9000000000000008401 AND 9000000000000008408;
INSERT INTO slx_metric_def (id,tenant_id,metric_key,name,formula,source_tables,granularity,owner,version,confirmed_by,confirmed_at,create_by,create_time,update_by,update_time) VALUES
(9000000000000008401,'000000','dau','日活跃用户数','当日登录去重用户数','slx_app_user','day','运营部',  '1.0',1,NOW() - INTERVAL 20 DAY,1,NOW() - INTERVAL 20 DAY,1,NOW() - INTERVAL 20 DAY),
(9000000000000008402,'000000','new_users','新增注册用户数','当日创建的用户记录数','slx_app_user','day','运营部','1.0',1,NOW() - INTERVAL 20 DAY,1,NOW() - INTERVAL 20 DAY,1,NOW() - INTERVAL 20 DAY),
(9000000000000008403,'000000','appointment_count','名师预约提交量','当日提交的预约单数量','slx_appointment','day','咨询部','1.0',1,NOW() - INTERVAL 20 DAY,1,NOW() - INTERVAL 20 DAY,1,NOW() - INTERVAL 20 DAY),
(9000000000000008404,'000000','paid_order_amount','支付订单金额','当日支付成功订单金额合计（元）','slx_order,slx_payment_record','day','财务部','1.0',1,NOW() - INTERVAL 20 DAY,1,NOW() - INTERVAL 20 DAY,1,NOW() - INTERVAL 20 DAY),
(9000000000000008405,'000000','remittance_amount','汇款确认金额','当日审核通过的汇款金额合计（元）','slx_remittance_record','day','财务部','1.0',1,NOW() - INTERVAL 20 DAY,1,NOW() - INTERVAL 20 DAY,1,NOW() - INTERVAL 20 DAY),
(9000000000000008406,'000000','post_publish_count','社区发帖量','当日审核通过并公开展示的帖子数','slx_post','day','社区运营','1.0',NULL,NULL,1,NOW() - INTERVAL 10 DAY,1,NOW() - INTERVAL 10 DAY),
(9000000000000008407,'000000','teacher_response_rate','老师 48h 响应率','48 小时内首次响应的预约数 / 已提交预约总数','slx_appointment','week','咨询部','1.0',NULL,NULL,1,NOW() - INTERVAL 10 DAY,1,NOW() - INTERVAL 10 DAY),
(9000000000000008408,'000000','credit_conversion_count','学分转化申请数','当日提交的学分转化申请数量','slx_credit_conversion','day','内容运营','1.0',1,NOW() - INTERVAL 5 DAY,1,NOW() - INTERVAL 5 DAY,1,NOW() - INTERVAL 5 DAY);

-- ---------------------------------------------------------------------
-- 2. 导出任务（导出中心）
-- ---------------------------------------------------------------------
DELETE FROM slx_export_task WHERE id BETWEEN 9000000000000008501 AND 9000000000000008505;
INSERT INTO slx_export_task (id,tenant_id,module,query_json,fields_json,status,total_rows,file_id,file_name,expires_at,approver_id,download_count,applicant_id,remark,finished_at,create_dept,create_by,create_time,update_by,update_time) VALUES
(9000000000000008501,'000000','orders','{"status":"paid"}','["orderNo","userId","payAmount","status","createdAt"]','pending_approval',0,NULL,NULL,NULL,NULL,0,1,'订单导出：12 月已支付订单',NULL,103,1,NOW() - INTERVAL 3 HOUR,1,NOW() - INTERVAL 3 HOUR),
(9000000000000008502,'000000','users','{"identity":"college"}','["userId","nickname","phoneMasked","identity","status"]','approved',128,9000000000000008599,'订单导出_20261229.xlsx',NOW() + INTERVAL 7 DAY,1,2,1,'用户导出：在校大学生身份',NOW() - INTERVAL 2 DAY,103,1,NOW() - INTERVAL 3 DAY,1,NOW() - INTERVAL 2 DAY),
(9000000000000008503,'000000','remittance','{"status":"approved"}','["id","userId","amount","currency","status"]','expired',46,NULL,'汇款记录导出_20261201.xlsx',NOW() - INTERVAL 5 DAY,1,1,1,'汇款记录导出（已过期）',NOW() - INTERVAL 30 DAY,103,1,NOW() - INTERVAL 31 DAY,1,NOW() - INTERVAL 30 DAY),
(9000000000000008504,'000000','leads','{"status":"new"}','["name","phoneMask","targetUniversity","source"]','rejected',0,NULL,NULL,NULL,1,0,1,'线索导出：含手机号需说明用途',NULL,103,1,NOW() - INTERVAL 4 DAY,1,NOW() - INTERVAL 3 DAY);

-- ---------------------------------------------------------------------
-- 3. 审批中心（统一待办）
-- ---------------------------------------------------------------------
DELETE FROM slx_approval WHERE id BETWEEN 9000000000000008601 AND 9000000000000008605;
INSERT INTO slx_approval (id,tenant_id,biz_type,biz_id,title,applicant_id,approver_role,status,payload_json,result_remark,approved_by,approved_at,create_dept,create_by,create_time,update_by,update_time) VALUES
(9000000000000008601,'000000','export',9000000000000008501,'订单导出申请：12 月已支付订单',1,'admin','pending','{"module":"orders","reason":"月度对账"}',NULL,NULL,NULL,103,1,NOW() - INTERVAL 3 HOUR,1,NOW() - INTERVAL 3 HOUR),
(9000000000000008602,'000000','remittance',9000000000000007701,'汇款审核：50,000.00 元',1,'finance','pending','{"amount":50000.00,"currency":"CNY"}',NULL,NULL,NULL,103,1,NOW() - INTERVAL 6 HOUR,1,NOW() - INTERVAL 6 HOUR),
(9000000000000008603,'000000','teacher_cert',9000000000000000222,'名师入驻资质审核：周岚',1,'admin','approved','{"school":"哥伦比亚大学","degree":"硕士"}','资质材料齐全，通过',1,NOW() - INTERVAL 2 DAY,103,1,NOW() - INTERVAL 3 DAY,1,NOW() - INTERVAL 2 DAY),
(9000000000000008604,'000000','export',9000000000000008504,'线索导出申请：含手机号',1,'admin','rejected','{"module":"leads"}','涉及敏感字段，请补充用途说明后重新提交',1,NOW() - INTERVAL 3 DAY,103,1,NOW() - INTERVAL 4 DAY,1,NOW() - INTERVAL 3 DAY),
(9000000000000008605,'000000','refund',9000000000000007601,'售后退款审核：订单 9000000000000007002',1,'finance','approved','{"amount":199.00}','同意退款',1,NOW() - INTERVAL 1 DAY,103,1,NOW() - INTERVAL 2 DAY,1,NOW() - INTERVAL 1 DAY);

-- ---------------------------------------------------------------------
-- 4. 敏感访问日志
-- ---------------------------------------------------------------------
DELETE FROM slx_sensitive_access_log WHERE id BETWEEN 9000000000000008701 AND 9000000000000008706;
INSERT INTO slx_sensitive_access_log (id,tenant_id,operator_id,scene,biz_type,biz_id,fields,reason,request_id,ip,create_dept,create_by,create_time,update_by,update_time) VALUES
(9000000000000008701,'000000',1,'user_detail','app_user',9000000000000000301,'phone,idNo','核实学生实名信息以处理申诉', 'req-sens-0001','10.10.1.21',103,1,NOW() - INTERVAL 2 HOUR,1,NOW() - INTERVAL 2 HOUR),
(9000000000000008702,'000000',1,'export_download','export_task',9000000000000008502,'phoneMasked','月度运营数据导出',            'req-sens-0002','10.10.1.21',103,1,NOW() - INTERVAL 1 DAY,1,NOW() - INTERVAL 1 DAY),
(9000000000000008703,'000000',1,'remittance_review','remittance_record',9000000000000007701,'bankAccount','汇款入账核对',                  'req-sens-0003','10.10.1.34',103,1,NOW() - INTERVAL 2 DAY,1,NOW() - INTERVAL 2 DAY),
(9000000000000008704,'000000',1,'teacher_cert_review','teacher_cert',9000000000000000222,'idNo','教师资质复核',                       'req-sens-0004','10.10.1.34',103,1,NOW() - INTERVAL 3 DAY,1,NOW() - INTERVAL 3 DAY),
(9000000000000008705,'000000',1,'user_detail','app_user',9000000000000000301,'phone','用户投诉回访联系',                          'req-sens-0005','10.10.1.21',103,1,NOW() - INTERVAL 4 DAY,1,NOW() - INTERVAL 4 DAY);

-- ---------------------------------------------------------------------
-- 5. App 首页配置：高中在读身份发布版本 v1（演示用）
-- ---------------------------------------------------------------------
DELETE FROM slx_app_config_version WHERE id = 9000000000000008801;
INSERT INTO slx_app_config_version (id,tenant_id,config_type,identity_scope,version_no,status,config_json,change_summary,effective_at,published_by,published_at,create_dept,create_by,create_time,update_by,update_time) VALUES
(9000000000000008801,'000000','home','high_school',1,'published',
 '{"banners":[{"id":"b1","imageFileId":"","title":"2027 申请季规划指南","linkType":"page","linkValue":"/articles/2027-plan","sort":1,"startAt":null,"endAt":null},{"id":"b2","imageFileId":"","title":"名师 1v1 预约开放中","linkType":"page","linkValue":"/teachers","sort":2,"startAt":null,"endAt":null}],"kingkong":[{"key":"rate_test","name":"录取率测试","iconFileId":"","sort":1,"visible":true,"link":"/rate-test"},{"key":"ranking","name":"排名榜单","iconFileId":"","sort":2,"visible":true,"link":"/rankings"},{"key":"university","name":"院校库","iconFileId":"","sort":3,"visible":true,"link":"/universities"},{"key":"teacher","name":"名师预约","iconFileId":"","sort":4,"visible":true,"link":"/teachers"},{"key":"community","name":"圈子社区","iconFileId":"","sort":5,"visible":true,"link":"/community"},{"key":"mall","name":"积分商城","iconFileId":"","sort":6,"visible":true,"link":"/mall"},{"key":"credit","name":"学分转化","iconFileId":"","sort":7,"visible":true,"link":"/credit"}],"blocks":[{"key":"hot_ranking","visible":true,"limit":5,"source":"auto","ids":[]},{"key":"hot_university","visible":true,"limit":6,"source":"auto","ids":[]},{"key":"recommend_case","visible":true,"limit":4,"source":"auto","ids":[]},{"key":"lecture","visible":true,"limit":3,"source":"auto","ids":[]}]}',
 '初始发布版本（演示数据）', NOW() - INTERVAL 1 DAY, 1, NOW() - INTERVAL 1 DAY, 103, 1, NOW() - INTERVAL 1 DAY, 1, NOW() - INTERVAL 1 DAY);

-- ---------------------------------------------------------------------
-- 6. sys_config(shlx.*) 恢复演示态（覆盖 EVD-019 自验残留）
-- ---------------------------------------------------------------------
DELETE FROM sys_config WHERE config_key IN ('shlx.ai.config','shlx.translation.config','shlx.rate_rule.base_config','shlx.app.search_config','shlx.app.invite_config','shlx.app.about_config');
INSERT INTO sys_config (config_id,tenant_id,config_name,config_key,config_value,config_type,create_time,update_time) VALUES
(115,'000000','AI 配置','shlx.ai.config','{"enabled":true,"dailyQuota":200,"model":"doubao-pro-32k","temperature":0.7,"systemPrompt":"你是闪留学 AI 顾问小闪，为学生提供选校、申请与文书规划建议。"}','Y',NOW(),NOW()),
(116,'000000','翻译配置','shlx.translation.config','{"enabled":true,"provider":"doubao","dailyQuota":100,"targetLanguages":["en","ja","ko"]}','Y',NOW(),NOW()),
(114,'000000','评估规则基础配置','shlx.rate_rule.base_config','{"baseScore":65,"weights":{"academic":0.45,"language":0.35,"schoolLevel":0.2}}','Y',NOW(),NOW()),
(117,'000000','App 搜索配置','shlx.app.search_config','{"hotSearchWords":[{"keyword":"墨尔本大学","sort":1,"status":"enabled"},{"keyword":"香港大学","sort":2,"status":"enabled"},{"keyword":"教育学硕士","sort":3,"status":"enabled"}],"hotSpots":[],"rateHotUniversities":[]}','Y',NOW(),NOW()),
(118,'000000','邀请配置','shlx.app.invite_config','{"enabled":true,"startAt":"2026-12-01T00:00:00+08:00","endAt":"2027-03-31T23:59:59+08:00","couponAmount":50,"cashbackText":"邀请好友注册并完成首次录取率测试，双方各得 50 元优惠券"}','Y',NOW(),NOW()),
(119,'000000','关于我们配置','shlx.app.about_config','{"appName":"闪留学","version":"2.0.0","intro":"闪留学是面向准留学生的一站式选校、测评与申请陪伴平台。","servicePhone":"400-800-2026","workHours":"周一至周五 9:00-18:00","downloadUrl":"https://shanliuxue.example.com/download"}','Y',NOW(),NOW());

-- ---------------------------------------------------------------------
-- 7. 补充演示数据：教师资料变更、AI 用量日表、注销申请（可重复执行）
-- ---------------------------------------------------------------------
DELETE FROM slx_teacher_profile_change WHERE id BETWEEN 9000000000000008901 AND 9000000000000008902;
INSERT INTO slx_teacher_profile_change (id,tenant_id,teacher_id,changed_fields,before_json,after_json,status,reject_reason,reviewer_id,reviewed_at,create_dept,create_by,create_time,update_by,update_time) VALUES
(9000000000000008901,'000000',9000000000000000211,'["intro","city"]','{"intro":"资深留学规划师，专注英联邦硕士申请。","city":"上海"}','{"intro":"资深留学规划师，专注英联邦与香港硕士申请，8 年从业经验。","city":"上海"}','pending',NULL,NULL,NULL,103,9000000000000000201,NOW() - INTERVAL 1 DAY,9000000000000000201,NOW() - INTERVAL 1 DAY),
(9000000000000008902,'000000',9000000000000000212,'["expert_business"]','{"expertBusiness":["本科申请"]}','{"expertBusiness":["本科申请","硕士申请"]}','approved',NULL,1,NOW() - INTERVAL 2 DAY,103,9000000000000000202,NOW() - INTERVAL 3 DAY,1,NOW() - INTERVAL 2 DAY);

DELETE FROM slx_ai_usage_daily WHERE id BETWEEN 9000000000000008951 AND 9000000000000008954;
INSERT INTO slx_ai_usage_daily (id,tenant_id,stat_date,scene,model,request_count,input_chars,output_chars,cost_amount,alert_sent,create_dept,create_by,create_time,update_by,update_time) VALUES
(9000000000000008951,'000000',CURDATE(),'chat','doubao-pro-32k',36,18240,42100,3.60,0,103,1,NOW(),1,NOW()),
(9000000000000008952,'000000',CURDATE(),'evaluate','doubao-pro-32k',12,7200,9800,1.25,0,103,1,NOW(),1,NOW()),
(9000000000000008953,'000000',CURDATE() - INTERVAL 1 DAY,'chat','doubao-pro-32k',41,20500,46800,4.05,0,103,1,NOW() - INTERVAL 1 DAY,1,NOW() - INTERVAL 1 DAY),
(9000000000000008954,'000000',CURDATE() - INTERVAL 1 DAY,'translate','doubao-lite',28,9100,10200,0.42,0,103,1,NOW() - INTERVAL 1 DAY,1,NOW() - INTERVAL 1 DAY);

UPDATE slx_app_user SET deletion_status='pending', deletion_apply_at=NOW() - INTERVAL 2 DAY, deletion_effective_at=NOW() + INTERVAL 5 DAY WHERE id=9000000000000000303;

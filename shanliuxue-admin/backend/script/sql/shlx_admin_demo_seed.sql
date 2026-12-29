-- =====================================================================
-- 闪留学管理端演示/测试数据（可重复执行，固定 ID 区间 9000000000000005xxx ~ 83xx）
-- 覆盖：线索、评论、院校讨论、敏感词、举报、申诉、订单/支付/发货/评价、
--       售后、汇款、消息模板、推送任务/日志、积分台账/调整
-- 说明：不影响 App EVD 用例基线（仅空模块或独立记录，不改 4 所院校/2 位名师/2 篇种子帖）
-- 执行：mysql -h127.0.0.1 -uroot -proot --default-character-set=utf8mb4 shanliuxue_admin < shlx_admin_demo_seed.sql
-- =====================================================================

SET NAMES utf8mb4;

-- 清理旧演示数据（可重复执行）
DELETE FROM slx_lead_follow WHERE id IN (9000000000000005101,9000000000000005102);
DELETE FROM slx_lead WHERE id IN (9000000000000005001,9000000000000005002,9000000000000005003,9000000000000005004);
DELETE FROM slx_comment WHERE id IN (9000000000000006001,9000000000000006002,9000000000000006003,9000000000000006004);
DELETE FROM slx_discussion WHERE id IN (9000000000000006101,9000000000000006102,9000000000000006103);
DELETE FROM slx_sensitive_word WHERE id BETWEEN 9000000000000006201 AND 9000000000000006206;
DELETE FROM slx_report WHERE id BETWEEN 9000000000000006301 AND 9000000000000006304;
DELETE FROM slx_appeal WHERE id BETWEEN 9000000000000006401 AND 9000000000000006403;
DELETE FROM slx_order_review WHERE order_id BETWEEN 9000000000000007001 AND 9000000000000007005;
DELETE FROM slx_order_delivery WHERE order_id BETWEEN 9000000000000007001 AND 9000000000000007005;
DELETE FROM slx_order_status_log WHERE order_id BETWEEN 9000000000000007001 AND 9000000000000007005;
DELETE FROM slx_payment_record WHERE order_id BETWEEN 9000000000000007001 AND 9000000000000007005;
DELETE FROM slx_order_item WHERE order_id BETWEEN 9000000000000007001 AND 9000000000000007005;
DELETE FROM slx_order WHERE id BETWEEN 9000000000000007001 AND 9000000000000007005;
DELETE FROM slx_after_sale_ticket WHERE id BETWEEN 9000000000000007601 AND 9000000000000007603;
DELETE FROM slx_remittance_review_log WHERE record_id BETWEEN 9000000000000007701 AND 9000000000000007703;
DELETE FROM slx_remittance_record WHERE id BETWEEN 9000000000000007701 AND 9000000000000007703;
DELETE FROM slx_message_template WHERE id BETWEEN 9000000000000007901 AND 9000000000000007905;
DELETE FROM slx_push_send_log WHERE task_id BETWEEN 9000000000000008001 AND 9000000000000008003;
DELETE FROM slx_push_task WHERE id BETWEEN 9000000000000008001 AND 9000000000000008003;
DELETE FROM slx_points_ledger WHERE id BETWEEN 9000000000000008201 AND 9000000000000008203;
DELETE FROM slx_points_adjustment WHERE id BETWEEN 9000000000000008301 AND 9000000000000008302;

-- =====================================================================
-- 1. 留资线索（用户与预约 → 线索池）
-- =====================================================================
INSERT INTO slx_lead (id,tenant_id,name,phone_mask,target_university,source,remark,status,assignee_id,contacted_at,converted_at,create_by,create_time,update_by,update_time) VALUES
(9000000000000005001,'000000','张雨桐','139****8821','墨尔本大学','landing_page','官网留资：想申请澳洲教育学硕士，计划 2027 年入学','new',NULL,NULL,NULL,1,NOW() - INTERVAL 2 HOUR,1,NOW() - INTERVAL 2 HOUR),
(9000000000000005002,'000000','陈子昂','137****6620','悉尼大学','rate_test','录取率测试后留资：均分 85，雅思 6.5，倾向商科','assigned',1,NULL,NULL,1,NOW() - INTERVAL 5 HOUR,1,NOW() - INTERVAL 5 HOUR),
(9000000000000005003,'000000','刘思涵','186****3390','香港大学','rate_test','已电话沟通，学生希望对比港大与新加坡院校','contacted',1,NOW() - INTERVAL 1 DAY,NULL,1,NOW() - INTERVAL 1 DAY,1,NOW() - INTERVAL 3 HOUR),
(9000000000000005004,'000000','赵一鸣','150****7742','哥伦比亚大学','content_download','下载申请指南后转化，已推荐顾问跟进','converted',1,NOW() - INTERVAL 2 DAY,NOW() - INTERVAL 1 DAY,1,NOW() - INTERVAL 3 DAY,1,NOW() - INTERVAL 1 DAY);

INSERT INTO slx_lead_follow (id,tenant_id,lead_id,operator_id,content,next_follow_at,create_by,create_time,update_by,update_time) VALUES
(9000000000000005101,'000000',9000000000000005003,1,'首次电话沟通：学生关注教育学与传媒方向，希望两周内出选校方案',NOW() + INTERVAL 2 DAY,1,NOW() - INTERVAL 3 HOUR,1,NOW() - INTERVAL 3 HOUR),
(9000000000000005102,'000000',9000000000000005002,1,'已分配顾问，待首次联系',NOW() + INTERVAL 1 DAY,1,NOW() - INTERVAL 4 HOUR,1,NOW() - INTERVAL 4 HOUR);

-- =====================================================================
-- 2. 社区评论 / 院校讨论
-- =====================================================================
INSERT INTO slx_comment (id,tenant_id,post_id,author_id,parent_id,content,images_json,like_count,status,review_status,create_by,create_time,update_by,update_time) VALUES
(9000000000000006001,'000000',9000000000000001751,9000000000000000201,0,'写得很详细，文书素材梳理这块很实用，建议再补充一下推荐信准备时间线。','[]',5,'published','approved',9000000000000000201,NOW() - INTERVAL 2 DAY,9000000000000000201,NOW() - INTERVAL 2 DAY),
(9000000000000006002,'000000',9000000000000001752,9000000000000000301,0,'两所学校的教育学项目各有侧重，建议结合实习资源和城市偏好一起看。','[]',3,'published','approved',9000000000000000301,NOW() - INTERVAL 1 DAY,9000000000000000301,NOW() - INTERVAL 1 DAY),
(9000000000000006003,'000000',9000000000000001752,9000000000000000202,9000000000000006002,'同意，悉尼的实习机会更多，墨尔本的研究方向更细。','[]',1,'published','pending',9000000000000000202,NOW() - INTERVAL 5 HOUR,9000000000000000202,NOW() - INTERVAL 5 HOUR),
(9000000000000006004,'000000',9000000000000001751,9000000000000000301,0,'包含联系方式的评论待审核，用于演示评论下架流程。','[]',0,'hidden','taken_down',9000000000000000301,NOW() - INTERVAL 3 HOUR,9000000000000000301,NOW() - INTERVAL 2 HOUR);

INSERT INTO slx_discussion (id,tenant_id,university_id,author_id,title,content,category_code,like_count,comment_count,status,review_status,create_by,create_time,update_by,update_time) VALUES
(9000000000000006101,'000000',9000000000000000101,9000000000000000301,'墨尔本大学教育学硕士宿舍怎么选？','准备申请 2027 年入学，想了解 Parkville 校区周边宿舍和通勤情况。','campus_life',4,1,'published','approved',9000000000000000301,NOW() - INTERVAL 1 DAY,9000000000000000301,NOW() - INTERVAL 1 DAY),
(9000000000000006102,'000000',9000000000000000102,9000000000000000201,'悉尼大学商科申请均分要求讨论','双非背景均分 85 左右，申请 Master of Commerce 需要哪些软背景补充？','application',2,0,'published','pending',9000000000000000201,NOW() - INTERVAL 4 HOUR,9000000000000000201,NOW() - INTERVAL 4 HOUR),
(9000000000000006103,'000000',9000000000000000104,9000000000000000301,'哥伦比亚大学 Data Science 项目课程体验','已拿到 offer，想和准备申请的同学交流一下先修课和项目选择。','academics',0,0,'published','approved',9000000000000000301,NOW() - INTERVAL 2 DAY,9000000000000000301,NOW() - INTERVAL 2 DAY);

-- =====================================================================
-- 3. 敏感词 / 举报 / 申诉
-- =====================================================================
INSERT INTO slx_sensitive_word (id,tenant_id,word,level,category,status,create_by,create_time,update_by,update_time) VALUES
(9000000000000006201,'000000','刷单','block','广告营销','enabled',1,NOW() - INTERVAL 5 DAY,1,NOW() - INTERVAL 5 DAY),
(9000000000000006202,'000000','加微信','review','联系方式','enabled',1,NOW() - INTERVAL 4 DAY,1,NOW() - INTERVAL 4 DAY),
(9000000000000006203,'000000','保过','replace','虚假宣传','enabled',1,NOW() - INTERVAL 3 DAY,1,NOW() - INTERVAL 3 DAY),
(9000000000000006204,'000000','内部名额','review','虚假宣传','enabled',1,NOW() - INTERVAL 2 DAY,1,NOW() - INTERVAL 2 DAY),
(9000000000000006205,'000000','代写文书','review','违规服务','enabled',1,NOW() - INTERVAL 1 DAY,1,NOW() - INTERVAL 1 DAY),
(9000000000000006206,'000000','违禁品','block','违禁内容','disabled',1,NOW() - INTERVAL 1 DAY,1,NOW() - INTERVAL 1 DAY);

INSERT INTO slx_report (id,tenant_id,reporter_id,target_type,target_id,reason_code,description,evidence_files,status,handler_id,handle_remark,handled_at,create_by,create_time,update_by,update_time) VALUES
(9000000000000006301,'000000',9000000000000000201,'post',9000000000000001752,'spam','疑似广告引流，内容中含营销信息','[]','pending',NULL,NULL,NULL,9000000000000000201,NOW() - INTERVAL 2 HOUR,9000000000000000201,NOW() - INTERVAL 2 HOUR),
(9000000000000006302,'000000',9000000000000000301,'comment',9000000000000006004,'abuse','评论中包含不当招揽信息','[]','pending',NULL,NULL,NULL,9000000000000000301,NOW() - INTERVAL 1 HOUR,9000000000000000301,NOW() - INTERVAL 1 HOUR),
(9000000000000006303,'000000',9000000000000000202,'post',9000000000000001751,'false_info','部分录取数据表述不准确','[]','handled',1,'已核实并要求作者补充数据来源',NOW() - INTERVAL 6 HOUR,9000000000000000202,NOW() - INTERVAL 1 DAY,1,NOW() - INTERVAL 6 HOUR),
(9000000000000006304,'000000',9000000000000000301,'user',9000000000000000202,'impersonation','头像信息疑似冒充他人','[]','rejected',1,'证据不足，驳回举报',NOW() - INTERVAL 2 DAY,9000000000000000301,NOW() - INTERVAL 2 DAY,1,NOW() - INTERVAL 2 DAY);

INSERT INTO slx_appeal (id,tenant_id,content_type,content_id,appellant_id,reason,status,reviewer_id,review_remark,reviewed_at,create_by,create_time,update_by,update_time) VALUES
(9000000000000006401,'000000','post',9000000000000001752,9000000000000000301,'帖子为正常经验分享，不包含广告，申请恢复展示。','pending',NULL,NULL,NULL,9000000000000000301,NOW() - INTERVAL 3 HOUR,9000000000000000301,NOW() - INTERVAL 3 HOUR),
(9000000000000006402,'000000','comment',9000000000000006004,9000000000000000301,'评论已修改，请重新审核。','pending',NULL,NULL,NULL,9000000000000000301,NOW() - INTERVAL 1 HOUR,9000000000000000301,NOW() - INTERVAL 1 HOUR),
(9000000000000006403,'000000','post',9000000000000001751,9000000000000000301,'补充了数据来源说明，申请复核。','approved',1,'复核通过，恢复展示',NOW() - INTERVAL 1 DAY,9000000000000000301,NOW() - INTERVAL 2 DAY,1,NOW() - INTERVAL 1 DAY);

-- =====================================================================
-- 4. 订单 / 明细 / 支付 / 状态日志 / 发货 / 评价
-- =====================================================================
INSERT INTO slx_order (id,tenant_id,order_no,user_id,goods_amount,freight_amount,coupon_discount,payable_amount,paid_amount,pay_channel,points_amount,status,pay_expire_at,paid_at,delivered_at,received_at,reviewed_at,completed_at,cancel_reason,remark,create_by,create_time,update_by,update_time) VALUES
(9000000000000007001,'000000','SLX202612290001',9000000000000000301,199.00,0.00,0.00,199.00,199.00,'WECHAT',0,'paid',NOW() + INTERVAL 1 HOUR,NOW() - INTERVAL 2 HOUR,NULL,NULL,NULL,NULL,NULL,NULL,9000000000000000301,NOW() - INTERVAL 3 HOUR,9000000000000000301,NOW() - INTERVAL 2 HOUR),
(9000000000000007002,'000000','SLX202612290002',9000000000000000301,59.90,0.00,0.00,59.90,0.00,'WECHAT',0,'pending_payment',NOW() + INTERVAL 15 MINUTE,NULL,NULL,NULL,NULL,NULL,NULL,NULL,9000000000000000301,NOW() - INTERVAL 10 MINUTE,9000000000000000301,NOW() - INTERVAL 10 MINUTE),
(9000000000000007003,'000000','SLX202612290003',9000000000000000301,39.00,0.00,0.00,39.00,39.00,'ALIPAY',0,'delivered',NULL,NOW() - INTERVAL 2 DAY,NOW() - INTERVAL 1 DAY,NULL,NULL,NULL,NULL,NULL,9000000000000000301,NOW() - INTERVAL 2 DAY,9000000000000000301,NOW() - INTERVAL 1 DAY),
(9000000000000007004,'000000','SLX202612290004',9000000000000000301,0.00,0.00,0.00,0.00,0.00,'POINTS',500,'completed',NULL,NOW() - INTERVAL 5 DAY,NOW() - INTERVAL 5 DAY,NOW() - INTERVAL 4 DAY,NOW() - INTERVAL 4 DAY,NOW() - INTERVAL 4 DAY,NULL,NULL,9000000000000000301,NOW() - INTERVAL 5 DAY,9000000000000000301,NOW() - INTERVAL 4 DAY),
(9000000000000007005,'000000','SLX202612280005',9000000000000000201,199.00,0.00,0.00,199.00,0.00,'WECHAT',0,'cancelled',NULL,NULL,NULL,NULL,NULL,NULL,'用户取消',NULL,9000000000000000201,NOW() - INTERVAL 1 DAY,9000000000000000201,NOW() - INTERVAL 1 DAY);

INSERT INTO slx_order_item (id,tenant_id,order_id,goods_id,goods_name,unit_price,points_price,quantity,amount,create_by,create_time,update_by,update_time) VALUES
(9000000000000007101,'000000',9000000000000007001,9000000000000004001,'留学文书精修券',199.00,500,1,199.00,9000000000000000301,NOW() - INTERVAL 3 HOUR,9000000000000000301,NOW() - INTERVAL 3 HOUR),
(9000000000000007102,'000000',9000000000000007002,9000000000000004002,'雅思备考词汇书（纸质）',59.90,800,1,59.90,9000000000000000301,NOW() - INTERVAL 10 MINUTE,9000000000000000301,NOW() - INTERVAL 10 MINUTE),
(9000000000000007103,'000000',9000000000000007003,9000000000000004003,'闪留学定制帆布袋',39.00,300,1,39.00,9000000000000000301,NOW() - INTERVAL 2 DAY,9000000000000000301,NOW() - INTERVAL 2 DAY),
(9000000000000007104,'000000',9000000000000007004,9000000000000004001,'留学文书精修券',199.00,500,1,0.00,9000000000000000301,NOW() - INTERVAL 5 DAY,9000000000000000301,NOW() - INTERVAL 5 DAY),
(9000000000000007105,'000000',9000000000000007005,9000000000000004001,'留学文书精修券',199.00,500,1,199.00,9000000000000000201,NOW() - INTERVAL 1 DAY,9000000000000000201,NOW() - INTERVAL 1 DAY);

INSERT INTO slx_payment_record (id,tenant_id,order_id,channel,transaction_no,amount,points,status,paid_at,raw_json,create_by,create_time,update_by,update_time) VALUES
(9000000000000007201,'000000',9000000000000007001,'WECHAT','WX2026122900000001',199.00,0,'success',NOW() - INTERVAL 2 HOUR,'{"tradeState":"SUCCESS"}',9000000000000000301,NOW() - INTERVAL 2 HOUR,9000000000000000301,NOW() - INTERVAL 2 HOUR),
(9000000000000007202,'000000',9000000000000007003,'ALIPAY','ALI2026122900000002',39.00,0,'success',NOW() - INTERVAL 2 DAY,'{"tradeState":"TRADE_SUCCESS"}',9000000000000000301,NOW() - INTERVAL 2 DAY,9000000000000000301,NOW() - INTERVAL 2 DAY),
(9000000000000007203,'000000',9000000000000007004,'POINTS','PTS2026122900000003',0.00,500,'success',NOW() - INTERVAL 5 DAY,'{"points":500}',9000000000000000301,NOW() - INTERVAL 5 DAY,9000000000000000301,NOW() - INTERVAL 5 DAY);

INSERT INTO slx_order_status_log (id,tenant_id,order_id,from_status,to_status,action,operator_type,operator_id,remark,create_time,update_time) VALUES
(9000000000000007301,'000000',9000000000000007001,'pending_payment','paid','pay','user',9000000000000000301,'微信支付成功',NOW() - INTERVAL 2 HOUR,NOW() - INTERVAL 2 HOUR),
(9000000000000007302,'000000',9000000000000007002,'','pending_payment','create','user',9000000000000000301,'创建订单',NOW() - INTERVAL 10 MINUTE,NOW() - INTERVAL 10 MINUTE),
(9000000000000007303,'000000',9000000000000007003,'paid','delivered','ship','admin',1,'顺丰已发出',NOW() - INTERVAL 1 DAY,NOW() - INTERVAL 1 DAY),
(9000000000000007304,'000000',9000000000000007004,'pending_payment','completed','complete','user',9000000000000000301,'虚拟商品交付并完成评价',NOW() - INTERVAL 4 DAY,NOW() - INTERVAL 4 DAY),
(9000000000000007305,'000000',9000000000000007005,'pending_payment','cancelled','cancel','user',9000000000000000201,'用户取消订单',NOW() - INTERVAL 1 DAY,NOW() - INTERVAL 1 DAY);

INSERT INTO slx_order_delivery (id,tenant_id,order_id,delivery_type,delivery_payload_snapshot,status,operator_type,operator_id,create_time,update_time) VALUES
(9000000000000007401,'000000',9000000000000007003,'EXPRESS','{"carrier":"顺丰速运","trackingNo":"SF1234567890"}','success','admin',1,NOW() - INTERVAL 1 DAY,NOW() - INTERVAL 1 DAY),
(9000000000000007402,'000000',9000000000000007004,'VIRTUAL_CODE','{"code":"WRITING-2026-001"}','success','admin',1,NOW() - INTERVAL 5 DAY,NOW() - INTERVAL 5 DAY);

INSERT INTO slx_order_review (id,tenant_id,order_id,user_id,rating,content,anonymous,create_time,update_time) VALUES
(9000000000000007501,'000000',9000000000000007004,9000000000000000301,5,'文书精修服务响应很快，修改意见具体，整体体验不错。',0,NOW() - INTERVAL 4 DAY,NOW() - INTERVAL 4 DAY);

-- =====================================================================
-- 5. 售后工单
-- =====================================================================
INSERT INTO slx_after_sale_ticket (id,tenant_id,ticket_no,order_id,type,description,status,handler_id,result,closed_at,create_by,create_time,update_by,update_time) VALUES
(9000000000000007601,'000000','AS202612290001',9000000000000007003,'refund','帆布袋有明显折痕，申请退货退款。','pending',NULL,NULL,NULL,9000000000000000301,NOW() - INTERVAL 3 HOUR,9000000000000000301,NOW() - INTERVAL 3 HOUR),
(9000000000000007602,'000000','AS202612290002',9000000000000007004,'resend','虚拟凭证未收到，申请补发。','processing',1,'已核对订单，正在补发凭证',NULL,9000000000000000301,NOW() - INTERVAL 1 DAY,1,NOW() - INTERVAL 4 HOUR),
(9000000000000007603,'000000','AS202612280003',9000000000000007001,'refund','重复下单，申请退还一笔费用。','closed',1,'已原路退款',NOW() - INTERVAL 1 DAY,9000000000000000301,NOW() - INTERVAL 2 DAY,1,NOW() - INTERVAL 1 DAY);

-- =====================================================================
-- 6. 汇款记录 / 审核日志
-- =====================================================================
INSERT INTO slx_remittance_record (id,tenant_id,user_id,amount,currency,remit_time,proof_file_id,status,reject_reason,recheck_required,first_reviewer_id,first_reviewed_at,reviewer_id,reviewed_at,review_round,sla_due_at,submitted_at,create_by,create_time,update_by,update_time) VALUES
(9000000000000007701,'000000',9000000000000000301,1000.50,'CNY',NOW() - INTERVAL 1 DAY,NULL,'pending',NULL,0,NULL,NULL,NULL,NULL,0,NOW() + INTERVAL 1 DAY,NOW() - INTERVAL 1 HOUR,9000000000000000301,NOW() - INTERVAL 1 HOUR,9000000000000000301,NOW() - INTERVAL 1 HOUR),
(9000000000000007702,'000000',9000000000000000301,50000.00,'CNY',NOW() - INTERVAL 2 DAY,NULL,'pending_recheck',NULL,1,1,NOW() - INTERVAL 2 HOUR,NULL,NULL,1,NOW() + INTERVAL 1 DAY,NOW() - INTERVAL 3 HOUR,9000000000000000301,NOW() - INTERVAL 3 HOUR,1,NOW() - INTERVAL 2 HOUR),
(9000000000000007703,'000000',9000000000000000201,3000.00,'CNY',NOW() - INTERVAL 3 DAY,NULL,'approved',NULL,0,1,NOW() - INTERVAL 3 DAY,1,NOW() - INTERVAL 3 DAY,1,NOW() - INTERVAL 2 DAY,NOW() - INTERVAL 4 DAY,9000000000000000201,NOW() - INTERVAL 4 DAY,1,NOW() - INTERVAL 3 DAY);

INSERT INTO slx_remittance_review_log (id,tenant_id,record_id,action,remark,operator_id,create_by,create_time,update_by,update_time) VALUES
(9000000000000007801,'000000',9000000000000007702,'review_approve','初审通过，金额 ≥ 5 万转双人复核',1,1,NOW() - INTERVAL 2 HOUR,1,NOW() - INTERVAL 2 HOUR),
(9000000000000007802,'000000',9000000000000007703,'review_approve','金额与汇款凭证一致，审核通过',1,1,NOW() - INTERVAL 3 DAY,1,NOW() - INTERVAL 3 DAY);

-- =====================================================================
-- 7. 消息模板 / 推送任务 / 发送日志
-- =====================================================================
INSERT INTO slx_message_template (id,tenant_id,code,category,title_tpl,sub_title_tpl,content_tpl,variables_json,channels,status,create_by,create_time,update_by,update_time) VALUES
(9000000000000007901,'000000','CERT_APPROVED','system','实名认证已通过','认证结果通知','{nickname}，您的实名认证已通过，现在可以预约名师咨询。','["nickname"]','["IN_APP","PUSH"]','published',1,NOW() - INTERVAL 3 DAY,1,NOW() - INTERVAL 3 DAY),
(9000000000000007902,'000000','APPOINTMENT_ACCEPTED','appointment','名师已接受您的预约','预约通知','{studentName}，{teacherName} 已接受您的预约，请按约定时间参加咨询。','["studentName","teacherName"]','["IN_APP","PUSH"]','published',1,NOW() - INTERVAL 2 DAY,1,NOW() - INTERVAL 2 DAY),
(9000000000000007903,'000000','APPOINTMENT_REMINDER','appointment','预约咨询即将开始','预约提醒','您的咨询将于 {time} 开始，请提前做好准备。','["time"]','["IN_APP"]','published',1,NOW() - INTERVAL 2 DAY,1,NOW() - INTERVAL 2 DAY),
(9000000000000007904,'000000','ORDER_PAID','trade','订单支付成功','交易通知','订单 {orderNo} 已支付成功，金额 {amount} 元，我们将尽快为您处理。','["orderNo","amount"]','["IN_APP"]','published',1,NOW() - INTERVAL 1 DAY,1,NOW() - INTERVAL 1 DAY),
(9000000000000007905,'000000','REMITTANCE_RESULT','finance','汇款审核结果通知','财务通知','您的汇款申请（{amount} 元）审核结果为：{result}。','["amount","result"]','["IN_APP"]','draft',1,NOW() - INTERVAL 1 DAY,1,NOW() - INTERVAL 1 DAY);

INSERT INTO slx_push_task (id,tenant_id,title,content,target_type,target_json,link_type,link_value,schedule_at,status,sent_count,failed_count,sent_at,create_by,create_time,update_by,update_time) VALUES
(9000000000000008001,'000000','双旦留学申请季福利来袭','名师 1v1 咨询限时开放预约，参与录取率测试还可领取专属选校报告。','all','{"identity":null}','H5','/pages/activity/season',NOW() - INTERVAL 1 HOUR,'sent',3,0,NOW() - INTERVAL 1 HOUR,1,NOW() - INTERVAL 2 HOUR,1,NOW() - INTERVAL 1 HOUR),
(9000000000000008002,'000000','本科生预约咨询提醒','您有一条待确认的名师预约，请及时查看并回复。','identity','{"identity":"UNDERGRADUATE"}','APPOINTMENT',NULL,NOW() + INTERVAL 1 DAY,'scheduled',0,0,NULL,1,NOW() - INTERVAL 1 HOUR,1,NOW() - INTERVAL 1 HOUR),
(9000000000000008003,'000000','2027 申请季选校指南上线','最新院校排名与专业解读已更新，点击查看完整指南。','all','{"identity":null}','H5','/pages/article/guide-2027',NULL,'draft',0,0,NULL,1,NOW() - INTERVAL 30 MINUTE,1,NOW() - INTERVAL 30 MINUTE);

INSERT INTO slx_push_send_log (id,tenant_id,task_id,user_id,status,error_msg,sent_at,create_time,update_time) VALUES
(9000000000000008101,'000000',9000000000000008001,9000000000000000301,'sent',NULL,NOW() - INTERVAL 1 HOUR,NOW() - INTERVAL 1 HOUR,NOW() - INTERVAL 1 HOUR),
(9000000000000008102,'000000',9000000000000008001,9000000000000000201,'sent',NULL,NOW() - INTERVAL 1 HOUR,NOW() - INTERVAL 1 HOUR,NOW() - INTERVAL 1 HOUR),
(9000000000000008103,'000000',9000000000000008001,9000000000000000202,'sent',NULL,NOW() - INTERVAL 1 HOUR,NOW() - INTERVAL 1 HOUR,NOW() - INTERVAL 1 HOUR);

-- =====================================================================
-- 8. 积分台账 / 积分调整（积分管理模块）
-- =====================================================================
INSERT INTO slx_points_ledger (id,tenant_id,user_id,change_type,change_amount,balance_after,biz_type,biz_id,remark,operator_id,create_by,create_time,update_by,update_time) VALUES
(9000000000000008201,'000000',9000000000000000301,'earn',100,100,'checkin',NULL,'连续签到奖励',9000000000000000301,9000000000000000301,NOW() - INTERVAL 3 DAY,9000000000000000301,NOW() - INTERVAL 3 DAY),
(9000000000000008202,'000000',9000000000000000301,'earn',20,120,'checkin',NULL,'每日签到',9000000000000000301,9000000000000000301,NOW() - INTERVAL 1 DAY,9000000000000000301,NOW() - INTERVAL 1 DAY),
(9000000000000008203,'000000',9000000000000000201,'adjust',50,50,'adjust',9000000000000008302,'运营活动补发积分',1,1,NOW() - INTERVAL 2 HOUR,1,NOW() - INTERVAL 2 HOUR);

INSERT INTO slx_points_adjustment (id,tenant_id,user_id,amount,reason,status,applicant_id,approver_id,approved_at,reject_reason,create_by,create_time,update_by,update_time) VALUES
(9000000000000008301,'000000',9000000000000000301,50,'用户反馈活动积分未到账，申请补发','pending',1,NULL,NULL,NULL,1,NOW() - INTERVAL 1 HOUR,1,NOW() - INTERVAL 1 HOUR),
(9000000000000008302,'000000',9000000000000000201,50,'运营活动补发积分','approved',1,1,NOW() - INTERVAL 2 HOUR,NULL,1,NOW() - INTERVAL 3 HOUR,1,NOW() - INTERVAL 2 HOUR);

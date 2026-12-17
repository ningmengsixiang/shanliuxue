package org.dromara.system.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.dromara.common.tenant.core.TenantEntity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** 闪留学-名师预约 slx_appointment（I1-01 SC-089 预约 SLA 快照所需字段）。 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("slx_appointment")
public class SlxAppointment extends TenantEntity {
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    private Long studentId;
    private Long teacherId;
    private String identityType;
    private String schoolName;
    private String grade;
    private String languageScoreText;
    private String academicScoreText;
    private BigDecimal schoolScore;
    private String targetCountries;
    private String degree;
    private String targetUniversities;
    private String major;
    private String budget;
    private LocalDateTime expectedTime;
    private String expectedSlot;
    private String status;
    private String source;
    private LocalDateTime submittedAt;
    private LocalDateTime firstResponseAt;
    private LocalDateTime acceptedAt;
    private LocalDateTime completedAt;
    private String reason;
    private Integer reassignCount;
    /** 提交时快照的响应 SLA 小时（后续系统参数修改不回溯） */
    private Integer responseSlaHours;
    /** 提交时计算的应响应时间（后续系统参数修改不回溯） */
    private LocalDateTime responseDueAt;
}
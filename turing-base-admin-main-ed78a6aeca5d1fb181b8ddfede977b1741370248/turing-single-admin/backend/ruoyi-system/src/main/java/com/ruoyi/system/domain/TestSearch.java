package com.ruoyi.system.domain;

import java.math.BigDecimal;

import com.ruoyi.common.annotation.Excel;
import com.ruoyi.common.core.domain.BaseEntity;
import jakarta.validation.constraints.NotBlank;

/**
 * 测试搜索对象 test_search
 */
public class TestSearch extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    private Long id;

    @Excel(name = "事项编号")
    private String searchKey;

    @Excel(name = "事项主题")
    private String subject;

    @Excel(name = "事项类别")
    private String category;

    @Excel(name = "优先级")
    private String level;

    @Excel(name = "状态")
    private String status;

    @Excel(name = "来源")
    private String source;

    @Excel(name = "所属地区")
    private String region;

    private Long deptId;

    private String deptName;

    private Long userId;

    private String userName;

    private BigDecimal amount;

    private Integer score;

    private String urgent;

    private String tags;

    /** 金额下限(查询用) */
    private BigDecimal amountMin;

    /** 金额上限(查询用) */
    private BigDecimal amountMax;

    /** 评分下限(查询用) */
    private Integer scoreMin;

    /** 创建时间起(查询用) */
    private String beginTime;

    /** 创建时间止(查询用) */
    private String endTime;

    public Long getId()
    {
        return id;
    }

    public void setId(Long id)
    {
        this.id = id;
    }

    @NotBlank(message = "事项编号不能为空")
    public String getSearchKey()
    {
        return searchKey;
    }

    public void setSearchKey(String searchKey)
    {
        this.searchKey = searchKey;
    }

    @NotBlank(message = "事项主题不能为空")
    public String getSubject()
    {
        return subject;
    }

    public void setSubject(String subject)
    {
        this.subject = subject;
    }

    public String getCategory()
    {
        return category;
    }

    public void setCategory(String category)
    {
        this.category = category;
    }

    public String getLevel()
    {
        return level;
    }

    public void setLevel(String level)
    {
        this.level = level;
    }

    public String getStatus()
    {
        return status;
    }

    public void setStatus(String status)
    {
        this.status = status;
    }

    public String getSource()
    {
        return source;
    }

    public void setSource(String source)
    {
        this.source = source;
    }

    public String getRegion()
    {
        return region;
    }

    public void setRegion(String region)
    {
        this.region = region;
    }

    public Long getDeptId()
    {
        return deptId;
    }

    public void setDeptId(Long deptId)
    {
        this.deptId = deptId;
    }

    public String getDeptName()
    {
        return deptName;
    }

    public void setDeptName(String deptName)
    {
        this.deptName = deptName;
    }

    public Long getUserId()
    {
        return userId;
    }

    public void setUserId(Long userId)
    {
        this.userId = userId;
    }

    public String getUserName()
    {
        return userName;
    }

    public void setUserName(String userName)
    {
        this.userName = userName;
    }

    public BigDecimal getAmount()
    {
        return amount;
    }

    public void setAmount(BigDecimal amount)
    {
        this.amount = amount;
    }

    public Integer getScore()
    {
        return score;
    }

    public void setScore(Integer score)
    {
        this.score = score;
    }

    public String getUrgent()
    {
        return urgent;
    }

    public void setUrgent(String urgent)
    {
        this.urgent = urgent;
    }

    public String getTags()
    {
        return tags;
    }

    public void setTags(String tags)
    {
        this.tags = tags;
    }

    public BigDecimal getAmountMin()
    {
        return amountMin;
    }

    public void setAmountMin(BigDecimal amountMin)
    {
        this.amountMin = amountMin;
    }

    public BigDecimal getAmountMax()
    {
        return amountMax;
    }

    public void setAmountMax(BigDecimal amountMax)
    {
        this.amountMax = amountMax;
    }

    public Integer getScoreMin()
    {
        return scoreMin;
    }

    public void setScoreMin(Integer scoreMin)
    {
        this.scoreMin = scoreMin;
    }

    public String getBeginTime()
    {
        return beginTime;
    }

    public void setBeginTime(String beginTime)
    {
        this.beginTime = beginTime;
    }

    public String getEndTime()
    {
        return endTime;
    }

    public void setEndTime(String endTime)
    {
        this.endTime = endTime;
    }
}

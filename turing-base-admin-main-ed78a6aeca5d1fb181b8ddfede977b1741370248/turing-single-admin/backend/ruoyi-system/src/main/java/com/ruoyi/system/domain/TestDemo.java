package com.ruoyi.system.domain;

import com.ruoyi.common.annotation.Excel;
import com.ruoyi.common.core.domain.BaseEntity;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * 测试单表对象 test_demo
 */
public class TestDemo extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    private Long id;

    @Excel(name = "归属部门")
    private Long deptId;

    @Excel(name = "用户")
    private Long userId;

    @Excel(name = "排序号")
    private Integer orderNum;

    @Excel(name = "key键")
    private String testKey;

    @Excel(name = "值")
    private String value;

    public Long getId()
    {
        return id;
    }

    public void setId(Long id)
    {
        this.id = id;
    }

    public Long getDeptId()
    {
        return deptId;
    }

    public void setDeptId(Long deptId)
    {
        this.deptId = deptId;
    }

    public Long getUserId()
    {
        return userId;
    }

    public void setUserId(Long userId)
    {
        this.userId = userId;
    }

    @NotNull(message = "排序号不能为空")
    public Integer getOrderNum()
    {
        return orderNum;
    }

    public void setOrderNum(Integer orderNum)
    {
        this.orderNum = orderNum;
    }

    @NotBlank(message = "key键不能为空")
    public String getTestKey()
    {
        return testKey;
    }

    public void setTestKey(String testKey)
    {
        this.testKey = testKey;
    }

    @NotBlank(message = "值不能为空")
    public String getValue()
    {
        return value;
    }

    public void setValue(String value)
    {
        this.value = value;
    }
}

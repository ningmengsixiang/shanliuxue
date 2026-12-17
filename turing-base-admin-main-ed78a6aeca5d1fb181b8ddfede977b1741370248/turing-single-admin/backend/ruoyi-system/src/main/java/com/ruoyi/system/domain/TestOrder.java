package com.ruoyi.system.domain;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.ruoyi.common.core.domain.BaseEntity;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * 测试主从(订单主表)对象 test_order
 */
public class TestOrder extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    private Long id;

    @NotBlank(message = "订单编号不能为空")
    private String orderNo;

    @NotBlank(message = "订单标题不能为空")
    private String title;

    private String supplier;

    @NotNull(message = "下单日期不能为空")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date orderDate;

    @NotBlank(message = "状态不能为空")
    private String status;

    private BigDecimal totalAmount;

    private List<TestOrderItem> items;

    /** 下单日期起(查询用) */
    private String beginOrderDate;

    /** 下单日期止(查询用) */
    private String endOrderDate;

    public Long getId()
    {
        return id;
    }

    public void setId(Long id)
    {
        this.id = id;
    }

    public String getOrderNo()
    {
        return orderNo;
    }

    public void setOrderNo(String orderNo)
    {
        this.orderNo = orderNo;
    }

    public String getTitle()
    {
        return title;
    }

    public void setTitle(String title)
    {
        this.title = title;
    }

    public String getSupplier()
    {
        return supplier;
    }

    public void setSupplier(String supplier)
    {
        this.supplier = supplier;
    }

    public Date getOrderDate()
    {
        return orderDate;
    }

    public void setOrderDate(Date orderDate)
    {
        this.orderDate = orderDate;
    }

    public String getStatus()
    {
        return status;
    }

    public void setStatus(String status)
    {
        this.status = status;
    }

    public BigDecimal getTotalAmount()
    {
        return totalAmount;
    }

    public void setTotalAmount(BigDecimal totalAmount)
    {
        this.totalAmount = totalAmount;
    }

    public List<TestOrderItem> getItems()
    {
        return items;
    }

    public void setItems(List<TestOrderItem> items)
    {
        this.items = items;
    }

    public String getBeginOrderDate()
    {
        return beginOrderDate;
    }

    public void setBeginOrderDate(String beginOrderDate)
    {
        this.beginOrderDate = beginOrderDate;
    }

    public String getEndOrderDate()
    {
        return endOrderDate;
    }

    public void setEndOrderDate(String endOrderDate)
    {
        this.endOrderDate = endOrderDate;
    }
}

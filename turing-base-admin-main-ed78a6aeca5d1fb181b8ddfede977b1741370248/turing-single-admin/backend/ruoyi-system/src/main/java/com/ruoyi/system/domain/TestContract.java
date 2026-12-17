package com.ruoyi.system.domain;

import java.math.BigDecimal;
import java.util.Date;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.ruoyi.common.core.domain.BaseEntity;
import jakarta.validation.constraints.NotBlank;

/**
 * 测试复杂表单(合同)对象 test_contract
 */
public class TestContract extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    private Long id;

    @NotBlank(message = "合同编号不能为空")
    private String contractNo;

    @NotBlank(message = "合同名称不能为空")
    private String contractName;

    private String contractType;

    private String contractStatus;

    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date signDate;

    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date effectiveDate;

    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date expireDate;

    private Long signDeptId;

    private String signDeptName;

    private Long signerUserId;

    private String signerName;

    private String contactPhone;

    private String partnerName;

    private String partnerContact;

    private String partnerPhone;

    private String contractSource;

    private BigDecimal amount;

    private BigDecimal taxRate;

    private BigDecimal taxAmount;

    private String paymentMethod;

    private String paymentCycle;

    private BigDecimal firstPaymentRatio;

    private BigDecimal warrantyRatio;

    private String invoiceType;

    private String performStatus;

    private Long performUserId;

    private String performUserName;

    private String projectName;

    private String acceptMethod;

    private String riskLevel;

    private String archiveNo;

    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date archiveDate;

    private String renewFlag;

    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date renewRemindDate;

    private String attachmentDesc;

    /** 签订日期起(查询用) */
    private String beginSignDate;

    /** 签订日期止(查询用) */
    private String endSignDate;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getContractNo() { return contractNo; }
    public void setContractNo(String contractNo) { this.contractNo = contractNo; }

    public String getContractName() { return contractName; }
    public void setContractName(String contractName) { this.contractName = contractName; }

    public String getContractType() { return contractType; }
    public void setContractType(String contractType) { this.contractType = contractType; }

    public String getContractStatus() { return contractStatus; }
    public void setContractStatus(String contractStatus) { this.contractStatus = contractStatus; }

    public Date getSignDate() { return signDate; }
    public void setSignDate(Date signDate) { this.signDate = signDate; }

    public Date getEffectiveDate() { return effectiveDate; }
    public void setEffectiveDate(Date effectiveDate) { this.effectiveDate = effectiveDate; }

    public Date getExpireDate() { return expireDate; }
    public void setExpireDate(Date expireDate) { this.expireDate = expireDate; }

    public Long getSignDeptId() { return signDeptId; }
    public void setSignDeptId(Long signDeptId) { this.signDeptId = signDeptId; }

    public String getSignDeptName() { return signDeptName; }
    public void setSignDeptName(String signDeptName) { this.signDeptName = signDeptName; }

    public Long getSignerUserId() { return signerUserId; }
    public void setSignerUserId(Long signerUserId) { this.signerUserId = signerUserId; }

    public String getSignerName() { return signerName; }
    public void setSignerName(String signerName) { this.signerName = signerName; }

    public String getContactPhone() { return contactPhone; }
    public void setContactPhone(String contactPhone) { this.contactPhone = contactPhone; }

    public String getPartnerName() { return partnerName; }
    public void setPartnerName(String partnerName) { this.partnerName = partnerName; }

    public String getPartnerContact() { return partnerContact; }
    public void setPartnerContact(String partnerContact) { this.partnerContact = partnerContact; }

    public String getPartnerPhone() { return partnerPhone; }
    public void setPartnerPhone(String partnerPhone) { this.partnerPhone = partnerPhone; }

    public String getContractSource() { return contractSource; }
    public void setContractSource(String contractSource) { this.contractSource = contractSource; }

    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }

    public BigDecimal getTaxRate() { return taxRate; }
    public void setTaxRate(BigDecimal taxRate) { this.taxRate = taxRate; }

    public BigDecimal getTaxAmount() { return taxAmount; }
    public void setTaxAmount(BigDecimal taxAmount) { this.taxAmount = taxAmount; }

    public String getPaymentMethod() { return paymentMethod; }
    public void setPaymentMethod(String paymentMethod) { this.paymentMethod = paymentMethod; }

    public String getPaymentCycle() { return paymentCycle; }
    public void setPaymentCycle(String paymentCycle) { this.paymentCycle = paymentCycle; }

    public BigDecimal getFirstPaymentRatio() { return firstPaymentRatio; }
    public void setFirstPaymentRatio(BigDecimal firstPaymentRatio) { this.firstPaymentRatio = firstPaymentRatio; }

    public BigDecimal getWarrantyRatio() { return warrantyRatio; }
    public void setWarrantyRatio(BigDecimal warrantyRatio) { this.warrantyRatio = warrantyRatio; }

    public String getInvoiceType() { return invoiceType; }
    public void setInvoiceType(String invoiceType) { this.invoiceType = invoiceType; }

    public String getPerformStatus() { return performStatus; }
    public void setPerformStatus(String performStatus) { this.performStatus = performStatus; }

    public Long getPerformUserId() { return performUserId; }
    public void setPerformUserId(Long performUserId) { this.performUserId = performUserId; }

    public String getPerformUserName() { return performUserName; }
    public void setPerformUserName(String performUserName) { this.performUserName = performUserName; }

    public String getProjectName() { return projectName; }
    public void setProjectName(String projectName) { this.projectName = projectName; }

    public String getAcceptMethod() { return acceptMethod; }
    public void setAcceptMethod(String acceptMethod) { this.acceptMethod = acceptMethod; }

    public String getRiskLevel() { return riskLevel; }
    public void setRiskLevel(String riskLevel) { this.riskLevel = riskLevel; }

    public String getArchiveNo() { return archiveNo; }
    public void setArchiveNo(String archiveNo) { this.archiveNo = archiveNo; }

    public Date getArchiveDate() { return archiveDate; }
    public void setArchiveDate(Date archiveDate) { this.archiveDate = archiveDate; }

    public String getRenewFlag() { return renewFlag; }
    public void setRenewFlag(String renewFlag) { this.renewFlag = renewFlag; }

    public Date getRenewRemindDate() { return renewRemindDate; }
    public void setRenewRemindDate(Date renewRemindDate) { this.renewRemindDate = renewRemindDate; }

    public String getAttachmentDesc() { return attachmentDesc; }
    public void setAttachmentDesc(String attachmentDesc) { this.attachmentDesc = attachmentDesc; }

    public String getBeginSignDate() { return beginSignDate; }
    public void setBeginSignDate(String beginSignDate) { this.beginSignDate = beginSignDate; }

    public String getEndSignDate() { return endSignDate; }
    public void setEndSignDate(String endSignDate) { this.endSignDate = endSignDate; }
}

package com.example.server.model;

import java.math.BigDecimal;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "quotations")
public class Quotation {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    private Long orderId;
    private Long materialId;
    private java.math.BigDecimal quantity;
    private java.math.BigDecimal unitPrice;
    @Column(nullable = false) private Long customerId;
    @Column(nullable = false) private String customerName;
    @Column(nullable = false) private String quotationDate;
    @Column(nullable = false, precision = 14, scale = 2) private BigDecimal amount;
    @Column(precision = 14, scale = 2) private BigDecimal labourCost = BigDecimal.ZERO;
    @Column(nullable = false) private String validUntil;
    @Column(nullable = false) private String status;
    @Column(nullable = false) private String branch;
    public Long getId(){return id;} public void setId(Long v){id=v;} public Long getCustomerId(){return customerId;} public void setCustomerId(Long v){customerId=v;} public String getCustomerName(){return customerName;} public void setCustomerName(String v){customerName=v;} public String getQuotationDate(){return quotationDate;} public void setQuotationDate(String v){quotationDate=v;} public BigDecimal getAmount(){return amount;} public void setAmount(BigDecimal v){amount=v;} public String getValidUntil(){return validUntil;} public void setValidUntil(String v){validUntil=v;} public String getStatus(){return status;} public void setStatus(String v){status=v;} public String getBranch(){return branch;} public void setBranch(String v){branch=v;}
    public Long getOrderId(){return orderId;} public void setOrderId(Long v){orderId=v;}
    public BigDecimal getLabourCost(){return labourCost == null ? BigDecimal.ZERO : labourCost;} public void setLabourCost(BigDecimal v){labourCost=v;}
    public Long getMaterialId(){return materialId;} public void setMaterialId(Long v){materialId=v;}
    public java.math.BigDecimal getQuantity(){return quantity;} public void setQuantity(java.math.BigDecimal v){quantity=v;}
    public java.math.BigDecimal getUnitPrice(){return unitPrice;} public void setUnitPrice(java.math.BigDecimal v){unitPrice=v;}
}

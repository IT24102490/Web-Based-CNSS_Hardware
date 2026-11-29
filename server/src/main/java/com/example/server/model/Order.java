package com.example.server.model;

import java.math.BigDecimal;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "orders")
public class Order {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String orderNumber;
    private Long customerId;
    private String customerName;
    private String productType;
    private Long materialId;
    private String branch;
    private String status;
    private String dueDate;
    private String estimatedValue;
    private String measurementMode;
    private String measurements;
    @jakarta.persistence.Column(precision = 14, scale = 2)
    private BigDecimal requestedQuantity;
    private String rejectionReason;

    public Order() {
    }

    public Order(Long id, String orderNumber, String customerName, String productType, String branch, String status, String dueDate, String estimatedValue) {
        this.id = id;
        this.orderNumber = orderNumber;
        this.customerName = customerName;
        this.productType = productType;
        this.branch = branch;
        this.status = status;
        this.dueDate = dueDate;
        this.estimatedValue = estimatedValue;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getOrderNumber() { return orderNumber; }
    public void setOrderNumber(String orderNumber) { this.orderNumber = orderNumber; }
    public Long getCustomerId() { return customerId; }
    public void setCustomerId(Long customerId) { this.customerId = customerId; }
    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }
    public String getProductType() { return productType; }
    public void setProductType(String productType) { this.productType = productType; }
    public Long getMaterialId() { return materialId; }
    public void setMaterialId(Long materialId) { this.materialId = materialId; }
    public String getBranch() { return branch; }
    public void setBranch(String branch) { this.branch = branch; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getDueDate() { return dueDate; }
    public void setDueDate(String dueDate) { this.dueDate = dueDate; }
    public String getEstimatedValue() { return estimatedValue; }
    public void setEstimatedValue(String estimatedValue) { this.estimatedValue = estimatedValue; }
    public String getMeasurementMode() { return measurementMode; }
    public void setMeasurementMode(String measurementMode) { this.measurementMode = measurementMode; }
    public String getMeasurements() { return measurements; }
    public void setMeasurements(String measurements) { this.measurements = measurements; }
    public BigDecimal getRequestedQuantity() { return requestedQuantity; }
    public void setRequestedQuantity(BigDecimal requestedQuantity) { this.requestedQuantity = requestedQuantity; }
    public String getRejectionReason() { return rejectionReason; }
    public void setRejectionReason(String rejectionReason) { this.rejectionReason = rejectionReason; }
}

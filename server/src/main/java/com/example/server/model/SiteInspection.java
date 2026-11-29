package com.example.server.model;

import java.math.BigDecimal;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "site_inspections")
public class SiteInspection {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(nullable = false, unique = true) private Long orderId;
    @Column(nullable = false) private String branch;
    @Column(nullable = false) private String status;
    private String scheduledDate;
    private String inspector;
    private String measurements;
    private String notes;
    private Long materialId;
    @Column(precision = 14, scale = 2) private BigDecimal requestedQuantity;

    public Long getId(){return id;} public void setId(Long v){id=v;}
    public Long getOrderId(){return orderId;} public void setOrderId(Long v){orderId=v;}
    public String getBranch(){return branch;} public void setBranch(String v){branch=v;}
    public String getStatus(){return status;} public void setStatus(String v){status=v;}
    public String getScheduledDate(){return scheduledDate;} public void setScheduledDate(String v){scheduledDate=v;}
    public String getInspector(){return inspector;} public void setInspector(String v){inspector=v;}
    public String getMeasurements(){return measurements;} public void setMeasurements(String v){measurements=v;}
    public String getNotes(){return notes;} public void setNotes(String v){notes=v;}
    public Long getMaterialId(){return materialId;} public void setMaterialId(Long v){materialId=v;}
    public BigDecimal getRequestedQuantity(){return requestedQuantity;} public void setRequestedQuantity(BigDecimal v){requestedQuantity=v;}
}

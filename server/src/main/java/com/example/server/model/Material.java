package com.example.server.model;

import java.math.BigDecimal;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;

@Entity
@Table(name = "materials")
public class Material {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String materialCode;
    @Column(nullable = false)
    private String name;
    @Column(precision = 14, scale = 2)
    private BigDecimal price = BigDecimal.ZERO;
    @Column(nullable = false, precision = 14, scale = 2)
    private BigDecimal quantity;
    @Column(precision = 14, scale = 2)
    private BigDecimal reservedQuantity = BigDecimal.ZERO;
    @Column(nullable = false)
    private String unit;
    private String supplier;
    @Column(nullable = false)
    private String branch;
    @Column(nullable = false, precision = 14, scale = 2)
    private BigDecimal reorderLevel = BigDecimal.ZERO;
    @Transient
    private BigDecimal inspectionShortageQuantity;
    @Transient
    private Integer inspectionShortageCount;
    @Transient
    private List<String> inspectionShortageReasons;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getMaterialCode() { return materialCode; }
    public void setMaterialCode(String materialCode) { this.materialCode = materialCode; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }
    public BigDecimal getQuantity() { return quantity; }
    public void setQuantity(BigDecimal quantity) { this.quantity = quantity; }
    public BigDecimal getReservedQuantity() { return reservedQuantity == null ? BigDecimal.ZERO : reservedQuantity; }
    public void setReservedQuantity(BigDecimal reservedQuantity) { this.reservedQuantity = reservedQuantity; }
    @Transient
    public BigDecimal getAvailableQuantity() { return getQuantity().subtract(getReservedQuantity()); }
    public String getUnit() { return unit; }
    public void setUnit(String unit) { this.unit = unit; }
    public String getSupplier() { return supplier; }
    public void setSupplier(String supplier) { this.supplier = supplier; }
    public String getBranch() { return branch; }
    public void setBranch(String branch) { this.branch = branch; }
    @JsonIgnore
    public BigDecimal getReorderLevel() { return reorderLevel; }
    public void setReorderLevel(BigDecimal reorderLevel) { this.reorderLevel = reorderLevel; }
    @Transient
    public BigDecimal getInspectionShortageQuantity() { return inspectionShortageQuantity; }
    public void setInspectionShortageQuantity(BigDecimal quantity) { this.inspectionShortageQuantity = quantity; }
    @Transient
    public Integer getInspectionShortageCount() { return inspectionShortageCount == null ? 0 : inspectionShortageCount; }
    public void setInspectionShortageCount(Integer count) { this.inspectionShortageCount = count; }
    @Transient
    public List<String> getInspectionShortageReasons() { return inspectionShortageReasons == null ? List.of() : inspectionShortageReasons; }
    public void setInspectionShortageReasons(List<String> reasons) { this.inspectionShortageReasons = reasons; }
}

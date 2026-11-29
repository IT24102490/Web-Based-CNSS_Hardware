package com.example.server.service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Set;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.server.model.Material;
import com.example.server.model.Order;
import com.example.server.model.SiteInspection;
import com.example.server.repository.MaterialRepository;
import com.example.server.repository.OrderRepository;
import com.example.server.repository.QuotationRepository;
import com.example.server.repository.SiteInspectionRepository;

@Service
public class SiteInspectionService {
    private final SiteInspectionRepository inspections;
    private final OrderRepository orders;
    private final MaterialRepository materials;
    private final QuotationRepository quotations;

    public SiteInspectionService(SiteInspectionRepository inspections, OrderRepository orders,
            MaterialRepository materials, QuotationRepository quotations) {
        this.inspections = inspections;
        this.orders = orders;
        this.materials = materials;
        this.quotations = quotations;
    }

    public List<SiteInspection> all() {
        return inspections.findAll();
    }

    public SiteInspection get(Long id) {
        return inspections.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Site inspection was not found"));
    }

    @Transactional
    public SiteInspection save(SiteInspection request, Long id) {
        validate(request);
        Order order = orders.findById(request.getOrderId())
                .orElseThrow(() -> new IllegalArgumentException("Order was not found"));
        if (!order.getBranch().equals(request.getBranch()))
            throw new IllegalArgumentException("Order and inspection must belong to the same branch");
        if (!"Inspection required".equals(order.getMeasurementMode()) && !"Rejected".equals(order.getStatus())
                && !(id != null && "Inspection".equals(order.getStatus())))
            throw new IllegalArgumentException("This order does not require a site inspection");
        if (id == null) {
            if (!"Inspection required".equals(order.getMeasurementMode()))
                throw new IllegalArgumentException("This order does not require a site inspection");
            if (inspections.existsByOrderId(request.getOrderId()))
                throw new IllegalArgumentException("This order already has a site inspection");
        }
        SiteInspection item = id == null ? new SiteInspection() : get(id);
        if (id != null && !item.getOrderId().equals(order.getId()))
            throw new IllegalArgumentException("An inspection cannot be moved to another order");
        if (id != null && quotations.existsByOrderIdAndIdNot(order.getId(), -1L))
            throw new IllegalArgumentException("An inspection cannot be changed after a quotation has been created");
        item.setOrderId(request.getOrderId());
        item.setBranch(request.getBranch());
        item.setStatus(request.getStatus());
        item.setScheduledDate(blank(request.getScheduledDate()));
        item.setInspector(blank(request.getInspector()));
        item.setMeasurements(blank(request.getMeasurements()));
        item.setNotes(blank(request.getNotes()));
        item.setMaterialId(request.getMaterialId());
        item.setRequestedQuantity(request.getRequestedQuantity());
        if ("Completed".equals(item.getStatus())) {
            if (item.getMeasurements() == null)
                throw new IllegalArgumentException("Measurements are required to complete an inspection");
            if (item.getMaterialId() == null)
                throw new IllegalArgumentException("Select the product or material confirmed during inspection");
            if (item.getRequestedQuantity() == null || item.getRequestedQuantity().compareTo(BigDecimal.ZERO) <= 0)
                throw new IllegalArgumentException("Requested quantity must be greater than zero");
            Material material = materials.findByIdForUpdate(item.getMaterialId())
                    .orElseThrow(() -> new IllegalArgumentException("Selected material was not found"));
            if (!order.getBranch().equals(material.getBranch()))
                throw new IllegalArgumentException("Selected material must belong to the order branch");
            if (item.getRequestedQuantity().compareTo(material.getAvailableQuantity()) > 0) {
                item.setStatus("Rejected");
                order.setStatus("Rejected");
                order.setRejectionReason("Site inspection rejected: requested "
                        + item.getRequestedQuantity().stripTrailingZeros().toPlainString()
                        + " " + material.getUnit() + " of " + material.getName() + ", but only "
                        + material.getAvailableQuantity().stripTrailingZeros().toPlainString() + " is available.");
            } else {
                order.setMaterialId(material.getId());
                order.setProductType(material.getName());
                order.setRequestedQuantity(item.getRequestedQuantity());
                order.setMeasurementMode("Confirmed");
                order.setMeasurements(item.getMeasurements());
                order.setStatus("Inspection");
                order.setRejectionReason(null);
            }
            orders.save(order);
        } else if ("Inspection".equals(order.getStatus()) || "Rejected".equals(order.getStatus())) {
            order.setMeasurementMode("Inspection required");
            order.setMeasurements(null);
            order.setRequestedQuantity(null);
            order.setStatus("Quotation");
            order.setRejectionReason(null);
            orders.save(order);
        }
        return inspections.save(item);
    }

    private void validate(SiteInspection item) {
        if (item.getOrderId() == null)
            throw new IllegalArgumentException("Order is required");
        if (item.getBranch() == null || item.getBranch().isBlank())
            throw new IllegalArgumentException("Branch is required");
        if (!Set.of("Scheduled", "In Progress", "Completed").contains(item.getStatus()))
            throw new IllegalArgumentException("Invalid inspection status");
    }

    private String blank(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}

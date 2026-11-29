package com.example.server.service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.Objects;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.server.model.Customer;
import com.example.server.model.Material;
import com.example.server.model.Order;
import com.example.server.model.Quotation;
import com.example.server.repository.CustomerRepository;
import com.example.server.repository.MaterialRepository;
import com.example.server.repository.OrderRepository;
import com.example.server.repository.ProductionJobRepository;
import com.example.server.repository.QuotationRepository;
import com.example.server.repository.SiteInspectionRepository;

@Service
public class QuotationService {
    private final QuotationRepository quotations;
    private final CustomerRepository customers;
    private final OrderRepository orders;
    private final ProductionJobRepository productionJobs;
    private final MaterialRepository materials;
    private final SiteInspectionRepository inspections;

    public QuotationService(QuotationRepository quotations, CustomerRepository customers, OrderRepository orders,
            ProductionJobRepository productionJobs, MaterialRepository materials, SiteInspectionRepository inspections) {
        this.quotations = quotations;
        this.customers = customers;
        this.orders = orders;
        this.productionJobs = productionJobs;
        this.materials = materials;
        this.inspections = inspections;
    }

    public List<Quotation> all() { return quotations.findAll(); }
    public Quotation get(Long id) { return quotations.findById(id).orElseThrow(() -> new IllegalArgumentException("Quotation was not found")); }

    @Transactional
    public Quotation save(Quotation request, Long id) {
        validate(request);
        Quotation existing = id == null ? null : get(id);
        Order order = orders.findById(request.getOrderId()).orElseThrow(() -> new IllegalArgumentException("Order was not found"));
        boolean sameExistingOrder = existing != null && Objects.equals(existing.getOrderId(), order.getId());
        if (!Set.of("Quotation", "Inspection", "Fabrication").contains(order.getStatus()) && !sameExistingOrder)
            throw new IllegalArgumentException("Quotations can only be created for quotation, inspection, or fabrication-stage orders");
        if (!Objects.equals(order.getBranch(), request.getBranch())) throw new IllegalArgumentException("Quotation branch must match the order branch");

        Customer customer = customers.findById(order.getCustomerId()).filter(Customer::isActive)
                .orElseThrow(() -> new IllegalArgumentException("The order customer is no longer active"));
        if (!Objects.equals(customer.getBranch(), order.getBranch())) throw new IllegalArgumentException("Order and customer branches must match");
        if (request.getMaterialId() == null || !Objects.equals(order.getMaterialId(), request.getMaterialId()))
            throw new IllegalArgumentException("Select the material assigned to this order");
        inspections.findByOrderId(order.getId()).ifPresent(inspection -> {
            if (!"Completed".equals(inspection.getStatus()) || !"Confirmed".equals(order.getMeasurementMode()))
                throw new IllegalArgumentException("Complete the site inspection before creating a quotation");
            if (!Objects.equals(inspection.getMaterialId(), request.getMaterialId())
                    || inspection.getRequestedQuantity() == null
                    || inspection.getRequestedQuantity().compareTo(request.getQuantity()) != 0)
                throw new IllegalArgumentException("The quotation material and quantity must match the confirmed site inspection");
        });

        Material material = materials.findByIdForUpdate(request.getMaterialId())
                .orElseThrow(() -> new IllegalArgumentException("Material was not found"));
        if (!Objects.equals(material.getBranch(), order.getBranch())) throw new IllegalArgumentException("Material and order branches must match");
        if (request.getQuantity() == null || request.getQuantity().compareTo(BigDecimal.ZERO) <= 0)
            throw new IllegalArgumentException("Requested quantity must be greater than zero");
        boolean wasAccepted = existing != null && "Accepted".equals(existing.getStatus());
        boolean productionStarted = productionJobs.existsByOrderId(order.getId());
        if (wasAccepted && productionStarted && (!"Accepted".equals(request.getStatus())
                || request.getQuantity().compareTo(value(existing.getQuantity())) != 0
                || value(request.getLabourCost()).compareTo(value(existing.getLabourCost())) != 0))
            throw new IllegalArgumentException("An accepted quotation cannot be changed after production has started");
        BigDecimal oldReservation = wasAccepted && !productionStarted ? value(existing.getQuantity()) : BigDecimal.ZERO;
        BigDecimal availableIncludingOwnReservation = material.getQuantity().subtract(material.getReservedQuantity()).add(oldReservation);
        if (!(wasAccepted && productionStarted) && request.getQuantity().compareTo(availableIncludingOwnReservation) > 0)
            throw new IllegalArgumentException("Not enough stock for the requested quantity");
        if ("Accepted".equals(request.getStatus()) && !isMeasurementsReady(order.getMeasurementMode()))
            throw new IllegalArgumentException("Confirm measurements before accepting the quotation");
        if ("Accepted".equals(request.getStatus()) && quotations.existsByOrderIdAndIdNot(order.getId(), id == null ? -1L : id))
            throw new IllegalArgumentException("This order already has a quotation");

        Quotation item = existing == null ? new Quotation() : existing;
        item.setOrderId(order.getId());
        item.setCustomerId(customer.getId());
        item.setCustomerName(customer.getName());
        item.setMaterialId(material.getId());
        item.setQuantity(request.getQuantity());
        item.setUnitPrice(material.getPrice() == null ? BigDecimal.ZERO : material.getPrice());
        BigDecimal labourCost = value(request.getLabourCost());
        if (labourCost.compareTo(BigDecimal.ZERO) < 0)
            throw new IllegalArgumentException("Labour cost cannot be negative");
        item.setLabourCost(labourCost);
        item.setQuotationDate(request.getQuotationDate().trim());
        item.setAmount(item.getUnitPrice().multiply(request.getQuantity()).add(labourCost));
        item.setValidUntil(request.getValidUntil().trim());
        item.setStatus(request.getStatus());
        item.setBranch(order.getBranch());

        BigDecimal newReservation = "Accepted".equals(request.getStatus()) && !productionStarted ? request.getQuantity() : oldReservation;
        BigDecimal reservationChange = newReservation.subtract(oldReservation);
        material.setReservedQuantity(material.getReservedQuantity().add(reservationChange));
        materials.save(material);

        if ("Accepted".equals(request.getStatus()) && !"Fabrication".equals(order.getStatus())) {
            order.setStatus("Fabrication");
            orders.save(order);
        }
        if ("Rejected".equals(request.getStatus()) && !"Cancelled".equals(order.getStatus())) {
            order.setStatus("Cancelled");
            orders.save(order);
        }
        return quotations.save(item);
    }

    @Transactional
    public void delete(Long id) {
        Quotation quotation = get(id);
        Order order = quotation.getOrderId() == null ? null : orders.findById(quotation.getOrderId()).orElse(null);
        if (order != null && productionJobs.existsByOrderId(order.getId())) throw new IllegalArgumentException("This quotation cannot be deleted after production has started");
        if ("Accepted".equals(quotation.getStatus()) && quotation.getMaterialId() != null && quotation.getQuantity() != null) {
            Material material = materials.findByIdForUpdate(quotation.getMaterialId()).orElse(null);
            if (material != null) {
                material.setReservedQuantity(material.getReservedQuantity().subtract(quotation.getQuantity()).max(BigDecimal.ZERO));
                materials.save(material);
            }
        }
        if (quotation.getOrderId() != null) {
            if (order != null && !quotations.existsByOrderIdAndIdNot(quotation.getOrderId(), id) && Set.of("Fabrication", "Inspection", "Cancelled").contains(order.getStatus())) {
                order.setStatus("Quotation");
                orders.save(order);
            }
        }
        quotations.delete(quotation);
    }

    private boolean isMeasurementsReady(String mode) { return mode == null || "Provided".equals(mode) || "Confirmed".equals(mode); }
    private BigDecimal value(BigDecimal amount) { return amount == null ? BigDecimal.ZERO : amount; }
    private void validate(Quotation q) {
        if (q.getOrderId() == null) throw new IllegalArgumentException("Order is required");
        required(q.getQuotationDate(), "Quotation date");
        required(q.getValidUntil(), "Valid until date");
        required(q.getBranch(), "Branch");
        if (!Set.of("Draft", "Sent", "Accepted", "Rejected", "Changes requested").contains(q.getStatus())) throw new IllegalArgumentException("Invalid quotation status");
    }
    private void required(String value, String label) { if (value == null || value.isBlank()) throw new IllegalArgumentException(label + " is required"); }
}

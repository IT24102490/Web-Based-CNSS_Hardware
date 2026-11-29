package com.example.server.service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Set;
import java.util.Objects;

import org.springframework.stereotype.Service;

import com.example.server.model.JobMaterial;
import com.example.server.model.Material;
import com.example.server.model.Order;
import com.example.server.model.ProductionJob;
import com.example.server.model.ProductionOrderOption;
import com.example.server.repository.JobMaterialRepository;
import com.example.server.repository.MaterialRepository;
import com.example.server.repository.OrderRepository;
import com.example.server.repository.ProductionJobRepository;
import com.example.server.repository.QuotationRepository;

@Service
public class ProductionService {
    private final ProductionJobRepository jobs;
    private final JobMaterialRepository jobMaterials;
    private final MaterialRepository materials;
    private final OrderRepository orders;
    private final QuotationRepository quotations;

    public ProductionService(ProductionJobRepository jobs, JobMaterialRepository jobMaterials,
            MaterialRepository materials, OrderRepository orders, QuotationRepository quotations) {
        this.jobs = jobs;
        this.jobMaterials = jobMaterials;
        this.materials = materials;
        this.orders = orders;
        this.quotations = quotations;
    }

    public List<ProductionJob> jobs() {
        return jobs.findAll().stream().map(this::includeAcceptedQuotationAmount).toList();
    }
    public ProductionJob job(Long id) {
        ProductionJob item = jobs.findById(id).orElseThrow(() -> new IllegalArgumentException("Production job was not found"));
        return includeAcceptedQuotationAmount(item);
    }

    private ProductionJob includeAcceptedQuotationAmount(ProductionJob item) {
        if (item.getQuotationAmount() == null) {
            quotations.findFirstByOrderIdAndStatus(item.getOrderId(), "Accepted")
                    .map(quote -> quote.getAmount())
                    .ifPresent(item::setQuotationAmount);
        }
        return item;
    }
    public List<JobMaterial> materials(Long jobId) { job(jobId); return jobMaterials.findByJobId(jobId); }

    public List<ProductionOrderOption> eligibleOrders() {
        return orders.findAll().stream()
                .filter(order -> "Fabrication".equals(order.getStatus()) && !jobs.existsByOrderId(order.getId()))
                .map(order -> quotations.findFirstByOrderIdAndStatus(order.getId(), "Accepted")
                        .map(quote -> new ProductionOrderOption(order.getId(), order.getOrderNumber(), order.getCustomerName(), order.getBranch(), quote.getAmount()))
                        .orElse(null))
                .filter(java.util.Objects::nonNull)
                .toList();
    }

    @org.springframework.transaction.annotation.Transactional
    public ProductionJob saveJob(ProductionJob request, Long id) {
        validateJob(request);
        Order order = orders.findById(request.getOrderId()).orElseThrow(() -> new IllegalArgumentException("Order was not found"));
        var acceptedQuotation = quotations.findFirstByOrderIdAndStatus(order.getId(), "Accepted")
                .orElseThrow(() -> new IllegalArgumentException("A production job requires an accepted quotation"));
        if (id == null && !"Fabrication".equals(order.getStatus()))
            throw new IllegalArgumentException("Only accepted orders in the fabrication stage can start production");
        if (id != null && !Set.of("Fabrication", "Delivery").contains(order.getStatus()))
            throw new IllegalArgumentException("This order is no longer in a production stage");
        if (!order.getBranch().equals(request.getBranch())) throw new IllegalArgumentException("Order and job must belong to the same branch");
        if (id == null && jobs.existsByOrderId(request.getOrderId())) throw new IllegalArgumentException("This order already has a production job");
        ProductionJob item = id == null ? new ProductionJob() : job(id);
        if (id != null && !item.getOrderId().equals(order.getId())) throw new IllegalArgumentException("A production job cannot be moved to another order");
        item.setOrderId(request.getOrderId()); item.setBranch(order.getBranch()); item.setQuotationAmount(acceptedQuotation.getAmount()); item.setStartDate(blank(request.getStartDate()));
        item.setDueDate(blank(request.getDueDate())); item.setStage(request.getStage()); item.setProgress(request.getProgress());
        item.setStatus(request.getStatus()); item.setQualityResult("Pending"); item.setQualityRemarks(null);
        item.setInspector("Quotation & Site Inspection"); item.setNotes(null);
        if ("Completed".equals(item.getStatus())) item.setProgress(100);
        ProductionJob saved = jobs.save(item);
        if (Set.of("Fabrication", "Completed").contains(saved.getStatus())) {
            order.setStatus("Delivery");
            orders.save(order);
        } else if ("Rework".equals(saved.getStatus()) && "Delivery".equals(order.getStatus())) {
            order.setStatus("Fabrication");
            orders.save(order);
        }
        return saved;
    }

    public JobMaterial allocate(Long jobId, JobMaterial request) {
        ProductionJob job = job(jobId);
        Material material = materials.findById(request.getMaterialId()).orElseThrow(() -> new IllegalArgumentException("Material was not found"));
        if (!job.getBranch().equals(material.getBranch())) throw new IllegalArgumentException("Job and material must belong to the same branch");
        if (request.getRequiredQuantity() == null || request.getRequiredQuantity().compareTo(BigDecimal.ZERO) <= 0) throw new IllegalArgumentException("Required quantity must be greater than zero");
        if (jobMaterials.existsByJobIdAndMaterialId(jobId, request.getMaterialId())) throw new IllegalArgumentException("This material is already listed on the job");
        JobMaterial item = new JobMaterial(); item.setJobId(jobId); item.setMaterialId(request.getMaterialId()); item.setRequiredQuantity(request.getRequiredQuantity());
        item.setAllocatedQuantity(BigDecimal.ZERO); item.setUsedQuantity(BigDecimal.ZERO);
        return jobMaterials.save(item);
    }

    @org.springframework.transaction.annotation.Transactional
    public JobMaterial updateAllocation(Long id, JobMaterial request) {
        JobMaterial item = jobMaterials.findById(id).orElseThrow(() -> new IllegalArgumentException("Job material was not found"));
        job(item.getJobId());
        BigDecimal allocated = value(request.getAllocatedQuantity()); BigDecimal used = value(request.getUsedQuantity());
        if (allocated.compareTo(BigDecimal.ZERO) < 0 || used.compareTo(BigDecimal.ZERO) < 0 || used.compareTo(allocated) > 0) throw new IllegalArgumentException("Material quantities are invalid");
        Material material = materials.findByIdForUpdate(item.getMaterialId()).orElseThrow(() -> new IllegalArgumentException("Material was not found"));
        BigDecimal previousAllocated = value(item.getAllocatedQuantity());
        BigDecimal delta = allocated.subtract(previousAllocated);
        ProductionJob productionJob = job(item.getJobId());
        Order order = orders.findById(productionJob.getOrderId()).orElseThrow(() -> new IllegalArgumentException("Order was not found"));
        var acceptedQuote = quotations.findFirstByOrderIdAndStatus(order.getId(), "Accepted")
                .filter(quote -> Objects.equals(quote.getMaterialId(), material.getId()));
        BigDecimal reservationAdjustment = BigDecimal.ZERO;
        if (delta.signum() > 0 && acceptedQuote.isPresent()) {
            BigDecimal unusedReservation = value(acceptedQuote.get().getQuantity()).subtract(previousAllocated).max(BigDecimal.ZERO);
            reservationAdjustment = delta.min(unusedReservation);
        } else if (delta.signum() < 0 && acceptedQuote.isPresent()) {
            BigDecimal unusedReservation = value(acceptedQuote.get().getQuantity()).subtract(previousAllocated).max(BigDecimal.ZERO);
            reservationAdjustment = delta.abs().min(unusedReservation).negate();
        }
        BigDecimal unreservedUse = delta.subtract(reservationAdjustment);
        if (unreservedUse.compareTo(material.getQuantity().subtract(material.getReservedQuantity())) > 0)
            throw new IllegalArgumentException("Not enough stock available for this allocation");
        material.setQuantity(material.getQuantity().subtract(delta));
        material.setReservedQuantity(material.getReservedQuantity().subtract(reservationAdjustment));
        materials.save(material);
        item.setAllocatedQuantity(allocated); item.setUsedQuantity(used); return jobMaterials.save(item);
    }

    public ProductionJob quality(Long id, String result, String remarks, String inspector) {
        ProductionJob item = job(id);
        if (!Set.of("Passed", "Failed").contains(result)) throw new IllegalArgumentException("Invalid quality result");
        item.setQualityResult(result); item.setQualityRemarks(blank(remarks)); item.setInspector(blank(inspector));
        if ("Failed".equals(result)) { item.setStatus("Rework"); item.setStage("Rework"); }
        return jobs.save(item);
    }

    private void complete(ProductionJob item, Order order) {
        if (!"Passed".equals(item.getQualityResult())) throw new IllegalArgumentException("A job must pass quality inspection before completion");
        if (jobMaterials.findByJobId(item.getId() == null ? -1L : item.getId()).stream().anyMatch(m -> value(m.getAllocatedQuantity()).compareTo(m.getRequiredQuantity()) < 0)) throw new IllegalArgumentException("Allocate all required materials before completion");
        item.setProgress(100); order.setStatus("Delivery"); orders.save(order);
    }

    private void validateJob(ProductionJob job) {
        if (job.getOrderId() == null) throw new IllegalArgumentException("Order is required");
        required(job.getBranch(), "Branch"); required(job.getStage(), "Fabrication stage"); required(job.getStatus(), "Job status");
        if (job.getProgress() == null || job.getProgress() < 0 || job.getProgress() > 100) throw new IllegalArgumentException("Progress must be between 0 and 100");
        if (!Set.of("Fabrication", "Rework", "Completed").contains(job.getStatus())) throw new IllegalArgumentException("Status must be Fabrication, Rework, or Completed");
        if (!Set.of("Cutting", "Welding", "Assembly", "Finishing", "Rework").contains(job.getStage())) throw new IllegalArgumentException("Invalid fabrication stage");
        if (job.getQualityResult() != null && !Set.of("Pending", "Passed", "Failed").contains(job.getQualityResult())) throw new IllegalArgumentException("Invalid quality result");
    }

    private BigDecimal value(BigDecimal value) { return value == null ? BigDecimal.ZERO : value; }
    private void required(String value, String field) { if (value == null || value.isBlank()) throw new IllegalArgumentException(field + " is required"); }
    private String blank(String value) { return value == null || value.isBlank() ? null : value.trim(); }
}

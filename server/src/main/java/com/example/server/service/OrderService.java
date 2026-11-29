package com.example.server.service;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.server.model.Customer;
import com.example.server.model.Order;
import com.example.server.model.ProductionJob;
import com.example.server.repository.CustomerRepository;
import com.example.server.repository.OrderRepository;
import com.example.server.repository.ProductionJobRepository;
import com.example.server.repository.QuotationRepository;
import com.example.server.repository.MaterialRepository;
import com.example.server.model.Material;

@Service
public class OrderService {
    private final OrderRepository orderRepository;
    private final CustomerRepository customerRepository;
    private final ProductionJobRepository productionJobRepository;
    private final QuotationRepository quotationRepository;
    private final MaterialRepository materialRepository;

    public OrderService(OrderRepository orderRepository, CustomerRepository customerRepository, ProductionJobRepository productionJobRepository, QuotationRepository quotationRepository, MaterialRepository materialRepository) {
        this.orderRepository = orderRepository;
        this.customerRepository = customerRepository;
        this.productionJobRepository = productionJobRepository;
        this.quotationRepository = quotationRepository;
        this.materialRepository = materialRepository;
    }

    @Transactional
    public List<Order> getOrders() {
        List<Order> allOrders = orderRepository.findAll();
        Map<Long, ProductionJob> deliveryReadyJobs = productionJobRepository
                .findByStatusIn(Set.of("Fabrication", "Completed")).stream()
                .collect(Collectors.toMap(ProductionJob::getOrderId, job -> job, (first, ignored) -> first));
        for (Order order : allOrders) {
            if ("Fabrication".equals(order.getStatus()) && deliveryReadyJobs.containsKey(order.getId())) {
                order.setStatus("Delivery");
                orderRepository.save(order);
            }
        }
        return allOrders;
    }

    public Order getOrder(Long id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Order was not found"));
    }

    public Order createOrder(Order order) {
        validateOrder(order);
        Customer customer = customerRepository.findById(order.getCustomerId())
                .filter(Customer::isActive)
                .orElseThrow(() -> new IllegalArgumentException("Select an active customer"));
        if (!customer.getBranch().equals(order.getBranch())) {
            throw new IllegalArgumentException("The order branch must match the customer's branch");
        }
        order.setCustomerName(customer.getName());
        Material material = validateMaterial(order.getMaterialId(), order.getBranch());
        order.setProductType(material.getName());
        order.setStatus("Quotation");
        if (order.getMeasurementMode() == null || order.getMeasurementMode().isBlank()) order.setMeasurementMode("Provided");
        order.setOrderNumber(String.format("ORD-2026-%03d", orderRepository.count() + 19));
        return orderRepository.save(order);
    }

    public Order updateOrder(Long id, Order request) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Order was not found"));
        validateOrder(request);
        boolean linkedWorkExists = quotationRepository.existsByOrderIdAndIdNot(id, -1L) || productionJobRepository.existsByOrderId(id);
        if (linkedWorkExists && (!java.util.Objects.equals(order.getMaterialId(), request.getMaterialId())
                || !java.util.Objects.equals(order.getCustomerId(), request.getCustomerId())
                || !java.util.Objects.equals(order.getBranch(), request.getBranch()))) {
            throw new IllegalArgumentException("Customer, branch, and material cannot be changed after a quotation or production job exists");
        }
        Customer customer = customerRepository.findById(request.getCustomerId())
                .filter(Customer::isActive)
                .orElseThrow(() -> new IllegalArgumentException("Select an active customer"));
        if (!customer.getBranch().equals(request.getBranch())) {
            throw new IllegalArgumentException("The order branch must match the customer's branch");
        }
        order.setCustomerId(customer.getId());
        order.setCustomerName(customer.getName());
        Material material = validateMaterial(request.getMaterialId(), request.getBranch());
        order.setMaterialId(material.getId());
        order.setProductType(material.getName());
        order.setBranch(request.getBranch());
        order.setDueDate(request.getDueDate());
        if (request.getMeasurementMode() != null) order.setMeasurementMode(request.getMeasurementMode());
        order.setMeasurements(request.getMeasurements());
        return orderRepository.save(order);
    }

    public void deleteOrder(Long id) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Order was not found"));
        if (quotationRepository.existsByOrderIdAndIdNot(id, -1L) || productionJobRepository.existsByOrderId(id)) {
            throw new IllegalArgumentException("Orders linked to quotations or production jobs cannot be deleted");
        }
        orderRepository.delete(order);
    }

    public Order transitionOrder(Long id, String nextStatus) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Order was not found"));
        if (!java.util.Set.of("Quotation", "Inspection", "Fabrication", "Delivery", "Installation", "Completed", "Cancelled").contains(nextStatus)) {
            throw new IllegalArgumentException("Invalid workflow status");
        }
        if ("Fabrication".equals(order.getStatus()) && "Delivery".equals(nextStatus)) {
            ProductionJobRepository jobRepository = productionJobRepository;
            var job = jobRepository.findByOrderId(id).orElseThrow(() -> new IllegalArgumentException("Create a production job before handing this order to delivery"));
            if (!"Completed".equals(job.getStatus()) || !"Passed".equals(job.getQualityResult())) {
                throw new IllegalArgumentException("Production must be completed and pass quality inspection before delivery");
            }
        }
        if ("Inspection".equals(order.getStatus()) && "Fabrication".equals(nextStatus)) {
            if (!("Provided".equals(order.getMeasurementMode()) || "Confirmed".equals(order.getMeasurementMode()))) throw new IllegalArgumentException("Confirm measurements before fabrication");
            quotationRepository.findFirstByOrderIdAndStatus(id, "Accepted").orElseThrow(() -> new IllegalArgumentException("An accepted quotation is required before fabrication"));
        }
        order.setStatus(nextStatus);
        return orderRepository.save(order);
    }

    private void validateOrder(Order order) {
        if (order.getCustomerId() == null) {
            throw new IllegalArgumentException("Customer is required");
        }
        if (order.getMaterialId() == null) throw new IllegalArgumentException("Select a product or material");
    }

    private Material validateMaterial(Long id, String branch) {
        Material material = materialRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("Select a valid product or material"));
        if (!material.getBranch().equals(branch)) throw new IllegalArgumentException("The material branch must match the order branch");
        return material;
    }
}

package com.example.server.service;

import java.util.List;
import java.util.Set;
import org.springframework.stereotype.Service;
import com.example.server.model.*;
import com.example.server.repository.*;

@Service
public class DeliveryInstallationService {
    private final LorryRepository lorries;
    private final DeliveryRepository deliveries;
    private final InstallationTeamRepository teams;
    private final InstallationRepository installations;
    private final OrderRepository orders;

    public DeliveryInstallationService(LorryRepository lorries, DeliveryRepository deliveries,
            InstallationTeamRepository teams, InstallationRepository installations, OrderRepository orders) {
        this.lorries = lorries;
        this.deliveries = deliveries;
        this.teams = teams;
        this.installations = installations;
        this.orders = orders;
    }

    public List<Lorry> lorries() {
        return lorries.findAll();
    }

    public List<Delivery> deliveries() {
        return deliveries.findAll();
    }

    public List<InstallationTeam> teams() {
        return teams.findAll();
    }

    public List<Installation> installations() {
        return installations.findAll();
    }

    public Lorry lorry(Long id) {
        return lorries.findById(id).orElseThrow(() -> new IllegalArgumentException("Lorry was not found"));
    }

    public Delivery delivery(Long id) {
        return deliveries.findById(id).orElseThrow(() -> new IllegalArgumentException("Delivery was not found"));
    }

    public InstallationTeam team(Long id) {
        return teams.findById(id).orElseThrow(() -> new IllegalArgumentException("Installation team was not found"));
    }

    public Installation installation(Long id) {
        return installations.findById(id).orElseThrow(() -> new IllegalArgumentException("Installation was not found"));
    }

    public Lorry saveLorry(Lorry request, Long id) {
        validateLorry(request);
        if (id == null ? lorries.existsByRegistrationNoIgnoreCase(request.getRegistrationNo().trim())
                : lorries.existsByRegistrationNoIgnoreCaseAndIdNot(request.getRegistrationNo().trim(), id))
            throw new IllegalArgumentException("Registration number already exists");
        Lorry item = id == null ? new Lorry() : lorry(id);
        item.setRegistrationNo(request.getRegistrationNo().trim());
        item.setLorryType(request.getLorryType().trim());
        item.setAvailabilityStatus(request.getAvailabilityStatus());
        item.setBranch(request.getBranch().trim());
        return lorries.save(item);
    }

    public InstallationTeam saveTeam(InstallationTeam request, Long id) {
        validateTeam(request);
        InstallationTeam item = id == null ? new InstallationTeam() : team(id);
        item.setTeamName(request.getTeamName().trim());
        item.setTeamLeader(request.getTeamLeader().trim());
        item.setContactNo(blank(request.getContactNo()));
        item.setAvailabilityStatus(request.getAvailabilityStatus());
        item.setBranch(request.getBranch().trim());
        return teams.save(item);
    }

    public Delivery saveDelivery(Delivery request, Long id) {
        validateDelivery(request);
        Order order = orders.findById(request.getOrderId())
                .orElseThrow(() -> new IllegalArgumentException("Order was not found"));
        Lorry lorry = lorry(request.getLorryId());
        if (!"Delivery".equals(order.getStatus()) && id == null)
            throw new IllegalArgumentException("Only orders ready for delivery can be scheduled");
        if (!order.getBranch().equals(request.getBranch()) || !lorry.getBranch().equals(request.getBranch()))
            throw new IllegalArgumentException("Order and lorry must belong to the delivery branch");
        if (id == null ? deliveries.existsByOrderIdAndIdNot(request.getOrderId(), -1L)
                : deliveries.existsByOrderIdAndIdNot(request.getOrderId(), id))
            throw new IllegalArgumentException("This order already has a delivery record");
        if (id == null
                ? deliveries.existsByLorryIdAndDeliveryDateAndTimeSlotAndIdNot(request.getLorryId(),
                        request.getDeliveryDate().trim(), request.getTimeSlot().trim(), -1L)
                : deliveries.existsByLorryIdAndDeliveryDateAndTimeSlotAndIdNot(request.getLorryId(),
                        request.getDeliveryDate().trim(), request.getTimeSlot().trim(), id))
            throw new IllegalArgumentException("This lorry is already booked for that date and time slot");
        Delivery item = id == null ? new Delivery() : delivery(id);
        item.setOrderId(request.getOrderId());
        item.setDeliveryDate(request.getDeliveryDate().trim());
        item.setTimeSlot(request.getTimeSlot().trim());
        item.setDeliveryLocation(request.getDeliveryLocation().trim());
        item.setLorryId(request.getLorryId());
        item.setStatus(request.getStatus());
        item.setNotes(blank(request.getNotes()));
        item.setFailureReason(blank(request.getFailureReason()));
        item.setBranch(request.getBranch().trim());
        Delivery saved = deliveries.save(item);
        if ("Delivered".equals(saved.getStatus())) {
            order.setStatus("Installation");
            orders.save(order);
        }
        return saved;
    }

    public Installation saveInstallation(Installation request, Long id) {
        validateInstallation(request);
        Delivery delivery = delivery(request.getDeliveryId());
        InstallationTeam team = team(request.getTeamId());
        if (!delivery.getBranch().equals(request.getBranch()) || !team.getBranch().equals(request.getBranch()))
            throw new IllegalArgumentException("Delivery and team must belong to the installation branch");
        if (!"Delivered".equals(delivery.getStatus()))
            throw new IllegalArgumentException("Installation can only be created after delivery is marked Delivered");
        if (id == null ? installations.existsByDeliveryIdAndIdNot(request.getDeliveryId(), -1L)
                : installations.existsByDeliveryIdAndIdNot(request.getDeliveryId(), id))
            throw new IllegalArgumentException("This delivery already has an installation record");
        Installation item = id == null ? new Installation() : installation(id);
        item.setDeliveryId(request.getDeliveryId());
        item.setTeamId(request.getTeamId());
        item.setInstallationDate(request.getInstallationDate().trim());
        item.setProgress(request.getProgress());
        item.setCompletionStatus(request.getCompletionStatus());
        item.setCustomerConfirmation(request.getCustomerConfirmation());
        item.setBranch(request.getBranch().trim());
        Installation saved = installations.save(item);
        if ("Completed".equals(saved.getCompletionStatus()) && "Confirmed".equals(saved.getCustomerConfirmation())) {
            Order order = orders.findById(delivery.getOrderId())
                    .orElseThrow(() -> new IllegalArgumentException("Order was not found"));
            order.setStatus("Completed");
            orders.save(order);
        }
        return saved;
    }

    public void deleteLorry(Long id) {
        lorries.delete(lorry(id));
    }

    public void deleteDelivery(Long id) {
        deliveries.delete(delivery(id));
    }

    public void deleteTeam(Long id) {
        teams.delete(team(id));
    }

    public void deleteInstallation(Long id) {
        installations.delete(installation(id));
    }

    private void validateLorry(Lorry r) {
        required(r.getRegistrationNo(), "Registration number");
        required(r.getLorryType(), "Lorry type");
        required(r.getBranch(), "Branch");
        choice(r.getAvailabilityStatus(), Set.of("Available", "Unavailable", "On delivery"), "availability status");
    }

    private void validateTeam(InstallationTeam r) {
        required(r.getTeamName(), "Team name");
        required(r.getTeamLeader(), "Team leader");
        required(r.getBranch(), "Branch");
        choice(r.getAvailabilityStatus(), Set.of("Available", "Unavailable", "Assigned"), "availability status");
    }

    private void validateDelivery(Delivery r) {
        if (r.getOrderId() == null || r.getLorryId() == null)
            throw new IllegalArgumentException("Order and lorry are required");
        required(r.getDeliveryDate(), "Delivery date");
        required(r.getTimeSlot(), "Time slot");
        required(r.getDeliveryLocation(), "Delivery location");
        required(r.getBranch(), "Branch");
        choice(r.getStatus(), Set.of("Scheduled", "Loaded", "In Transit", "Out for delivery", "Delivered", "Failed"),
                "delivery status");
        if ("Failed".equals(r.getStatus()))
            required(r.getFailureReason(), "Failure reason");
    }

    private void validateInstallation(Installation r) {
        if (r.getDeliveryId() == null || r.getTeamId() == null)
            throw new IllegalArgumentException("Delivery and installation team are required");
        required(r.getInstallationDate(), "Installation date");
        required(r.getBranch(), "Branch");
        if (r.getProgress() == null || r.getProgress() < 0 || r.getProgress() > 100)
            throw new IllegalArgumentException("Progress must be between 0 and 100");
        choice(r.getCompletionStatus(), Set.of("Pending", "In progress", "Completed"), "completion status");
        choice(r.getCustomerConfirmation(), Set.of("Pending", "Confirmed"), "customer confirmation");
    }

    private void required(String value, String field) {
        if (value == null || value.isBlank())
            throw new IllegalArgumentException(field + " is required");
    }

    private void choice(String value, Set<String> choices, String field) {
        if (!choices.contains(value))
            throw new IllegalArgumentException("Invalid " + field);
    }

    private String blank(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}

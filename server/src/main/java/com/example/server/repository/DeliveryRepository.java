package com.example.server.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.server.model.Delivery;

public interface DeliveryRepository extends JpaRepository<Delivery, Long> {
    boolean existsByOrderIdAndIdNot(Long orderId, Long id);

    boolean existsByLorryIdAndDeliveryDateAndTimeSlotAndIdNot(Long lorryId, String deliveryDate, String timeSlot,
            Long id);
}

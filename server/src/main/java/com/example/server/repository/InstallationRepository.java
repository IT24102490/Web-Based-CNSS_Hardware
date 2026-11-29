package com.example.server.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.example.server.model.Installation;

public interface InstallationRepository extends JpaRepository<Installation, Long> {
    boolean existsByDeliveryIdAndIdNot(Long deliveryId, Long id);
}

package com.example.server.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.server.model.SiteInspection;

public interface SiteInspectionRepository extends JpaRepository<SiteInspection, Long> {
    boolean existsByOrderId(Long orderId);
    Optional<SiteInspection> findByOrderId(Long orderId);
    List<SiteInspection> findByBranch(String branch);
    List<SiteInspection> findByMaterialIdAndStatus(Long materialId, String status);
}

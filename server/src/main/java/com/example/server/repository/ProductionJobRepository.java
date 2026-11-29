package com.example.server.repository;

import java.util.List;
import java.util.Optional;
import java.util.Collection;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.server.model.ProductionJob;

public interface ProductionJobRepository extends JpaRepository<ProductionJob, Long> {
    boolean existsByOrderId(Long orderId);
    Optional<com.example.server.model.ProductionJob> findByOrderId(Long orderId);
    List<ProductionJob> findByBranch(String branch);
    List<ProductionJob> findByStatusIn(Collection<String> statuses);
}

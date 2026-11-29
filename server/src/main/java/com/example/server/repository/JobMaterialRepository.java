package com.example.server.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.server.model.JobMaterial;

public interface JobMaterialRepository extends JpaRepository<JobMaterial, Long> {
    List<JobMaterial> findByJobId(Long jobId);
    boolean existsByJobIdAndMaterialId(Long jobId, Long materialId);
}
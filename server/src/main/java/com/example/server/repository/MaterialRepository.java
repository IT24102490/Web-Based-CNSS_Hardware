package com.example.server.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.server.model.Material;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface MaterialRepository extends JpaRepository<Material, Long> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select m from Material m where m.id = :id")
    java.util.Optional<Material> findByIdForUpdate(@Param("id") Long id);
    boolean existsByMaterialCodeIgnoreCase(String materialCode);
    boolean existsByMaterialCodeIgnoreCaseAndIdNot(String materialCode, Long id);
}

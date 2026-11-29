package com.example.server.repository;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.server.model.Quotation;
public interface QuotationRepository extends JpaRepository<Quotation, Long> {
	Optional<Quotation> findFirstByOrderIdAndStatus(Long orderId, String status);
	boolean existsByOrderIdAndIdNot(Long orderId, Long id);
	boolean existsByMaterialId(Long materialId);
}

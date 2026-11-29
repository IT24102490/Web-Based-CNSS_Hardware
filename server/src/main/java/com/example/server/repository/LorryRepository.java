package com.example.server.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.example.server.model.Lorry;

public interface LorryRepository extends JpaRepository<Lorry, Long> {
    boolean existsByRegistrationNoIgnoreCase(String registrationNo);

    boolean existsByRegistrationNoIgnoreCaseAndIdNot(String registrationNo, Long id);
}

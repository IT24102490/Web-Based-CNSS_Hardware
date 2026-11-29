package com.example.server.repository;

import com.example.server.model.Customer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface CustomerRepository extends JpaRepository<Customer, Long> {
    List<Customer> findByActiveTrue();
    List<Customer> findByActiveFalse();
    List<Customer> findByBranchAndActiveTrue(String branch);
}

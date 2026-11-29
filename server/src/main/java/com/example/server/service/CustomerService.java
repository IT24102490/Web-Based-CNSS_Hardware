package com.example.server.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.example.server.model.Customer;
import com.example.server.repository.CustomerRepository;
import com.example.server.repository.OrderRepository;

@Service
public class CustomerService {
    private final CustomerRepository customerRepository;
    private final OrderRepository orderRepository;

    public CustomerService(CustomerRepository customerRepository, OrderRepository orderRepository) {
        this.customerRepository = customerRepository;
        this.orderRepository = orderRepository;
    }

    public List<Customer> getCustomers() {
        return customerRepository.findByActiveTrue().stream()
                .peek(customer -> customer.setOrderCount(orderRepository.countByCustomerId(customer.getId()))).toList();
    }

    public List<Customer> getArchivedCustomers() {
        return customerRepository.findByActiveFalse().stream()
                .peek(customer -> customer.setOrderCount(orderRepository.countByCustomerId(customer.getId()))).toList();
    }

    public Customer createCustomer(Customer customer) {
        validate(customer);
        customer.setName(customer.getName().trim());
        customer.setPhone(customer.getPhone().trim());
        customer.setActive(true);
        return customerRepository.save(customer);
    }

    public Customer getCustomer(Long id) {
        return customerRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Customer was not found"));
    }

    public Customer updateCustomer(Long id, Customer request) {
        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Customer was not found"));
        validate(request);
        customer.setName(request.getName().trim());
        customer.setPhone(request.getPhone().trim());
        customer.setEmail(request.getEmail());
        customer.setAddress(request.getAddress());
        customer.setBranch(request.getBranch());
        return customerRepository.save(customer);
    }

    public void archiveCustomer(Long id) {
        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Customer was not found"));
        customer.setActive(false);
        customerRepository.save(customer);
    }

    public long orderCount(Long customerId) {
        return orderRepository.countByCustomerId(customerId);
    }

    private void validate(Customer customer) {
        if (customer.getName() == null || customer.getName().isBlank()) {
            throw new IllegalArgumentException("Customer name is required");
        }
        if (customer.getPhone() == null || customer.getPhone().isBlank()) {
            throw new IllegalArgumentException("Phone number is required");
        }
        String phone = customer.getPhone().trim();
        if (!phone.matches("[0-9+() .-]+") || phone.replaceAll("[^0-9]", "").length() > 10
                || phone.replaceAll("[^0-9]", "").isEmpty()) {
            throw new IllegalArgumentException("Phone number must contain no more than 10 digits");
        }
        if (customer.getBranch() == null || customer.getBranch().isBlank()) {
            throw new IllegalArgumentException("Branch is required");
        }
    }
}

package com.example.server.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.example.server.model.Customer;
import com.example.server.service.CustomerService;
import com.example.server.service.CurrentUserService;
import com.example.server.model.User;
import jakarta.servlet.http.HttpSession;

@RestController
@RequestMapping("/api/customers")
public class CustomerController {
    private final CustomerService customerService;
    private final CurrentUserService currentUserService;

    public CustomerController(CustomerService customerService, CurrentUserService currentUserService) {
        this.customerService = customerService;
        this.currentUserService = currentUserService;
    }

    @GetMapping
    public List<Customer> getCustomers(HttpSession session) {
        User user = currentUserService.requireUser(session);
        return customerService.getCustomers().stream().filter(customer ->
                currentUserService.canAccessBranch(user, customer.getBranch())).toList();
    }

    @GetMapping("/archived")
    public List<Customer> getArchivedCustomers(HttpSession session) {
        User user = currentUserService.requireUser(session);
        currentUserService.requireRole(user, "ADMIN", "ORDER_MANAGER");
        return customerService.getArchivedCustomers().stream().filter(customer ->
                currentUserService.canAccessBranch(user, customer.getBranch())).toList();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Customer createCustomer(@RequestBody Customer customer, HttpSession session) {
        User user = currentUserService.requireUser(session);
        currentUserService.requireRole(user, "ADMIN", "ORDER_MANAGER");
        currentUserService.requireBranch(user, customer.getBranch());
        return customerService.createCustomer(customer);
    }

    @PutMapping("/{id}")
    public Customer updateCustomer(@PathVariable Long id, @RequestBody Customer customer, HttpSession session) {
        User user = currentUserService.requireUser(session);
        currentUserService.requireRole(user, "ADMIN", "ORDER_MANAGER");
        currentUserService.requireBranch(user, customerService.getCustomer(id).getBranch());
        currentUserService.requireBranch(user, customer.getBranch());
        return customerService.updateCustomer(id, customer);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void archiveCustomer(@PathVariable Long id, HttpSession session) {
        User user = currentUserService.requireUser(session);
        currentUserService.requireRole(user, "ADMIN", "ORDER_MANAGER");
        currentUserService.requireBranch(user, customerService.getCustomer(id).getBranch());
        customerService.archiveCustomer(id);
    }
}

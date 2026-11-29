package com.example.server.controller;

import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.example.server.model.Order;
import com.example.server.service.OrderService;
import com.example.server.service.CurrentUserService;
import com.example.server.model.User;
import jakarta.servlet.http.HttpSession;

@RestController
@RequestMapping("/api/orders")
public class OrderController {
    private final OrderService orderService;
    private final CurrentUserService currentUserService;

    public OrderController(OrderService orderService, CurrentUserService currentUserService) {
        this.orderService = orderService;
        this.currentUserService = currentUserService;
    }

    @GetMapping
    public List<Order> getOrders(HttpSession session) {
        User user = currentUserService.requireUser(session);
        return orderService.getOrders().stream().filter(order ->
                currentUserService.canAccessBranch(user, order.getBranch())).toList();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Order createOrder(@RequestBody Order order, HttpSession session) {
        User user = currentUserService.requireUser(session);
        currentUserService.requireRole(user, "ADMIN", "ORDER_MANAGER");
        currentUserService.requireBranch(user, order.getBranch());
        return orderService.createOrder(order);
    }

    @PutMapping("/{id}")
    public Order updateOrder(@PathVariable Long id, @RequestBody Order order, HttpSession session) {
        User user = currentUserService.requireUser(session);
        currentUserService.requireRole(user, "ADMIN", "ORDER_MANAGER");
        currentUserService.requireBranch(user, orderService.getOrder(id).getBranch());
        currentUserService.requireBranch(user, order.getBranch());
        return orderService.updateOrder(id, order);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteOrder(@PathVariable Long id, HttpSession session) {
        User user = currentUserService.requireUser(session);
        Order order = orderService.getOrder(id);
        currentUserService.requireBranch(user, order.getBranch());
        if (!"ADMIN".equals(user.getRole()) && !("ORDER_MANAGER".equals(user.getRole()) && "Quotation".equals(order.getStatus()))) {
            throw new org.springframework.web.server.ResponseStatusException(HttpStatus.FORBIDDEN, "Only quotation-stage orders can be deleted by an order manager");
        }
        orderService.deleteOrder(id);
    }

    @PutMapping("/{id}/status")
    public Order transitionOrder(@PathVariable Long id, @RequestBody Map<String, String> request, HttpSession session) {
        User user = currentUserService.requireUser(session);
        Order order = orderService.getOrder(id);
        currentUserService.requireBranch(user, order.getBranch());
        String nextStatus = request.get("status");
        if (!canTransition(user.getRole(), order.getStatus(), nextStatus)) {
            throw new org.springframework.web.server.ResponseStatusException(HttpStatus.FORBIDDEN, "Your role cannot move this order to that stage");
        }
        return orderService.transitionOrder(id, nextStatus);
    }

    private boolean canTransition(String role, String currentStatus, String nextStatus) {
        if ("ADMIN".equals(role)) return true;
        return ("SITE_INSPECTOR".equals(role) && "Quotation".equals(currentStatus) && "Inspection".equals(nextStatus))
                || ("SITE_INSPECTOR".equals(role) && "Inspection".equals(currentStatus) && "Fabrication".equals(nextStatus))
                || ("PRODUCTION_STAFF".equals(role) && "Fabrication".equals(currentStatus) && "Delivery".equals(nextStatus))
                || ("DELIVERY_INSTALLATION_STAFF".equals(role) && "Delivery".equals(currentStatus) && "Installation".equals(nextStatus))
                || ("DELIVERY_INSTALLATION_STAFF".equals(role) && "Installation".equals(currentStatus) && "Completed".equals(nextStatus));
    }
}

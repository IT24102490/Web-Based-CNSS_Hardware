package com.example.server.controller;

import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.example.server.model.JobMaterial;
import com.example.server.model.ProductionJob;
import com.example.server.model.ProductionOrderOption;
import com.example.server.model.User;
import com.example.server.service.CurrentUserService;
import com.example.server.service.ProductionService;

import jakarta.servlet.http.HttpSession;

@RestController
@RequestMapping("/api/production-jobs")
public class ProductionController {
    private final ProductionService service;
    private final CurrentUserService current;

    public ProductionController(ProductionService service, CurrentUserService current) { this.service = service; this.current = current; }
    private User user(HttpSession session) { User user = current.requireUser(session); current.requireRole(user, "ADMIN", "PRODUCTION_STAFF"); return user; }
    private void branch(User user, String branch) { current.requireBranch(user, branch); }

    @GetMapping
    public List<ProductionJob> jobs(HttpSession session) { User user = user(session); return service.jobs().stream().filter(job -> "All branches".equals(user.getBranch()) || user.getBranch().equals(job.getBranch())).toList(); }

    @GetMapping("/eligible-orders")
    public List<ProductionOrderOption> eligibleOrders(HttpSession session) {
        User user = user(session);
        return service.eligibleOrders().stream().filter(order -> "All branches".equals(user.getBranch()) || user.getBranch().equals(order.branch())).toList();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ProductionJob create(@RequestBody ProductionJob request, HttpSession session) { User user = user(session); branch(user, request.getBranch()); return service.saveJob(request, null); }

    @PutMapping("/{id}")
    public ProductionJob update(@PathVariable Long id, @RequestBody ProductionJob request, HttpSession session) { User user = user(session); branch(user, service.job(id).getBranch()); branch(user, request.getBranch()); return service.saveJob(request, id); }

    @GetMapping("/{id}/materials")
    public List<JobMaterial> materials(@PathVariable Long id, HttpSession session) { User user = user(session); branch(user, service.job(id).getBranch()); return service.materials(id); }

    @PostMapping("/{id}/materials")
    @ResponseStatus(HttpStatus.CREATED)
    public JobMaterial addMaterial(@PathVariable Long id, @RequestBody JobMaterial request, HttpSession session) { User user = user(session); branch(user, service.job(id).getBranch()); return service.allocate(id, request); }

    @PutMapping("/materials/{materialId}")
    public JobMaterial updateMaterial(@PathVariable Long materialId, @RequestBody JobMaterial request, HttpSession session) { user(session); return service.updateAllocation(materialId, request); }

    @PostMapping("/{id}/quality")
    public ProductionJob quality(@PathVariable Long id, @RequestBody Map<String, String> request, HttpSession session) { User user = user(session); branch(user, service.job(id).getBranch()); return service.quality(id, request.get("result"), request.get("remarks"), request.get("inspector")); }
}

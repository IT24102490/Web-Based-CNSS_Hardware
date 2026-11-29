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

import com.example.server.model.Material;
import com.example.server.model.User;
import com.example.server.service.CurrentUserService;
import com.example.server.service.MaterialService;

import jakarta.servlet.http.HttpSession;

@RestController
@RequestMapping("/api/materials")
public class MaterialController {
    private final MaterialService materialService;
    private final CurrentUserService currentUserService;

    public MaterialController(MaterialService materialService, CurrentUserService currentUserService) {
        this.materialService = materialService;
        this.currentUserService = currentUserService;
    }

    @GetMapping
    public List<Material> getMaterials(HttpSession session) {
        User user = currentUserService.requireUser(session);
        currentUserService.requireRole(user, "ADMIN", "PRODUCTION_STAFF", "SITE_INSPECTOR", "ORDER_MANAGER");
        return materialService.getMaterials().stream()
                .filter(material -> currentUserService.canAccessBranch(user, material.getBranch()))
                .toList();
    }

    @GetMapping("/next-id")
    public Map<String, String> getNextMaterialId(HttpSession session) {
        User user = currentUserService.requireUser(session);
        currentUserService.requireRole(user, "ADMIN", "PRODUCTION_STAFF");
        return Map.of("materialCode", materialService.nextMaterialCode());
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Material createMaterial(@RequestBody Material material, HttpSession session) {
        User user = currentUserService.requireUser(session);
        currentUserService.requireRole(user, "ADMIN", "PRODUCTION_STAFF");
        currentUserService.requireBranch(user, material.getBranch());
        return materialService.createMaterial(material);
    }

    @PutMapping("/{id}")
    public Material updateMaterial(@PathVariable Long id, @RequestBody Material material, HttpSession session) {
        User user = currentUserService.requireUser(session);
        currentUserService.requireRole(user, "ADMIN", "PRODUCTION_STAFF");
        currentUserService.requireBranch(user, materialService.getMaterial(id).getBranch());
        currentUserService.requireBranch(user, material.getBranch());
        return materialService.updateMaterial(id, material);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteMaterial(@PathVariable Long id, HttpSession session) {
        User user = currentUserService.requireUser(session);
        currentUserService.requireRole(user, "ADMIN", "PRODUCTION_STAFF");
        Material material = materialService.getMaterial(id);
        currentUserService.requireBranch(user, material.getBranch());
        materialService.deleteMaterial(id);
    }
}

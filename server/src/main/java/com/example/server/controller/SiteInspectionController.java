package com.example.server.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.example.server.model.SiteInspection;
import com.example.server.model.User;
import com.example.server.service.CurrentUserService;
import com.example.server.service.SiteInspectionService;

import jakarta.servlet.http.HttpSession;

@RestController
@RequestMapping("/api/site-inspections")
public class SiteInspectionController {
    private final SiteInspectionService service;
    private final CurrentUserService current;

    public SiteInspectionController(SiteInspectionService service, CurrentUserService current) { this.service = service; this.current = current; }
    private User user(HttpSession session) { User user = current.requireUser(session); current.requireRole(user, "ADMIN", "SITE_INSPECTOR"); return user; }
    private void branch(User user, String branch) { current.requireBranch(user, branch); }

    @GetMapping
    public List<SiteInspection> all(HttpSession session) { User user = user(session); return service.all().stream().filter(item -> current.canAccessBranch(user, item.getBranch())).toList(); }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public SiteInspection create(@RequestBody SiteInspection request, HttpSession session) { User user = user(session); branch(user, request.getBranch()); return service.save(request, null); }

    @PutMapping("/{id}")
    public SiteInspection update(@PathVariable Long id, @RequestBody SiteInspection request, HttpSession session) { User user = user(session); branch(user, service.get(id).getBranch()); branch(user, request.getBranch()); return service.save(request, id); }
}

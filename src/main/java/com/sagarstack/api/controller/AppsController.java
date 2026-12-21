package com.sagarstack.api.controller;

import com.sagarstack.api.model.Models.AppItemEntity;
import com.sagarstack.api.repository.Repositories.AppItemRepo;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/apps")
@PreAuthorize("hasRole('ADMIN')")
public class AppsController {

    private final AppItemRepo appRepo;

    public AppsController(AppItemRepo appRepo) {
        this.appRepo = appRepo;
    }

    @GetMapping
    public List<AppItemEntity> getAll() {
        return appRepo.findAll();
    }

    @PostMapping
    public ResponseEntity<AppItemEntity> create(@RequestBody AppItemEntity app) {
        return ResponseEntity.status(HttpStatus.CREATED).body(appRepo.save(app));
    }
}

package com.sagarstack.api.controller;

import com.sagarstack.api.model.Models.*;
import com.sagarstack.api.repository.Repositories.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/events")
public class EventsController {

    private final EventRepo eventRepo;
    private final EventRegistrationRepo regRepo;

    public EventsController(EventRepo eventRepo, EventRegistrationRepo regRepo) {
        this.eventRepo = eventRepo;
        this.regRepo = regRepo;
    }

    @GetMapping
    public List<EventEntity> getAll() {
        return eventRepo.findAll();
    }

    @PostMapping("/{id}/register")
    public ResponseEntity<?> register(@PathVariable UUID id, Authentication auth) {
        if (!eventRepo.existsById(id)) return ResponseEntity.notFound().build();
        UUID userId = UUID.fromString(auth.getName());
        if (regRepo.existsByEventIdAndUserId(id, userId)) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("message", "Already registered."));
        }
        var r = new EventRegistrationEntity();
        r.eventId = id;
        r.userId = userId;
        return ResponseEntity.status(HttpStatus.CREATED).body(regRepo.save(r));
    }
}

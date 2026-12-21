package com.sagarstack.api.controller;

import com.sagarstack.api.model.Models.*;
import com.sagarstack.api.repository.Repositories.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/memberships")
public class MembershipController {

    public record SubscribeReq(UUID planId, boolean yearly) {}

    private final MembershipPlanRepo planRepo;
    private final UserMembershipRepo userMemRepo;

    public MembershipController(MembershipPlanRepo planRepo, UserMembershipRepo userMemRepo) {
        this.planRepo = planRepo;
        this.userMemRepo = userMemRepo;
    }

    @GetMapping("/plans")
    public List<MembershipPlanEntity> getPlans() {
        return planRepo.findAll();
    }

    @PostMapping("/subscribe")
    public ResponseEntity<UserMembershipEntity> subscribe(@RequestBody SubscribeReq req, Authentication auth) {
        var m = new UserMembershipEntity();
        m.userId = UUID.fromString(auth.getName());
        m.planId = req.planId();
        m.expiresAt = Instant.now().plus(req.yearly() ? 365 : 30, ChronoUnit.DAYS);
        return ResponseEntity.status(HttpStatus.CREATED).body(userMemRepo.save(m));
    }
}

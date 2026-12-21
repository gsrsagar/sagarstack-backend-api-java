package com.sagarstack.api.controller;

import com.sagarstack.api.model.Models.*;
import com.sagarstack.api.repository.Repositories.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/mentorship")
public class MentorshipController {

    public record BookReq(UUID mentorId, Instant slotStart, Instant slotEnd) {}

    private final MentorProfileRepo mentorRepo;
    private final MentorshipBookingRepo bookingRepo;

    public MentorshipController(MentorProfileRepo mentorRepo, MentorshipBookingRepo bookingRepo) {
        this.mentorRepo = mentorRepo;
        this.bookingRepo = bookingRepo;
    }

    @GetMapping("/mentors")
    public List<MentorProfileEntity> getMentors() {
        return mentorRepo.findAll();
    }

    @PostMapping("/bookings")
    public ResponseEntity<MentorshipBookingEntity> book(@RequestBody BookReq req, Authentication auth) {
        var b = new MentorshipBookingEntity();
        b.mentorId = req.mentorId();
        b.studentId = UUID.fromString(auth.getName());
        b.slotStart = req.slotStart();
        b.slotEnd = req.slotEnd();
        b.meetingUrl = "https://meet.sagarstack.local/" + UUID.randomUUID();
        return ResponseEntity.status(HttpStatus.CREATED).body(bookingRepo.save(b));
    }
}

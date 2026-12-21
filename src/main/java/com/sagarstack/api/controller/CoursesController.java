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
@RequestMapping("/api/v1/courses")
public class CoursesController {

    private final CourseRepo courseRepo;
    private final EnrollmentRepo enrollmentRepo;

    public CoursesController(CourseRepo courseRepo, EnrollmentRepo enrollmentRepo) {
        this.courseRepo = courseRepo;
        this.enrollmentRepo = enrollmentRepo;
    }

    @GetMapping
    public List<CourseEntity> getAll() {
        return courseRepo.findAll();
    }

    @PostMapping
    public ResponseEntity<CourseEntity> create(@RequestBody CourseEntity course) {
        return ResponseEntity.status(HttpStatus.CREATED).body(courseRepo.save(course));
    }

    @PostMapping("/{id}/enroll")
    public ResponseEntity<?> enroll(@PathVariable UUID id, Authentication auth) {
        if (!courseRepo.existsById(id)) return ResponseEntity.notFound().build();
        UUID userId = UUID.fromString(auth.getName());
        if (enrollmentRepo.existsByUserIdAndCourseId(userId, id)) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("message", "Already enrolled."));
        }
        var e = new EnrollmentEntity();
        e.userId = userId;
        e.courseId = id;
        return ResponseEntity.status(HttpStatus.CREATED).body(enrollmentRepo.save(e));
    }
}

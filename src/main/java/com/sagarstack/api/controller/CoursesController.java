package com.sagarstack.api.controller;

import com.sagarstack.api.model.Models.*;
import com.sagarstack.api.repository.Repositories.*;
import com.sagarstack.api.service.CourseService;
import com.sagarstack.api.service.CourseService.CourseDetail;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/courses")
@Tag(name = "Courses", description = "Course browsing, full curriculum details, and student enrollment")
public class CoursesController {

    private final CourseRepo courseRepo;
    private final EnrollmentRepo enrollmentRepo;
    private final CourseService courseService;

    public CoursesController(CourseRepo courseRepo, EnrollmentRepo enrollmentRepo, CourseService courseService) {
        this.courseRepo = courseRepo;
        this.enrollmentRepo = enrollmentRepo;
        this.courseService = courseService;
    }

    @GetMapping
    @Operation(summary = "List all courses")
    public List<CourseEntity> getAll() {
        return courseService.getAllCourses();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get full course details including subjects, modules, topics, and links")
    public ResponseEntity<CourseDetail> getById(@PathVariable UUID id) {
        return courseService.getCourseDetail(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/my")
    @Operation(summary = "Get courses assigned/enrolled for the currently logged-in user")
    public List<CourseDetail> getMyCourses(Authentication auth) {
        UUID userId = UUID.fromString(auth.getName());
        return courseService.getCoursesForUser(userId);
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Create a course (Admin only)")
    public ResponseEntity<CourseEntity> create(@RequestBody CourseEntity course) {
        return ResponseEntity.status(HttpStatus.CREATED).body(courseService.createCourse(course));
    }

    @PostMapping("/{id}/enroll")
    @Operation(summary = "Enroll the current user in a course")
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

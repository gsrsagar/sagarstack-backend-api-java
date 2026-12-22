package com.sagarstack.api.controller;

import com.sagarstack.api.dto.CourseDtos.*;
import com.sagarstack.api.model.Models.EnrollmentEntity;
import com.sagarstack.api.repository.Repositories.CourseRepo;
import com.sagarstack.api.repository.Repositories.EnrollmentRepo;
import com.sagarstack.api.service.CourseService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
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
@Tag(name = "Courses", description = "Course -> Subject -> Module -> Topic & Links hierarchy, enrollment, and admin management")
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
    @Operation(summary = "List all courses (public)")
    public List<CourseDto> getAll() {
        return courseService.getAllCourses();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get course by ID with full hierarchy (public)")
    public ResponseEntity<CourseDto> getById(@PathVariable UUID id) {
        return courseService.getCourseById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/my")
    @SecurityRequirement(name = "BearerAuth")
    @Operation(summary = "Get courses assigned to or enrolled by the logged-in user")
    public List<CourseDto> getMyCourses(Authentication auth) {
        UUID userId = UUID.fromString(auth.getName());
        return courseService.getMyCourses(userId);
    }

    @PostMapping("/{id}/enroll")
    @SecurityRequirement(name = "BearerAuth")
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

    @PatchMapping("/modules/{moduleId}/status")
    @SecurityRequirement(name = "BearerAuth")
    @Operation(summary = "Update module status (COMPLETED=green, NOT_COMPLETED=yellow, RESERVED=orange)")
    public ResponseEntity<CourseModuleDto> updateModuleStatus(
            @PathVariable UUID moduleId,
            @RequestBody UpdateModuleStatusRequest req) {
        return courseService.updateModuleStatus(moduleId, req)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'MENTOR')")
    @SecurityRequirement(name = "BearerAuth")
    @Operation(summary = "Create a course (Admin or Mentor)")
    public ResponseEntity<CourseDto> createCourse(@RequestBody CreateCourseRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(courseService.createCourse(req));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @SecurityRequirement(name = "BearerAuth")
    @Operation(summary = "Update a course (Admin only)")
    public ResponseEntity<CourseDto> updateCourse(@PathVariable UUID id, @RequestBody UpdateCourseRequest req) {
        return courseService.updateCourse(id, req)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @SecurityRequirement(name = "BearerAuth")
    @Operation(summary = "Delete a course (Admin only)")
    public ResponseEntity<?> deleteCourse(@PathVariable UUID id) {
        return courseService.deleteCourse(id)
                ? ResponseEntity.noContent().build()
                : ResponseEntity.notFound().build();
    }

    @PostMapping("/{courseId}/subjects")
    @PreAuthorize("hasRole('ADMIN')")
    @SecurityRequirement(name = "BearerAuth")
    @Operation(summary = "Add a subject to a course (Admin only)")
    public ResponseEntity<SubjectDto> addSubject(@PathVariable UUID courseId, @RequestBody CreateSubjectRequest req) {
        return courseService.addSubject(courseId, req)
                .map(s -> ResponseEntity.status(HttpStatus.CREATED).body(s))
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/subjects/{subjectId}")
    @PreAuthorize("hasRole('ADMIN')")
    @SecurityRequirement(name = "BearerAuth")
    @Operation(summary = "Delete a subject (Admin only)")
    public ResponseEntity<?> deleteSubject(@PathVariable UUID subjectId) {
        return courseService.deleteSubject(subjectId)
                ? ResponseEntity.noContent().build()
                : ResponseEntity.notFound().build();
    }

    @PostMapping("/subjects/{subjectId}/modules")
    @PreAuthorize("hasRole('ADMIN')")
    @SecurityRequirement(name = "BearerAuth")
    @Operation(summary = "Add a module under a subject (Admin only)")
    public ResponseEntity<CourseModuleDto> addModule(@PathVariable UUID subjectId, @RequestBody CreateModuleRequest req) {
        return courseService.addModule(subjectId, req)
                .map(m -> ResponseEntity.status(HttpStatus.CREATED).body(m))
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/modules/{moduleId}")
    @PreAuthorize("hasRole('ADMIN')")
    @SecurityRequirement(name = "BearerAuth")
    @Operation(summary = "Delete a module (Admin only)")
    public ResponseEntity<?> deleteModule(@PathVariable UUID moduleId) {
        return courseService.deleteModule(moduleId)
                ? ResponseEntity.noContent().build()
                : ResponseEntity.notFound().build();
    }

    @PostMapping("/modules/{moduleId}/topics")
    @PreAuthorize("hasRole('ADMIN')")
    @SecurityRequirement(name = "BearerAuth")
    @Operation(summary = "Add a topic to a module (Admin only)")
    public ResponseEntity<ModuleTopicDto> addTopic(@PathVariable UUID moduleId, @RequestBody CreateTopicRequest req) {
        return courseService.addTopic(moduleId, req)
                .map(t -> ResponseEntity.status(HttpStatus.CREATED).body(t))
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/topics/{topicId}")
    @PreAuthorize("hasRole('ADMIN')")
    @SecurityRequirement(name = "BearerAuth")
    @Operation(summary = "Delete a topic (Admin only)")
    public ResponseEntity<?> deleteTopic(@PathVariable UUID topicId) {
        return courseService.deleteTopic(topicId)
                ? ResponseEntity.noContent().build()
                : ResponseEntity.notFound().build();
    }

    @PutMapping("/modules/{moduleId}/topics/reorder")
    @PreAuthorize("hasRole('ADMIN')")
    @SecurityRequirement(name = "BearerAuth")
    @Operation(summary = "Reorder topic indexes in a module (Admin only)")
    public ResponseEntity<List<ModuleTopicDto>> reorderTopics(
            @PathVariable UUID moduleId,
            @RequestBody ReorderTopicsRequest req) {
        return courseService.reorderTopics(moduleId, req)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping("/modules/{moduleId}/links")
    @PreAuthorize("hasRole('ADMIN')")
    @SecurityRequirement(name = "BearerAuth")
    @Operation(summary = "Add a YouTube or GitHub link to a module (Admin only)")
    public ResponseEntity<ModuleLinkDto> addLink(@PathVariable UUID moduleId, @RequestBody CreateModuleLinkRequest req) {
        return courseService.addLink(moduleId, req)
                .map(l -> ResponseEntity.status(HttpStatus.CREATED).body(l))
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/links/{linkId}")
    @PreAuthorize("hasRole('ADMIN')")
    @SecurityRequirement(name = "BearerAuth")
    @Operation(summary = "Delete a module link (Admin only)")
    public ResponseEntity<?> deleteLink(@PathVariable UUID linkId) {
        return courseService.deleteLink(linkId)
                ? ResponseEntity.noContent().build()
                : ResponseEntity.notFound().build();
    }

    @PostMapping("/{courseId}/assign")
    @PreAuthorize("hasRole('ADMIN')")
    @SecurityRequirement(name = "BearerAuth")
    @Operation(summary = "Assign a course to a student (Admin only)")
    public ResponseEntity<?> assignCourse(@PathVariable UUID courseId, @RequestBody AssignCourseRequest req) {
        String result = courseService.assignCourse(courseId, req.studentId());
        return switch (result) {
            case "COURSE_NOT_FOUND", "USER_NOT_FOUND" ->
                    ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("message", result));
            case "ALREADY_ENROLLED" ->
                    ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("message", "Student already assigned to this course."));
            default ->
                    ResponseEntity.status(HttpStatus.CREATED).body(Map.of("message", "Course assigned to student."));
        };
    }

    @DeleteMapping("/{courseId}/assign/{studentId}")
    @PreAuthorize("hasRole('ADMIN')")
    @SecurityRequirement(name = "BearerAuth")
    @Operation(summary = "Unassign a course from a student (Admin only)")
    public ResponseEntity<?> unassignCourse(@PathVariable UUID courseId, @PathVariable UUID studentId) {
        return courseService.unassignCourse(courseId, studentId)
                ? ResponseEntity.noContent().build()
                : ResponseEntity.notFound().build();
    }
}

package com.sagarstack.api.controller;

import com.sagarstack.api.model.Models.*;
import com.sagarstack.api.service.CourseService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/admin/courses")
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "Admin Courses", description = "Admin management for courses, subjects, modules, topics, and student assignments")
public class AdminCoursesController {

    private final CourseService courseService;

    public AdminCoursesController(CourseService courseService) {
        this.courseService = courseService;
    }

    public record AssignCourseReq(UUID userId) {}
    public record ReorderTopicsReq(List<UUID> topicIds) {}

    @PostMapping
    @Operation(summary = "Create a new course")
    public ResponseEntity<CourseEntity> createCourse(@RequestBody CourseEntity course) {
        return ResponseEntity.status(HttpStatus.CREATED).body(courseService.createCourse(course));
    }

    @DeleteMapping("/{courseId}")
    @Operation(summary = "Delete a course and all its subjects, modules, and topics")
    public ResponseEntity<?> deleteCourse(@PathVariable UUID courseId) {
        return courseService.deleteCourse(courseId)
                ? ResponseEntity.noContent().build()
                : ResponseEntity.notFound().build();
    }

    @PostMapping("/{courseId}/subjects")
    @Operation(summary = "Add a subject to a course")
    public ResponseEntity<SubjectEntity> addSubject(@PathVariable UUID courseId, @RequestBody SubjectEntity subject) {
        return courseService.addSubject(courseId, subject)
                .map(s -> ResponseEntity.status(HttpStatus.CREATED).body(s))
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/subjects/{subjectId}")
    @Operation(summary = "Delete a subject and its modules/topics")
    public ResponseEntity<?> deleteSubject(@PathVariable UUID subjectId) {
        return courseService.deleteSubject(subjectId)
                ? ResponseEntity.noContent().build()
                : ResponseEntity.notFound().build();
    }

    @PostMapping("/{courseId}/modules")
    @Operation(summary = "Add a module to a course (optionally under a subjectId)")
    public ResponseEntity<ModuleEntity> addModule(@PathVariable UUID courseId, @RequestBody ModuleEntity module) {
        return courseService.addModule(courseId, module)
                .map(m -> ResponseEntity.status(HttpStatus.CREATED).body(m))
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/modules/{moduleId}")
    @Operation(summary = "Update a module (status, level, youtubeLinks, githubLinks, etc.)")
    public ResponseEntity<ModuleEntity> updateModule(@PathVariable UUID moduleId, @RequestBody ModuleEntity module) {
        return courseService.updateModule(moduleId, module)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/modules/{moduleId}")
    @Operation(summary = "Delete a module and its topics")
    public ResponseEntity<?> deleteModule(@PathVariable UUID moduleId) {
        return courseService.deleteModule(moduleId)
                ? ResponseEntity.noContent().build()
                : ResponseEntity.notFound().build();
    }

    @PostMapping("/modules/{moduleId}/topics")
    @Operation(summary = "Add a topic to a module")
    public ResponseEntity<TopicEntity> addTopic(@PathVariable UUID moduleId, @RequestBody TopicEntity topic) {
        return courseService.addTopic(moduleId, topic)
                .map(t -> ResponseEntity.status(HttpStatus.CREATED).body(t))
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/topics/{topicId}")
    @Operation(summary = "Delete a topic")
    public ResponseEntity<?> deleteTopic(@PathVariable UUID topicId) {
        return courseService.deleteTopic(topicId)
                ? ResponseEntity.noContent().build()
                : ResponseEntity.notFound().build();
    }

    @PutMapping("/modules/{moduleId}/topics/reorder")
    @Operation(summary = "Reorder topics in a module by providing ordered topicIds")
    public ResponseEntity<List<TopicEntity>> reorderTopics(
            @PathVariable UUID moduleId,
            @RequestBody ReorderTopicsReq req) {
        return courseService.reorderTopics(moduleId, req.topicIds())
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping("/{courseId}/assign")
    @Operation(summary = "Assign a course to a student")
    public ResponseEntity<?> assignCourse(@PathVariable UUID courseId, @RequestBody AssignCourseReq req) {
        String result = courseService.assignCourseToStudent(courseId, req.userId());
        return switch (result) {
            case "COURSE_NOT_FOUND", "USER_NOT_FOUND" ->
                    ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("message", result));
            case "ALREADY_ENROLLED" ->
                    ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("message", "Student already assigned to this course."));
            default ->
                    ResponseEntity.status(HttpStatus.CREATED).body(Map.of("message", "Course assigned to student."));
        };
    }
}

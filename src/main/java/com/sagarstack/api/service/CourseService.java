package com.sagarstack.api.service;

import com.sagarstack.api.model.Models.*;
import com.sagarstack.api.repository.Repositories.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
public class CourseService {

    private final CourseRepo courseRepo;
    private final SubjectRepo subjectRepo;
    private final ModuleRepo moduleRepo;
    private final TopicRepo topicRepo;
    private final EnrollmentRepo enrollmentRepo;
    private final UserRepo userRepo;

    public CourseService(
            CourseRepo courseRepo,
            SubjectRepo subjectRepo,
            ModuleRepo moduleRepo,
            TopicRepo topicRepo,
            EnrollmentRepo enrollmentRepo,
            UserRepo userRepo) {
        this.courseRepo = courseRepo;
        this.subjectRepo = subjectRepo;
        this.moduleRepo = moduleRepo;
        this.topicRepo = topicRepo;
        this.enrollmentRepo = enrollmentRepo;
        this.userRepo = userRepo;
    }

    public record ModuleDetail(
            UUID id,
            UUID courseId,
            UUID subjectId,
            String title,
            String description,
            int orderIndex,
            String status,
            String statusColor,
            String level,
            List<String> youtubeLinks,
            List<String> githubLinks,
            List<TopicEntity> topics
    ) {}

    public record SubjectDetail(
            UUID id,
            UUID courseId,
            String title,
            String description,
            int orderIndex,
            List<ModuleDetail> modules
    ) {}

    public record CourseDetail(
            CourseEntity course,
            List<SubjectDetail> subjects,
            List<ModuleDetail> unassignedModules
    ) {}

    public List<CourseEntity> getAllCourses() {
        return courseRepo.findAll();
    }

    public Optional<CourseDetail> getCourseDetail(UUID courseId) {
        return courseRepo.findById(courseId).map(this::buildCourseDetail);
    }

    public List<CourseDetail> getCoursesForUser(UUID userId) {
        List<EnrollmentEntity> enrollments = enrollmentRepo.findByUserId(userId);
        List<CourseDetail> result = new ArrayList<>();
        for (EnrollmentEntity e : enrollments) {
            courseRepo.findById(e.courseId).ifPresent(c -> result.add(buildCourseDetail(c)));
        }
        return result;
    }

    private CourseDetail buildCourseDetail(CourseEntity course) {
        List<SubjectEntity> subjects = subjectRepo.findByCourseIdOrderByOrderIndexAsc(course.id);
        List<ModuleEntity> allModules = moduleRepo.findByCourseIdOrderByOrderIndexAsc(course.id);

        Map<UUID, List<ModuleDetail>> modulesBySubject = new HashMap<>();
        List<ModuleDetail> unassignedModules = new ArrayList<>();

        for (ModuleEntity m : allModules) {
            List<TopicEntity> topics = topicRepo.findByModuleIdOrderByOrderIndexAsc(m.id);
            ModuleDetail md = new ModuleDetail(
                    m.id, m.courseId, m.subjectId, m.title, m.description,
                    m.orderIndex, m.status, m.getStatusColor(), m.level,
                    m.youtubeLinks, m.githubLinks, topics
            );
            if (m.subjectId != null) {
                modulesBySubject.computeIfAbsent(m.subjectId, k -> new ArrayList<>()).add(md);
            } else {
                unassignedModules.add(md);
            }
        }

        List<SubjectDetail> subjectDetails = subjects.stream()
                .map(s -> new SubjectDetail(
                        s.id, s.courseId, s.title, s.description, s.orderIndex,
                        modulesBySubject.getOrDefault(s.id, List.of())
                ))
                .toList();

        return new CourseDetail(course, subjectDetails, unassignedModules);
    }

    public CourseEntity createCourse(CourseEntity course) {
        return courseRepo.save(course);
    }

    @Transactional
    public boolean deleteCourse(UUID courseId) {
        if (!courseRepo.existsById(courseId)) return false;
        List<ModuleEntity> modules = moduleRepo.findByCourseIdOrderByOrderIndexAsc(courseId);
        for (ModuleEntity m : modules) {
            topicRepo.deleteByModuleId(m.id);
        }
        moduleRepo.deleteByCourseId(courseId);
        subjectRepo.deleteByCourseId(courseId);
        courseRepo.deleteById(courseId);
        return true;
    }

    public Optional<SubjectEntity> addSubject(UUID courseId, SubjectEntity subject) {
        if (!courseRepo.existsById(courseId)) return Optional.empty();
        subject.courseId = courseId;
        return Optional.of(subjectRepo.save(subject));
    }

    @Transactional
    public boolean deleteSubject(UUID subjectId) {
        if (!subjectRepo.existsById(subjectId)) return false;
        List<ModuleEntity> modules = moduleRepo.findBySubjectIdOrderByOrderIndexAsc(subjectId);
        for (ModuleEntity m : modules) {
            topicRepo.deleteByModuleId(m.id);
        }
        moduleRepo.deleteBySubjectId(subjectId);
        subjectRepo.deleteById(subjectId);
        return true;
    }

    public Optional<ModuleEntity> addModule(UUID courseId, ModuleEntity module) {
        if (!courseRepo.existsById(courseId)) return Optional.empty();
        module.courseId = courseId;
        return Optional.of(moduleRepo.save(module));
    }

    public Optional<ModuleEntity> updateModule(UUID moduleId, ModuleEntity updated) {
        return moduleRepo.findById(moduleId).map(existing -> {
            if (updated.title != null) existing.title = updated.title;
            if (updated.description != null) existing.description = updated.description;
            if (updated.status != null) existing.status = updated.status;
            if (updated.level != null) existing.level = updated.level;
            if (updated.subjectId != null) existing.subjectId = updated.subjectId;
            existing.orderIndex = updated.orderIndex;
            if (updated.youtubeLinks != null) existing.youtubeLinks = updated.youtubeLinks;
            if (updated.githubLinks != null) existing.githubLinks = updated.githubLinks;
            return moduleRepo.save(existing);
        });
    }

    @Transactional
    public boolean deleteModule(UUID moduleId) {
        if (!moduleRepo.existsById(moduleId)) return false;
        topicRepo.deleteByModuleId(moduleId);
        moduleRepo.deleteById(moduleId);
        return true;
    }

    public Optional<TopicEntity> addTopic(UUID moduleId, TopicEntity topic) {
        if (!moduleRepo.existsById(moduleId)) return Optional.empty();
        topic.moduleId = moduleId;
        return Optional.of(topicRepo.save(topic));
    }

    public boolean deleteTopic(UUID topicId) {
        if (!topicRepo.existsById(topicId)) return false;
        topicRepo.deleteById(topicId);
        return true;
    }

    @Transactional
    public Optional<List<TopicEntity>> reorderTopics(UUID moduleId, List<UUID> orderedTopicIds) {
        if (!moduleRepo.existsById(moduleId)) return Optional.empty();
        List<TopicEntity> topics = topicRepo.findByModuleIdOrderByOrderIndexAsc(moduleId);
        Map<UUID, TopicEntity> byId = new HashMap<>();
        for (TopicEntity t : topics) byId.put(t.id, t);

        for (int i = 0; i < orderedTopicIds.size(); i++) {
            TopicEntity t = byId.get(orderedTopicIds.get(i));
            if (t != null) {
                t.orderIndex = i;
                topicRepo.save(t);
            }
        }
        return Optional.of(topicRepo.findByModuleIdOrderByOrderIndexAsc(moduleId));
    }

    public String assignCourseToStudent(UUID courseId, UUID userId) {
        if (!courseRepo.existsById(courseId)) return "COURSE_NOT_FOUND";
        if (!userRepo.existsById(userId)) return "USER_NOT_FOUND";
        if (enrollmentRepo.existsByUserIdAndCourseId(userId, courseId)) return "ALREADY_ENROLLED";
        EnrollmentEntity e = new EnrollmentEntity();
        e.courseId = courseId;
        e.userId = userId;
        enrollmentRepo.save(e);
        return "ASSIGNED";
    }
}

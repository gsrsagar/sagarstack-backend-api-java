package com.sagarstack.api.service;

import com.sagarstack.api.dto.CourseDtos.*;
import com.sagarstack.api.model.Models.*;
import com.sagarstack.api.repository.Repositories.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.*;

@Service
public class CourseService {

    private final CourseRepo courseRepo;
    private final SubjectRepo subjectRepo;
    private final CourseModuleRepo moduleRepo;
    private final ModuleTopicRepo topicRepo;
    private final ModuleLinkRepo linkRepo;
    private final EnrollmentRepo enrollmentRepo;
    private final UserRepo userRepo;

    public CourseService(
            CourseRepo courseRepo,
            SubjectRepo subjectRepo,
            CourseModuleRepo moduleRepo,
            ModuleTopicRepo topicRepo,
            ModuleLinkRepo linkRepo,
            EnrollmentRepo enrollmentRepo,
            UserRepo userRepo) {
        this.courseRepo = courseRepo;
        this.subjectRepo = subjectRepo;
        this.moduleRepo = moduleRepo;
        this.topicRepo = topicRepo;
        this.linkRepo = linkRepo;
        this.enrollmentRepo = enrollmentRepo;
        this.userRepo = userRepo;
    }

    @Transactional(readOnly = true)
    public List<CourseDto> getAllCourses() {
        return courseRepo.findAll().stream().map(this::toCourseDto).toList();
    }

    @Transactional(readOnly = true)
    public Optional<CourseDto> getCourseById(UUID id) {
        return courseRepo.findById(id).map(this::toCourseDto);
    }

    @Transactional(readOnly = true)
    public List<CourseDto> getMyCourses(UUID userId) {
        List<EnrollmentEntity> enrollments = enrollmentRepo.findByUserId(userId);
        List<CourseDto> result = new ArrayList<>();
        for (EnrollmentEntity e : enrollments) {
            courseRepo.findById(e.courseId).ifPresent(c -> result.add(toCourseDto(c)));
        }
        return result;
    }

    @Transactional
    public CourseDto createCourse(CreateCourseRequest req) {
        CourseEntity c = new CourseEntity();
        c.title = req.title();
        c.slug = req.slug();
        c.description = req.description();
        c.price = req.price() != null ? req.price() : BigDecimal.ZERO;
        c.status = req.status() != null ? req.status() : "PUBLISHED";
        c.level = req.level() != null ? req.level() : CourseLevel.FRESHER;
        c.instructorId = req.instructorId();
        return toCourseDto(courseRepo.save(c));
    }

    @Transactional
    public Optional<CourseDto> updateCourse(UUID id, UpdateCourseRequest req) {
        return courseRepo.findById(id).map(c -> {
            if (req.title() != null) c.title = req.title();
            if (req.slug() != null) c.slug = req.slug();
            if (req.description() != null) c.description = req.description();
            if (req.price() != null) c.price = req.price();
            if (req.status() != null) c.status = req.status();
            if (req.level() != null) c.level = req.level();
            if (req.instructorId() != null) c.instructorId = req.instructorId();
            return toCourseDto(courseRepo.save(c));
        });
    }

    @Transactional
    public boolean deleteCourse(UUID id) {
        if (!courseRepo.existsById(id)) return false;
        courseRepo.deleteById(id);
        return true;
    }

    @Transactional
    public Optional<SubjectDto> addSubject(UUID courseId, CreateSubjectRequest req) {
        return courseRepo.findById(courseId).map(course -> {
            SubjectEntity s = new SubjectEntity();
            s.course = course;
            s.title = req.title();
            s.description = req.description();
            s.sortOrder = req.sortOrder() != null ? req.sortOrder() : 0;
            return toSubjectDto(subjectRepo.save(s));
        });
    }

    @Transactional
    public boolean deleteSubject(UUID subjectId) {
        if (!subjectRepo.existsById(subjectId)) return false;
        subjectRepo.deleteById(subjectId);
        return true;
    }

    @Transactional
    public Optional<CourseModuleDto> addModule(UUID subjectId, CreateModuleRequest req) {
        return subjectRepo.findById(subjectId).map(subject -> {
            CourseModuleEntity m = new CourseModuleEntity();
            m.subject = subject;
            m.title = req.title();
            m.description = req.description();
            m.sortOrder = req.sortOrder() != null ? req.sortOrder() : 0;
            m.status = req.status() != null ? req.status() : ModuleStatus.NOT_COMPLETED;
            m.level = req.level() != null ? req.level() : CourseLevel.FRESHER;
            return toModuleDto(moduleRepo.save(m));
        });
    }

    @Transactional
    public boolean deleteModule(UUID moduleId) {
        if (!moduleRepo.existsById(moduleId)) return false;
        moduleRepo.deleteById(moduleId);
        return true;
    }

    @Transactional
    public Optional<CourseModuleDto> updateModuleStatus(UUID moduleId, UpdateModuleStatusRequest req) {
        return moduleRepo.findById(moduleId).map(m -> {
            if (req.status() != null) {
                m.status = req.status();
            }
            return toModuleDto(moduleRepo.save(m));
        });
    }

    @Transactional
    public Optional<ModuleTopicDto> addTopic(UUID moduleId, CreateTopicRequest req) {
        return moduleRepo.findById(moduleId).map(module -> {
            ModuleTopicEntity t = new ModuleTopicEntity();
            t.module = module;
            t.title = req.title();
            t.description = req.description();
            t.sortOrder = req.sortOrder() != null ? req.sortOrder() : 0;
            return toTopicDto(topicRepo.save(t));
        });
    }

    @Transactional
    public boolean deleteTopic(UUID topicId) {
        if (!topicRepo.existsById(topicId)) return false;
        topicRepo.deleteById(topicId);
        return true;
    }

    @Transactional
    public Optional<List<ModuleTopicDto>> reorderTopics(UUID moduleId, ReorderTopicsRequest req) {
        if (!moduleRepo.existsById(moduleId)) return Optional.empty();
        List<ModuleTopicEntity> topics = topicRepo.findByModuleIdOrderBySortOrderAsc(moduleId);
        Map<UUID, ModuleTopicEntity> byId = new HashMap<>();
        for (ModuleTopicEntity t : topics) byId.put(t.id, t);

        if (req.topics() != null) {
            for (TopicOrderItem item : req.topics()) {
                ModuleTopicEntity t = byId.get(item.topicId());
                if (t != null) {
                    t.sortOrder = item.sortOrder();
                    topicRepo.save(t);
                }
            }
        }
        return Optional.of(topicRepo.findByModuleIdOrderBySortOrderAsc(moduleId).stream().map(this::toTopicDto).toList());
    }

    @Transactional
    public Optional<ModuleLinkDto> addLink(UUID moduleId, CreateModuleLinkRequest req) {
        return moduleRepo.findById(moduleId).map(module -> {
            ModuleLinkEntity l = new ModuleLinkEntity();
            l.module = module;
            l.type = req.type();
            l.title = req.title();
            l.url = req.url();
            l.sortOrder = req.sortOrder() != null ? req.sortOrder() : 0;
            return toLinkDto(linkRepo.save(l));
        });
    }

    @Transactional
    public boolean deleteLink(UUID linkId) {
        if (!linkRepo.existsById(linkId)) return false;
        linkRepo.deleteById(linkId);
        return true;
    }

    @Transactional
    public String assignCourse(UUID courseId, UUID studentId) {
        if (!courseRepo.existsById(courseId)) return "COURSE_NOT_FOUND";
        if (!userRepo.existsById(studentId)) return "USER_NOT_FOUND";
        if (enrollmentRepo.existsByUserIdAndCourseId(studentId, courseId)) return "ALREADY_ENROLLED";
        EnrollmentEntity e = new EnrollmentEntity();
        e.courseId = courseId;
        e.userId = studentId;
        enrollmentRepo.save(e);
        return "ASSIGNED";
    }

    @Transactional
    public boolean unassignCourse(UUID courseId, UUID studentId) {
        return enrollmentRepo.findByUserIdAndCourseId(studentId, courseId)
                .map(e -> {
                    enrollmentRepo.delete(e);
                    return true;
                })
                .orElse(false);
    }

    private CourseDto toCourseDto(CourseEntity c) {
        List<SubjectDto> subjectDtos = subjectRepo.findByCourseIdOrderBySortOrderAsc(c.id)
                .stream().map(this::toSubjectDto).toList();
        return new CourseDto(c.id, c.title, c.slug, c.description, c.price, c.status, c.level, c.instructorId, subjectDtos);
    }

    private SubjectDto toSubjectDto(SubjectEntity s) {
        List<CourseModuleDto> moduleDtos = moduleRepo.findBySubjectIdOrderBySortOrderAsc(s.id)
                .stream().map(this::toModuleDto).toList();
        return new SubjectDto(s.id, s.title, s.description, s.sortOrder, moduleDtos);
    }

    private CourseModuleDto toModuleDto(CourseModuleEntity m) {
        List<ModuleTopicDto> topicDtos = topicRepo.findByModuleIdOrderBySortOrderAsc(m.id)
                .stream().map(this::toTopicDto).toList();
        List<ModuleLinkEntity> links = linkRepo.findByModuleIdOrderBySortOrderAsc(m.id);
        List<ModuleLinkDto> youtubeLinks = links.stream()
                .filter(l -> l.type == ModuleLinkType.YOUTUBE)
                .map(this::toLinkDto)
                .toList();
        List<ModuleLinkDto> githubLinks = links.stream()
                .filter(l -> l.type == ModuleLinkType.GITHUB)
                .map(this::toLinkDto)
                .toList();
        return new CourseModuleDto(
                m.id, m.title, m.description, m.sortOrder, m.status,
                CourseModuleDto.computeStatusColor(m.status), m.level,
                topicDtos, youtubeLinks, githubLinks
        );
    }

    private ModuleTopicDto toTopicDto(ModuleTopicEntity t) {
        return new ModuleTopicDto(t.id, t.title, t.description, t.sortOrder);
    }

    private ModuleLinkDto toLinkDto(ModuleLinkEntity l) {
        return new ModuleLinkDto(l.id, l.type, l.title, l.url, l.sortOrder);
    }
}

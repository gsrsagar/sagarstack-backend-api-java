package com.sagarstack.api.repository;

import com.sagarstack.api.model.Models.*;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class Repositories {
    public interface UserRepo extends JpaRepository<UserEntity, UUID> {
        Optional<UserEntity> findByEmail(String email);
        Optional<UserEntity> findByRefreshToken(String refreshToken);
        boolean existsByEmail(String email);
    }
    public interface CourseRepo extends JpaRepository<CourseEntity, UUID> {}
    public interface SubjectRepo extends JpaRepository<SubjectEntity, UUID> {
        List<SubjectEntity> findByCourseIdOrderByOrderIndexAsc(UUID courseId);
        void deleteByCourseId(UUID courseId);
    }
    public interface ModuleRepo extends JpaRepository<ModuleEntity, UUID> {
        List<ModuleEntity> findByCourseIdOrderByOrderIndexAsc(UUID courseId);
        List<ModuleEntity> findBySubjectIdOrderByOrderIndexAsc(UUID subjectId);
        void deleteByCourseId(UUID courseId);
        void deleteBySubjectId(UUID subjectId);
    }
    public interface TopicRepo extends JpaRepository<TopicEntity, UUID> {
        List<TopicEntity> findByModuleIdOrderByOrderIndexAsc(UUID moduleId);
        void deleteByModuleId(UUID moduleId);
    }
    public interface EnrollmentRepo extends JpaRepository<EnrollmentEntity, UUID> {
        boolean existsByUserIdAndCourseId(UUID userId, UUID courseId);
        List<EnrollmentEntity> findByUserId(UUID userId);
    }
    public interface MentorProfileRepo extends JpaRepository<MentorProfileEntity, UUID> {}
    public interface MentorshipBookingRepo extends JpaRepository<MentorshipBookingEntity, UUID> {}
    public interface MembershipPlanRepo extends JpaRepository<MembershipPlanEntity, UUID> {}
    public interface UserMembershipRepo extends JpaRepository<UserMembershipEntity, UUID> {}
    public interface AppItemRepo extends JpaRepository<AppItemEntity, UUID> {}
    public interface EventRepo extends JpaRepository<EventEntity, UUID> {}
    public interface EventRegistrationRepo extends JpaRepository<EventRegistrationEntity, UUID> {
        boolean existsByEventIdAndUserId(UUID eventId, UUID userId);
    }
    public interface CorePageRepo extends JpaRepository<CorePageEntity, UUID> {
        Optional<CorePageEntity> findBySlug(String slug);
    }
    public interface NavigationLinkRepo extends JpaRepository<NavigationLinkEntity, UUID> {}
    public interface ContactInquiryRepo extends JpaRepository<ContactInquiryEntity, UUID> {}
}

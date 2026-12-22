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
        List<SubjectEntity> findByCourseIdOrderBySortOrderAsc(UUID courseId);
    }
    public interface CourseModuleRepo extends JpaRepository<CourseModuleEntity, UUID> {
        List<CourseModuleEntity> findBySubjectIdOrderBySortOrderAsc(UUID subjectId);
    }
    public interface ModuleTopicRepo extends JpaRepository<ModuleTopicEntity, UUID> {
        List<ModuleTopicEntity> findByModuleIdOrderBySortOrderAsc(UUID moduleId);
    }
    public interface ModuleLinkRepo extends JpaRepository<ModuleLinkEntity, UUID> {
        List<ModuleLinkEntity> findByModuleIdOrderBySortOrderAsc(UUID moduleId);
    }
    public interface EnrollmentRepo extends JpaRepository<EnrollmentEntity, UUID> {
        boolean existsByUserIdAndCourseId(UUID userId, UUID courseId);
        List<EnrollmentEntity> findByUserId(UUID userId);
        Optional<EnrollmentEntity> findByUserIdAndCourseId(UUID userId, UUID courseId);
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

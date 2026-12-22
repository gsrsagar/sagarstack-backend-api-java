package com.sagarstack.api.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class Models {

    public enum CourseLevel { FRESHER, EXPERIENCED }
    public enum ModuleStatus { NOT_COMPLETED, RESERVED, COMPLETED }
    public enum ModuleLinkType { YOUTUBE, GITHUB }

    @Entity @Table(name = "users")
    public static class UserEntity {
        @Id @GeneratedValue(strategy = GenerationType.UUID) public UUID id;
        @Column(unique = true, nullable = false) public String email;
        @Column(nullable = false) public String passwordHash;
        @Column(nullable = false) public String fullName;
        public String role = "STUDENT";
        public boolean isActive = true;
        @Column(length = 512) public String refreshToken;
        public Instant refreshTokenExpiry;
        public Instant createdAt = Instant.now();
    }

    @Entity @Table(name = "courses")
    public static class CourseEntity {
        @Id @GeneratedValue(strategy = GenerationType.UUID) public UUID id;
        @Column(nullable = false) public String title;
        @Column(unique = true, nullable = false) public String slug;
        public String description;
        public BigDecimal price = BigDecimal.ZERO;
        public String status = "PUBLISHED";
        @Enumerated(EnumType.STRING) public CourseLevel level = CourseLevel.FRESHER;
        public UUID instructorId;

        @OneToMany(mappedBy = "course", cascade = CascadeType.ALL, orphanRemoval = true)
        @OrderBy("sortOrder ASC")
        public List<SubjectEntity> subjects = new ArrayList<>();
    }

    @Entity @Table(name = "subjects")
    public static class SubjectEntity {
        @Id @GeneratedValue(strategy = GenerationType.UUID) public UUID id;

        @ManyToOne(fetch = FetchType.LAZY)
        @JoinColumn(name = "course_id", nullable = false)
        public CourseEntity course;

        @Column(nullable = false) public String title;
        public String description;
        public int sortOrder = 0;

        @OneToMany(mappedBy = "subject", cascade = CascadeType.ALL, orphanRemoval = true)
        @OrderBy("sortOrder ASC")
        public List<CourseModuleEntity> modules = new ArrayList<>();
    }

    @Entity @Table(name = "course_modules")
    public static class CourseModuleEntity {
        @Id @GeneratedValue(strategy = GenerationType.UUID) public UUID id;

        @ManyToOne(fetch = FetchType.LAZY)
        @JoinColumn(name = "subject_id", nullable = false)
        public SubjectEntity subject;

        @Column(nullable = false) public String title;
        public String description;
        public int sortOrder = 0;
        @Enumerated(EnumType.STRING) public ModuleStatus status = ModuleStatus.NOT_COMPLETED;
        @Enumerated(EnumType.STRING) public CourseLevel level = CourseLevel.FRESHER;

        @OneToMany(mappedBy = "module", cascade = CascadeType.ALL, orphanRemoval = true)
        @OrderBy("sortOrder ASC")
        public List<ModuleTopicEntity> topics = new ArrayList<>();

        @OneToMany(mappedBy = "module", cascade = CascadeType.ALL, orphanRemoval = true)
        @OrderBy("sortOrder ASC")
        public List<ModuleLinkEntity> links = new ArrayList<>();
    }

    @Entity @Table(name = "module_topics")
    public static class ModuleTopicEntity {
        @Id @GeneratedValue(strategy = GenerationType.UUID) public UUID id;

        @ManyToOne(fetch = FetchType.LAZY)
        @JoinColumn(name = "module_id", nullable = false)
        public CourseModuleEntity module;

        @Column(nullable = false) public String title;
        public String description;
        public int sortOrder = 0;
    }

    @Entity @Table(name = "module_links")
    public static class ModuleLinkEntity {
        @Id @GeneratedValue(strategy = GenerationType.UUID) public UUID id;

        @ManyToOne(fetch = FetchType.LAZY)
        @JoinColumn(name = "module_id", nullable = false)
        public CourseModuleEntity module;

        @Enumerated(EnumType.STRING)
        @Column(nullable = false)
        public ModuleLinkType type;

        public String title;
        @Column(nullable = false, length = 512) public String url;
        public int sortOrder = 0;
    }

    @Entity @Table(name = "enrollments")
    public static class EnrollmentEntity {
        @Id @GeneratedValue(strategy = GenerationType.UUID) public UUID id;
        public UUID userId;
        public UUID courseId;
        public int progressPct = 0;
        public Instant enrolledAt = Instant.now();
    }

    @Entity @Table(name = "mentor_profiles")
    public static class MentorProfileEntity {
        @Id @GeneratedValue(strategy = GenerationType.UUID) public UUID id;
        @Column(unique = true) public UUID userId;
        public String bio;
        public String skills;
        public BigDecimal hourlyRate = BigDecimal.ZERO;
    }

    @Entity @Table(name = "mentorship_bookings")
    public static class MentorshipBookingEntity {
        @Id @GeneratedValue(strategy = GenerationType.UUID) public UUID id;
        public UUID mentorId;
        public UUID studentId;
        public Instant slotStart;
        public Instant slotEnd;
        public String status = "CONFIRMED";
        public String meetingUrl;
    }

    @Entity @Table(name = "membership_plans")
    public static class MembershipPlanEntity {
        @Id @GeneratedValue(strategy = GenerationType.UUID) public UUID id;
        @Column(unique = true, nullable = false) public String name;
        public BigDecimal monthlyPrice = BigDecimal.ZERO;
        public BigDecimal yearlyPrice = BigDecimal.ZERO;
        public String features;
    }

    @Entity @Table(name = "user_memberships")
    public static class UserMembershipEntity {
        @Id @GeneratedValue(strategy = GenerationType.UUID) public UUID id;
        public UUID userId;
        public UUID planId;
        public String status = "ACTIVE";
        public Instant expiresAt;
    }

    @Entity @Table(name = "apps")
    public static class AppItemEntity {
        @Id @GeneratedValue(strategy = GenerationType.UUID) public UUID id;
        @Column(nullable = false) public String name;
        @Column(unique = true, nullable = false) public String slug;
        public String description;
        public String version = "1.0.0";
        public String downloadUrl;
    }

    @Entity @Table(name = "events")
    public static class EventEntity {
        @Id @GeneratedValue(strategy = GenerationType.UUID) public UUID id;
        @Column(nullable = false) public String title;
        public String type = "WEBINAR";
        public Instant startsAt;
        public int capacity = 100;
        public String locationOrUrl;
    }

    @Entity @Table(name = "event_registrations")
    public static class EventRegistrationEntity {
        @Id @GeneratedValue(strategy = GenerationType.UUID) public UUID id;
        public UUID eventId;
        public UUID userId;
        public Instant registeredAt = Instant.now();
    }

    @Entity @Table(name = "core_pages")
    public static class CorePageEntity {
        @Id @GeneratedValue(strategy = GenerationType.UUID) public UUID id;
        @Column(unique = true, nullable = false) public String slug;
        @Column(nullable = false) public String title;
        @Column(columnDefinition = "TEXT") public String contentJson = "{}";
        public Instant updatedAt = Instant.now();
    }

    @Entity @Table(name = "navigation_links")
    public static class NavigationLinkEntity {
        @Id @GeneratedValue(strategy = GenerationType.UUID) public UUID id;
        public String placement = "HEADER";
        public String label;
        public String url;
        public int sortOrder = 0;
    }

    @Entity @Table(name = "contact_inquiries")
    public static class ContactInquiryEntity {
        @Id @GeneratedValue(strategy = GenerationType.UUID) public UUID id;
        public String name;
        public String email;
        public String subject;
        @Column(columnDefinition = "TEXT") public String message;
        public String status = "NEW";
        public Instant createdAt = Instant.now();
    }
}

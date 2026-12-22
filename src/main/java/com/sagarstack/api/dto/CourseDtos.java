package com.sagarstack.api.dto;

import com.sagarstack.api.model.Models.*;
import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public class CourseDtos {

    public record ModuleLinkDto(
            UUID id,
            ModuleLinkType type,
            String title,
            String url,
            int sortOrder
    ) {}

    public record ModuleTopicDto(
            UUID id,
            String title,
            String description,
            int sortOrder
    ) {}

    public record CourseModuleDto(
            UUID id,
            String title,
            String description,
            int sortOrder,
            ModuleStatus status,
            String statusColor,
            CourseLevel level,
            List<ModuleTopicDto> topics,
            List<ModuleLinkDto> youtubeLinks,
            List<ModuleLinkDto> githubLinks
    ) {
        public static String computeStatusColor(ModuleStatus status) {
            if (status == null) return "yellow";
            return switch (status) {
                case COMPLETED -> "green";
                case NOT_COMPLETED -> "yellow";
                case RESERVED -> "orange";
            };
        }
    }

    public record SubjectDto(
            UUID id,
            String title,
            String description,
            int sortOrder,
            List<CourseModuleDto> modules
    ) {}

    public record CourseDto(
            UUID id,
            String title,
            String slug,
            String description,
            BigDecimal price,
            String status,
            CourseLevel level,
            UUID instructorId,
            List<SubjectDto> subjects
    ) {}

    public record CreateCourseRequest(
            String title,
            String slug,
            String description,
            BigDecimal price,
            String status,
            CourseLevel level,
            UUID instructorId
    ) {}

    public record UpdateCourseRequest(
            String title,
            String slug,
            String description,
            BigDecimal price,
            String status,
            CourseLevel level,
            UUID instructorId
    ) {}

    public record CreateSubjectRequest(
            String title,
            String description,
            Integer sortOrder
    ) {}

    public record CreateModuleRequest(
            String title,
            String description,
            Integer sortOrder,
            ModuleStatus status,
            CourseLevel level
    ) {}

    public record UpdateModuleStatusRequest(
            ModuleStatus status
    ) {}

    public record CreateTopicRequest(
            String title,
            String description,
            Integer sortOrder
    ) {}

    public record TopicOrderItem(
            UUID topicId,
            int sortOrder
    ) {}

    public record ReorderTopicsRequest(
            List<TopicOrderItem> topics
    ) {}

    public record CreateModuleLinkRequest(
            ModuleLinkType type,
            String title,
            String url,
            Integer sortOrder
    ) {}

    public record AssignCourseRequest(
            UUID studentId
    ) {}
}

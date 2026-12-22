package com.sagarstack.api;

import com.sagarstack.api.model.Models.*;
import com.sagarstack.api.repository.Repositories.*;
import com.sagarstack.api.security.JwtService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.UUID;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class CourseManagementTests {

    @Autowired MockMvc mockMvc;
    @Autowired UserRepo userRepo;
    @Autowired PasswordEncoder passwordEncoder;
    @Autowired JwtService jwtService;

    @Test
    void adminAndStudentCourseWorkflow() throws Exception {
        UserEntity admin = new UserEntity();
        admin.email = "admin_" + UUID.randomUUID() + "@sagarstack.com";
        admin.passwordHash = passwordEncoder.encode("pass123");
        admin.fullName = "Admin User";
        admin.role = "ADMIN";
        admin = userRepo.save(admin);

        UserEntity student = new UserEntity();
        student.email = "student_" + UUID.randomUUID() + "@sagarstack.com";
        student.passwordHash = passwordEncoder.encode("pass123");
        student.fullName = "Student User";
        student.role = "STUDENT";
        student = userRepo.save(student);

        String adminToken = jwtService.generateAccessToken(admin);
        String studentToken = jwtService.generateAccessToken(student);

        // Student cannot access admin endpoints
        mockMvc.perform(post("/api/v1/admin/courses")
                        .header("Authorization", "Bearer " + studentToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Unauthorized\",\"slug\":\"unauth-" + UUID.randomUUID() + "\"}"))
                .andExpect(status().isForbidden());

        // Admin creates course
        String courseRes = mockMvc.perform(post("/api/v1/admin/courses")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Java Full Stack\",\"slug\":\"java-fs-" + UUID.randomUUID() + "\",\"level\":\"FRESHER\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.level").value("FRESHER"))
                .andReturn().getResponse().getContentAsString();

        String courseId = com.fasterxml.jackson.databind.json.JsonMapper.builder().build()
                .readTree(courseRes).get("id").asText();

        // Admin adds subject "Core Java"
        String subjectRes = mockMvc.perform(post("/api/v1/admin/courses/" + courseId + "/subjects")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Core Java\",\"orderIndex\":0}"))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();

        String subjectId = com.fasterxml.jackson.databind.json.JsonMapper.builder().build()
                .readTree(subjectRes).get("id").asText();

        // Admin adds module with YouTube & GitHub links, NOT_COMPLETED (yellow)
        String moduleRes = mockMvc.perform(post("/api/v1/admin/courses/" + courseId + "/modules")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"subjectId\":\"" + subjectId + "\",\"title\":\"OOPs\",\"status\":\"NOT_COMPLETED\",\"level\":\"FRESHER\",\"youtubeLinks\":[\"https://youtu.be/1\"],\"githubLinks\":[\"https://github.com/gsrsagar/repo1\"]}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.statusColor").value("yellow"))
                .andReturn().getResponse().getContentAsString();

        String moduleId = com.fasterxml.jackson.databind.json.JsonMapper.builder().build()
                .readTree(moduleRes).get("id").asText();

        // Admin updates module status to COMPLETED (green)
        mockMvc.perform(put("/api/v1/admin/courses/modules/" + moduleId)
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"COMPLETED\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.statusColor").value("green"));

        // Admin adds 2 topics and reorders them
        String t1Res = mockMvc.perform(post("/api/v1/admin/courses/modules/" + moduleId + "/topics")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Classes\",\"orderIndex\":0}"))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        String t1Id = com.fasterxml.jackson.databind.json.JsonMapper.builder().build().readTree(t1Res).get("id").asText();

        String t2Res = mockMvc.perform(post("/api/v1/admin/courses/modules/" + moduleId + "/topics")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Interfaces\",\"orderIndex\":1}"))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        String t2Id = com.fasterxml.jackson.databind.json.JsonMapper.builder().build().readTree(t2Res).get("id").asText();

        mockMvc.perform(put("/api/v1/admin/courses/modules/" + moduleId + "/topics/reorder")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"topicIds\":[\"" + t2Id + "\",\"" + t1Id + "\"]}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(t2Id))
                .andExpect(jsonPath("$[0].orderIndex").value(0));

        // Admin assigns course to student
        mockMvc.perform(post("/api/v1/admin/courses/" + courseId + "/assign")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"userId\":\"" + student.id + "\"}"))
                .andExpect(status().isCreated());

        // Student views their assigned courses
        mockMvc.perform(get("/api/v1/courses/my")
                        .header("Authorization", "Bearer " + studentToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].subjects[0].title").value("Core Java"))
                .andExpect(jsonPath("$[0].subjects[0].modules[0].statusColor").value("green"))
                .andExpect(jsonPath("$[0].subjects[0].modules[0].youtubeLinks[0]").value("https://youtu.be/1"))
                .andExpect(jsonPath("$[0].subjects[0].modules[0].topics[0].title").value("Interfaces"));
    }
}

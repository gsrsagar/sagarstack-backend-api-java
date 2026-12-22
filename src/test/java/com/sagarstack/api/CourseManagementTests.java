package com.sagarstack.api;

import com.fasterxml.jackson.databind.json.JsonMapper;
import com.sagarstack.api.model.Models.UserEntity;
import com.sagarstack.api.repository.Repositories.UserRepo;
import com.sagarstack.api.security.JwtService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(properties = {
        "spring.datasource.url=jdbc:h2:mem:coursetest;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.H2Dialect",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
class CourseManagementTests {

    @Autowired MockMvc mockMvc;
    @Autowired UserRepo userRepo;
    @Autowired PasswordEncoder passwordEncoder;
    @Autowired JwtService jwtService;

    @Test
    void fullCourseHierarchyAndRoleAccessWorkflow() throws Exception {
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
        JsonMapper mapper = JsonMapper.builder().build();

        // Public GET /api/v1/courses works anonymously
        mockMvc.perform(get("/api/v1/courses"))
                .andExpect(status().isOk());

        // Student cannot create course
        mockMvc.perform(post("/api/v1/courses")
                        .header("Authorization", "Bearer " + studentToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Unauthorized\",\"slug\":\"unauth-" + UUID.randomUUID() + "\"}"))
                .andExpect(status().isForbidden());

        // Admin creates course
        String courseRes = mockMvc.perform(post("/api/v1/courses")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Java Full Stack\",\"slug\":\"java-fs-" + UUID.randomUUID() + "\",\"level\":\"FRESHER\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.level").value("FRESHER"))
                .andReturn().getResponse().getContentAsString();
        String courseId = mapper.readTree(courseRes).get("id").asText();

        // Public GET /api/v1/courses/{id} works anonymously
        mockMvc.perform(get("/api/v1/courses/" + courseId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Java Full Stack"));

        // Admin adds subject "Core Java"
        String subjectRes = mockMvc.perform(post("/api/v1/courses/" + courseId + "/subjects")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Core Java\",\"sortOrder\":0}"))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        String subjectId = mapper.readTree(subjectRes).get("id").asText();

        // Admin adds module under subject (default NOT_COMPLETED -> yellow)
        String moduleRes = mockMvc.perform(post("/api/v1/courses/subjects/" + subjectId + "/modules")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"OOPs\",\"sortOrder\":0,\"level\":\"EXPERIENCED\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.statusColor").value("yellow"))
                .andExpect(jsonPath("$.level").value("EXPERIENCED"))
                .andReturn().getResponse().getContentAsString();
        String moduleId = mapper.readTree(moduleRes).get("id").asText();

        // Authenticated user updates module status to RESERVED -> orange, then COMPLETED -> green
        mockMvc.perform(patch("/api/v1/courses/modules/" + moduleId + "/status")
                        .header("Authorization", "Bearer " + studentToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"RESERVED\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.statusColor").value("orange"));

        mockMvc.perform(patch("/api/v1/courses/modules/" + moduleId + "/status")
                        .header("Authorization", "Bearer " + studentToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"COMPLETED\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.statusColor").value("green"));

        // Admin adds YouTube & GitHub links
        mockMvc.perform(post("/api/v1/courses/modules/" + moduleId + "/links")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"type\":\"YOUTUBE\",\"title\":\"OOPs Video\",\"url\":\"https://youtu.be/1\",\"sortOrder\":0}"))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/v1/courses/modules/" + moduleId + "/links")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"type\":\"GITHUB\",\"title\":\"OOPs Repo\",\"url\":\"https://github.com/gsrsagar/repo1\",\"sortOrder\":0}"))
                .andExpect(status().isCreated());

        // Admin adds 2 topics and reorders them
        String t1Res = mockMvc.perform(post("/api/v1/courses/modules/" + moduleId + "/topics")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Classes\",\"sortOrder\":0}"))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        String t1Id = mapper.readTree(t1Res).get("id").asText();

        String t2Res = mockMvc.perform(post("/api/v1/courses/modules/" + moduleId + "/topics")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Interfaces\",\"sortOrder\":1}"))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        String t2Id = mapper.readTree(t2Res).get("id").asText();

        mockMvc.perform(put("/api/v1/courses/modules/" + moduleId + "/topics/reorder")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"topics\":[{\"topicId\":\"" + t2Id + "\",\"sortOrder\":0},{\"topicId\":\"" + t1Id + "\",\"sortOrder\":1}]}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(t2Id))
                .andExpect(jsonPath("$[0].sortOrder").value(0));

        // Admin assigns course to student
        mockMvc.perform(post("/api/v1/courses/" + courseId + "/assign")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"studentId\":\"" + student.id + "\"}"))
                .andExpect(status().isCreated());

        // Student views their assigned courses
        mockMvc.perform(get("/api/v1/courses/my")
                        .header("Authorization", "Bearer " + studentToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].subjects[0].title").value("Core Java"))
                .andExpect(jsonPath("$[0].subjects[0].modules[0].statusColor").value("green"))
                .andExpect(jsonPath("$[0].subjects[0].modules[0].youtubeLinks[0].url").value("https://youtu.be/1"))
                .andExpect(jsonPath("$[0].subjects[0].modules[0].githubLinks[0].url").value("https://github.com/gsrsagar/repo1"))
                .andExpect(jsonPath("$[0].subjects[0].modules[0].topics[0].title").value("Interfaces"));

        // Admin unassigns course from student
        mockMvc.perform(delete("/api/v1/courses/" + courseId + "/assign/" + student.id)
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/v1/courses/my")
                        .header("Authorization", "Bearer " + studentToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }
}

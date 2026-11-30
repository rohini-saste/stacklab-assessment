package com.stacklab.assessment.integration;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.stacklab.assessment.dto.request.*;
import com.stacklab.assessment.model.enums.Role;
import com.stacklab.assessment.model.enums.TaskStatus;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.time.LocalDate;
import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Testcontainers
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class TaskLifecycleIntegrationTest {

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine")
            .withDatabaseName("stacklab_task_test")
            .withUsername("test")
            .withPassword("test");

    @DynamicPropertySource
    static void props(DynamicPropertyRegistry r) {
        r.add("spring.datasource.url", postgres::getJdbcUrl);
        r.add("spring.datasource.username", postgres::getUsername);
        r.add("spring.datasource.password", postgres::getPassword);
    }

    @Autowired MockMvc mockMvc;
    @Autowired ObjectMapper mapper;

    static String adminToken;
    static String managerToken;
    static String employeeToken;
    static UUID managerUuid;
    static UUID employeeUuid;
    static UUID projectUuid;
    static UUID taskUuid;
    static Long taskVersion;

    // ── Setup: create users and log in ──────────────────────────────────────

    @Test @Order(1)
    void setup_loginAdmin() throws Exception {
        MvcResult r = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(
                                new LoginRequest("admin@stacklab.com", "Admin@123"))))
                .andExpect(status().isOk()).andReturn();
        adminToken = extractJson(r, "$.data.token");
    }

    @Test @Order(2)
    void setup_createManagerUser() throws Exception {
        MvcResult r = mockMvc.perform(post("/api/v1/users")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(
                                new CreateUserRequest("mgr@test.com", "Manager@123", "Manager One", Role.MANAGER))))
                .andExpect(status().isCreated()).andReturn();
        managerUuid = UUID.fromString(extractJson(r, "$.data.uuid"));

        MvcResult login = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(new LoginRequest("mgr@test.com", "Manager@123"))))
                .andReturn();
        managerToken = extractJson(login, "$.data.token");
    }

    @Test @Order(3)
    void setup_createEmployee() throws Exception {
        MvcResult r = mockMvc.perform(post("/api/v1/users")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(
                                new CreateUserRequest("emp@test.com", "Employee@123", "Employee One", Role.EMPLOYEE))))
                .andExpect(status().isCreated()).andReturn();
        employeeUuid = UUID.fromString(extractJson(r, "$.data.uuid"));

        MvcResult login = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(new LoginRequest("emp@test.com", "Employee@123"))))
                .andReturn();
        employeeToken = extractJson(login, "$.data.token");
    }

    // ── Project lifecycle ───────────────────────────────────────────────────

    @Test @Order(4)
    void manager_createProject() throws Exception {
        MvcResult r = mockMvc.perform(post("/api/v1/projects")
                        .header("Authorization", "Bearer " + managerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(
                                new CreateProjectRequest("Test Project", "Integration test project", managerUuid))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.name").value("Test Project"))
                .andReturn();
        projectUuid = UUID.fromString(extractJson(r, "$.data.uuid"));
    }

    @Test @Order(5)
    void employee_cannotCreateProject_forbidden() throws Exception {
        mockMvc.perform(post("/api/v1/projects")
                        .header("Authorization", "Bearer " + employeeToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(
                                new CreateProjectRequest("Bad Project", null, null))))
                .andExpect(status().isForbidden());
    }

    // ── Task lifecycle ──────────────────────────────────────────────────────

    @Test @Order(6)
    void manager_createTask_assignedToEmployee() throws Exception {
        MvcResult r = mockMvc.perform(post("/api/v1/tasks")
                        .header("Authorization", "Bearer " + managerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(
                                new CreateTaskRequest("Fix bug #42", "Description", null,
                                        projectUuid, employeeUuid, LocalDate.now().plusDays(7)))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.assignee.uuid").value(employeeUuid.toString()))
                .andReturn();
        taskUuid = UUID.fromString(extractJson(r, "$.data.uuid"));
        taskVersion = Long.parseLong(extractJson(r, "$.data.version"));
    }

    @Test @Order(7)
    void employee_updateOwnTask_success() throws Exception {
        mockMvc.perform(put("/api/v1/tasks/" + taskUuid)
                        .header("Authorization", "Bearer " + employeeToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(
                                new UpdateTaskRequest(null, null, TaskStatus.IN_PROGRESS,
                                        null, null, null, taskVersion))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("IN_PROGRESS"));
    }

    @Test @Order(8)
    void employee_updateTask_staleVersion_conflict() throws Exception {
        // Send the OLD version again (should be version 0, task is now at version 1)
        mockMvc.perform(put("/api/v1/tasks/" + taskUuid)
                        .header("Authorization", "Bearer " + employeeToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(
                                new UpdateTaskRequest(null, null, TaskStatus.REVIEW,
                                        null, null, null, taskVersion)))) // stale version
                .andExpect(status().isConflict());
    }

    @Test @Order(9)
    void unauthenticated_access_returns401() throws Exception {
        mockMvc.perform(get("/api/v1/tasks")).andExpect(status().isUnauthorized());
    }

    // ── Helper ──────────────────────────────────────────────────────────────

    private static String extractJson(MvcResult result, String path) throws Exception {
        String body = result.getResponse().getContentAsString();
        // Simple extraction using Jackson
        com.fasterxml.jackson.databind.JsonNode node = new ObjectMapper().readTree(body);
        String[] parts = path.replaceAll("^\\$\\.", "").split("\\.");
        com.fasterxml.jackson.databind.JsonNode current = node;
        for (String part : parts) {
            current = current.get(part);
        }
        return current.asText();
    }
}

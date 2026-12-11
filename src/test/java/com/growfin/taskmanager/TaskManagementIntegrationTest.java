
package com.growfin.taskmanager;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class TaskManagementIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    private Integer userId;
    private String testEmail;

    @BeforeEach
    void createTestUser() throws Exception {

        // Generate a unique email for every test execution
        testEmail = "integration-" + UUID.randomUUID() + "@example.com";

        String userJson = """
                {
                    "name": "Integration User",
                    "email": "%s"
                }
                """.formatted(testEmail);

        String response = mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(userJson))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();

        JsonNode userNode = objectMapper.readTree(response);

        userId = userNode.get("id").asInt();
    }

    @Test
    void shouldCreateRetrieveUpdateAndDeleteTask() throws Exception {

        // 1. Create task
        String taskJson = """
                {
                    "title": "Integration Test Task",
                    "description": "Test complete API flow",
                    "status": "TODO",
                    "userId": %d
                }
                """.formatted(userId);

        String createResponse = mockMvc.perform(post("/api/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(taskJson))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.title")
                        .value("Integration Test Task"))
                .andReturn()
                .getResponse()
                .getContentAsString();

        Integer taskId = objectMapper.readTree(createResponse)
                .get("id").asInt();

        // 2. Retrieve task
        mockMvc.perform(get("/api/tasks/{id}", taskId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(taskId));

        // 3. Search tasks by user
        mockMvc.perform(get("/api/tasks")
                        .param("userId", userId.toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(taskId));

        // 4. Update task status
        String statusJson = """
                {
                    "status": "DONE"
                }
                """;

        mockMvc.perform(patch("/api/tasks/{id}/status", taskId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(statusJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("DONE"));

        // 5. Delete task
        mockMvc.perform(delete("/api/tasks/{id}", taskId))
                .andExpect(status().isNoContent());

        // 6. Confirm task no longer exists
        mockMvc.perform(get("/api/tasks/{id}", taskId))
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldCreateAndRetrieveUser() throws Exception {

        mockMvc.perform(get("/api/users/{id}", userId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(userId))
                .andExpect(jsonPath("$.email").value(testEmail));
    }

    @Test
    void shouldRejectInvalidUserRequest() throws Exception {

        String invalidJson = """
                {
                    "name": "",
                    "email": "not-an-email"
                }
                """;

        mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidJson))
                .andExpect(status().isBadRequest());
    }
}

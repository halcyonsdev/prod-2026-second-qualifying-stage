package main.user;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import main.entity.User;
import main.repository.UserRepository;
import main.security.JwtUtils;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
public class UserMeTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;
    @Autowired private UserRepository userRepository;
    @Autowired private JwtUtils jwtUtils;

    private String userToken;
    private User testUser;

    @BeforeEach
    void setUp() {
        testUser = User.builder()
                .email("me-test@example.com")
                .password("hash")
                .fullName("Original Name")
                .role(User.Role.USER)
                .isActive(true)
                .build();
        userRepository.saveAndFlush(testUser);
        userToken = "Bearer " + jwtUtils.generateToken(testUser);
    }

    @Test
    @DisplayName("GET /me: Успех")
    void getMe_Success() throws Exception {
        mockMvc.perform(get("/api/v1/users/me")
                        .header("Authorization", userToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value(testUser.getEmail()))
                .andExpect(jsonPath("$.role").value("USER"));
    }

    @Test
    @DisplayName("GET /me: Ошибка 401 (нет токена)")
    void getMe_Unauthorized() throws Exception {
        mockMvc.perform(get("/api/v1/users/me"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("UNAUTHORIZED"));
    }

    @Test
    @DisplayName("PUT /me: Успешное полное обновление")
    void updateMe_Success() throws Exception {
        Map<String, Object> request = Map.of(
                "fullName", "Updated Name",
                "age", 25,
                "region", "RU-MOW",
                "gender", "MALE",
                "maritalStatus", "SINGLE"
        );

        mockMvc.perform(put("/api/v1/users/me")
                        .header("Authorization", userToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.fullName").value("Updated Name"))
                .andExpect(jsonPath("$.age").value(25));
    }

    @Test
    @DisplayName("PUT /me: Успешная очистка через null")
    void updateMe_NullFields() throws Exception {
        ObjectNode node = objectMapper.createObjectNode();
        node.put("fullName", "Still Ivan");
        node.putNull("age");
        node.putNull("region");
        node.putNull("gender");
        node.putNull("maritalStatus");

        mockMvc.perform(put("/api/v1/users/me")
                        .header("Authorization", userToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(node.toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.age").isEmpty())
                .andExpect(jsonPath("$.region").isEmpty());
    }

    @Test
    @DisplayName("PUT /me: Ошибка 422 - пропущено обязательное поле (missing key)")
    void updateMe_MissingKey() throws Exception {
        ObjectNode node = objectMapper.createObjectNode();
        node.put("fullName", "No Age Here");

        mockMvc.perform(put("/api/v1/users/me")
                        .header("Authorization", userToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(node.toString()))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.code").value("VALIDATION_FAILED"))
                .andExpect(jsonPath("$.fieldErrors[?(@.field == 'age')]").exists());
    }

    @Test
    @DisplayName("PUT /me: Ошибка 403 - USER пытается изменить свою роль")
    void updateMe_ForbiddenRole() throws Exception {
        ObjectNode node = objectMapper.createObjectNode();
        node.put("fullName", "Hacker");
        node.put("age", 20);
        node.put("region", "RU");
        node.put("gender", "MALE");
        node.put("maritalStatus", "SINGLE");
        node.put("role", "ADMIN");

        mockMvc.perform(put("/api/v1/users/me")
                        .header("Authorization", userToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(node.toString()))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value("FORBIDDEN"));
    }

    @Test
    @DisplayName("PUT /me: Ошибка 422 - fullName не может быть null")
    void updateMe_FullNameValidation() throws Exception {
        ObjectNode node = objectMapper.createObjectNode();
        node.putNull("fullName");
        node.put("age", 20);
        node.put("region", "RU");
        node.put("gender", "MALE");
        node.put("maritalStatus", "SINGLE");

        mockMvc.perform(put("/api/v1/users/me")
                        .header("Authorization", userToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(node.toString()))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.fieldErrors[?(@.field == 'fullName')]").exists());
    }
}

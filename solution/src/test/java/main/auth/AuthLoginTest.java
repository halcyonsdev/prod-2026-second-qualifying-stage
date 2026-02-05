package main.auth;

import com.fasterxml.jackson.databind.ObjectMapper;
import main.dto.auth.LoginRequest;
import main.dto.auth.RegisterRequest;
import main.entity.User;
import main.repository.UserRepository;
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

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
public class AuthLoginTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserRepository userRepository;

    private final String VALID_EMAIL = "login-master@test.ru";
    private final String VALID_PASS = "SecurePass123";

    @BeforeEach
    void setUp() throws Exception {
        var reg = RegisterRequest.builder()
                .email(VALID_EMAIL)
                .password(VALID_PASS)
                .fullName("Login Tester")
                .build();

        mockMvc.perform(post("/api/v1/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(reg)));
    }

    @Test
    @DisplayName("Успех: Вход с корректными данными")
    void loginSuccess() throws Exception {
        var req = new LoginRequest(VALID_EMAIL, VALID_PASS);

        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken", is(notNullValue())))
                .andExpect(jsonPath("$.expiresIn", is(3600)))
                .andExpect(jsonPath("$.user.email", is(VALID_EMAIL)))
                .andExpect(jsonPath("$.user.id", is(notNullValue())));
    }

    @Test
    @DisplayName("Ошибка 401: Неверный пароль")
    void loginWrongPassword() throws Exception {
        var req = new LoginRequest(VALID_EMAIL, "WrongPassword123");

        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code", is("UNAUTHORIZED")))
                .andExpect(jsonPath("$.message", containsStringIgnoringCase("пароль")));
    }

    @Test
    @DisplayName("Ошибка 401: Пользователь не найден")
    void loginUserNotFound() throws Exception {
        var req = new LoginRequest("non-existent@test.ru", VALID_PASS);

        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code", is("UNAUTHORIZED")));
    }

    @Test
    @DisplayName("Ошибка 423: Пользователь деактивирован (LOCKED)")
    void loginUserDeactivated() throws Exception {
        User user = userRepository.findByEmail(VALID_EMAIL).orElseThrow();
        user.setIsActive(false);
        userRepository.saveAndFlush(user);

        var req = new LoginRequest(VALID_EMAIL, VALID_PASS);

        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isLocked())
                .andExpect(jsonPath("$.code", is("USER_INACTIVE")));
    }

    @Test
    @DisplayName("Ошибка 422: Невалидный формат email при логине")
    void loginInvalidEmailFormat() throws Exception {
        var req = new LoginRequest("invalid-email", VALID_PASS);

        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.code", is("VALIDATION_FAILED")))
                .andExpect(jsonPath("$.fieldErrors[?(@.field == 'email')]").exists());
    }

    @Test
    @DisplayName("Ошибка 422: Пустые поля")
    void loginEmptyFields() throws Exception {
        var req = new LoginRequest("", "");

        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.fieldErrors", hasSize(greaterThanOrEqualTo(1))));
    }

    @Test
    @DisplayName("Ошибка 400: Битый JSON")
    void loginMalformedJson() throws Exception {
        String malformed = "{ \"email\": \"" + VALID_EMAIL + "\", \"password\": }";

        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(malformed))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code", is("BAD_REQUEST")));
    }

}

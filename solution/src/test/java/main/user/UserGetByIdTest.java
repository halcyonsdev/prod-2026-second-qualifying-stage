package main.user;

import main.entity.User;
import main.repository.UserRepository;
import main.security.JwtUtils;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
public class UserGetByIdTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private UserRepository userRepository;
    @Autowired private JwtUtils jwtUtils;

    private User userA;
    private User userB;
    private User admin;

    private String tokenA;
    private String tokenAdmin;

    @BeforeEach
    void setUp() {
        userA = User.builder()
                .email("userA@test.ru")
                .password("hash")
                .fullName("User Alpha")
                .role(User.Role.USER)
                .isActive(true).build();
        userRepository.saveAndFlush(userA);
        tokenA = "Bearer " + jwtUtils.generateToken(userA);

        userB = User.builder()
                .email("userB@test.ru")
                .password("hash")
                .fullName("User Beta")
                .role(User.Role.USER)
                .isActive(true).build();
        userRepository.saveAndFlush(userB);

        admin = User.builder()
                .email("admin@test.ru")
                .password("hash")
                .role(User.Role.ADMIN)
                .isActive(true).build();
        userRepository.saveAndFlush(admin);
        tokenAdmin = "Bearer " + jwtUtils.generateToken(admin);
    }

    @Test
    @DisplayName("GET /users/{id}: USER получает собственный профиль (Успех 200)")
    void userGetsSelfSuccess() throws Exception {
        mockMvc.perform(get("/api/v1/users/" + userA.getId())
                        .header("Authorization", tokenA))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(userA.getId().toString()))
                .andExpect(jsonPath("$.email").value(userA.getEmail()));
    }

    @Test
    @DisplayName("GET /users/{id}: USER пытается получить чужой профиль (Ошибка 403)")
    void userGetsOtherForbidden() throws Exception {
        mockMvc.perform(get("/api/v1/users/" + userB.getId())
                        .header("Authorization", tokenA))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value("FORBIDDEN"));
    }

    @Test
    @DisplayName("GET /users/{id}: ADMIN получает профиль любого пользователя (Успех 200)")
    void adminGetsAnySuccess() throws Exception {
        mockMvc.perform(get("/api/v1/users/" + userA.getId())
                        .header("Authorization", tokenAdmin))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(userA.getId().toString()));

        mockMvc.perform(get("/api/v1/users/" + userB.getId())
                        .header("Authorization", tokenAdmin))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(userB.getId().toString()));
    }

    @Test
    @DisplayName("GET /users/{id}: Ошибка 404 если пользователя не существует (для ADMIN)")
    void adminGetsNonExistentNotFound() throws Exception {
        var randomId = UUID.randomUUID();
        mockMvc.perform(get("/api/v1/users/" + randomId)
                        .header("Authorization", tokenAdmin))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("NOT_FOUND"))
                .andExpect(jsonPath("$.details.userId").value(randomId.toString()));
    }

    @Test
    @DisplayName("GET /users/{id}: Ошибка 422 при неверном формате UUID")
    void getInvalidUuidFormat() throws Exception {
        mockMvc.perform(get("/api/v1/users/not-a-uuid")
                        .header("Authorization", tokenAdmin))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.code").value("VALIDATION_FAILED"));
    }

    @Test
    @DisplayName("GET /users/{id}: Ошибка 401 без токена")
    void getNoTokenUnauthorized() throws Exception {
        mockMvc.perform(get("/api/v1/users/" + userA.getId()))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("UNAUTHORIZED"));
    }
}

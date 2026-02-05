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

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
public class UserListTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private UserRepository userRepository;
    @Autowired private JwtUtils jwtUtils;

    private String adminToken;
    private String userToken;

    @BeforeEach
    void setUp() throws InterruptedException {
        userRepository.deleteAll();

        User admin = User.builder()
                .email("admin-list@test.ru")
                .password("hash")
                .fullName("Admin")
                .role(User.Role.ADMIN)
                .isActive(true).build();
        userRepository.saveAndFlush(admin);
        adminToken = "Bearer " + jwtUtils.generateToken(admin);

        Thread.sleep(10);

        User user1 = User.builder()
                .email("user1@test.ru")
                .password("hash")
                .fullName("First User")
                .role(User.Role.USER)
                .isActive(true).build();
        userRepository.saveAndFlush(user1);
        userToken = "Bearer " + jwtUtils.generateToken(user1);

        Thread.sleep(10);

        User user2 = User.builder()
                .email("user2@test.ru")
                .password("hash")
                .fullName("Second User")
                .role(User.Role.USER)
                .isActive(true).build();
        userRepository.saveAndFlush(user2);
    }

    @Test
    @DisplayName("GET /users: Успешное получение списка админом (Defaults)")
    void getAllUsers_Success() throws Exception {
        mockMvc.perform(get("/api/v1/users")
                        .header("Authorization", adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items", hasSize(3)))
                .andExpect(jsonPath("$.total").value(3))
                .andExpect(jsonPath("$.page").value(0))
                .andExpect(jsonPath("$.size").value(20));
    }

    @Test
    @DisplayName("GET /users: Проверка пагинации (size=1)")
    void getAllUsers_PaginationSize() throws Exception {
        mockMvc.perform(get("/api/v1/users")
                        .header("Authorization", adminToken)
                        .param("page", "0")
                        .param("size", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items", hasSize(1)))
                .andExpect(jsonPath("$.total").value(3))
                .andExpect(jsonPath("$.size").value(1));
    }

    @Test
    @DisplayName("GET /users: Ошибка 403 (USER не имеет доступа)")
    void getAllUsers_ForbiddenForUser() throws Exception {
        mockMvc.perform(get("/api/v1/users")
                        .header("Authorization", userToken))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value("FORBIDDEN"));
    }

    @Test
    @DisplayName("GET /users: Ошибка 422 - некорректный размер страницы (size=500)")
    void getAllUsers_InvalidSize() throws Exception {
        mockMvc.perform(get("/api/v1/users")
                        .header("Authorization", adminToken)
                        .param("size", "500"))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.code").value("VALIDATION_FAILED"))
                .andExpect(jsonPath("$.fieldErrors[?(@.field == 'size')]").exists());
    }

    @Test
    @DisplayName("GET /users: Ошибка 422 - отрицательная страница")
    void getAllUsers_InvalidPage() throws Exception {
        mockMvc.perform(get("/api/v1/users")
                        .header("Authorization", adminToken)
                        .param("page", "-1"))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.code").value("VALIDATION_FAILED"))
                .andExpect(jsonPath("$.fieldErrors[?(@.field == 'page')]").exists());
    }

    @Test
    @DisplayName("GET /users: Ошибка 401 без токена")
    void getAllUsers_Unauthorized() throws Exception {
        mockMvc.perform(get("/api/v1/users"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("UNAUTHORIZED"));
    }
}

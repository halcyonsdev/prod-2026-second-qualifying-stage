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

import java.util.UUID;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
public class UserUpdateByIdTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;
    @Autowired private UserRepository userRepository;
    @Autowired private JwtUtils jwtUtils;

    private User userSelf;
    private User userOther;
    private User admin;

    private String tokenSelf;
    private String tokenAdmin;

    @BeforeEach
    void setUp() {
        userRepository.deleteAll();

        userSelf = User.builder()
                .email("self@test.ru").password("hash").fullName("Original Self")
                .role(User.Role.USER).isActive(true).build();
        userRepository.saveAndFlush(userSelf);
        tokenSelf = "Bearer " + jwtUtils.generateToken(userSelf);

        userOther = User.builder()
                .email("other@test.ru").password("hash").fullName("Original Other")
                .role(User.Role.USER).isActive(true).build();
        userRepository.saveAndFlush(userOther);

        admin = User.builder()
                .email("admin@test.ru").password("hash").fullName("Admin User")
                .role(User.Role.ADMIN).isActive(true).build();
        userRepository.saveAndFlush(admin);
        tokenAdmin = "Bearer " + jwtUtils.generateToken(admin);
    }

    @Test
    @DisplayName("PUT /users/{id}: USER успешно обновляет свой профиль")
    void userUpdatesSelf_Success() throws Exception {
        ObjectNode node = createFullValidNode();
        node.put("fullName", "Updated My Name");

        mockMvc.perform(put("/api/v1/users/" + userSelf.getId())
                        .header("Authorization", tokenSelf)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(node.toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.fullName").value("Updated My Name"));
    }

    @Test
    @DisplayName("PUT /users/me: Успешное обновление через эндпоинт /me")
    void updateMe_Success() throws Exception {
        ObjectNode node = createFullValidNode();
        node.put("fullName", "Me Endpoint Update");

        mockMvc.perform(put("/api/v1/users/me")
                        .header("Authorization", tokenSelf)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(node.toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.fullName").value("Me Endpoint Update"));
    }

    @Test
    @DisplayName("PUT: Успешная очистка опциональных полей (age, region) через null")
    void update_ClearFieldsWithNull_Success() throws Exception {
        ObjectNode node = createFullValidNode();
        node.putNull("age");
        node.putNull("region");

        mockMvc.perform(put("/api/v1/users/me")
                        .header("Authorization", tokenSelf)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(node.toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.age").isEmpty())
                .andExpect(jsonPath("$.region").isEmpty());
    }

    @Test
    @DisplayName("PUT /users/{id}: USER получает 403 при попытке обновить чужой профиль")
    void userUpdatesOther_Forbidden() throws Exception {
        ObjectNode node = createFullValidNode();

        mockMvc.perform(put("/api/v1/users/" + userOther.getId())
                        .header("Authorization", tokenSelf)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(node.toString()))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value("FORBIDDEN"));
    }

    @Test
    @DisplayName("PUT /me: USER получает 403 при попытке изменить роль или статус")
    void userChangesRole_Forbidden() throws Exception {
        ObjectNode node = createFullValidNode();
        node.put("role", "ADMIN");
        node.put("isActive", false);

        mockMvc.perform(put("/api/v1/users/me")
                        .header("Authorization", tokenSelf)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(node.toString()))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("PUT: Ошибка 422 если отсутствует хотя бы один ключ (maritalStatus)")
    void update_MissingKey_Returns422() throws Exception {
        ObjectNode node = createFullValidNode();
        node.remove("maritalStatus");

        mockMvc.perform(put("/api/v1/users/me")
                        .header("Authorization", tokenSelf)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(node.toString()))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.code").value("VALIDATION_FAILED"))
                .andExpect(jsonPath("$.fieldErrors[0].field").value("maritalStatus"));
    }

    @Test
    @DisplayName("PUT: Валидация fullName (границы 2 и 200 символов)")
    void update_FullNameBoundaries() throws Exception {
        performUpdateWithField(tokenSelf, "fullName", "A", status().isUnprocessableEntity());
        performUpdateWithField(tokenSelf, "fullName", "Ab", status().isOk());
        performUpdateWithField(tokenSelf, "fullName", "A".repeat(200), status().isOk());
        performUpdateWithField(tokenSelf, "fullName", "A".repeat(201), status().isUnprocessableEntity());
    }

    @Test
    @DisplayName("PUT: Валидация age (границы 18 и 120 лет)")
    void update_AgeBoundaries() throws Exception {
        performUpdateWithField(tokenSelf, "age", 17, status().isUnprocessableEntity());
        performUpdateWithField(tokenSelf, "age", 18, status().isOk());
        performUpdateWithField(tokenSelf, "age", 120, status().isOk());
        performUpdateWithField(tokenSelf, "age", 121, status().isUnprocessableEntity());
    }

    @Test
    @DisplayName("PUT: Сбор всех ошибок одновременно (имя, возраст, регион, пол)")
    void update_MultipleInvalidFields_ReturnsAllErrors() throws Exception {
        ObjectNode node = objectMapper.createObjectNode();
        node.put("fullName", "A");
        node.put("age", 150);
        node.put("region", "VeryLongRegionNameThatExceedsLimit32");
        node.put("gender", "INVALID_ENUM_VALUE");
        node.put("maritalStatus", "NOT_EXIST");

        mockMvc.perform(put("/api/v1/users/me")
                        .header("Authorization", tokenSelf)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(node.toString()))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.fieldErrors", hasSize(5)))
                .andExpect(jsonPath("$.fieldErrors[*].field", containsInAnyOrder(
                        "fullName", "age", "region", "gender", "maritalStatus"
                )));
    }

    @Test
    @DisplayName("PUT: Попытка отправить строку вместо числа в age -> 422")
    void update_InvalidDataType_Returns422() throws Exception {
        ObjectNode node = createFullValidNode();
        node.put("age", "not-a-number");

        mockMvc.perform(put("/api/v1/users/me")
                        .header("Authorization", tokenSelf)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(node.toString()))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.fieldErrors[0].field").value("age"));
    }

    @Test
    @DisplayName("PUT: Проверка, что email игнорируется при обновлении")
    void update_EmailIsImmutable() throws Exception {
        ObjectNode node = createFullValidNode();
        node.put("email", "hacker@evil.com");

        mockMvc.perform(put("/api/v1/users/me")
                        .header("Authorization", tokenSelf)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(node.toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("self@test.ru"));
    }

    @Test
    @DisplayName("PUT: Ошибка 404 при обновлении несуществующего ID админом")
    void updateNotFound() throws Exception {
        ObjectNode node = createFullValidNode();
        var randomId = UUID.randomUUID();

        mockMvc.perform(put("/api/v1/users/" + randomId)
                        .header("Authorization", tokenAdmin)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(node.toString()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.details.userId").value(randomId.toString()));
    }

    private ObjectNode createFullValidNode() {
        ObjectNode node = objectMapper.createObjectNode();
        node.put("fullName", "John Doe");
        node.put("age", 25);
        node.put("region", "RU-MOW");
        node.put("gender", "MALE");
        node.put("maritalStatus", "SINGLE");
        return node;
    }

    private void performUpdateWithField(String token, String field, Object value, org.springframework.test.web.servlet.ResultMatcher expectedStatus) throws Exception {
        ObjectNode node = createFullValidNode();
        if (value instanceof String s) node.put(field, s);
        else if (value instanceof Integer i) node.put(field, i);

        mockMvc.perform(put("/api/v1/users/me")
                        .header("Authorization", token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(node.toString()))
                .andExpect(expectedStatus);
    }
}
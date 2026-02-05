package main.auth;

import com.fasterxml.jackson.databind.ObjectMapper;
import main.dto.auth.RegisterRequest;
import main.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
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
@ActiveProfiles("test")
@AutoConfigureMockMvc
@Transactional
public class AuthRegisterTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        userRepository.deleteAll();
    }

    @Test
    @DisplayName("Успех: Минимальный набор полей (email, password, fullName)")
    void registerMinimalSuccess() throws Exception {
        var request = new RegisterRequest();
        request.setEmail("minimal@test.com");
        request.setPassword("Password123");
        request.setFullName("Ivan Ivanov");

        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.accessToken").isString())
                .andExpect(jsonPath("$.expiresIn").value(3600))
                .andExpect(jsonPath("$.user.role").value("USER"))
                .andExpect(jsonPath("$.user.email").value("minimal@test.com"))
                .andExpect(jsonPath("$.user.id").exists());
    }

    @Test
    @DisplayName("Успех: Полный профиль со всеми опциональными полями")
    void registerFullSuccess() throws Exception {
        var request = new RegisterRequest();
        request.setEmail("full@test.com");
        request.setPassword("Secure1234");
        request.setFullName("Petr Petrov");
        request.setAge(30);
        request.setRegion("RU-MOW");
        request.setGender("MALE");
        request.setMaritalStatus("MARRIED");

        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.user.gender").value("MALE"))
                .andExpect(jsonPath("$.user.maritalStatus").value("MARRIED"))
                .andExpect(jsonPath("$.user.age").value(30));
    }

    @Test
    @DisplayName("Ошибка 409: Повторная регистрация на один email")
    void registerDuplicateEmail() throws Exception {
        String email = "duplicate@test.com";
        registerMinimal(email);

        var request = new RegisterRequest();
        request.setEmail(email);
        request.setPassword("Pass5678");
        request.setFullName("User 2");

        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("EMAIL_ALREADY_EXISTS"))
                .andExpect(jsonPath("$.details.field").value("email"))
                .andExpect(jsonPath("$.details.value").value(email));
    }

    @Test
    @DisplayName("Ошибка 422: Пароль без цифр")
    void registerInvalidPasswordNoDigits() throws Exception {
        var request = new RegisterRequest();
        request.setEmail("pass@test.com");
        request.setPassword("OnlyLetters");
        request.setFullName("Tester");

        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.code").value("VALIDATION_FAILED"))
                .andExpect(jsonPath("$.fieldErrors[?(@.field == 'password')].issue").exists());
    }


    @Test
    @DisplayName("Ошибка 422: Возраст вне диапазона (17 лет)")
    void registerInvalidAgeTooYoung() throws Exception {
        RegisterRequest request = new RegisterRequest();
        request.setEmail("young@test.com");
        request.setPassword("Pass123");
        request.setFullName("Kid");
        request.setAge(17);

        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.fieldErrors[?(@.field == 'age')].rejectedValue").value(17));
    }

    @Test
    @DisplayName("Ошибка 422: некорректный email")
    void register_BadEmail() throws Exception {
        var request = RegisterRequest.builder()
                .email("not-an-email")
                .password("Pass12345")
                .fullName("Tester")
                .build();

        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.fieldErrors[0].field").value("email"));
    }

    @Test
    @DisplayName("Ошибка 422: Слишком длинный регион (>32 символа)")
    void registerTooLongRegion() throws Exception {
        var request = new RegisterRequest();
        request.setEmail("region@test.com");
        request.setPassword("Pass123");
        request.setFullName("Tester");
        request.setRegion("A".repeat(33));

        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.fieldErrors[?(@.field == 'region')]").exists());
    }

    @Test
    @DisplayName("Ошибка 400: Пустое тело запроса")
    void registerEmptyBody() throws Exception {
        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(""))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("BAD_REQUEST"));
    }

    @Test
    @DisplayName("Ошибка 400: невалидный JSON (синтаксис)")
    void register_MalformedJson() throws Exception {
        String brokenJson = "{\"email\": \"test@test.ru\", \"password\": ";

        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(brokenJson))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("BAD_REQUEST"));
    }

    @Test
    @DisplayName("Валидация: Сбор множественных ошибок (Multiple Field Errors)")
    void registerMultipleValidationErrors() throws Exception {
        var request = RegisterRequest.builder()
                .email("not-an-email")
                .password("123")
                .fullName("A")
                .age(17)
                .region("VeryLongRegionNameThatExceeds32CharactersLimit")
                .gender("UNKNOWN_GENDER")
                .maritalStatus("NOT_STATED")
                .build();

        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.code").value("VALIDATION_FAILED"))
                .andExpect(jsonPath("$.fieldErrors[*].field", hasItems(
                        "email", "password", "fullName", "age", "region", "gender", "maritalStatus"
                )))
                .andExpect(jsonPath("$.fieldErrors", hasSize(7)));
    }

    @Test
    @DisplayName("Валидация Password: Граничные значения (7 vs 8 символов)")
    void registerPasswordBoundaries() throws Exception {
        var shortPass = RegisterRequest.builder()
                .email("test1@test.ru").fullName("Ivan").password("Pass123").build();

        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(shortPass)))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.fieldErrors[?(@.field == 'password')].issue").exists());

        var noDigits = RegisterRequest.builder()
                .email("test2@test.ru").fullName("Ivan").password("OnlyLetters").build();

        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(noDigits)))
                .andExpect(status().isUnprocessableEntity());
    }

    @Test
    @DisplayName("Валидация Password: Максимальная длина (72 vs 73)")
    void registerPasswordMaxLength() throws Exception {
        String pass72 = "A1" + "a".repeat(70);
        String pass73 = "A1" + "a".repeat(71);

        RegisterRequest okReq = RegisterRequest.builder()
                .email("ok@test.ru").password(pass72).fullName("Ivan").build();
        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(okReq)))
                .andExpect(status().isCreated());

        RegisterRequest failReq = RegisterRequest.builder()
                .email("fail@test.ru").password(pass73).fullName("Ivan").build();
        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(failReq)))
                .andExpect(status().isUnprocessableEntity());
    }

    @Test
    @DisplayName("Валидация Age: Граничные значения (17, 18, 120, 121)")
    void registerAgeBoundaries() throws Exception {
        int[] invalidAges = {17, 121, -1};
        int[] validAges = {18, 120, 25};

        for (int age : invalidAges) {
            RegisterRequest req = RegisterRequest.builder()
                    .email("age"+age+"@test.ru").password("Pass1234").fullName("Ivan").age(age).build();
            mockMvc.perform(post("/api/v1/auth/register")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(req)))
                    .andExpect(status().isUnprocessableEntity())
                    .andExpect(jsonPath("$.fieldErrors[0].field").value("age"));
        }

        for (int age : validAges) {
            RegisterRequest req = RegisterRequest.builder()
                    .email("age"+age+"@test.ru").password("Pass1234").fullName("Ivan").age(age).build();
            mockMvc.perform(post("/api/v1/auth/register")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(req)))
                    .andExpect(status().isCreated());
        }
    }


    @ParameterizedTest
    @ValueSource(strings = {
            "plainaddress",
            "#@%^%#$@#$@#.com",
            "@example.com",
            "Joe Smith <email@example.com>",
            "email.example.com",
            "email@example@example.com",
            ".email@example.com",
            "email.@example.com",
            "email..email@example.com",
            "email@example.com (Joe Smith)",
            "email@example",
            "email@-example.com",
            "email@example..com",
            "email@111.222.333.44444",
            "   email@example.com",
            "email@example.com   "
    })
    @DisplayName("Валидация Email: Некорректные форматы (Ожидаем 422)")
    void registerInvalidEmailFormats(String badEmail) throws Exception {
        RegisterRequest request = RegisterRequest.builder()
                .email(badEmail)
                .password("Password123")
                .fullName("Ivan Ivanov")
                .build();

        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.code").value("VALIDATION_FAILED"))
                .andExpect(jsonPath("$.fieldErrors[?(@.field == 'email')]").exists());
    }

    @Test
    @DisplayName("Валидация Email: Превышение максимальной длины 254 символа")
    void registerEmailTooLong() throws Exception {
        String localPart = "a".repeat(64);
        String domain = "b".repeat(185) + ".com";
        String email255 = "a" + localPart + "@" + domain;

        RegisterRequest request = RegisterRequest.builder()
                .email(email255)
                .password("Password123")
                .fullName("Ivan Ivanov")
                .build();

        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.fieldErrors[?(@.field == 'email')]").exists());
    }

    @Test
    @DisplayName("Безопасность: Регистрация не должна возвращать пароль в JSON")
    void registerShouldNotReturnPassword() throws Exception {
        var reg = RegisterRequest.builder()
                .email("no-pass-in-json@test.ru")
                .password("Secret123")
                .fullName("Security Check")
                .build();

        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(reg)))
                .andExpect(jsonPath("$.user.password").doesNotExist());
    }

    private void registerMinimal(String email) throws Exception {
        var request = new RegisterRequest();
        request.setEmail(email);
        request.setPassword("Pass1234");
        request.setFullName("User 1");
        mockMvc.perform(post("/api/v1/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)));
    }

}

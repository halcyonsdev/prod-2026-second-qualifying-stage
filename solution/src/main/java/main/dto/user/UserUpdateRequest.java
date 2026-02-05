package main.dto.user;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import lombok.Data;
import main.entity.User;
import main.validation.EnumValidator;
import main.validation.JsonAdminRequired;
import main.validation.JsonRequired;
import org.openapitools.jackson.nullable.JsonNullable;

@Data
public class UserUpdateRequest {

    @JsonRequired(allowNull = false)
    @Size(min = 2, max = 200, message = "имя должно быть от 2 до 200 символов")
    private JsonNullable<String> fullName = JsonNullable.undefined();

    @JsonRequired()
    @Min(value = 18, message = "возраст должен быть не меньше 18 лет")
    @Max(value = 120, message = "возраст должен быть не больше 120 лет")
    private JsonNullable<Integer> age = JsonNullable.undefined();

    @JsonRequired()
    @Size(max = 32, message = "регион не должен превышать 32 символа")
    private JsonNullable<String> region = JsonNullable.undefined();

    @JsonRequired()
    @EnumValidator(enumClass = User.Gender.class, message = "недопустимое значение пола")
    private JsonNullable<String> gender = JsonNullable.undefined();

    @JsonRequired()
    @EnumValidator(enumClass = User.MaritalStatus.class, message = "недопустимое значение семейного статуса")
    private JsonNullable<String> maritalStatus = JsonNullable.undefined();

    @JsonAdminRequired(allowNull = false)
    private JsonNullable<User.Role> role = JsonNullable.undefined();

    @JsonAdminRequired(allowNull = false)
    private JsonNullable<Boolean> isActive = JsonNullable.undefined();
}
package main.dto.params;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class UserFilterParams {

    @NotNull(message = "Параметр 'page' обязателен")
    @Min(value = 0, message = "Номер страницы не может быть меньше 0")
    private Integer page = 0;

    @NotNull(message = "Параметр 'size' обязателен")
    @Min(value = 1, message = "Размер страницы должен быть не менее 1")
    @Max(value = 100, message = "Размер страницы не может превышать 100")
    private Integer size = 20;
}
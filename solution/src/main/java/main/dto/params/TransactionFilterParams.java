package main.dto.params;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.Getter;
import lombok.Setter;
import main.entity.support.TransactionStatus;
import main.validation.ValidDateRange;

import java.time.Instant;
import java.util.UUID;

@Getter
@Setter
@ValidDateRange
public class TransactionFilterParams {

    private UUID userId;

    private TransactionStatus status;

    private Boolean isFraud;

    private Instant from;

    private Instant to;

    @Min(value = 0, message = "Номер страницы не может быть меньше 0")
    private Integer page = 0;

    @Min(value = 1, message = "Размер страницы должен быть не менее 1")
    @Max(value = 100, message = "Размер страницы не может превышать 100")
    private Integer size = 20;
}

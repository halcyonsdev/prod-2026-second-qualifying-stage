package main.dto.transaction;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import main.entity.support.PaymentChannel;
import main.validation.AdminUserIdRequired;
import main.validation.EnumValidator;
import main.validation.ValidLocation;
import main.validation.ValidTransactionTimestamp;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@AdminUserIdRequired
public class TransactionRequest {

    @NotNull(message = "userId обязательно")
    private UUID userId;

    @NotNull(message = "Сумма обязательна для заполнения")
    @DecimalMin(value = "0.01", message = "Минимальная сумма транзакции — 0.01")
    @DecimalMax(value = "999999999.99", message = "Максимальная сумма транзакции превышена")
    private BigDecimal amount;

    @NotBlank(message = "Валюта обязательна")
    @Pattern(regexp = "^[A-Z]{3}$", message = "Код валюты должен состоять из 3 заглавных букв (ISO 4217)")
    private String currency;

    @NotNull(message = "Время операции обязательно")
    @ValidTransactionTimestamp
    private Instant timestamp;

    @Size(max = 64, message = "Идентификатор магазина слишком длинный")
    private String merchantId;

    @Pattern(regexp = "^\\d{4}$", message = "MCC-код должен состоять из 4 цифр")
    private String merchantCategoryCode;

    @Size(max = 64, message = "IP-адрес слишком длинный")
    private String ipAddress;

    @Size(max = 128, message = "ID устройства слишком длинный")
    private String deviceId;

    @EnumValidator(enumClass = PaymentChannel.class)
    private String channel;

    @Valid
    private LocationDto location;

    private Map<String, Object> metadata;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @ValidLocation
    public static class LocationDto {

        @Pattern(regexp = "^[A-Z]{2}$", message = "Код страны должен состоять из 2 заглавных букв (ISO 3166-1)")
        private String country;

        @Size(max = 128, message = "Название города слишком длинное")
        private String city;

        @Min(value = -90, message = "Широта должна быть от -90 до 90")
        @Max(value = 90, message = "Широта должна быть от -90 до 90")
        private Double latitude;

        @Min(value = -180, message = "Долгота должна быть от -180 до 180")
        @Max(value = 180, message = "Долгота должна быть от -180 до 180")
        private Double longitude;
    }
}

package main.dto.fraud;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Builder;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
@Builder
public class DslValidateResponse {

    private Boolean isValid;
    private String normalizedExpression;

    @Builder.Default
    private List<DslErrorDetail> errors = new ArrayList<>();

    @Data
    @Builder
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class DslErrorDetail {

        private String code;
        private String message;
        private Integer position;
        private String near;
    }
}

package main.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

import java.util.List;
import java.util.Map;

@Data
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ApiError {

    private String code;
    private String message;
    private String traceId;
    private String timestamp;
    private String path;
    private List<FieldErrorDetail> fieldErrors;
    private Map<String, Object> details;

    @Data
    @Builder
    @AllArgsConstructor
    public static class FieldErrorDetail {

        private String field;
        private String issue;
        private Object rejectedValue;
    }
}

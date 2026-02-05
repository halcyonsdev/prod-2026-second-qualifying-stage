package main.dto.transaction;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import main.dto.ApiError;

import java.util.List;

@Data
@AllArgsConstructor
public class BatchTransactionResponse {

    private List<BatchItemResult> items;

    @Data
    @Builder
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class BatchItemResult {

        private int index;
        private TransactionDecisionResponse decision;
        private BatchError error;

        @Data
        @Builder
        public static class BatchError {

            private String code;
            private String message;
        }
    }
}

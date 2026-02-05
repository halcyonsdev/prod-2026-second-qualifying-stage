package main.dto.transaction;

import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class TransactionListResponse {

    private List<TransactionDecisionResponse.TransactionDto> items;
    private long total;
    private int page;
    private int size;
}

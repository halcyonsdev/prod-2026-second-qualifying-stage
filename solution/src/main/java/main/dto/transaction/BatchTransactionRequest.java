package main.dto.transaction;

import com.fasterxml.jackson.databind.JsonNode;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.List;

@Data
public class BatchTransactionRequest {

    @NotEmpty(message = "Список транзакций не может быть пустым")
    @Size(max = 500, message = "Максимальный размер батча — 500 элементов")
    private List<JsonNode> items;
}

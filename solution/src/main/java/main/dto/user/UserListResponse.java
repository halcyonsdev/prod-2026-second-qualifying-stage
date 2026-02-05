package main.dto.user;

import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class UserListResponse {

    private List<UserDto> items;
    private long total;
    private int page;
    private int size;
}

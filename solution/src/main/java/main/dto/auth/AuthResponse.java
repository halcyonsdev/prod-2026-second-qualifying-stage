package main.dto.auth;

import lombok.Builder;
import lombok.Data;
import main.dto.user.UserDto;

@Data
@Builder
public class AuthResponse {

    private String accessToken;
    private Integer expiresIn;
    private UserDto user;
}

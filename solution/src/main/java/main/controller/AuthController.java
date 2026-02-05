package main.controller;

import lombok.RequiredArgsConstructor;
import main.dto.auth.AuthResponse;
import main.dto.auth.LoginRequest;
import main.dto.auth.RegisterRequest;
import main.service.AuthService;
import main.validation.ValidBody;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public AuthResponse register(@ValidBody RegisterRequest request) {
        return authService.register(request);
    }

    @PostMapping("/login")
    @ResponseStatus(HttpStatus.OK)
    public AuthResponse login(@ValidBody LoginRequest request) {
        return authService.login(request);
    }
}

package main.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import main.dto.auth.AuthResponse;
import main.dto.auth.LoginRequest;
import main.dto.auth.RegisterRequest;
import main.dto.user.UserDto;
import main.entity.User;
import main.exception.BusinessException;
import main.exception.ErrorCode;
import main.mapper.UserMapper;
import main.repository.UserRepository;
import main.security.JwtUtils;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtils jwtUtils;
    private final UserMapper userMapper;

    public AuthResponse register(RegisterRequest request) {
        validateEmailUniqueness(request.getEmail());

        User user = createNewUser(request);
        User savedUser = userRepository.saveAndFlush(user);

        log.info("Successfully registered new user: {}", savedUser.getEmail());

        return createAuthResponse(savedUser);
    }

    private void validateEmailUniqueness(String email) {
        if (userRepository.existsByEmail(email)) {
            log.warn("Registration failed: email {} already exists", email);
            throw new BusinessException(
                    ErrorCode.EMAIL_ALREADY_EXISTS,
                    Map.of("field", "email", "value", email)
            );
        }
    }

    private User createNewUser(RegisterRequest request) {
        User user = userMapper.toEntity(request);
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        return user;
    }

    private AuthResponse createAuthResponse(User user) {
        String token = jwtUtils.generateToken(user);
        UserDto userDto = userMapper.toDto(user);

        return AuthResponse.builder()
                .accessToken(token)
                .expiresIn(3600)
                .user(userDto)
                .build();
    }

    public AuthResponse login(LoginRequest request) {
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new BusinessException(ErrorCode.INVALID_CREDENTIALS));

        verifyPassword(request.getPassword(), user.getPassword());
        verifyUserIsActive(user);

        return createAuthResponse(user);
    }

    private void verifyPassword(String rawPassword, String encodedPassword) {
        if (!passwordEncoder.matches(rawPassword, encodedPassword)) {
            throw new BusinessException(ErrorCode.INVALID_CREDENTIALS);
        }
    }

    private void verifyUserIsActive(User user) {
        if (!user.getIsActive()) {
            throw new BusinessException(ErrorCode.USER_INACTIVE);
        }
    }
}

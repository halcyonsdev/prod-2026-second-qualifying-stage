package main.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import main.dto.user.AdminCreateUserRequest;
import main.dto.user.UserDto;
import main.dto.user.UserListResponse;
import main.dto.user.UserUpdateRequest;
import main.entity.User;
import main.exception.BusinessException;
import main.exception.ErrorCode;
import main.mapper.UserMapper;
import main.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    private static final String ROLE_PREFIX = "ROLE_";

    public UserDto create(AdminCreateUserRequest request) {
        ensureEmailIsUnique(request.getEmail());

        User user = userMapper.toEntity(request);
        user.setPassword(passwordEncoder.encode(request.getPassword()));

        User savedUser = userRepository.save(user);
        log.info("Admin created new user: {} with role {}", savedUser.getEmail(), savedUser.getRole());

        return userMapper.toDto(savedUser);
    }

    private void ensureEmailIsUnique(String email) {
        if (userRepository.existsByEmail(email)) {
            throw new BusinessException(ErrorCode.EMAIL_ALREADY_EXISTS, Map.of("email", email));
        }
    }

    public UserDto getById(UUID userId) {
        return userMapper.toDto(findEntityById(userId));
    }

    public User findEntityById(UUID userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException(
                        ErrorCode.NOT_FOUND,
                        Map.of("userId", userId.toString())
                ));
    }

    public UserListResponse getAll(int page, int size) {
        Page<User> userPage = userRepository.findAll(
                PageRequest.of(page, size, Sort.by(Sort.Direction.ASC, "createdAt"))
        );

        return UserListResponse.builder()
                .items(userMapper.toDtoList(userPage.getContent()))
                .total(userPage.getTotalElements())
                .page(page)
                .size(size)
                .build();
    }

    public UserDto update(UUID userId, UserUpdateRequest request,
                          String currentUserId, String currentUserRole) {
        User user = findEntityById(userId);

        boolean isAdmin = (ROLE_PREFIX + User.Role.ADMIN).equals(currentUserRole);
        boolean isOwner = user.getId().equals(UUID.fromString(currentUserId));

        validatePermissions(isAdmin, isOwner, request);

        applyUpdateFields(user, request, isAdmin);

        log.info("User updated: id={}, by_admin={}", userId, isAdmin);
        return userMapper.toDto(userRepository.save(user));
    }

    private void validatePermissions(boolean isAdmin, boolean isOwner, UserUpdateRequest request) {
        if (!isAdmin && !isOwner) {
            throw new BusinessException(ErrorCode.FORBIDDEN, "У вас нет прав на редактирование этого профиля");
        }

        if (!isAdmin && (request.getRole().isPresent() || request.getIsActive().isPresent())) {
            throw new BusinessException(ErrorCode.FORBIDDEN, "Пользователь не может изменять свою роль или статус активности");
        }
    }

    private void applyUpdateFields(User user, UserUpdateRequest request, boolean isAdmin) {
        request.getFullName().ifPresent(user::setFullName);
        request.getAge().ifPresent(user::setAge);
        request.getRegion().ifPresent(user::setRegion);

        request.getGender().ifPresent(v ->
                user.setGender(v == null ? null : User.Gender.valueOf(v)));

        request.getMaritalStatus().ifPresent(v ->
                user.setMaritalStatus(v == null ? null : User.MaritalStatus.valueOf(v)));

        if (isAdmin) {
            request.getRole().ifPresent(v ->
                    user.setRole(v == null ? null : User.Role.valueOf(v.toString())));
            request.getIsActive().ifPresent(user::setIsActive);
        }
    }

    public void delete(UUID userId) {
        User user = findEntityById(userId);

        if (Boolean.TRUE.equals(user.getIsActive())) {
            user.setIsActive(false);
            userRepository.save(user);
            log.info("Пользователь с ID {} успешно деактивирован", userId);
        } else {
            log.debug("Пользователь с ID {} уже был деактивирован", userId);
        }
    }


}

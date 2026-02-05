package main.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import main.dto.params.UserFilterParams;
import main.dto.user.AdminCreateUserRequest;
import main.dto.user.UserDto;
import main.dto.user.UserListResponse;
import main.dto.user.UserUpdateRequest;
import main.service.UserService;
import main.validation.ValidBody;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
@Validated
public class UserController {

    private final UserService userService;

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.CREATED)
    public UserDto create(@ValidBody AdminCreateUserRequest request) {
        return userService.create(request);
    }

    @GetMapping("/me")
    @ResponseStatus(HttpStatus.OK)
    public UserDto getMe(@AuthenticationPrincipal String currentUserId) {
        return userService.getById(UUID.fromString(currentUserId));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or #id.toString() == authentication.principal")
    public UserDto getById(@PathVariable UUID id) {
        return userService.getById(id);
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public UserListResponse getAllUsers(@Valid @ModelAttribute UserFilterParams params) {
        return userService.getAll(params.getPage(), params.getSize());
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or #id.toString() == authentication.principal")
    public UserDto update(
            @PathVariable UUID id,
            @ValidBody UserUpdateRequest request,
            @AuthenticationPrincipal String currentUserId,
            Authentication authentication
    ) {
        String currentUserRole = authentication.getAuthorities().iterator().next().getAuthority();
        return userService.update(id, request, currentUserId, currentUserRole);
    }

    @PutMapping("/me")
    public UserDto updateMe(
            @ValidBody UserUpdateRequest request,
            @AuthenticationPrincipal String currentUserId,
            Authentication authentication
    ) {
        String currentUserRole = authentication.getAuthorities().iterator().next().getAuthority();

        return userService.update(
                UUID.fromString(currentUserId),
                request,
                currentUserId,
                currentUserRole
        );
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable UUID id) {
        userService.delete(id);
    }
}

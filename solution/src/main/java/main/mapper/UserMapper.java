package main.mapper;

import main.dto.auth.RegisterRequest;
import main.dto.user.AdminCreateUserRequest;
import main.dto.user.UserDto;
import main.entity.User;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.time.Instant;
import java.util.List;

@Mapper(componentModel = "spring")
public interface UserMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "password", ignore = true)
    @Mapping(target = "role", constant = "USER")
    @Mapping(target = "isActive", constant = "true")
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    User toEntity(RegisterRequest request);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "password", ignore = true)
    @Mapping(target = "isActive", constant = "true")
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    User toEntity(AdminCreateUserRequest request);

    UserDto toDto(User user);

    List<UserDto> toDtoList(List<User> users);

    default String map(Instant instant) {
        return instant == null ? null : instant.toString();
    }
}

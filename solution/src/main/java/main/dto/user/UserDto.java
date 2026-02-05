package main.dto.user;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import main.entity.User;

import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserDto {

    private UUID id;
    private String email;
    private String fullName;
    private String region;
    private User.Gender gender;
    private Integer age;
    private User.MaritalStatus maritalStatus;
    private User.Role role;
    private Boolean isActive;
    private String createdAt;
    private String updatedAt;
}

package main.mapper;

import java.util.ArrayList;
import java.util.List;
import javax.annotation.processing.Generated;
import main.dto.auth.RegisterRequest;
import main.dto.user.AdminCreateUserRequest;
import main.dto.user.UserDto;
import main.entity.User;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-01-24T19:17:58+0300",
    comments = "version: 1.5.5.Final, compiler: IncrementalProcessingEnvironment from gradle-language-java-8.10.jar, environment: Java 21.0.8 (Microsoft)"
)
@Component
public class UserMapperImpl implements UserMapper {

    @Override
    public User toEntity(RegisterRequest request) {
        if ( request == null ) {
            return null;
        }

        User.UserBuilder user = User.builder();

        user.email( request.getEmail() );
        user.fullName( request.getFullName() );
        user.age( request.getAge() );
        user.region( request.getRegion() );
        if ( request.getGender() != null ) {
            user.gender( Enum.valueOf( User.Gender.class, request.getGender() ) );
        }
        if ( request.getMaritalStatus() != null ) {
            user.maritalStatus( Enum.valueOf( User.MaritalStatus.class, request.getMaritalStatus() ) );
        }

        user.role( User.Role.USER );
        user.isActive( true );

        return user.build();
    }

    @Override
    public User toEntity(AdminCreateUserRequest request) {
        if ( request == null ) {
            return null;
        }

        User.UserBuilder user = User.builder();

        user.email( request.getEmail() );
        user.fullName( request.getFullName() );
        user.age( request.getAge() );
        user.region( request.getRegion() );
        if ( request.getGender() != null ) {
            user.gender( Enum.valueOf( User.Gender.class, request.getGender() ) );
        }
        if ( request.getMaritalStatus() != null ) {
            user.maritalStatus( Enum.valueOf( User.MaritalStatus.class, request.getMaritalStatus() ) );
        }
        if ( request.getRole() != null ) {
            user.role( Enum.valueOf( User.Role.class, request.getRole() ) );
        }

        user.isActive( true );

        return user.build();
    }

    @Override
    public UserDto toDto(User user) {
        if ( user == null ) {
            return null;
        }

        UserDto userDto = new UserDto();

        userDto.setId( user.getId() );
        userDto.setEmail( user.getEmail() );
        userDto.setFullName( user.getFullName() );
        userDto.setRegion( user.getRegion() );
        userDto.setGender( user.getGender() );
        userDto.setAge( user.getAge() );
        userDto.setMaritalStatus( user.getMaritalStatus() );
        userDto.setRole( user.getRole() );
        userDto.setIsActive( user.getIsActive() );
        userDto.setCreatedAt( map( user.getCreatedAt() ) );
        userDto.setUpdatedAt( map( user.getUpdatedAt() ) );

        return userDto;
    }

    @Override
    public List<UserDto> toDtoList(List<User> users) {
        if ( users == null ) {
            return null;
        }

        List<UserDto> list = new ArrayList<UserDto>( users.size() );
        for ( User user : users ) {
            list.add( toDto( user ) );
        }

        return list;
    }
}

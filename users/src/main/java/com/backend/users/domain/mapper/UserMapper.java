package com.backend.users.domain.mapper;

import com.backend.users.domain.User;
import com.backend.users.domain.dto.UserDto;
import org.springframework.stereotype.Component;

@Component
public class UserMapper {
    public UserDto toUserDto(User user) {
        if (user == null) {
            return null;
        }

        return UserDto.builder()
                .id(user.getId())
                .login(user.getLogin())
                .name(user.getUsername())
                .password(user.getPassword())
                .roles(user.getRoles())
                .build();
    }

    public User toUser(UserDto userDto) {
        if (userDto == null) {
            return null;
        }

        return User.builder()
                .id(userDto.getId())
                .login(userDto.getLogin())
                .username(userDto.getName())
                .password(userDto.getPassword())
                .roles(userDto.getRoles())
                .build();
    }
}
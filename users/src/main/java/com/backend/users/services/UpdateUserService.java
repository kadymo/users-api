package com.backend.users.services;

import java.util.ArrayList;
import java.util.UUID;

import com.backend.users.domain.User;
import com.backend.users.domain.dto.UserDto;
import com.backend.users.domain.mapper.UserMapper;
import com.backend.users.repository.UserRepository;

public class UpdateUserService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;

    public UpdateUserService(UserRepository userRepository, UserMapper userMapper) {
        this.userRepository = userRepository;
        this.userMapper = userMapper;
    }

    /**
     * Update a user by id.
     */
    public UserDto updateUser(UUID id, UserDto updateDto) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (updateDto.getUsername() != null && !updateDto.getUsername().equals(user.getUsername())) {
            if (userRepository.existsUserByUsername(updateDto.getUsername())) {
                throw new RuntimeException("Username already exists");
            }
            user.setUsername(updateDto.getUsername());
        }

        if (updateDto.getEmail() != null && !updateDto.getEmail().equals(user.getEmail())) {
            if (userRepository.existsUserByEmail(updateDto.getEmail())) {
                throw new RuntimeException("Email already exists");
            }
            user.setEmail(updateDto.getEmail());
        }

        if (updateDto.getPassword() != null) {
            user.setPassword(updateDto.getPassword());
        }

        User updatedUser = userRepository.save(user);

        return userMapper.toUserDto(updatedUser);
    }

    /**
     * Update multiple users.
     */
    public ArrayList<UserDto> updateAllUsers(ArrayList<UserDto> userDtos) {
        ArrayList<UserDto> updatedUsers = new ArrayList<>();
        for (UserDto userDto : userDtos) {
            UUID userId = userDto.getId();
            User user = userRepository.findById(userId)
                    .orElseThrow(() -> new RuntimeException("User not found"));

            if (userDto.getUsername() != null && !userDto.getUsername().equals(user.getUsername())) {
                if (userRepository.existsUserByUsername(userDto.getUsername())) {
                    throw new RuntimeException("Username already exists");
                }
                user.setUsername(userDto.getUsername());
            }

            if (userDto.getEmail() != null && !userDto.getEmail().equals(user.getEmail())) {
                if (userRepository.existsUserByEmail(userDto.getEmail())) {
                    throw new RuntimeException("Email already exists");
                }
                user.setEmail(userDto.getEmail());
            }

            if (userDto.getPassword() != null) {
                user.setPassword(userDto.getPassword());
            }

            User updatedUser = userRepository.save(user);
            updatedUsers.add(userMapper.toUserDto(updatedUser));
        }
        return updatedUsers;
    }
}

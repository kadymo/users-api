package com.backend.users.services;

import com.backend.users.domain.User;
import com.backend.users.domain.dto.UserDto;
import com.backend.users.domain.mapper.UserMapper;

import lombok.RequiredArgsConstructor;
import com.backend.users.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;

    public UserDto getUserById(UUID id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));
        return userMapper.toUserDto(user);
    } // DataBase Test 

    public UserDto updateUser(UUID id, UserDto updateDto) {

        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));

        updateDto.setUsername(user.getUsername());
        updateDto.setEmail(user.getEmail());

        if (updateDto.getUsername() != null) {
            if (userRepository.existsUserByUsername(updateDto.getUsername())
                    && !user.getUsername().equals(updateDto.getUsername())) {
                throw new RuntimeException("Username already exists");
            }
            user.setUsername(updateDto.getUsername());
        }

        if (updateDto.getEmail() != null) {
            if (userRepository.existsUserByEmail(updateDto.getEmail())
                    && !user.getEmail().equals(updateDto.getEmail())) {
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
}
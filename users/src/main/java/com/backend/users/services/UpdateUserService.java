package com.backend.users.services;

import java.util.ArrayList;
import java.util.UUID;
import java.util.List;

import com.backend.users.domain.User;
import com.backend.users.domain.dto.UserDto;
import com.backend.users.domain.mapper.UserMapper;
import com.backend.users.repository.UserRepository;
import com.backend.users.exceptions.*;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UpdateUserService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;

    /**
     * Update a user by id.
     */
    public UserDto updateUser(UUID id, UserDto updateDto) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException("User not found"));

        if (updateDto.getUsername() != null && !updateDto.getUsername().isBlank()) {
            if (userRepository.existsUserByUsername(updateDto.getUsername())
                    && !updateDto.getUsername().equals(user.getUsername())) {
                throw new UsernameExistsException("Username already exists");
            }
            user.setUsername(updateDto.getUsername());
        }

        if (updateDto.getEmail() != null && !updateDto.getEmail().isBlank()) {
            if (userRepository.existsUserByEmail(updateDto.getEmail())
                    && !updateDto.getEmail().equals(user.getEmail())) {
                throw new EmailExistsException("Email already exists");
            }
            user.setEmail(updateDto.getEmail());
        }

        if (updateDto.getPassword() != null && !updateDto.getPassword().isBlank()) {
            user.setPassword(updateDto.getPassword());
        }

        return userMapper.toUserDto(userRepository.save(user));
    }

    /**
     * Partially update a user by id.
     */
    public UserDto partialUpdateUser(UUID id, UserDto updateDto) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException("User not found"));

        boolean hasChanges = false;

        if (updateDto.getUsername() != null && !updateDto.getUsername().isBlank()
                && !updateDto.getUsername().equals(user.getUsername())) {
            if (userRepository.existsUserByUsername(updateDto.getUsername())) {
                throw new UsernameExistsException("Username already exists");
            }
            user.setUsername(updateDto.getUsername());
            hasChanges = true;
        }

        if (updateDto.getEmail() != null && !updateDto.getEmail().isBlank()
                && !updateDto.getEmail().equals(user.getEmail())) {
            if (userRepository.existsUserByEmail(updateDto.getEmail())) {
                throw new EmailExistsException("Email already exists");
            }
            user.setEmail(updateDto.getEmail());
            hasChanges = true;
        }

        if (updateDto.getPassword() != null && !updateDto.getPassword().isBlank()) {
            user.setPassword(updateDto.getPassword());
            hasChanges = true;
        }

        return hasChanges
                ? userMapper.toUserDto(userRepository.save(user))
                : userMapper.toUserDto(user);
    }

    /**
     * Update multiple users.
     */
    @Transactional
    public List<UserDto> updateAllUsers(List<UserDto> userDtos) {
        if (userDtos == null || userDtos.isEmpty()) {
            return new ArrayList<>();
        }

        List<UserDto> updatedUsers = new ArrayList<>();

        for (UserDto userDto : userDtos) {
            if (userDto.getId() == null) {
                throw new UserNotFoundException("User ID cannot be null");
            }

            UUID userId = userDto.getId();
            User user = userRepository.findById(userId)
                    .orElseThrow(() -> new UserNotFoundException("User not found with ID: " + userId));

            if (userDto.getUsername() != null && !userDto.getUsername().isBlank()) {
                if (userRepository.existsUserByUsername(userDto.getUsername())
                        && !userDto.getUsername().equals(user.getUsername())) {
                    throw new UsernameExistsException("Username already exists");
                }
                user.setUsername(userDto.getUsername());
            }

            if (userDto.getEmail() != null && !userDto.getEmail().isBlank()) {
                if (userRepository.existsUserByEmail(userDto.getEmail())
                        && !userDto.getEmail().equals(user.getEmail())) {
                    throw new EmailExistsException("Email already exists");
                }
                user.setEmail(userDto.getEmail());
            }

            if (userDto.getPassword() != null && !userDto.getPassword().isBlank()) {
                user.setPassword(userDto.getPassword());
            }

            updatedUsers.add(userMapper.toUserDto(userRepository.save(user)));
        }

        return updatedUsers;
    }

    /**
     * Partially update multiple users.
     */
    @Transactional
    public List<UserDto> partialUpdateAllUsers(List<UserDto> userDtos) {
        if (userDtos == null || userDtos.isEmpty()) {
            return new ArrayList<>();
        }

        List<UserDto> updatedUsers = new ArrayList<>();

        for (UserDto userDto : userDtos) {
            if (userDto.getId() == null) {
                throw new UserNotFoundException("User ID cannot be null");
            }

            UUID userId = userDto.getId();
            User user = userRepository.findById(userId)
                    .orElseThrow(() -> new UserNotFoundException("User not found with ID: " + userId));

            boolean hasChanges = false;

            if (userDto.getUsername() != null && !userDto.getUsername().isBlank()
                    && !userDto.getUsername().equals(user.getUsername())) {
                if (userRepository.existsUserByUsername(userDto.getUsername())) {
                    throw new UsernameExistsException("Username already exists");
                }
                user.setUsername(userDto.getUsername());
                hasChanges = true;
            }

            if (userDto.getEmail() != null && !userDto.getEmail().isBlank()
                    && !userDto.getEmail().equals(user.getEmail())) {
                if (userRepository.existsUserByEmail(userDto.getEmail())) {
                    throw new EmailExistsException("Email already exists");
                }
                user.setEmail(userDto.getEmail());
                hasChanges = true;
            }

            if (userDto.getPassword() != null && !userDto.getPassword().isBlank()) {
                user.setPassword(userDto.getPassword());
                hasChanges = true;
            }

            updatedUsers.add(
                    hasChanges
                            ? userMapper.toUserDto(userRepository.save(user))
                            : userMapper.toUserDto(user));
        }

        return updatedUsers;
    }
}

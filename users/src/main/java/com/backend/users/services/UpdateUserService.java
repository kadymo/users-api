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
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UpdateUserService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    /**
     * Update a user by id.
     */
    public UserDto updateUser(String id, UserDto updateDto) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException("User not found"));

        if (updateDto.getName() != null && !updateDto.getName().isBlank()) {
            if (userRepository.existsUserByUsername(updateDto.getName())
                    && !updateDto.getName().equals(user.getUsername())) {
                throw new UsernameExistsException("Username already exists");
            }
            user.setUsername(updateDto.getName());
        }

        if (updateDto.getLogin() != null && !updateDto.getLogin().isBlank()) {
            if (userRepository.existsUserByLogin(updateDto.getLogin())
                    && !updateDto.getLogin().equals(user.getLogin())) {
                throw new LoginExistsException("Login already exists");
            }
            user.setLogin(updateDto.getLogin());
        }

        if (updateDto.getPassword() != null && !updateDto.getPassword().isBlank()) {
            user.setPassword(passwordEncoder.encode(updateDto.getPassword()));
        }

        return userMapper.toUserDto(userRepository.save(user));
    }

    /**
     * Partially update a user by id.
     */
    public UserDto partialUpdateUser(String id, UserDto updateDto) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException("User not found"));

        boolean hasChanges = false;

        if (updateDto.getName() != null && !updateDto.getName().isBlank()
                && !updateDto.getName().equals(user.getUsername())) {
            if (userRepository.existsUserByUsername(updateDto.getName())) {
                throw new UsernameExistsException("Username already exists");
            }
            user.setUsername(updateDto.getName());
            hasChanges = true;
        }

        if (updateDto.getLogin() != null && !updateDto.getLogin().isBlank()
                && !updateDto.getLogin().equals(user.getLogin())) {
            if (userRepository.existsUserByLogin(updateDto.getLogin())) {
                throw new LoginExistsException("Login already exists");
            }
            user.setLogin(updateDto.getLogin());
            hasChanges = true;
        }

        if (updateDto.getPassword() != null && !updateDto.getPassword().isBlank()) {
            user.setPassword(passwordEncoder.encode(updateDto.getPassword()));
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

            String userId = userDto.getId();
            User user = userRepository.findById(userId)
                    .orElseThrow(() -> new UserNotFoundException("User not found with ID: " + userId));

            if (userDto.getName() != null && !userDto.getName().isBlank()) {
                if (userRepository.existsUserByUsername(userDto.getName())
                        && !userDto.getName().equals(user.getUsername())) {
                    throw new UsernameExistsException("Username already exists");
                }
                user.setUsername(userDto.getName());
            }

            if (userDto.getLogin() != null && !userDto.getLogin().isBlank()) {
                if (userRepository.existsUserByLogin(userDto.getLogin())
                        && !userDto.getLogin().equals(user.getLogin())) {
                    throw new LoginExistsException("Login already exists");
                }
                user.setLogin(userDto.getLogin());
            }

            if (userDto.getPassword() != null && !userDto.getPassword().isBlank()) {
                user.setPassword(passwordEncoder.encode(userDto.getPassword()));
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

            String userId = userDto.getId();
            User user = userRepository.findById(userId)
                    .orElseThrow(() -> new UserNotFoundException("User not found with ID: " + userId));

            boolean hasChanges = false;

            if (userDto.getName() != null && !userDto.getName().isBlank()
                    && !userDto.getName().equals(user.getUsername())) {
                if (userRepository.existsUserByUsername(userDto.getName())) {
                    throw new UsernameExistsException("Username already exists");
                }
                user.setUsername(userDto.getName());
                hasChanges = true;
            }

            if (userDto.getLogin() != null && !userDto.getLogin().isBlank()
                    && !userDto.getLogin().equals(user.getLogin())) {
                if (userRepository.existsUserByLogin(userDto.getLogin())) {
                    throw new LoginExistsException("Login already exists");
                }
                user.setLogin(userDto.getLogin());
                hasChanges = true;
            }

            if (userDto.getPassword() != null && !userDto.getPassword().isBlank()) {
                user.setPassword(passwordEncoder.encode(userDto.getPassword()));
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

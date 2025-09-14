package com.backend.users.service;

import com.backend.users.domain.User;
import com.backend.users.domain.dto.UserDto;
import com.backend.users.domain.mapper.UserMapper;
import com.backend.users.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CreateUserServiceTest {
    @Mock
    private UserRepository userRepository;

    @Mock
    private UserMapper userMapper;

    @InjectMocks
    private CreateUserService createUserService;

    @BeforeEach
    void setUp() {
        // Reset mocks before each test
        reset(userRepository, userMapper);
    }

    @Test
    void createUser_shouldReturnCreatedUser_whenInputIsValid() {
        // Arrange
        UserDto userDto = UserDto.builder()
                .username("kadymo")
                .email("kadymo@email.com")
                .password("kadymo123")
                .build();

        when(userRepository.existsUserByUsername(userDto.getUsername())).thenReturn(false);
        when(userRepository.existsUserByEmail(userDto.getEmail())).thenReturn(false);

        User savedUser = User.builder()
                .id(UUID.randomUUID())
                .username(userDto.getUsername())
                .email(userDto.getEmail())
                .password(userDto.getPassword())
                .build();

        when(userRepository.save(any(User.class))).thenReturn(savedUser);

        UserDto expectedUserDto = UserDto.builder()
                .id(savedUser.getId())
                .username(savedUser.getUsername())
                .email(savedUser.getEmail())
                .password(savedUser.getPassword())
                .build();

        when(userMapper.toUserDto(savedUser)).thenReturn(expectedUserDto);

        // Act
        UserDto resultDto = createUserService.createUser(userDto);

        // Assert
        assertThat(resultDto).isNotNull();
        assertThat(resultDto.getId()).isEqualTo(expectedUserDto.getId());
        assertThat(resultDto.getUsername()).isEqualTo(expectedUserDto.getUsername());
        verify(userRepository).save(any(User.class));

        ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(userCaptor.capture());
        User userPassedToSave = userCaptor.getValue();
        assertThat(userPassedToSave.getUsername()).isEqualTo("kadymo");
    }

    @Test
    void createUser_shouldThrowException_whenUsernameAlreadyExists() {
        // Arrange
        UserDto userDto = UserDto.builder()
                .username("kadymo")
                .email("kadymo@email.com")
                .build();

        when(userRepository.existsUserByUsername("kadymo")).thenReturn(true);

        // Act
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            createUserService.createUser(userDto);
        });

        // Assert
        assertThat(exception.getMessage()).isEqualTo("Username is already in use");
        verify(userRepository, never()).save(any());
    }

    @Test
    void createUser_shouldThrowException_whenEmailAlreadyExists() {
        // Arrange
        UserDto inputDto = UserDto.builder()
                .username("kadymo")
                .email("kadymo@email.com")
                .build();

        when(userRepository.existsUserByUsername("kadymo")).thenReturn(false);
        when(userRepository.existsUserByEmail("kadymo@email.com")).thenReturn(true);

        // Act
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            createUserService.createUser(inputDto);
        });

        // Assert

        assertThat(exception.getMessage()).isEqualTo("Email is already in use");
        verify(userRepository, never()).save(any());
    }
}

package com.backend.users.service;

import com.backend.users.repository.UserRepository;
import com.backend.users.domain.mapper.UserMapper;
import com.backend.users.exceptions.UserNotFoundException;
import com.backend.users.services.ReadUserService;
import com.backend.users.domain.User;
import com.backend.users.domain.dto.UserDto;

import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.mockito.Mock;
import org.mockito.InjectMocks;
import org.springframework.boot.test.context.SpringBootTest;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.http.ResponseEntity;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@SpringBootTest
@ExtendWith(MockitoExtension.class)
public class ReadUserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private UserMapper userMapper;

    @InjectMocks
    private ReadUserService readUserService;

    @BeforeEach
    void setUp() {
        reset(userRepository, userMapper);
    }

    @Test
    void getUserById_shouldReturnUser_whenUserExists() {

        // Arrange
        UUID id = UUID.randomUUID();
        User user = User.builder()
                .id(id)
                .username("jvictor")
                .email("jvictorr@email.com")
                .password("jvictor123")
                .build();

        UserDto userDto = UserDto.builder()
                .id(id)
                .username("victorp")
                .email("victorp@email.com")
                .password("victorp123")
                .build();

        when(userRepository.findById(id)).thenReturn(Optional.of(user));
        when(userMapper.toUserDto(user)).thenReturn(userDto);

        // Act
        ResponseEntity<UserDto> result = readUserService.getUserById(id);

        // Assert
        assertThat(result.getStatusCode().value()).isEqualTo(200);
        assertThat(result.getBody()).isEqualTo(userDto);
        verify(userRepository).findById(id);
        verify(userMapper).toUserDto(user);
    }

    @Test
    void getUserById_shouldThrowException_whenUserDoesNotExist() {

        // Arrange
        UUID id = UUID.randomUUID();
        when(userRepository.findById(id)).thenReturn(Optional.empty());

        // Act & Assert
        UserNotFoundException exception = assertThrows(UserNotFoundException.class,
                () -> readUserService.getUserById(id));

        assertThat(exception.getMessage()).isEqualTo("User not found with id: " + id);

        verify(userRepository).findById(id);
        verify(userMapper, never()).toUserDto(any(User.class));
    }
}

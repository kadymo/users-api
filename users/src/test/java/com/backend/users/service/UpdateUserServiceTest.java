package com.backend.users.service;

import com.backend.users.domain.User;
import com.backend.users.domain.dto.UserDto;
import com.backend.users.domain.mapper.UserMapper;
import com.backend.users.repository.UserRepository;
import com.backend.users.services.UpdateUserService;
import com.backend.users.exceptions.UserNotFoundException;
import com.backend.users.exceptions.LoginExistsException;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(SpringExtension.class)
public class UpdateUserServiceTest {

        @Mock
        private UserRepository userRepository;

        @Mock
        private UserMapper userMapper;

        @InjectMocks
        private UpdateUserService updateUserService;

        @BeforeEach
        void setUp() {
                reset(userRepository, userMapper);
        }

        @Test
        void updateUser_shouldThrowException_whenUserDoesNotExist() {
                // Arrange
                String id = UUID.randomUUID().toString();
                UserDto userDto = UserDto.builder()
                                .name("jvictorTest")
                                .build();

                when(userRepository.findById(id)).thenReturn(Optional.empty());

                // Act
                UserNotFoundException exception = assertThrows(UserNotFoundException.class,
                                () -> updateUserService.updateUser(id, userDto));

                // Assert
                assertThat(exception.getMessage()).isEqualTo("User not found");
                verify(userRepository).findById(id);
                verify(userRepository, never()).save(any(User.class));
        }

        @Test
        void updateUser_shouldUpdateUser_whenUserAlreadyExists() {
                // Arrange
                String id = UUID.randomUUID().toString();
                UserDto updateDto = UserDto.builder()
                                .name("pessoatest")
                                .login("pessoatest@email.com")
                                .build();

                User existingUser = User.builder()
                                .id(id)
                                .username("pessoatest")
                                .login("pessoa@email.com")
                                .build();

                when(userRepository.findById(id)).thenReturn(Optional.of(existingUser));
                when(userRepository.existsUserByLogin("pessoatest@email.com")).thenReturn(false);
                when(userMapper.toUser(any(UserDto.class))).thenReturn(existingUser);

                // Act
                updateUserService.updateUser(id, updateDto);

                // Assert
                verify(userRepository).findById(id);
                verify(userRepository).existsUserByLogin("pessoatest@email.com");
                verify(userRepository).save(existingUser);
        }

        @Test
        void updateUser_shouldThrowException_whenLoginAlreadyExists() {
                // Arrange
                String id = UUID.randomUUID().toString();
                UserDto updateDto = UserDto.builder()
                                .login("pessoatest@email.com")
                                .build();

                User existingUser = User.builder()
                                .id(id)
                                .username("pessoatest")
                                .login("victorpessoa@email.com")
                                .build();

                when(userRepository.findById(id)).thenReturn(Optional.of(existingUser));
                when(userRepository.existsUserByLogin("pessoatest@email.com")).thenReturn(true);

                // Act & Assert
                LoginExistsException exception = assertThrows(LoginExistsException.class,
                                () -> updateUserService.updateUser(id, updateDto));

                assertThat(exception.getMessage()).isEqualTo("Login already exists");
                verify(userRepository).findById(id);
                verify(userRepository).existsUserByLogin("pessoatest@email.com");
                verify(userRepository, never()).save(any(User.class));
        }
}

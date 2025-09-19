package com.backend.users.service;

import com.backend.users.domain.User;
import com.backend.users.domain.dto.UserDto;
import com.backend.users.domain.mapper.UserMapper;
import com.backend.users.exceptions.EmailExistsException;
import com.backend.users.exceptions.InvalidFieldException;
import com.backend.users.exceptions.UsernameExistsException;
import com.backend.users.repository.UserRepository;
import com.backend.users.services.CreateUserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@SpringBootTest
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
                UsernameExistsException exception = assertThrows(UsernameExistsException.class, () -> {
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
                EmailExistsException exception = assertThrows(EmailExistsException.class, () -> {
                        createUserService.createUser(inputDto);
                });

                // Assert
                assertThat(exception.getMessage()).isEqualTo("Email is already in use");
                verify(userRepository, never()).save(any());
        }

        @Test
        void createMultipleUsers_shouldReturnListOfCreatedUsers_whenInputIsValid() {
                // Arrange
                UserDto firstUserDto = UserDto.builder()
                                .username("kadymo")
                                .email("kadymo@email.com")
                                .password("kadymo123")
                                .build();

                UserDto secondUserDto = UserDto.builder()
                                .username("heisenberg")
                                .email("heisenberg@email.com")
                                .password("heisenberg123")
                                .build();

                List<UserDto> userDtos = List.of(firstUserDto, secondUserDto);

                when(userRepository.existsUserByUsername("kadymo")).thenReturn(false);
                when(userRepository.existsUserByUsername("heisenberg")).thenReturn(false);

                User firstSavedUser = User.builder()
                                .id(UUID.randomUUID())
                                .username(firstUserDto.getUsername())
                                .email(firstUserDto.getEmail())
                                .password(firstUserDto.getPassword())
                                .build();

                User secondSavedUser = User.builder()
                                .id(UUID.randomUUID())
                                .username(secondUserDto.getUsername())
                                .email(secondUserDto.getEmail())
                                .password(secondUserDto.getPassword())
                                .build();

                UserDto firstMappedDto = UserDto.builder()
                                .id(firstSavedUser.getId())
                                .username(firstSavedUser.getUsername())
                                .email(firstSavedUser.getEmail())
                                .password(firstSavedUser.getPassword())
                                .build();

                UserDto secondMappedDto = UserDto.builder()
                                .id(secondSavedUser.getId())
                                .username(secondSavedUser.getUsername())
                                .email(secondSavedUser.getEmail())
                                .password(secondSavedUser.getPassword())
                                .build();

                when(userRepository.save(any(User.class))).thenReturn(firstSavedUser).thenReturn(secondSavedUser);
                when(userMapper.toUserDto(any(User.class))).thenReturn(firstMappedDto).thenReturn(secondMappedDto);

                // Act
                List<UserDto> resultList = createUserService.createMultipleUsers(userDtos);

                // Assert
                assertThat(resultList).isNotNull();
                assertThat(resultList.size()).isEqualTo(2);

                assertThat(resultList.get(0).getId()).isNotNull();
                assertThat(resultList.get(1).getId()).isNotNull();

                assertThat(resultList.get(0).getUsername()).isEqualTo("kadymo");
                assertThat(resultList.get(1).getUsername()).isEqualTo("heisenberg");

                verify(userRepository, times(2)).save(any(User.class));
                verify(userMapper, times(2)).toUserDto(any(User.class));
        }

        @Test
        void createMultipleUsers_shouldReturnEmptyList_whenInputListIsEmpty() {
                // Arrange
                List<UserDto> emptyList = new ArrayList<>();

                // Act
                List<UserDto> resultList = createUserService.createMultipleUsers(emptyList);

                // Assert
                assertThat(resultList).isNotNull();
                assertThat(resultList.size()).isEqualTo(0);
                verifyNoInteractions(userRepository, userMapper);
        }

        @Test
        void createMultipleUsers_shouldThrowExceptionAndNotSaveAnyUser_whenOneUsernameIsDuplicated() {
                // Arrange
                UserDto firstUserDto = UserDto.builder()
                                .username("kadymo")
                                .email("kadymo@email.com")
                                .password("kadymo123")
                                .build();

                UserDto secondUserDto = UserDto.builder()
                                .username("heisenberg")
                                .email("heisenberg@email.com")
                                .password("heisenberg123")
                                .build();

                List<UserDto> userDtos = List.of(firstUserDto, secondUserDto);

                when(userRepository.existsUserByUsername("kadymo")).thenReturn(false);
                when(userRepository.existsUserByEmail("kadymo@email.com")).thenReturn(false);

                when(userRepository.existsUserByUsername("heisenberg")).thenReturn(true);

                // Act
                UsernameExistsException exception = assertThrows(UsernameExistsException.class, () -> {
                        createUserService.createMultipleUsers(userDtos);
                });

                // Assert

                assertThat(exception.getMessage()).isEqualTo("Username is already in use");
                verify(userRepository, never()).save(any(User.class));
        }

        @Test
        void createMultipleUsers_shouldThrowException_whenAnyUserHasNullAttributes() {
                // Arrange
                UserDto validUser = UserDto.builder()
                                .username("kadymo")
                                .email("kadymo@email.com")
                                .password("kadymo123")
                                .build();

                UserDto invalidUser = UserDto.builder()
                                .username("heisenberg")
                                .email(null)
                                .password("heisenberg123")
                                .build();

                List<UserDto> userDtos = List.of(validUser, invalidUser);

                // Act & Assert
                InvalidFieldException exception = assertThrows(InvalidFieldException.class, () -> {
                        createUserService.createMultipleUsers(userDtos);
                });

                assertThat(exception.getMessage()).isEqualTo("Attributes cannot be null");
                verify(userRepository, never()).save(any(User.class));
        }
}

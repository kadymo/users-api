package com.backend.users.service;

import com.backend.users.domain.User;
import com.backend.users.domain.dto.UserDto;
import com.backend.users.domain.mapper.UserMapper;
import com.backend.users.exceptions.UsernameExistsException;
import com.backend.users.repository.UserRepository;
import com.backend.users.services.UpdateUserService;
import com.backend.users.exceptions.UserNotFoundException;
import com.backend.users.exceptions.LoginExistsException;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.util.List;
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

        @Mock
        private PasswordEncoder passwordEncoder;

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
                        .name("pessoatestUpdated")
                        .login("pessoatestUpdated@email.com")
                        .password("newPassword123")
                        .build();

                User existingUser = User.builder()
                        .id(id)
                        .username("pessoatest")
                        .login("pessoa@email.com")
                        .password("oldPassword")
                        .build();

                User updatedUserInDb = User.builder()
                        .id(id)
                        .username(updateDto.getName())
                        .login(updateDto.getLogin())
                        .password("encodedNewPassword")
                        .build();

                UserDto expectedUserDto = UserDto.builder()
                        .id(id)
                        .name(updateDto.getName())
                        .login(updateDto.getLogin())
                        .password(updatedUserInDb.getPassword())
                        .build();

                when(userRepository.findById(id)).thenReturn(Optional.of(existingUser));
                when(userRepository.existsUserByUsername(updateDto.getName())).thenReturn(false);
                when(userRepository.existsUserByLogin(updateDto.getLogin())).thenReturn(false);
                when(passwordEncoder.encode(updateDto.getPassword())).thenReturn("encodedNewPassword");
                when(userRepository.save(any(User.class))).thenReturn(updatedUserInDb);
                when(userMapper.toUserDto(updatedUserInDb)).thenReturn(expectedUserDto);

                // Act
                UserDto resultDto = updateUserService.updateUser(id, updateDto);

                // Assert
                assertThat(resultDto).isNotNull();
                assertThat(resultDto.getId()).isEqualTo(expectedUserDto.getId());
                assertThat(resultDto.getName()).isEqualTo(expectedUserDto.getName());
                assertThat(resultDto.getLogin()).isEqualTo(expectedUserDto.getLogin());
                assertThat(resultDto.getPassword()).isEqualTo(expectedUserDto.getPassword());
//
                verify(userRepository).findById(id);
                verify(userRepository).existsUserByLogin(updateDto.getLogin());
                verify(userRepository).save(existingUser);

                ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
                verify(userRepository).save(userCaptor.capture());
                User userPassedToSave = userCaptor.getValue();

                assertThat(userPassedToSave.getUsername()).isEqualTo(updateDto.getName());
                assertThat(userPassedToSave.getLogin()).isEqualTo(updateDto.getLogin());
                assertThat(userPassedToSave.getPassword()).isEqualTo("encodedNewPassword"); // Verifica que a senha encodificada foi salva

                verify(userMapper).toUserDto(updatedUserInDb);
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
                verify(passwordEncoder, never()).encode(anyString());
                verify(userMapper, never()).toUserDto(any(User.class));
        }

        @Test
        void updateUser_shouldThrowException_whenUsernameAlreadyExists() {
                // Arrange
                String id = UUID.randomUUID().toString();
                UserDto updateDto = UserDto.builder()
                        .name("kadymosantana")
                        .build();

                User existingUser = User.builder()
                        .id(id)
                        .username("kadymo")
                        .login("kadymo@email.com")
                        .build();

                when(userRepository.findById(id)).thenReturn(Optional.of(existingUser));
                when(userRepository.existsUserByUsername(updateDto.getName())).thenReturn(true);

                // Act & Assert
                UsernameExistsException exception = assertThrows(UsernameExistsException.class,
                        () -> updateUserService.updateUser(id, updateDto));

                assertThat(exception.getMessage()).isEqualTo("Username already exists");
                verify(userRepository).findById(id);
                verify(userRepository).existsUserByUsername(updateDto.getName());
                verify(userRepository, never()).save(any(User.class));
                verify(passwordEncoder, never()).encode(anyString());
                verify(userMapper, never()).toUserDto(any(User.class));
        }

        @Test
        void updateAllUsers_shouldReturnUpdatedUsers() {
                // Arrange
                String id1 = UUID.randomUUID().toString();
                String id2 = UUID.randomUUID().toString();

                UserDto userDto1 = UserDto.builder().id(id1).name("user1_updated").login("user1_updated@email.com").password("newpass1").build();
                UserDto userDto2 = UserDto.builder().id(id2).name("user2_updated").login("user2_updated@email.com").password("newpass2").build();
                List<UserDto> inputUserDtos = List.of(userDto1, userDto2);

                User existingUser1 = User.builder().id(id1).username("user1_old").login("user1_old@email.com").password("oldpass1").build();
                User existingUser2 = User.builder().id(id2).username("user2_old").login("user2_old@email.com").password("oldpass2").build();

                User savedUser1 = User.builder().id(id1).username(userDto1.getName()).login(userDto1.getLogin()).password("encodednewpass1").build();
                User savedUser2 = User.builder().id(id2).username(userDto2.getName()).login(userDto2.getLogin()).password("encodednewpass2").build();

                UserDto expectedDto1 = UserDto.builder().id(id1).name(userDto1.getName()).login(userDto1.getLogin()).password("encodednewpass1").build();
                UserDto expectedDto2 = UserDto.builder().id(id2).name(userDto2.getName()).login(userDto2.getLogin()).password("encodednewpass2").build();

                when(userRepository.findById(id1)).thenReturn(Optional.of(existingUser1));
                when(userRepository.findById(id2)).thenReturn(Optional.of(existingUser2));

                when(userRepository.existsUserByUsername("user1_updated")).thenReturn(false);
                when(userRepository.existsUserByUsername("user2_updated")).thenReturn(false);

                when(userRepository.existsUserByLogin("user1_updated@email.com")).thenReturn(false);
                when(userRepository.existsUserByLogin("user2_updated@email.com")).thenReturn(false);

                when(passwordEncoder.encode("newpass1")).thenReturn("encodednewpass1");
                when(passwordEncoder.encode("newpass2")).thenReturn("encodednewpass2");

                when(userRepository.save(any(User.class))).thenReturn(savedUser1, savedUser2);
                when(userMapper.toUserDto(savedUser1)).thenReturn(expectedDto1);
                when(userMapper.toUserDto(savedUser2)).thenReturn(expectedDto2);

                // Act
                List<UserDto> resultList = updateUserService.updateAllUsers(inputUserDtos);

                // Assert
                assertThat(resultList).isNotNull();
                assertThat(resultList.size()).isEqualTo(2);
                assertThat(resultList.get(0).getName()).isEqualTo("user1_updated");
                assertThat(resultList.get(1).getName()).isEqualTo("user2_updated");

                verify(userRepository, times(2)).findById(anyString());
                verify(userRepository, times(2)).save(any(User.class));
                verify(passwordEncoder, times(2)).encode(anyString());
                verify(userMapper, times(2)).toUserDto(any(User.class));
        }

        @Test
        void updateAllUsers_shouldThrowException_whenOneUserDoesNotExist() {
                // Arrange
                String id1 = UUID.randomUUID().toString();
                String id2 = UUID.randomUUID().toString();

                UserDto userDto1 = UserDto.builder().id(id1).name("user1_updated").login("user1_updated@email.com").password("newpass1").build();
                UserDto userDto2 = UserDto.builder().id(id2).name("user2_updated").login("user2_updated@email.com").password("newpass2").build();
                List<UserDto> inputUserDtos = List.of(userDto1, userDto2);

                User existingUser1 = User.builder().id(id1).username("user1_old").login("user1_old@email.com").password("oldpass1").build();

                when(userRepository.findById(id1)).thenReturn(Optional.of(existingUser1));
                when(userRepository.findById(id2)).thenReturn(Optional.empty());

                // Act & Assert
                UserNotFoundException exception = assertThrows(UserNotFoundException.class,
                        () -> updateUserService.updateAllUsers(inputUserDtos));

                assertThat(exception.getMessage()).isEqualTo("User not found with ID: " + id2);
                verify(userRepository).findById(id1);
                verify(userRepository).findById(id2);
        }
}

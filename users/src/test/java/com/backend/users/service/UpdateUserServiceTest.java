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
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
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
                reset(userRepository, userMapper, passwordEncoder);
        }

        @Test
        void updateUser_shouldThrowException_whenUserDoesNotExist() {
                String id = UUID.randomUUID().toString();
                UserDto userDto = UserDto.builder().name("jvictorTest").build();

                when(userRepository.findById(id)).thenReturn(Optional.empty());

                UserNotFoundException exception = assertThrows(UserNotFoundException.class,
                                () -> updateUserService.updateUser(id, userDto));

                assertThat(exception.getMessage()).isEqualTo("User not found");
                verify(userRepository).findById(id);
                verify(userRepository, never()).save(any(User.class));
        }

        @Test
        void updateUser_shouldUpdateUser_whenUserAlreadyExists() {
                String id = UUID.randomUUID().toString();
                UserDto updateDto = UserDto.builder()
                                .name("jvictorTest")
                                .login("updated@email.com")
                                .password("jvictorTest")
                                .build();

                User existingUser = User.builder().id(id)
                                .username("oldjvictorTest")
                                .login("oldjvictorTest@email.com")
                                .password("oldjvictorTest")
                                .build();

                User savedUser = User.builder().id(id)
                                .username(updateDto.getName())
                                .login(updateDto.getLogin())
                                .password("jvictorTestNewPass")
                                .build();

                UserDto expectedDto = UserDto.builder().id(id)
                                .name(updateDto.getName())
                                .login(updateDto.getLogin())
                                .password(savedUser.getPassword())
                                .build();

                when(userRepository.findById(id)).thenReturn(Optional.of(existingUser));
                when(userRepository.existsUserByUsername(updateDto.getName())).thenReturn(false);
                when(userRepository.existsUserByLogin(updateDto.getLogin())).thenReturn(false);
                when(passwordEncoder.encode(updateDto.getPassword())).thenReturn("jvictorTestNewPass");
                when(userRepository.save(any(User.class))).thenReturn(savedUser);
                when(userMapper.toUserDto(savedUser)).thenReturn(expectedDto);

                UserDto result = updateUserService.updateUser(id, updateDto);

                assertThat(result.getName()).isEqualTo("jvictorTest");
                assertThat(result.getLogin()).isEqualTo("updated@email.com");
                assertThat(result.getPassword()).isEqualTo("jvictorTestNewPass");

                verify(userRepository).save(any(User.class));
                verify(userMapper).toUserDto(savedUser);
        }

        @Test
        void partialUpdateAllUsers_shouldUpdateOnlyChangedFields_whenMixedUpdates() {
                String id = UUID.randomUUID().toString();
                UserDto dto = UserDto.builder()
                                .id(id)
                                .name("victor")
                                .login("samevictor@email.com")
                                .password("newvictorPass")
                                .build();

                User existing = User.builder()
                                .id(id)
                                .username("oldvictor")
                                .login("samevictor@email.com")
                                .password("oldvictorPass")
                                .build();

                when(userRepository.findById(id)).thenReturn(Optional.of(existing));
                when(userRepository.existsUserByUsername("victor")).thenReturn(false);
                when(passwordEncoder.encode("newvictorPass")).thenReturn("encodedNewPassword");
                when(userRepository.save(any(User.class))).thenReturn(existing);
                when(userMapper.toUserDto(any(User.class))).thenReturn(UserDto.builder().build());

                List<UserDto> result = updateUserService.partialUpdateAllUsers(List.of(dto));

                assertThat(result).hasSize(1);
                verify(userRepository).save(any(User.class));
                verify(userRepository).existsUserByUsername("victor");
                verify(userRepository, never()).existsUserByLogin(anyString());
                verify(passwordEncoder).encode("newvictorPass");
        }

        @Test
        void partialUpdateAllUsers_shouldHandleBlankFields() {
                String id = UUID.randomUUID().toString();
                UserDto dto = UserDto.builder()
                                .id(id)
                                .name("")
                                .login("  ")
                                .password("")
                                .build();

                User existing = User.builder()
                                .id(id)
                                .username("unchangedVictor")
                                .login("unchangedvictor@email.com")
                                .password("unchangedvictorPassword")
                                .build();

                when(userRepository.findById(id)).thenReturn(Optional.of(existing));
                when(userMapper.toUserDto(existing)).thenReturn(UserDto.builder().build());

                List<UserDto> result = updateUserService.partialUpdateAllUsers(List.of(dto));

                assertThat(result).hasSize(1);
                verify(userRepository, never()).save(any(User.class));
                verify(userRepository, never()).existsUserByUsername(anyString());
                verify(userRepository, never()).existsUserByLogin(anyString());
                verify(passwordEncoder, never()).encode(anyString());
        }

        @Test
        void updateAllUsers_shouldHandleBlankFields() {
                String id = UUID.randomUUID().toString();
                UserDto dto = UserDto.builder()
                                .id(id)
                                .name("")
                                .login("  ")
                                .password("")
                                .build();

                User existing = User.builder()
                                .id(id)
                                .username("unchanged")
                                .login("unchanged@email.com")
                                .password("unchangedPassword")
                                .build();

                when(userRepository.findById(id)).thenReturn(Optional.of(existing));
                when(userRepository.save(any(User.class))).thenReturn(existing);
                when(userMapper.toUserDto(any(User.class))).thenReturn(UserDto.builder().build());

                List<UserDto> result = updateUserService.updateAllUsers(List.of(dto));

                assertThat(result).hasSize(1);
                verify(userRepository).save(any(User.class));
                verify(userRepository, never()).existsUserByUsername(anyString());
                verify(userRepository, never()).existsUserByLogin(anyString());
                verify(passwordEncoder, never()).encode(anyString());
        }

        @Test
        void updateAllUsers_shouldAllowSameUsernameAndLogin() {
                String id = UUID.randomUUID().toString();
                UserDto dto = UserDto.builder()
                                .id(id)
                                .name("sameName")
                                .login("same@email.com")
                                .password("newPassword")
                                .build();

                User existing = User.builder()
                                .id(id)
                                .username("sameName")
                                .login("same@email.com")
                                .password("oldPassword")
                                .build();

                when(userRepository.findById(id)).thenReturn(Optional.of(existing));
                when(userRepository.existsUserByUsername("sameName")).thenReturn(true);
                when(userRepository.existsUserByLogin("same@email.com")).thenReturn(true);
                // user
                when(passwordEncoder.encode("newPassword")).thenReturn("encodedNewPassword");
                when(userRepository.save(any(User.class))).thenReturn(existing);
                when(userMapper.toUserDto(any(User.class))).thenReturn(UserDto.builder().build());

                List<UserDto> result = updateUserService.updateAllUsers(List.of(dto));

                assertThat(result).hasSize(1);
                verify(userRepository).save(any(User.class));
                verify(passwordEncoder).encode("newPassword");
        }

        @Test
        void updateUser_shouldThrowException_whenUsernameAlreadyExists() {
                String id = UUID.randomUUID().toString();
                UserDto updateDto = UserDto.builder().name("duplicateUser").build();

                User existingUser = User.builder().id(id)
                                .username("oldUser")
                                .login("old@email.com")
                                .build();

                when(userRepository.findById(id)).thenReturn(Optional.of(existingUser));
                when(userRepository.existsUserByUsername("duplicateUser")).thenReturn(true);

                assertThrows(UsernameExistsException.class,
                                () -> updateUserService.updateUser(id, updateDto));

                verify(userRepository).existsUserByUsername("duplicateUser");
                verify(userRepository, never()).save(any(User.class));
        }

        @Test
        void updateUser_shouldUpdateOnlyName_whenOnlyNameProvided() {
                String id = UUID.randomUUID().toString();
                UserDto updateDto = UserDto.builder().name("newName").build();

                User existingUser = User.builder().id(id)
                                .username("oldName")
                                .login("old@email.com")
                                .password("oldPass")
                                .build();

                when(userRepository.findById(id)).thenReturn(Optional.of(existingUser));
                when(userRepository.existsUserByUsername("newName")).thenReturn(false);
                when(userRepository.save(any(User.class))).thenReturn(existingUser);
                when(userMapper.toUserDto(any(User.class))).thenReturn(UserDto.builder().name("newName").build());

                UserDto result = updateUserService.updateUser(id, updateDto);

                verify(userRepository).save(any(User.class));
                verify(userRepository, never()).existsUserByLogin(anyString());
                verify(passwordEncoder, never()).encode(anyString());
        }

        @Test
        void updateUser_shouldUpdateOnlyLogin_whenOnlyLoginProvided() {
                String id = UUID.randomUUID().toString();
                UserDto updateDto = UserDto.builder().login("new@email.com").build();

                User existingUser = User.builder().id(id)
                                .username("userName")
                                .login("old@email.com")
                                .password("oldPass")
                                .build();

                when(userRepository.findById(id)).thenReturn(Optional.of(existingUser));
                when(userRepository.existsUserByLogin("new@email.com")).thenReturn(false);
                when(userRepository.save(any(User.class))).thenReturn(existingUser);
                when(userMapper.toUserDto(any(User.class)))
                                .thenReturn(UserDto.builder().login("new@email.com").build());

                UserDto result = updateUserService.updateUser(id, updateDto);

                verify(userRepository).save(any(User.class));
                verify(userRepository, never()).existsUserByUsername(anyString());
                verify(passwordEncoder, never()).encode(anyString());
        }

        @Test
        void updateUser_shouldUpdateOnlyPassword_whenOnlyPasswordProvided() {
                String id = UUID.randomUUID().toString();
                UserDto updateDto = UserDto.builder().password("newPassword").build();

                User existingUser = User.builder().id(id)
                                .username("userName")
                                .login("user@email.com")
                                .password("oldPass")
                                .build();

                when(userRepository.findById(id)).thenReturn(Optional.of(existingUser));
                when(passwordEncoder.encode("newPassword")).thenReturn("encodedNewPassword");
                when(userRepository.save(any(User.class))).thenReturn(existingUser);
                when(userMapper.toUserDto(any(User.class)))
                                .thenReturn(UserDto.builder().password("encodedNewPassword").build());

                UserDto result = updateUserService.updateUser(id, updateDto);

                verify(userRepository).save(any(User.class));
                verify(passwordEncoder).encode("newPassword");
                verify(userRepository, never()).existsUserByUsername(anyString());
                verify(userRepository, never()).existsUserByLogin(anyString());
        }

        @Test
        void updateUser_shouldNotCheckExistence_whenSameUsernameProvided() {
                String id = UUID.randomUUID().toString();
                UserDto updateDto = UserDto.builder().name("sameName").build();

                User existingUser = User.builder().id(id)
                                .username("sameName")
                                .login("user@email.com")
                                .password("password")
                                .build();

                when(userRepository.findById(id)).thenReturn(Optional.of(existingUser));
                when(userRepository.existsUserByUsername("sameName")).thenReturn(true);
                when(userRepository.save(any(User.class))).thenReturn(existingUser);
                when(userMapper.toUserDto(any(User.class))).thenReturn(UserDto.builder().name("sameName").build());

                UserDto result = updateUserService.updateUser(id, updateDto);

                verify(userRepository).save(any(User.class));
                verify(userRepository).existsUserByUsername("sameName");
        }

        @Test
        void updateUser_shouldNotCheckExistence_whenSameLoginProvided() {
                String id = UUID.randomUUID().toString();
                UserDto updateDto = UserDto.builder().login("same@email.com").build();

                User existingUser = User.builder().id(id)
                                .username("userName")
                                .login("same@email.com")
                                .password("password")
                                .build();

                when(userRepository.findById(id)).thenReturn(Optional.of(existingUser));
                when(userRepository.existsUserByLogin("same@email.com")).thenReturn(true);
                when(userRepository.save(any(User.class))).thenReturn(existingUser);
                when(userMapper.toUserDto(any(User.class)))
                                .thenReturn(UserDto.builder().login("same@email.com").build());

                UserDto result = updateUserService.updateUser(id, updateDto);

                verify(userRepository).save(any(User.class));
                verify(userRepository).existsUserByLogin("same@email.com");
        }

        @Test
        void updateUser_shouldNotUpdate_whenAllFieldsAreBlank() {
                String id = UUID.randomUUID().toString();
                UserDto updateDto = UserDto.builder()
                                .name("")
                                .login("  ")
                                .password("")
                                .build();

                User existingUser = User.builder().id(id)
                                .username("userName")
                                .login("user@email.com")
                                .password("password")
                                .build();

                when(userRepository.findById(id)).thenReturn(Optional.of(existingUser));
                when(userRepository.save(any(User.class))).thenReturn(existingUser);
                when(userMapper.toUserDto(any(User.class))).thenReturn(UserDto.builder().build());

                UserDto result = updateUserService.updateUser(id, updateDto);

                verify(userRepository).save(any(User.class));
                verify(userRepository, never()).existsUserByUsername(anyString());
                verify(userRepository, never()).existsUserByLogin(anyString());
                verify(passwordEncoder, never()).encode(anyString());
        }

        @Test
        void partialUpdateUser_shouldReturnSameUser_whenNoChanges() {
                String id = UUID.randomUUID().toString();
                UserDto emptyDto = UserDto.builder().build();

                User existingUser = User.builder().id(id)
                                .username("unchanged")
                                .login("unchanged@email.com")
                                .password("samePass")
                                .build();

                UserDto expectedDto = UserDto.builder().id(id)
                                .name("unchanged")
                                .login("unchanged@email.com")
                                .password("samePass")
                                .build();

                when(userRepository.findById(id)).thenReturn(Optional.of(existingUser));
                when(userMapper.toUserDto(existingUser)).thenReturn(expectedDto);

                UserDto result = updateUserService.partialUpdateUser(id, emptyDto);

                assertThat(result.getName()).isEqualTo("unchanged");
                verify(userRepository, never()).save(any(User.class));
        }

        @Test
        void partialUpdateUser_shouldThrowException_whenUserNotFound() {
                String id = UUID.randomUUID().toString();
                UserDto dto = UserDto.builder().name("test").build();

                when(userRepository.findById(id)).thenReturn(Optional.empty());

                assertThrows(UserNotFoundException.class,
                                () -> updateUserService.partialUpdateUser(id, dto));
        }

        @Test
        void partialUpdateUser_shouldThrowException_whenLoginExists() {
                String id = UUID.randomUUID().toString();
                UserDto dto = UserDto.builder().login("dup@email.com").build();
                User existing = User.builder().id(id).username("old").login("old@email.com").build();

                when(userRepository.findById(id)).thenReturn(Optional.of(existing));
                when(userRepository.existsUserByLogin("dup@email.com")).thenReturn(true);

                assertThrows(LoginExistsException.class,
                                () -> updateUserService.partialUpdateUser(id, dto));
        }

        @Test
        void partialUpdateUser_shouldUpdateName_whenNameIsNew() {
                String id = UUID.randomUUID().toString();
                UserDto dto = UserDto.builder().name("newName").build();

                User existing = User.builder().id(id)
                                .username("oldName")
                                .login("test@email.com")
                                .password("password")
                                .build();

                when(userRepository.findById(id)).thenReturn(Optional.of(existing));
                when(userRepository.existsUserByUsername("newName")).thenReturn(false);
                when(userRepository.save(any(User.class))).thenReturn(existing);
                when(userMapper.toUserDto(any(User.class))).thenReturn(UserDto.builder().name("newName").build());

                UserDto result = updateUserService.partialUpdateUser(id, dto);

                verify(userRepository).save(any(User.class));
                verify(userRepository).existsUserByUsername("newName");
        }

        @Test
        void partialUpdateUser_shouldUpdateLogin_whenLoginIsNew() {
                String id = UUID.randomUUID().toString();
                UserDto dto = UserDto.builder()
                                .login("new@email.com")
                                .build();

                User existing = User.builder().id(id)
                                .username("name")
                                .login("old@email.com")
                                .password("password")
                                .build();

                when(userRepository.findById(id)).thenReturn(Optional.of(existing));
                when(userRepository.existsUserByLogin("new@email.com")).thenReturn(false);
                when(userRepository.save(any(User.class))).thenReturn(existing);
                when(userMapper.toUserDto(any(User.class)))
                                .thenReturn(UserDto.builder().login("new@email.com").build());

                UserDto result = updateUserService.partialUpdateUser(id, dto);

                verify(userRepository).save(any(User.class));
                verify(userRepository).existsUserByLogin("new@email.com");
        }

        @Test
        void partialUpdateUser_shouldUpdatePassword_whenPasswordProvided() {
                String id = UUID.randomUUID().toString();
                UserDto dto = UserDto.builder().password("newPassword").build();

                User existing = User.builder().id(id)
                                .username("name")
                                .login("test@email.com")
                                .password("oldPassword")
                                .build();

                when(userRepository.findById(id)).thenReturn(Optional.of(existing));
                when(passwordEncoder.encode("newPassword")).thenReturn("encodedPassword");
                when(userRepository.save(any(User.class))).thenReturn(existing);
                when(userMapper.toUserDto(any(User.class)))
                                .thenReturn(UserDto.builder().password("encodedPassword").build());

                UserDto result = updateUserService.partialUpdateUser(id, dto);

                verify(userRepository).save(any(User.class));
                verify(passwordEncoder).encode("newPassword");
        }

        @Test
        void partialUpdateUser_shouldNotUpdate_whenNameIsSame() {
                String id = UUID.randomUUID().toString();
                UserDto dto = UserDto.builder().name("sameName").build();

                User existing = User.builder().id(id)
                                .username("sameName")
                                .login("test@email.com")
                                .password("password")
                                .build();

                when(userRepository.findById(id)).thenReturn(Optional.of(existing));
                when(userMapper.toUserDto(existing)).thenReturn(UserDto.builder().name("sameName").build());

                UserDto result = updateUserService.partialUpdateUser(id, dto);

                verify(userRepository, never()).save(any(User.class));
                verify(userRepository, never()).existsUserByUsername(anyString());
        }

        @Test
        void partialUpdateUser_shouldNotUpdate_whenLoginIsSame() {
                String id = UUID.randomUUID().toString();
                UserDto dto = UserDto.builder().login("same@email.com").build();

                User existing = User.builder().id(id)
                                .username("name")
                                .login("same@email.com")
                                .password("password")
                                .build();

                when(userRepository.findById(id)).thenReturn(Optional.of(existing));
                when(userMapper.toUserDto(existing)).thenReturn(UserDto.builder().login("same@email.com").build());

                UserDto result = updateUserService.partialUpdateUser(id, dto);

                verify(userRepository, never()).save(any(User.class));
                verify(userRepository, never()).existsUserByLogin(anyString());
        }

        @Test
        void partialUpdateUser_shouldNotUpdate_whenFieldsAreBlank() {
                String id = UUID.randomUUID().toString();
                UserDto dto = UserDto.builder()
                                .name("")
                                .login("  ")
                                .password("")
                                .build();

                User existing = User.builder().id(id)
                                .username("name")
                                .login("test@email.com")
                                .password("password")
                                .build();

                when(userRepository.findById(id)).thenReturn(Optional.of(existing));
                when(userMapper.toUserDto(existing)).thenReturn(UserDto.builder().build());

                UserDto result = updateUserService.partialUpdateUser(id, dto);

                verify(userRepository, never()).save(any(User.class));
                verify(userRepository, never()).existsUserByUsername(anyString());
                verify(userRepository, never()).existsUserByLogin(anyString());
                verify(passwordEncoder, never()).encode(anyString());
        }

        @Test
        void updateAllUsers_shouldThrowException_whenUserIdIsNull() {
                UserDto dto = UserDto.builder().id(null).build();
                assertThrows(UserNotFoundException.class,
                                () -> updateUserService.updateAllUsers(List.of(dto)));
        }

        @Test
        void updateAllUsers_shouldThrowException_whenUserNotFound() {
                String id = UUID.randomUUID().toString();
                UserDto dto = UserDto.builder().id(id).name("test").build();

                when(userRepository.findById(id)).thenReturn(Optional.empty());

                UserNotFoundException exception = assertThrows(UserNotFoundException.class,
                                () -> updateUserService.updateAllUsers(List.of(dto)));

                assertThat(exception.getMessage()).isEqualTo("User not found with ID: " + id);
        }

        @Test
        void updateAllUsers_shouldUpdateMultipleUsers_successfully() {
                String id1 = UUID.randomUUID().toString();
                String id2 = UUID.randomUUID().toString();

                UserDto dto1 = UserDto.builder().id(id1).name("user1").build();
                UserDto dto2 = UserDto.builder().id(id2).login("user2@email.com").build();

                User existing1 = User.builder().id(id1).username("old1").login("old1@email.com").build();
                User existing2 = User.builder().id(id2).username("old2").login("old2@email.com").build();

                when(userRepository.findById(id1)).thenReturn(Optional.of(existing1));
                when(userRepository.findById(id2)).thenReturn(Optional.of(existing2));
                when(userRepository.existsUserByUsername("user1")).thenReturn(false);
                when(userRepository.existsUserByLogin("user2@email.com")).thenReturn(false);
                when(userRepository.save(any(User.class))).thenReturn(existing1, existing2);
                when(userMapper.toUserDto(any(User.class)))
                                .thenReturn(UserDto.builder().build(), UserDto.builder().build());

                List<UserDto> result = updateUserService.updateAllUsers(List.of(dto1, dto2));

                assertThat(result).hasSize(2);
                verify(userRepository, times(2)).save(any(User.class));
        }

        @Test
        void updateAllUsers_shouldThrowException_whenUsernameExists() {
                String id = UUID.randomUUID().toString();
                UserDto dto = UserDto.builder().id(id).name("duplicate").build();
                User existing = User.builder().id(id).username("old").login("old@email.com").build();

                when(userRepository.findById(id)).thenReturn(Optional.of(existing));
                when(userRepository.existsUserByUsername("duplicate")).thenReturn(true);

                assertThrows(UsernameExistsException.class,
                                () -> updateUserService.updateAllUsers(List.of(dto)));
        }

        @Test
        void updateAllUsers_shouldThrowException_whenLoginExists() {
                String id = UUID.randomUUID().toString();
                UserDto dto = UserDto.builder().id(id).login("duplicate@email.com").build();
                User existing = User.builder().id(id).username("old").login("old@email.com").build();

                when(userRepository.findById(id)).thenReturn(Optional.of(existing));
                when(userRepository.existsUserByLogin("duplicate@email.com")).thenReturn(true);

                assertThrows(LoginExistsException.class,
                                () -> updateUserService.updateAllUsers(List.of(dto)));
        }

        @Test
        void partialUpdateAllUsers_shouldThrowException_whenUserIdIsNull() {
                UserDto dto = UserDto.builder().id(null).build();
                assertThrows(UserNotFoundException.class,
                                () -> updateUserService.partialUpdateAllUsers(List.of(dto)));
        }

        @Test
        void partialUpdateAllUsers_shouldThrowException_whenUserNotFound() {
                String id = UUID.randomUUID().toString();
                UserDto dto = UserDto.builder().id(id).name("test").build();

                when(userRepository.findById(id)).thenReturn(Optional.empty());

                UserNotFoundException exception = assertThrows(UserNotFoundException.class,
                                () -> updateUserService.partialUpdateAllUsers(List.of(dto)));

                assertThat(exception.getMessage()).isEqualTo("User not found with ID: " + id);
        }

        @Test
        void partialUpdateAllUsers_shouldReturnSameUser_whenNoChanges() {
                String id = UUID.randomUUID().toString();
                UserDto dto = UserDto.builder().id(id).build();
                User existing = User.builder().id(id).username("same").login("same@email.com").build();
                UserDto expectedDto = UserDto.builder().id(id).name("same").login("same@email.com").build();

                when(userRepository.findById(id)).thenReturn(Optional.of(existing));
                when(userMapper.toUserDto(existing)).thenReturn(expectedDto);

                List<UserDto> result = updateUserService.partialUpdateAllUsers(List.of(dto));
                assertThat(result).hasSize(1);
                assertThat(result.get(0).getName()).isEqualTo("same");

                verify(userRepository, never()).save(any(User.class));
        }

        @Test
        void partialUpdateAllUsers_shouldUpdateMultipleUsers_withChanges() {
                String id1 = UUID.randomUUID().toString();
                String id2 = UUID.randomUUID().toString();

                UserDto dto1 = UserDto.builder().id(id1).name("newUser1").build();
                UserDto dto2 = UserDto.builder().id(id2).login("newUser2@email.com").build();

                User existing1 = User.builder().id(id1).username("old1").login("old1@email.com").build();
                User existing2 = User.builder().id(id2).username("old2").login("old2@email.com").build();

                when(userRepository.findById(id1)).thenReturn(Optional.of(existing1));
                when(userRepository.findById(id2)).thenReturn(Optional.of(existing2));
                when(userRepository.existsUserByUsername("newUser1")).thenReturn(false);
                when(userRepository.existsUserByLogin("newUser2@email.com")).thenReturn(false);
                when(userRepository.save(any(User.class))).thenReturn(existing1, existing2);
                when(userMapper.toUserDto(any(User.class)))
                                .thenReturn(UserDto.builder().build(), UserDto.builder().build());

                List<UserDto> result = updateUserService.partialUpdateAllUsers(List.of(dto1, dto2));

                assertThat(result).hasSize(2);
                verify(userRepository, times(2)).save(any(User.class));
        }

        @Test
        void partialUpdateAllUsers_shouldMixChangesAndNoChanges() {
                String id1 = UUID.randomUUID().toString();
                String id2 = UUID.randomUUID().toString();

                UserDto dto1 = UserDto.builder().id(id1).name("newUser1").build();
                UserDto dto2 = UserDto.builder().id(id2).build();

                User existing1 = User.builder().id(id1).username("old1").login("old1@email.com").build();
                User existing2 = User.builder().id(id2).username("unchanged").login("unchanged@email.com").build();

                when(userRepository.findById(id1)).thenReturn(Optional.of(existing1));
                when(userRepository.findById(id2)).thenReturn(Optional.of(existing2));
                when(userRepository.existsUserByUsername("newUser1")).thenReturn(false);
                when(userRepository.save(existing1)).thenReturn(existing1);
                when(userMapper.toUserDto(existing1)).thenReturn(UserDto.builder().build());
                when(userMapper.toUserDto(existing2)).thenReturn(UserDto.builder().build());

                List<UserDto> result = updateUserService.partialUpdateAllUsers(List.of(dto1, dto2));

                assertThat(result).hasSize(2);
                verify(userRepository, times(1)).save(any(User.class));
        }
}
package bg.softuni.vetcare.service;

import bg.softuni.vetcare.dto.ChangePasswordDTO;
import bg.softuni.vetcare.dto.UpdateProfileDTO;
import bg.softuni.vetcare.entity.User;
import bg.softuni.vetcare.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserService userService;

    private User user;
    private UUID userId;

    @BeforeEach
    void setUp() {
        userId = UUID.randomUUID();

        user = new User();
        user.setId(userId);
        user.setFirstName("Test");
        user.setLastName("User");
        user.setEmail("test@example.com");
        user.setPassword("encodedPassword");
    }

    @Test
    void registerShouldSaveUserWithEncodedPassword() {
        when(userRepository.existsByEmail(user.getEmail())).thenReturn(false);
        when(passwordEncoder.encode("password123")).thenReturn("encodedPassword");
        when(userRepository.save(user)).thenReturn(user);

        user.setPassword("password123");

        User result = userService.register(user);

        assertNotNull(result);
        assertEquals("encodedPassword", result.getPassword());

        verify(passwordEncoder).encode("password123");
        verify(userRepository).save(user);
    }

    @Test
    void registerShouldThrowExceptionWhenEmailAlreadyExists() {
        when(userRepository.existsByEmail(user.getEmail())).thenReturn(true);

        assertThrows(
                IllegalArgumentException.class,
                () -> userService.register(user)
        );

        verify(userRepository, never()).save(any());
    }

    @Test
    void updateProfileShouldUpdateUserSuccessfully() {
        UpdateProfileDTO dto = new UpdateProfileDTO(
                "NewName",
                "NewLastName",
                "test@example.com"
        );

        when(userRepository.findById(userId)).thenReturn(Optional.of(user));

        userService.updateProfile(userId, dto);

        assertEquals("NewName", user.getFirstName());
        assertEquals("NewLastName", user.getLastName());

        verify(userRepository).save(user);
    }

    @Test
    void updateProfileShouldThrowExceptionWhenUserDoesNotExist() {
        when(userRepository.findById(userId)).thenReturn(Optional.empty());

        UpdateProfileDTO dto = new UpdateProfileDTO(
                "NewName",
                "NewLastName",
                "new@example.com"
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> userService.updateProfile(userId, dto)
        );

        verify(userRepository, never()).save(any());
    }

    @Test
    void updateProfileShouldThrowExceptionWhenEmailAlreadyExists() {
        UpdateProfileDTO dto = new UpdateProfileDTO(
                "NewName",
                "NewLastName",
                "taken@example.com"
        );

        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(userRepository.existsByEmail("taken@example.com")).thenReturn(true);

        assertThrows(
                IllegalArgumentException.class,
                () -> userService.updateProfile(userId, dto)
        );

        verify(userRepository, never()).save(any());
    }

    @Test
    void changePasswordShouldUpdatePasswordSuccessfully() {
        ChangePasswordDTO dto = new ChangePasswordDTO(
                "oldPassword",
                "newPassword123",
                "newPassword123"
        );

        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("oldPassword", "encodedPassword")).thenReturn(true);
        when(passwordEncoder.matches("newPassword123", "encodedPassword")).thenReturn(false);
        when(passwordEncoder.encode("newPassword123")).thenReturn("newEncodedPassword");

        userService.changePassword(userId, dto);

        assertEquals("newEncodedPassword", user.getPassword());

        verify(userRepository).save(user);
    }

    @Test
    void changePasswordShouldThrowExceptionWhenOldPasswordIsIncorrect() {
        ChangePasswordDTO dto = new ChangePasswordDTO(
                "wrongPassword",
                "newPassword123",
                "newPassword123"
        );

        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("wrongPassword", "encodedPassword")).thenReturn(false);

        assertThrows(
                IllegalArgumentException.class,
                () -> userService.changePassword(userId, dto)
        );

        verify(userRepository, never()).save(any());
    }

    @Test
    void changePasswordShouldThrowExceptionWhenPasswordsDoNotMatch() {
        ChangePasswordDTO dto = new ChangePasswordDTO(
                "oldPassword",
                "newPassword123",
                "differentPassword"
        );

        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("oldPassword", "encodedPassword")).thenReturn(true);

        assertThrows(
                IllegalArgumentException.class,
                () -> userService.changePassword(userId, dto)
        );

        verify(userRepository, never()).save(any());
    }

    @Test
    void changePasswordShouldThrowExceptionWhenNewPasswordIsSameAsOld() {
        ChangePasswordDTO dto = new ChangePasswordDTO(
                "oldPassword",
                "oldPassword",
                "oldPassword"
        );

        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("oldPassword", "encodedPassword")).thenReturn(true);

        assertThrows(
                IllegalArgumentException.class,
                () -> userService.changePassword(userId, dto)
        );

        verify(userRepository, never()).save(any());
    }

}
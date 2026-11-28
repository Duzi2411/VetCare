package bg.softuni.vetcare.controller;

import bg.softuni.vetcare.dto.ChangePasswordDTO;
import bg.softuni.vetcare.dto.UpdateProfileDTO;
import bg.softuni.vetcare.entity.User;
import bg.softuni.vetcare.repository.UserRepository;
import bg.softuni.vetcare.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.ui.ExtendedModelMap;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.BindingResult;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProfileControllerTest {

    @Mock
    private UserService userService;

    @Mock
    private UserRepository userRepository;

    @Mock
    private User user;

    private ProfileController profileController;
    private Authentication authentication;
    private UUID userId;

    @BeforeEach
    void setUp() {
        profileController = new ProfileController(userService, userRepository);

        authentication = new UsernamePasswordAuthenticationToken(
                "user@example.com",
                "password"
        );

        userId = UUID.randomUUID();

        lenient().when(userRepository.findByEmail("user@example.com"))
                .thenReturn(Optional.of(user));

        lenient().when(user.getId()).thenReturn(userId);
        lenient().when(user.getFirstName()).thenReturn("Ivan");
        lenient().when(user.getLastName()).thenReturn("Ivanov");
        lenient().when(user.getEmail()).thenReturn("user@example.com");
    }

    @Test
    void showProfileShouldReturnProfilePage() {
        ExtendedModelMap model = new ExtendedModelMap();

        String result = profileController.showProfile(authentication, model);

        assertEquals("profile", result);
        assertNotNull(model.getAttribute("profile"));
        assertNotNull(model.getAttribute("changePassword"));
    }

    @Test
    void showProfileShouldThrowWhenUserDoesNotExist() {
        when(userRepository.findByEmail("user@example.com"))
                .thenReturn(Optional.empty());

        assertThrows(
                IllegalArgumentException.class,
                () -> profileController.showProfile(
                        authentication,
                        new ExtendedModelMap()
                )
        );
    }

    @Test
    void updateProfileShouldReturnProfilePageWhenValidationFails() {
        UpdateProfileDTO dto = new UpdateProfileDTO(
                "Ivan",
                "Ivanov",
                "user@example.com"
        );

        BindingResult bindingResult =
                new BeanPropertyBindingResult(dto, "profile");

        bindingResult.reject("invalid", "Invalid profile");

        ExtendedModelMap model = new ExtendedModelMap();

        String result = profileController.updateProfile(
                dto,
                bindingResult,
                authentication,
                model
        );

        assertEquals("profile", result);
        assertNotNull(model.getAttribute("changePassword"));

        verify(userService, never()).updateProfile(any(), any());
    }

    @Test
    void updateProfileShouldRedirectWhenSuccessful() {
        UpdateProfileDTO dto = new UpdateProfileDTO(
                "Ivan",
                "Ivanov",
                "user@example.com"
        );

        BindingResult bindingResult =
                new BeanPropertyBindingResult(dto, "profile");

        String result = profileController.updateProfile(
                dto,
                bindingResult,
                authentication,
                new ExtendedModelMap()
        );

        assertEquals("redirect:/profile?updated", result);

        verify(userService).updateProfile(userId, dto);
    }

    @Test
    void updateProfileShouldReturnProfilePageWhenServiceThrowsException() {
        UpdateProfileDTO dto = new UpdateProfileDTO(
                "Ivan",
                "Ivanov",
                "user@example.com"
        );

        BindingResult bindingResult =
                new BeanPropertyBindingResult(dto, "profile");

        doThrow(new IllegalArgumentException("Email already exists."))
                .when(userService).updateProfile(userId, dto);

        ExtendedModelMap model = new ExtendedModelMap();

        String result = profileController.updateProfile(
                dto,
                bindingResult,
                authentication,
                model
        );

        assertEquals("profile", result);
        assertEquals("Email already exists.", model.getAttribute("error"));
        assertNotNull(model.getAttribute("changePassword"));
    }

    @Test
    void changePasswordShouldReturnProfilePageWhenValidationFails() {
        ChangePasswordDTO dto = new ChangePasswordDTO(
                "",
                "",
                ""
        );

        BindingResult bindingResult =
                new BeanPropertyBindingResult(dto, "changePassword");

        bindingResult.reject("invalid", "Invalid password");

        ExtendedModelMap model = new ExtendedModelMap();

        String result = profileController.changePassword(
                dto,
                bindingResult,
                authentication,
                model
        );

        assertEquals("profile", result);
        assertNotNull(model.getAttribute("profile"));

        verify(userService, never()).changePassword(any(), any());
    }

    @Test
    void changePasswordShouldRedirectWhenSuccessful() {
        ChangePasswordDTO dto = new ChangePasswordDTO(
                "oldPassword",
                "newPassword",
                "newPassword"
        );

        BindingResult bindingResult =
                new BeanPropertyBindingResult(dto, "changePassword");

        String result = profileController.changePassword(
                dto,
                bindingResult,
                authentication,
                new ExtendedModelMap()
        );

        assertEquals("redirect:/profile?passwordChanged", result);

        verify(userService).changePassword(userId, dto);
    }

    @Test
    void changePasswordShouldReturnProfilePageWhenServiceThrowsException() {
        ChangePasswordDTO dto = new ChangePasswordDTO(
                "wrongPassword",
                "newPassword",
                "newPassword"
        );

        BindingResult bindingResult =
                new BeanPropertyBindingResult(dto, "changePassword");

        doThrow(new IllegalArgumentException("Incorrect current password."))
                .when(userService).changePassword(userId, dto);

        ExtendedModelMap model = new ExtendedModelMap();

        String result = profileController.changePassword(
                dto,
                bindingResult,
                authentication,
                model
        );

        assertEquals("profile", result);
        assertEquals(
                "Incorrect current password.",
                model.getAttribute("passwordError")
        );
        assertNotNull(model.getAttribute("profile"));
        assertNotNull(model.getAttribute("changePassword"));
    }

    @Test
    void changePasswordShouldThrowWhenUserDoesNotExist() {
        when(userRepository.findByEmail("user@example.com"))
                .thenReturn(Optional.empty());

        ChangePasswordDTO dto = new ChangePasswordDTO(
                "oldPassword",
                "newPassword",
                "newPassword"
        );

        BindingResult bindingResult =
                new BeanPropertyBindingResult(dto, "changePassword");

        assertThrows(
                IllegalArgumentException.class,
                () -> profileController.changePassword(
                        dto,
                        bindingResult,
                        authentication,
                        new ExtendedModelMap()
                )
        );

        verify(userService, never()).changePassword(any(), any());
    }
}
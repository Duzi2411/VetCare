package bg.softuni.vetcare.service;

import bg.softuni.vetcare.entity.Role;
import bg.softuni.vetcare.entity.User;
import bg.softuni.vetcare.exception.ResourceNotFoundException;
import bg.softuni.vetcare.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AdminServiceTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private AdminService adminService;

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
        user.setRole(Role.USER);
    }

    @Test
    void getAllUsersShouldReturnUsers() {
        when(userRepository.findAll()).thenReturn(List.of(user));

        List<User> result = adminService.getAllUsers();

        assertEquals(1, result.size());
        assertEquals("test@example.com", result.get(0).getEmail());

        verify(userRepository).findAll();
    }

    @Test
    void getAllUsersShouldReturnEmptyList() {
        when(userRepository.findAll()).thenReturn(List.of());

        List<User> result = adminService.getAllUsers();

        assertTrue(result.isEmpty());

        verify(userRepository).findAll();
    }

    @Test
    void changeUserRoleShouldUpdateRoleSuccessfully() {
        when(userRepository.findById(userId))
                .thenReturn(Optional.of(user));

        adminService.changeUserRole(userId, Role.ADMIN);

        assertEquals(Role.ADMIN, user.getRole());

        verify(userRepository).save(user);
    }

    @Test
    void changeUserRoleShouldThrowExceptionWhenUserDoesNotExist() {
        when(userRepository.findById(userId))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> adminService.changeUserRole(userId, Role.ADMIN)
        );

        verify(userRepository, never()).save(any());
    }
}
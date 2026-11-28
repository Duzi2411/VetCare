package bg.softuni.vetcare.controller;

import bg.softuni.vetcare.dto.CreateAppointmentDTO;
import bg.softuni.vetcare.entity.Appointment;
import bg.softuni.vetcare.entity.Pet;
import bg.softuni.vetcare.entity.User;
import bg.softuni.vetcare.repository.UserRepository;
import bg.softuni.vetcare.service.AppointmentService;
import bg.softuni.vetcare.service.PetService;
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

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AppointmentControllerTest {

    @Mock
    private AppointmentService appointmentService;

    @Mock
    private PetService petService;

    @Mock
    private UserRepository userRepository;

    @Mock
    private User user;

    @Mock
    private Pet pet;

    private AppointmentController appointmentController;
    private Authentication authentication;
    private UUID userId;

    @BeforeEach
    void setUp() {
        appointmentController = new AppointmentController(
                appointmentService,
                petService,
                userRepository
        );

        authentication = new UsernamePasswordAuthenticationToken(
                "user@example.com",
                "password"
        );

        userId = UUID.randomUUID();

        lenient().when(userRepository.findByEmail("user@example.com"))
                .thenReturn(Optional.of(user));

        lenient().when(user.getId()).thenReturn(userId);
    }

    @Test
    void getAppointmentsShouldReturnAppointmentsPage() {
        when(appointmentService.getAppointmentsByOwner(userId))
                .thenReturn(List.of(new Appointment()));

        ExtendedModelMap model = new ExtendedModelMap();

        String result = appointmentController.getAppointments(
                authentication,
                model
        );

        assertEquals("appointments", result);
        assertNotNull(model.getAttribute("appointments"));

        verify(appointmentService).getAppointmentsByOwner(userId);
    }

    @Test
    void getAppointmentsShouldThrowWhenUserDoesNotExist() {
        when(userRepository.findByEmail("user@example.com"))
                .thenReturn(Optional.empty());

        assertThrows(
                IllegalArgumentException.class,
                () -> appointmentController.getAppointments(
                        authentication,
                        new ExtendedModelMap()
                )
        );
    }

    @Test
    void addAppointmentFormShouldReturnFormPage() {
        when(petService.getPetsByOwner(userId))
                .thenReturn(List.of(pet));

        ExtendedModelMap model = new ExtendedModelMap();

        String result = appointmentController.addAppointmentForm(
                authentication,
                model
        );

        assertEquals("add-appointment", result);
        assertNotNull(model.getAttribute("appointment"));
        assertNotNull(model.getAttribute("pets"));

        verify(petService).getPetsByOwner(userId);
    }

    @Test
    void addAppointmentFormShouldThrowWhenUserDoesNotExist() {
        when(userRepository.findByEmail("user@example.com"))
                .thenReturn(Optional.empty());

        assertThrows(
                IllegalArgumentException.class,
                () -> appointmentController.addAppointmentForm(
                        authentication,
                        new ExtendedModelMap()
                )
        );
    }

    @Test
    void createAppointmentShouldReturnFormWhenBindingHasErrors() {
        CreateAppointmentDTO dto = new CreateAppointmentDTO(
                null,
                null,
                null
        );

        BindingResult bindingResult =
                new BeanPropertyBindingResult(dto, "appointment");

        bindingResult.reject("invalid", "Invalid appointment");

        when(petService.getPetsByOwner(userId))
                .thenReturn(List.of(pet));

        String result = appointmentController.createAppointment(
                dto,
                bindingResult,
                authentication,
                new ExtendedModelMap()
        );

        assertEquals("add-appointment", result);

        verify(petService).getPetsByOwner(userId);
        verify(appointmentService, never()).createAppointment(any());
    }

    @Test
    void createAppointmentShouldCreateAppointmentSuccessfully() {
        UUID petId = UUID.randomUUID();

        CreateAppointmentDTO dto = new CreateAppointmentDTO(
                petId,
                null,
                null
        );

        BindingResult bindingResult =
                new BeanPropertyBindingResult(dto, "appointment");

        User owner = mock(User.class);

        when(petService.getPetById(petId)).thenReturn(pet);
        when(pet.getOwner()).thenReturn(owner);
        when(owner.getId()).thenReturn(userId);

        String result = appointmentController.createAppointment(
                dto,
                bindingResult,
                authentication,
                new ExtendedModelMap()
        );

        assertEquals("redirect:/appointments", result);

        verify(appointmentService).createAppointment(any(Appointment.class));
    }

    @Test
    void createAppointmentShouldThrowWhenPetBelongsToAnotherUser() {
        UUID petId = UUID.randomUUID();

        CreateAppointmentDTO dto = new CreateAppointmentDTO(
                petId,
                null,
                null
        );

        BindingResult bindingResult =
                new BeanPropertyBindingResult(dto, "appointment");

        User owner = mock(User.class);

        when(petService.getPetById(petId)).thenReturn(pet);
        when(pet.getOwner()).thenReturn(owner);
        when(owner.getId()).thenReturn(UUID.randomUUID());

        assertThrows(
                IllegalArgumentException.class,
                () -> appointmentController.createAppointment(
                        dto,
                        bindingResult,
                        authentication,
                        new ExtendedModelMap()
                )
        );

        verify(appointmentService, never()).createAppointment(any());
    }

    @Test
    void cancelAppointmentShouldCancelAppointmentSuccessfully() {
        UUID appointmentId = UUID.randomUUID();

        Appointment appointment = mock(Appointment.class);
        User owner = mock(User.class);

        when(appointmentService.getAppointmentById(appointmentId))
                .thenReturn(appointment);
        when(appointment.getPet()).thenReturn(pet);
        when(pet.getOwner()).thenReturn(owner);
        when(owner.getId()).thenReturn(userId);

        String result = appointmentController.cancelAppointment(
                appointmentId,
                authentication
        );

        assertEquals("redirect:/appointments", result);

        verify(appointmentService).cancelAppointment(appointmentId);
    }

    @Test
    void cancelAppointmentShouldThrowWhenAppointmentBelongsToAnotherUser() {
        UUID appointmentId = UUID.randomUUID();

        Appointment appointment = mock(Appointment.class);
        User owner = mock(User.class);

        when(appointmentService.getAppointmentById(appointmentId))
                .thenReturn(appointment);
        when(appointment.getPet()).thenReturn(pet);
        when(pet.getOwner()).thenReturn(owner);
        when(owner.getId()).thenReturn(UUID.randomUUID());

        assertThrows(
                IllegalArgumentException.class,
                () -> appointmentController.cancelAppointment(
                        appointmentId,
                        authentication
                )
        );

        verify(appointmentService, never())
                .cancelAppointment(appointmentId);
    }

    @Test
    void cancelAppointmentShouldThrowWhenUserDoesNotExist() {
        UUID appointmentId = UUID.randomUUID();

        when(userRepository.findByEmail("user@example.com"))
                .thenReturn(Optional.empty());

        assertThrows(
                IllegalArgumentException.class,
                () -> appointmentController.cancelAppointment(
                        appointmentId,
                        authentication
                )
        );

        verify(appointmentService, never()).cancelAppointment(any());
    }
}
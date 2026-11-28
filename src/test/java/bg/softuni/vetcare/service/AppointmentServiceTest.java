package bg.softuni.vetcare.service;

import bg.softuni.vetcare.entity.Appointment;
import bg.softuni.vetcare.entity.AppointmentStatus;
import bg.softuni.vetcare.entity.Pet;
import bg.softuni.vetcare.entity.User;
import bg.softuni.vetcare.exception.ResourceNotFoundException;
import bg.softuni.vetcare.repository.AppointmentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AppointmentServiceTest {

    @Mock
    private AppointmentRepository appointmentRepository;

    @InjectMocks
    private AppointmentService appointmentService;

    private Appointment appointment;
    private UUID appointmentId;
    private UUID ownerId;

    @BeforeEach
    void setUp() {
        appointmentId = UUID.randomUUID();
        ownerId = UUID.randomUUID();

        User owner = new User();
        owner.setId(ownerId);

        Pet pet = new Pet();
        pet.setId(UUID.randomUUID());
        pet.setName("Rex");
        pet.setSpecies("Dog");
        pet.setOwner(owner);

        appointment = new Appointment();
        appointment.setId(appointmentId);
        appointment.setPet(pet);
        appointment.setAppointmentDate(LocalDateTime.now().plusDays(2));
        appointment.setDescription("Regular checkup");
        appointment.setStatus(AppointmentStatus.PENDING);
    }

    @Test
    void createAppointmentShouldSaveWithPendingStatus() {
        when(appointmentRepository.save(appointment)).thenReturn(appointment);

        Appointment result = appointmentService.createAppointment(appointment);

        assertNotNull(result);
        assertEquals(AppointmentStatus.PENDING, result.getStatus());

        verify(appointmentRepository).save(appointment);
    }

    @Test
    void getAppointmentsByOwnerShouldReturnAppointments() {
        when(appointmentRepository.findByPetOwnerId(ownerId))
                .thenReturn(List.of(appointment));

        List<Appointment> result =
                appointmentService.getAppointmentsByOwner(ownerId);

        assertEquals(1, result.size());
        assertEquals(appointmentId, result.get(0).getId());

        verify(appointmentRepository).findByPetOwnerId(ownerId);
    }

    @Test
    void getAppointmentsByOwnerShouldReturnEmptyList() {
        when(appointmentRepository.findByPetOwnerId(ownerId))
                .thenReturn(List.of());

        List<Appointment> result =
                appointmentService.getAppointmentsByOwner(ownerId);

        assertTrue(result.isEmpty());

        verify(appointmentRepository).findByPetOwnerId(ownerId);
    }

    @Test
    void getAppointmentByIdShouldReturnAppointmentWhenItExists() {
        when(appointmentRepository.findById(appointmentId))
                .thenReturn(Optional.of(appointment));

        Appointment result =
                appointmentService.getAppointmentById(appointmentId);

        assertNotNull(result);
        assertEquals(appointmentId, result.getId());

        verify(appointmentRepository).findById(appointmentId);
    }

    @Test
    void getAppointmentByIdShouldThrowExceptionWhenNotFound() {
        when(appointmentRepository.findById(appointmentId))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> appointmentService.getAppointmentById(appointmentId)
        );

        verify(appointmentRepository).findById(appointmentId);
    }

    @Test
    void cancelAppointmentShouldChangeStatusToCancelled() {
        when(appointmentRepository.findById(appointmentId))
                .thenReturn(Optional.of(appointment));
        when(appointmentRepository.save(appointment)).thenReturn(appointment);

        appointmentService.cancelAppointment(appointmentId);

        assertEquals(AppointmentStatus.CANCELLED, appointment.getStatus());

        verify(appointmentRepository).save(appointment);
    }
}
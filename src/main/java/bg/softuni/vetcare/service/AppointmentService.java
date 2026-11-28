package bg.softuni.vetcare.service;

import bg.softuni.vetcare.entity.Appointment;
import bg.softuni.vetcare.entity.AppointmentStatus;
import bg.softuni.vetcare.exception.ResourceNotFoundException;
import bg.softuni.vetcare.repository.AppointmentRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class AppointmentService {

    private static final Logger logger =
            LoggerFactory.getLogger(AppointmentService.class);

    private final AppointmentRepository appointmentRepository;

    public AppointmentService(AppointmentRepository appointmentRepository) {
        this.appointmentRepository = appointmentRepository;
    }

    @Transactional
    @CacheEvict(value = "appointments", allEntries = true)
    public Appointment createAppointment(Appointment appointment) {
        appointment.setStatus(AppointmentStatus.PENDING);

        Appointment savedAppointment = appointmentRepository.save(appointment);

        logger.info("Appointment created with ID: {}", savedAppointment.getId());

        return savedAppointment;
    }

    @Cacheable(value = "appointments", key = "#ownerId")
    public List<Appointment> getAppointmentsByOwner(UUID ownerId) {
        return appointmentRepository.findByPetOwnerId(ownerId);
    }

    public Appointment getAppointmentById(UUID id) {
        return appointmentRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Часът не е намерен."));
    }

    @Transactional
    @CacheEvict(value = "appointments", allEntries = true)
    public void cancelAppointment(UUID id) {
        Appointment appointment = getAppointmentById(id);

        appointment.setStatus(AppointmentStatus.CANCELLED);
        appointmentRepository.save(appointment);

        logger.info("Appointment cancelled with ID: {}", id);
    }
}
package bg.softuni.vetcare.scheduler;

import bg.softuni.vetcare.entity.Appointment;
import bg.softuni.vetcare.entity.AppointmentStatus;
import bg.softuni.vetcare.repository.AppointmentRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Component
public class AppointmentScheduler {

    private static final Logger logger =
            LoggerFactory.getLogger(AppointmentScheduler.class);

    private final AppointmentRepository appointmentRepository;

    public AppointmentScheduler(AppointmentRepository appointmentRepository) {
        this.appointmentRepository = appointmentRepository;
    }

    @Scheduled(cron = "0 0 8 * * *")
    public void checkUpcomingAppointments() {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime tomorrow = now.plusDays(1);

        List<Appointment> appointments =
                appointmentRepository.findAll().stream()
                        .filter(a -> a.getStatus() == AppointmentStatus.CONFIRMED)
                        .filter(a -> !a.getAppointmentDate().isBefore(now))
                        .filter(a -> !a.getAppointmentDate().isAfter(tomorrow))
                        .toList();

        logger.info("Daily appointment check completed. Upcoming confirmed appointments: {}",
                appointments.size());
    }

    @Scheduled(fixedRate = 60000)
    @Transactional
    public void completeExpiredAppointments() {
        LocalDateTime now = LocalDateTime.now();

        List<Appointment> appointments =
                appointmentRepository.findAll().stream()
                        .filter(a -> a.getStatus() == AppointmentStatus.CONFIRMED)
                        .filter(a -> a.getAppointmentDate().isBefore(now))
                        .toList();

        for (Appointment appointment : appointments) {
            appointment.setStatus(AppointmentStatus.COMPLETED);
        }

        if (!appointments.isEmpty()) {
            appointmentRepository.saveAll(appointments);
            logger.info("Automatically completed {} expired appointments.",
                    appointments.size());
        }
    }
}
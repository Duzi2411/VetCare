package bg.softuni.vetcare.repository;

import bg.softuni.vetcare.entity.Appointment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface AppointmentRepository extends JpaRepository<Appointment, UUID> {

    List<Appointment> findByPetOwnerId(UUID ownerId);

    void deleteByPetId(UUID petId);
}
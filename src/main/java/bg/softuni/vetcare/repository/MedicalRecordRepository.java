package bg.softuni.vetcare.repository;

import bg.softuni.vetcare.entity.MedicalRecord;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface MedicalRecordRepository extends JpaRepository<MedicalRecord, UUID> {

    List<MedicalRecord> findByPetId(UUID petId);

    void deleteByPetId(UUID petId);
}
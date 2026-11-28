package bg.softuni.vetcare.service;

import bg.softuni.vetcare.entity.MedicalRecord;
import bg.softuni.vetcare.exception.ResourceNotFoundException;
import bg.softuni.vetcare.repository.MedicalRecordRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class MedicalRecordService {

    private static final Logger logger =
            LoggerFactory.getLogger(MedicalRecordService.class);

    private final MedicalRecordRepository medicalRecordRepository;

    public MedicalRecordService(MedicalRecordRepository medicalRecordRepository) {
        this.medicalRecordRepository = medicalRecordRepository;
    }

    @Transactional
    @CacheEvict(value = "medicalRecords", allEntries = true)
    public MedicalRecord createMedicalRecord(MedicalRecord record) {
        MedicalRecord savedRecord = medicalRecordRepository.save(record);

        logger.info("Medical record created with ID: {}", savedRecord.getId());

        return savedRecord;
    }

    @Cacheable(value = "medicalRecords", key = "#petId")
    public List<MedicalRecord> getMedicalRecordsByPet(UUID petId) {
        return medicalRecordRepository.findByPetId(petId);
    }

    public MedicalRecord getMedicalRecordById(UUID id) {
        return medicalRecordRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Медицинският запис не е намерен."
                        ));
    }
}
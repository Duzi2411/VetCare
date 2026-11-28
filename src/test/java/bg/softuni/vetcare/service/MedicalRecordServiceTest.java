package bg.softuni.vetcare.service;

import bg.softuni.vetcare.entity.MedicalRecord;
import bg.softuni.vetcare.entity.Pet;
import bg.softuni.vetcare.entity.User;
import bg.softuni.vetcare.exception.ResourceNotFoundException;
import bg.softuni.vetcare.repository.MedicalRecordRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MedicalRecordServiceTest {

    @Mock
    private MedicalRecordRepository medicalRecordRepository;

    @InjectMocks
    private MedicalRecordService medicalRecordService;

    private MedicalRecord record;
    private UUID recordId;
    private UUID petId;

    @BeforeEach
    void setUp() {
        recordId = UUID.randomUUID();
        petId = UUID.randomUUID();

        User owner = new User();
        owner.setId(UUID.randomUUID());

        Pet pet = new Pet();
        pet.setId(petId);
        pet.setName("Rex");
        pet.setSpecies("Dog");
        pet.setOwner(owner);

        record = new MedicalRecord();
        record.setId(recordId);
        record.setPet(pet);
        record.setDiagnosis("Routine checkup");
        record.setTreatment("Regular monitoring");
        record.setVisitDate(LocalDate.now());
    }

    @Test
    void createMedicalRecordShouldSaveAndReturnRecord() {
        when(medicalRecordRepository.save(record)).thenReturn(record);

        MedicalRecord result =
                medicalRecordService.createMedicalRecord(record);

        assertNotNull(result);
        assertEquals(recordId, result.getId());
        assertEquals("Routine checkup", result.getDiagnosis());

        verify(medicalRecordRepository).save(record);
    }

    @Test
    void getMedicalRecordsByPetShouldReturnRecords() {
        when(medicalRecordRepository.findByPetId(petId))
                .thenReturn(List.of(record));

        List<MedicalRecord> result =
                medicalRecordService.getMedicalRecordsByPet(petId);

        assertEquals(1, result.size());
        assertEquals(recordId, result.get(0).getId());

        verify(medicalRecordRepository).findByPetId(petId);
    }

    @Test
    void getMedicalRecordsByPetShouldReturnEmptyList() {
        when(medicalRecordRepository.findByPetId(petId))
                .thenReturn(List.of());

        List<MedicalRecord> result =
                medicalRecordService.getMedicalRecordsByPet(petId);

        assertTrue(result.isEmpty());

        verify(medicalRecordRepository).findByPetId(petId);
    }

    @Test
    void getMedicalRecordByIdShouldReturnRecordWhenItExists() {
        when(medicalRecordRepository.findById(recordId))
                .thenReturn(Optional.of(record));

        MedicalRecord result =
                medicalRecordService.getMedicalRecordById(recordId);

        assertNotNull(result);
        assertEquals(recordId, result.getId());

        verify(medicalRecordRepository).findById(recordId);
    }

    @Test
    void getMedicalRecordByIdShouldThrowExceptionWhenNotFound() {
        when(medicalRecordRepository.findById(recordId))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> medicalRecordService.getMedicalRecordById(recordId)
        );

        verify(medicalRecordRepository).findById(recordId);
    }
}
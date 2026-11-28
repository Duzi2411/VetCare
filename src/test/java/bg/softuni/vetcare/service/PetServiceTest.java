package bg.softuni.vetcare.service;

import bg.softuni.vetcare.entity.Pet;
import bg.softuni.vetcare.entity.User;
import bg.softuni.vetcare.exception.ResourceNotFoundException;
import bg.softuni.vetcare.repository.AppointmentRepository;
import bg.softuni.vetcare.repository.MedicalRecordRepository;
import bg.softuni.vetcare.repository.PetRepository;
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
class PetServiceTest {

    @Mock
    private PetRepository petRepository;

    @Mock
    private AppointmentRepository appointmentRepository;

    @Mock
    private MedicalRecordRepository medicalRecordRepository;

    @InjectMocks
    private PetService petService;

    private Pet pet;
    private UUID petId;
    private UUID ownerId;

    @BeforeEach
    void setUp() {
        petId = UUID.randomUUID();
        ownerId = UUID.randomUUID();

        User owner = new User();
        owner.setId(ownerId);

        pet = new Pet();
        pet.setId(petId);
        pet.setName("Rex");
        pet.setSpecies("Dog");
        pet.setOwner(owner);
    }

    @Test
    void addPetShouldSaveAndReturnPet() {
        when(petRepository.save(pet)).thenReturn(pet);

        Pet result = petService.addPet(pet);

        assertNotNull(result);
        assertEquals(petId, result.getId());
        assertEquals("Rex", result.getName());

        verify(petRepository).save(pet);
    }

    @Test
    void getPetsByOwnerShouldReturnPets() {
        when(petRepository.findByOwnerId(ownerId))
                .thenReturn(List.of(pet));

        List<Pet> result = petService.getPetsByOwner(ownerId);

        assertEquals(1, result.size());
        assertEquals(petId, result.get(0).getId());

        verify(petRepository).findByOwnerId(ownerId);
    }

    @Test
    void getPetsByOwnerShouldReturnEmptyList() {
        when(petRepository.findByOwnerId(ownerId))
                .thenReturn(List.of());

        List<Pet> result = petService.getPetsByOwner(ownerId);

        assertTrue(result.isEmpty());

        verify(petRepository).findByOwnerId(ownerId);
    }

    @Test
    void getPetByIdShouldReturnPetWhenItExists() {
        when(petRepository.findById(petId))
                .thenReturn(Optional.of(pet));

        Pet result = petService.getPetById(petId);

        assertNotNull(result);
        assertEquals(petId, result.getId());
        assertEquals("Rex", result.getName());

        verify(petRepository).findById(petId);
    }

    @Test
    void getPetByIdShouldThrowExceptionWhenPetDoesNotExist() {
        when(petRepository.findById(petId))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> petService.getPetById(petId)
        );

        verify(petRepository).findById(petId);
    }

    @Test
    void deletePetShouldDeleteRelatedRecordsAndPet() {
        when(petRepository.findById(petId))
                .thenReturn(Optional.of(pet));

        petService.deletePet(petId);

        verify(petRepository).findById(petId);
        verify(appointmentRepository).deleteByPetId(petId);
        verify(medicalRecordRepository).deleteByPetId(petId);
        verify(petRepository).delete(pet);
    }
}
package bg.softuni.vetcare.controller;

import bg.softuni.vetcare.dto.CreateMedicalRecordDTO;
import bg.softuni.vetcare.entity.MedicalRecord;
import bg.softuni.vetcare.entity.Pet;
import bg.softuni.vetcare.entity.User;
import bg.softuni.vetcare.repository.UserRepository;
import bg.softuni.vetcare.service.MedicalRecordService;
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
class MedicalRecordControllerTest {

    @Mock
    private MedicalRecordService medicalRecordService;

    @Mock
    private PetService petService;

    @Mock
    private UserRepository userRepository;

    @Mock
    private User user;

    @Mock
    private Pet pet;

    private MedicalRecordController medicalRecordController;
    private Authentication authentication;
    private UUID userId;
    private UUID petId;

    @BeforeEach
    void setUp() {
        medicalRecordController = new MedicalRecordController(
                medicalRecordService,
                petService,
                userRepository
        );

        authentication = new UsernamePasswordAuthenticationToken(
                "user@example.com",
                "password"
        );

        userId = UUID.randomUUID();
        petId = UUID.randomUUID();

        lenient().when(userRepository.findByEmail("user@example.com"))
                .thenReturn(Optional.of(user));

        lenient().when(user.getId()).thenReturn(userId);

        lenient().when(petService.getPetById(petId))
                .thenReturn(pet);

        lenient().when(pet.getOwner()).thenReturn(user);
    }

    @Test
    void getMedicalRecordsShouldReturnMedicalRecordsPage() {
        when(medicalRecordService.getMedicalRecordsByPet(petId))
                .thenReturn(List.of(new MedicalRecord()));

        ExtendedModelMap model = new ExtendedModelMap();

        String result = medicalRecordController.getMedicalRecords(
                petId,
                authentication,
                model
        );

        assertEquals("medical-records", result);
        assertEquals(pet, model.getAttribute("pet"));
        assertNotNull(model.getAttribute("records"));

        verify(medicalRecordService).getMedicalRecordsByPet(petId);
    }

    @Test
    void getMedicalRecordsShouldThrowWhenUserDoesNotExist() {
        when(userRepository.findByEmail("user@example.com"))
                .thenReturn(Optional.empty());

        assertThrows(
                IllegalArgumentException.class,
                () -> medicalRecordController.getMedicalRecords(
                        petId,
                        authentication,
                        new ExtendedModelMap()
                )
        );

        verify(petService, never()).getPetById(any());
    }

    @Test
    void getMedicalRecordsShouldThrowWhenPetBelongsToAnotherUser() {
        User anotherOwner = mock(User.class);

        when(pet.getOwner()).thenReturn(anotherOwner);
        when(anotherOwner.getId()).thenReturn(UUID.randomUUID());

        assertThrows(
                IllegalArgumentException.class,
                () -> medicalRecordController.getMedicalRecords(
                        petId,
                        authentication,
                        new ExtendedModelMap()
                )
        );

        verify(medicalRecordService, never())
                .getMedicalRecordsByPet(any());
    }

    @Test
    void showAddMedicalRecordFormShouldReturnFormPage() {
        ExtendedModelMap model = new ExtendedModelMap();

        String result = medicalRecordController.showAddMedicalRecordForm(
                petId,
                authentication,
                model
        );

        assertEquals("add-medical-record", result);
        assertEquals(petId, model.getAttribute("petId"));
        assertNotNull(model.getAttribute("record"));

        verify(petService).getPetById(petId);
    }

    @Test
    void showAddMedicalRecordFormShouldThrowWhenPetBelongsToAnotherUser() {
        User anotherOwner = mock(User.class);

        when(pet.getOwner()).thenReturn(anotherOwner);
        when(anotherOwner.getId()).thenReturn(UUID.randomUUID());

        assertThrows(
                IllegalArgumentException.class,
                () -> medicalRecordController.showAddMedicalRecordForm(
                        petId,
                        authentication,
                        new ExtendedModelMap()
                )
        );
    }

    @Test
    void addMedicalRecordShouldReturnFormWhenBindingHasErrors() {
        CreateMedicalRecordDTO dto = new CreateMedicalRecordDTO(
                petId,
                null,
                null,
                null
        );

        BindingResult bindingResult =
                new BeanPropertyBindingResult(dto, "record");

        bindingResult.reject("invalid", "Invalid medical record");

        ExtendedModelMap model = new ExtendedModelMap();

        String result = medicalRecordController.addMedicalRecord(
                dto,
                bindingResult,
                authentication,
                model
        );

        assertEquals("add-medical-record", result);
        assertEquals(petId, model.getAttribute("petId"));

        verify(petService, never()).getPetById(any());
        verify(medicalRecordService, never()).createMedicalRecord(any());
    }

    @Test
    void addMedicalRecordShouldCreateRecordSuccessfully() {
        CreateMedicalRecordDTO dto = new CreateMedicalRecordDTO(
                petId,
                "Healthy",
                "Regular check-up",
                null
        );

        BindingResult bindingResult =
                new BeanPropertyBindingResult(dto, "record");

        String result = medicalRecordController.addMedicalRecord(
                dto,
                bindingResult,
                authentication,
                new ExtendedModelMap()
        );

        assertEquals(
                "redirect:/medical-records/pet/" + petId,
                result
        );

        verify(petService).getPetById(petId);
        verify(medicalRecordService).createMedicalRecord(
                any(MedicalRecord.class)
        );
    }

    @Test
    void addMedicalRecordShouldThrowWhenPetBelongsToAnotherUser() {
        CreateMedicalRecordDTO dto = new CreateMedicalRecordDTO(
                petId,
                "Healthy",
                "Regular check-up",
                null
        );

        BindingResult bindingResult =
                new BeanPropertyBindingResult(dto, "record");

        User anotherOwner = mock(User.class);

        when(pet.getOwner()).thenReturn(anotherOwner);
        when(anotherOwner.getId()).thenReturn(UUID.randomUUID());

        assertThrows(
                IllegalArgumentException.class,
                () -> medicalRecordController.addMedicalRecord(
                        dto,
                        bindingResult,
                        authentication,
                        new ExtendedModelMap()
                )
        );

        verify(medicalRecordService, never()).createMedicalRecord(any());
    }

    @Test
    void addMedicalRecordShouldThrowWhenUserDoesNotExist() {
        CreateMedicalRecordDTO dto = new CreateMedicalRecordDTO(
                petId,
                "Healthy",
                "Regular check-up",
                null
        );

        BindingResult bindingResult =
                new BeanPropertyBindingResult(dto, "record");

        when(userRepository.findByEmail("user@example.com"))
                .thenReturn(Optional.empty());

        assertThrows(
                IllegalArgumentException.class,
                () -> medicalRecordController.addMedicalRecord(
                        dto,
                        bindingResult,
                        authentication,
                        new ExtendedModelMap()
                )
        );

        verify(medicalRecordService, never()).createMedicalRecord(any());
    }
}
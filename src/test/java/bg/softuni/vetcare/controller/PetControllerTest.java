package bg.softuni.vetcare.controller;

import bg.softuni.vetcare.dto.AddPetDTO;
import bg.softuni.vetcare.entity.Pet;
import bg.softuni.vetcare.entity.User;
import bg.softuni.vetcare.repository.UserRepository;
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
class PetControllerTest {

    @Mock
    private PetService petService;

    @Mock
    private UserRepository userRepository;

    @Mock
    private User user;

    @Mock
    private Pet pet;

    private PetController petController;
    private Authentication authentication;
    private UUID userId;

    @BeforeEach
    void setUp() {
        petController = new PetController(petService, userRepository);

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
    void getPetsShouldReturnPetsPage() {
        when(petService.getPetsByOwner(userId))
                .thenReturn(List.of(pet));

        ExtendedModelMap model = new ExtendedModelMap();

        String result = petController.getPets(authentication, model);

        assertEquals("pets", result);
        assertNotNull(model.getAttribute("pets"));

        verify(petService).getPetsByOwner(userId);
    }

    @Test
    void getPetsShouldThrowWhenUserDoesNotExist() {
        when(userRepository.findByEmail("user@example.com"))
                .thenReturn(Optional.empty());

        assertThrows(
                IllegalArgumentException.class,
                () -> petController.getPets(
                        authentication,
                        new ExtendedModelMap()
                )
        );

        verify(petService, never()).getPetsByOwner(any());
    }

    @Test
    void addPetFormShouldReturnFormPage() {
        ExtendedModelMap model = new ExtendedModelMap();

        String result = petController.addPetForm(model);

        assertEquals("add-pet", result);
        assertNotNull(model.getAttribute("pet"));
    }

    @Test
    void addPetShouldReturnFormWhenBindingHasErrors() {
        AddPetDTO dto = new AddPetDTO(
                null,
                null,
                null,
                null
        );

        BindingResult bindingResult =
                new BeanPropertyBindingResult(dto, "pet");

        bindingResult.reject("invalid", "Invalid pet");

        String result = petController.addPet(
                dto,
                bindingResult,
                authentication
        );

        assertEquals("add-pet", result);

        verify(userRepository, never()).findByEmail(any());
        verify(petService, never()).addPet(any());
    }

    @Test
    void addPetShouldCreatePetSuccessfully() {
        AddPetDTO dto = new AddPetDTO(
                "Max",
                "Dog",
                "Labrador",
                3
        );

        BindingResult bindingResult =
                new BeanPropertyBindingResult(dto, "pet");

        String result = petController.addPet(
                dto,
                bindingResult,
                authentication
        );

        assertEquals("redirect:/pets", result);

        verify(userRepository).findByEmail("user@example.com");
        verify(petService).addPet(any(Pet.class));
    }

    @Test
    void addPetShouldThrowWhenUserDoesNotExist() {
        AddPetDTO dto = new AddPetDTO(
                "Max",
                "Dog",
                "Labrador",
                3
        );

        BindingResult bindingResult =
                new BeanPropertyBindingResult(dto, "pet");

        when(userRepository.findByEmail("user@example.com"))
                .thenReturn(Optional.empty());

        assertThrows(
                IllegalArgumentException.class,
                () -> petController.addPet(
                        dto,
                        bindingResult,
                        authentication
                )
        );

        verify(petService, never()).addPet(any());
    }

    @Test
    void deletePetShouldDeletePetSuccessfully() {
        UUID petId = UUID.randomUUID();

        User owner = mock(User.class);

        when(petService.getPetById(petId)).thenReturn(pet);
        when(pet.getOwner()).thenReturn(owner);
        when(owner.getId()).thenReturn(userId);

        String result = petController.deletePet(petId, authentication);

        assertEquals("redirect:/pets", result);

        verify(petService).deletePet(petId);
    }

    @Test
    void deletePetShouldThrowWhenPetBelongsToAnotherUser() {
        UUID petId = UUID.randomUUID();

        User owner = mock(User.class);

        when(petService.getPetById(petId)).thenReturn(pet);
        when(pet.getOwner()).thenReturn(owner);
        when(owner.getId()).thenReturn(UUID.randomUUID());

        assertThrows(
                IllegalArgumentException.class,
                () -> petController.deletePet(petId, authentication)
        );

        verify(petService, never()).deletePet(petId);
    }

    @Test
    void deletePetShouldThrowWhenUserDoesNotExist() {
        UUID petId = UUID.randomUUID();

        when(userRepository.findByEmail("user@example.com"))
                .thenReturn(Optional.empty());

        assertThrows(
                IllegalArgumentException.class,
                () -> petController.deletePet(petId, authentication)
        );

        verify(petService, never()).getPetById(any());
        verify(petService, never()).deletePet(any());
    }
}
package bg.softuni.vetcare.controller;

import bg.softuni.vetcare.dto.AddPetDTO;
import bg.softuni.vetcare.entity.Pet;
import bg.softuni.vetcare.entity.User;
import bg.softuni.vetcare.repository.UserRepository;
import bg.softuni.vetcare.service.PetService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@Controller
@RequestMapping("/pets")
public class PetController {

    private final PetService petService;
    private final UserRepository userRepository;

    public PetController(PetService petService,
                         UserRepository userRepository) {
        this.petService = petService;
        this.userRepository = userRepository;
    }

    @GetMapping
    public String getPets(Authentication authentication, Model model) {

        User user = userRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new IllegalArgumentException("User not found."));

        model.addAttribute("pets",
                petService.getPetsByOwner(user.getId()));

        return "pets";
    }

    @GetMapping("/add")
    public String addPetForm(Model model) {
        model.addAttribute("pet", new AddPetDTO(null, null, null, null));
        return "add-pet";
    }

    @PostMapping("/add")
    public String addPet(
            @Valid @ModelAttribute("pet") AddPetDTO addPetDTO,
            BindingResult bindingResult,
            Authentication authentication) {

        if (bindingResult.hasErrors()) {
            return "add-pet";
        }

        User user = userRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new IllegalArgumentException("User not found."));

        Pet pet = new Pet();
        pet.setName(addPetDTO.name());
        pet.setSpecies(addPetDTO.species());
        pet.setBreed(addPetDTO.breed());
        pet.setAge(addPetDTO.age());
        pet.setOwner(user);

        petService.addPet(pet);

        return "redirect:/pets";
    }

    @PostMapping("/{id}/delete")
    public String deletePet(
            @PathVariable UUID id,
            Authentication authentication) {

        User user = userRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new IllegalArgumentException("User not found."));

        Pet pet = petService.getPetById(id);

        if (!pet.getOwner().getId().equals(user.getId())) {
            throw new IllegalArgumentException(
                    "You cannot delete another user's pet.");
        }

        petService.deletePet(id);

        return "redirect:/pets";
    }
}
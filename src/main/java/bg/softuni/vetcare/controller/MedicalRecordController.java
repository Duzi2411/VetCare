package bg.softuni.vetcare.controller;

import bg.softuni.vetcare.dto.CreateMedicalRecordDTO;
import bg.softuni.vetcare.entity.MedicalRecord;
import bg.softuni.vetcare.entity.Pet;
import bg.softuni.vetcare.entity.User;
import bg.softuni.vetcare.repository.UserRepository;
import bg.softuni.vetcare.service.MedicalRecordService;
import bg.softuni.vetcare.service.PetService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@Controller
@RequestMapping("/medical-records")
public class MedicalRecordController {

    private final MedicalRecordService medicalRecordService;
    private final PetService petService;
    private final UserRepository userRepository;

    public MedicalRecordController(
            MedicalRecordService medicalRecordService,
            PetService petService,
            UserRepository userRepository) {
        this.medicalRecordService = medicalRecordService;
        this.petService = petService;
        this.userRepository = userRepository;
    }

    @GetMapping("/pet/{petId}")
    public String getMedicalRecords(
            @PathVariable UUID petId,
            Authentication authentication,
            Model model) {

        User user = getCurrentUser(authentication);
        Pet pet = getOwnedPet(petId, user);

        model.addAttribute("pet", pet);
        model.addAttribute("records",
                medicalRecordService.getMedicalRecordsByPet(petId));

        return "medical-records";
    }

    @GetMapping("/add/{petId}")
    public String showAddMedicalRecordForm(
            @PathVariable UUID petId,
            Authentication authentication,
            Model model) {

        User user = getCurrentUser(authentication);
        getOwnedPet(petId, user);

        model.addAttribute("petId", petId);
        model.addAttribute("record",
                new CreateMedicalRecordDTO(petId, null, null, null));

        return "add-medical-record";
    }

    @PostMapping("/add")
    public String addMedicalRecord(
            @Valid @ModelAttribute("record") CreateMedicalRecordDTO recordDTO,
            BindingResult bindingResult,
            Authentication authentication,
            Model model) {

        User user = getCurrentUser(authentication);
        UUID petId = recordDTO.petId();

        if (bindingResult.hasErrors()) {
            model.addAttribute("petId", petId);
            return "add-medical-record";
        }

        Pet pet = getOwnedPet(petId, user);

        MedicalRecord record = new MedicalRecord();
        record.setPet(pet);
        record.setDiagnosis(recordDTO.diagnosis());
        record.setTreatment(recordDTO.treatment());
        record.setVisitDate(recordDTO.visitDate());

        medicalRecordService.createMedicalRecord(record);

        return "redirect:/medical-records/pet/" + petId;
    }

    private User getCurrentUser(Authentication authentication) {
        return userRepository.findByEmail(authentication.getName())
                .orElseThrow(() ->
                        new IllegalArgumentException("User not found."));
    }

    private Pet getOwnedPet(UUID petId, User user) {
        Pet pet = petService.getPetById(petId);

        if (!pet.getOwner().getId().equals(user.getId())) {
            throw new IllegalArgumentException(
                    "You cannot access another user's pet.");
        }

        return pet;
    }
}
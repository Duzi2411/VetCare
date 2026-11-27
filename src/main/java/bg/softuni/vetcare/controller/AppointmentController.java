package bg.softuni.vetcare.controller;

import bg.softuni.vetcare.dto.CreateAppointmentDTO;
import bg.softuni.vetcare.entity.Appointment;
import bg.softuni.vetcare.entity.Pet;
import bg.softuni.vetcare.entity.User;
import bg.softuni.vetcare.repository.UserRepository;
import bg.softuni.vetcare.service.AppointmentService;
import bg.softuni.vetcare.service.PetService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@Controller
@RequestMapping("/appointments")
public class AppointmentController {

    private final AppointmentService appointmentService;
    private final PetService petService;
    private final UserRepository userRepository;

    public AppointmentController(
            AppointmentService appointmentService,
            PetService petService,
            UserRepository userRepository
    ) {
        this.appointmentService = appointmentService;
        this.petService = petService;
        this.userRepository = userRepository;
    }

    @GetMapping
    public String getAppointments(Authentication authentication, Model model) {
        User user = userRepository.findByEmail(authentication.getName())
                .orElseThrow(() ->
                        new IllegalArgumentException("Потребителят не е намерен."));

        model.addAttribute(
                "appointments",
                appointmentService.getAppointmentsByOwner(user.getId())
        );

        return "appointments";
    }

    @GetMapping("/add")
    public String addAppointmentForm(Authentication authentication, Model model) {
        User user = userRepository.findByEmail(authentication.getName())
                .orElseThrow(() ->
                        new IllegalArgumentException("Потребителят не е намерен."));

        model.addAttribute(
                "appointment",
                new CreateAppointmentDTO(null, null, null)
        );

        model.addAttribute(
                "pets",
                petService.getPetsByOwner(user.getId())
        );

        return "add-appointment";
    }

    @PostMapping("/add")
    public String createAppointment(
            @Valid @ModelAttribute("appointment") CreateAppointmentDTO appointmentDTO,
            BindingResult bindingResult,
            Authentication authentication,
            Model model
    ) {
        User user = userRepository.findByEmail(authentication.getName())
                .orElseThrow(() ->
                        new IllegalArgumentException("Потребителят не е намерен."));

        if (bindingResult.hasErrors()) {
            model.addAttribute(
                    "pets",
                    petService.getPetsByOwner(user.getId())
            );
            return "add-appointment";
        }

        Pet pet = petService.getPetById(appointmentDTO.petId());

        if (!pet.getOwner().getId().equals(user.getId())) {
            throw new IllegalArgumentException(
                    "Нямате право да запазвате час за този любимец."
            );
        }

        Appointment appointment = new Appointment();
        appointment.setPet(pet);
        appointment.setAppointmentDate(appointmentDTO.appointmentDate());
        appointment.setDescription(appointmentDTO.description());

        appointmentService.createAppointment(appointment);

        return "redirect:/appointments";
    }

    @PostMapping("/{id}/cancel")
    public String cancelAppointment(
            @PathVariable UUID id,
            Authentication authentication
    ) {
        User user = userRepository.findByEmail(authentication.getName())
                .orElseThrow(() ->
                        new IllegalArgumentException("Потребителят не е намерен."));

        Appointment appointment = appointmentService.getAppointmentById(id);

        if (!appointment.getPet().getOwner().getId().equals(user.getId())) {
            throw new IllegalArgumentException(
                    "Нямате право да отменяте този час."
            );
        }

        appointmentService.cancelAppointment(id);

        return "redirect:/appointments";
    }
}
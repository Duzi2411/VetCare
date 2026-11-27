package bg.softuni.vetcare.controller;

import bg.softuni.vetcare.dto.ChangePasswordDTO;
import bg.softuni.vetcare.dto.UpdateProfileDTO;
import bg.softuni.vetcare.entity.User;
import bg.softuni.vetcare.repository.UserRepository;
import bg.softuni.vetcare.service.UserService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/profile")
public class ProfileController {

    private final UserService userService;
    private final UserRepository userRepository;

    public ProfileController(
            UserService userService,
            UserRepository userRepository) {
        this.userService = userService;
        this.userRepository = userRepository;
    }

    @GetMapping
    public String showProfile(Authentication authentication, Model model) {
        User user = getCurrentUser(authentication);

        model.addAttribute("profile", new UpdateProfileDTO(
                user.getFirstName(),
                user.getLastName(),
                user.getEmail()
        ));

        model.addAttribute("changePassword", new ChangePasswordDTO("", "", ""));

        return "profile";
    }

    @PostMapping
    public String updateProfile(
            @Valid @ModelAttribute("profile") UpdateProfileDTO profileDTO,
            BindingResult bindingResult,
            Authentication authentication,
            Model model) {

        User user = getCurrentUser(authentication);

        if (bindingResult.hasErrors()) {
            model.addAttribute("changePassword",
                    new ChangePasswordDTO("", "", ""));
            return "profile";
        }

        try {
            userService.updateProfile(user.getId(), profileDTO);
        } catch (IllegalArgumentException exception) {
            model.addAttribute("error", exception.getMessage());
            model.addAttribute("changePassword",
                    new ChangePasswordDTO("", "", ""));
            return "profile";
        }

        return "redirect:/profile?updated";
    }

    @PostMapping("/change-password")
    public String changePassword(
            @Valid @ModelAttribute("changePassword") ChangePasswordDTO dto,
            BindingResult bindingResult,
            Authentication authentication,
            Model model) {

        User user = getCurrentUser(authentication);

        if (bindingResult.hasErrors()) {
            model.addAttribute("profile", new UpdateProfileDTO(
                    user.getFirstName(),
                    user.getLastName(),
                    user.getEmail()
            ));
            return "profile";
        }

        try {
            userService.changePassword(user.getId(), dto);
        } catch (IllegalArgumentException exception) {
            model.addAttribute("passwordError", exception.getMessage());
            model.addAttribute("profile", new UpdateProfileDTO(
                    user.getFirstName(),
                    user.getLastName(),
                    user.getEmail()
            ));
            model.addAttribute("changePassword",
                    new ChangePasswordDTO("", "", ""));
            return "profile";
        }

        return "redirect:/profile?passwordChanged";
    }

    private User getCurrentUser(Authentication authentication) {
        return userRepository.findByEmail(authentication.getName())
                .orElseThrow(() ->
                        new IllegalArgumentException("User not found."));
    }
}
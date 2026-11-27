package bg.softuni.vetcare.controller;

import bg.softuni.vetcare.entity.Role;
import bg.softuni.vetcare.service.AdminService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@Controller
@RequestMapping("/admin")
public class AdminController {

    private final AdminService adminService;

    public AdminController(AdminService adminService) {
        this.adminService = adminService;
    }

    @GetMapping
    public String dashboard() {
        return "admin";
    }

    @GetMapping("/users")
    public String getUsers(Model model) {
        model.addAttribute("users", adminService.getAllUsers());
        model.addAttribute("roles", Role.values());

        return "admin-users";
    }

    @PostMapping("/users/{id}/role")
    public String changeUserRole(
            @PathVariable UUID id,
            @RequestParam Role role) {

        adminService.changeUserRole(id, role);

        return "redirect:/admin/users";
    }
}
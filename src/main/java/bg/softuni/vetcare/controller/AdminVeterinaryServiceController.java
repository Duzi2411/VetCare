package bg.softuni.vetcare.controller;

import bg.softuni.vetcare.dto.VeterinaryServiceDTO;
import bg.softuni.vetcare.service.VeterinaryCatalogService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.UUID;

@Controller
@RequestMapping("/admin/services")
public class AdminVeterinaryServiceController {

    private final VeterinaryCatalogService catalogService;

    public AdminVeterinaryServiceController(
            VeterinaryCatalogService catalogService) {
        this.catalogService = catalogService;
    }

    @GetMapping
    public String getServices(Model model) {
        model.addAttribute("services", catalogService.getActiveServices());
        return "admin-services";
    }

    @GetMapping("/add")
    public String addForm(Model model) {
        model.addAttribute("service", new VeterinaryServiceDTO(
                null, "", "", BigDecimal.ZERO, 30, true
        ));
        return "add-veterinary-service";
    }

    @PostMapping("/add")
    public String create(
            @Valid @ModelAttribute("service") VeterinaryServiceDTO dto,
            BindingResult bindingResult) {

        if (bindingResult.hasErrors()) {
            return "add-veterinary-service";
        }

        catalogService.create(dto);
        return "redirect:/admin/services";
    }

    @GetMapping("/edit/{id}")
    public String editForm(@PathVariable UUID id, Model model) {
        model.addAttribute("service", catalogService.getById(id));
        return "edit-veterinary-service";
    }

    @PostMapping("/edit/{id}")
    public String update(
            @PathVariable UUID id,
            @Valid @ModelAttribute("service") VeterinaryServiceDTO dto,
            BindingResult bindingResult) {

        if (bindingResult.hasErrors()) {
            return "edit-veterinary-service";
        }

        catalogService.update(id, dto);
        return "redirect:/admin/services";
    }

    @PostMapping("/delete/{id}")
    public String delete(@PathVariable UUID id) {
        catalogService.delete(id);
        return "redirect:/admin/services";
    }
}
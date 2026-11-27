package bg.softuni.vetcare.controller;

import bg.softuni.vetcare.service.VeterinaryCatalogService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/services")
public class VeterinaryCatalogController {

    private final VeterinaryCatalogService veterinaryCatalogService;

    public VeterinaryCatalogController(
            VeterinaryCatalogService veterinaryCatalogService) {
        this.veterinaryCatalogService = veterinaryCatalogService;
    }

    @GetMapping
    public String getServices(Model model) {
        model.addAttribute(
                "services",
                veterinaryCatalogService.getActiveServices()
        );

        return "services";
    }
}
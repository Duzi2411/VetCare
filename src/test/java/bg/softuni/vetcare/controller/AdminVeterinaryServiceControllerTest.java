package bg.softuni.vetcare.controller;

import bg.softuni.vetcare.dto.VeterinaryServiceDTO;
import bg.softuni.vetcare.service.VeterinaryCatalogService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.ui.ExtendedModelMap;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.BindingResult;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AdminVeterinaryServiceControllerTest {

    @Mock
    private VeterinaryCatalogService catalogService;

    private AdminVeterinaryServiceController controller;

    private UUID serviceId;
    private VeterinaryServiceDTO serviceDTO;

    @BeforeEach
    void setUp() {
        controller = new AdminVeterinaryServiceController(catalogService);

        serviceId = UUID.randomUUID();

        serviceDTO = new VeterinaryServiceDTO(
                serviceId,
                "Vaccination",
                "Annual vaccination",
                new BigDecimal("50.00"),
                30,
                true
        );
    }

    @Test
    void getServicesShouldReturnAdminServicesPage() {
        when(catalogService.getActiveServices())
                .thenReturn(List.of(serviceDTO));

        ExtendedModelMap model = new ExtendedModelMap();

        String result = controller.getServices(model);

        assertEquals("admin-services", result);
        assertNotNull(model.getAttribute("services"));

        verify(catalogService).getActiveServices();
    }

    @Test
    void addFormShouldReturnAddServicePage() {
        ExtendedModelMap model = new ExtendedModelMap();

        String result = controller.addForm(model);

        assertEquals("add-veterinary-service", result);
        assertNotNull(model.getAttribute("service"));
    }

    @Test
    void createShouldReturnFormWhenBindingHasErrors() {
        BindingResult bindingResult =
                new BeanPropertyBindingResult(serviceDTO, "service");

        bindingResult.reject("invalid", "Invalid service");

        String result = controller.create(serviceDTO, bindingResult);

        assertEquals("add-veterinary-service", result);

        verify(catalogService, never()).create(any());
    }

    @Test
    void createShouldCreateServiceSuccessfully() {
        BindingResult bindingResult =
                new BeanPropertyBindingResult(serviceDTO, "service");

        String result = controller.create(serviceDTO, bindingResult);

        assertEquals("redirect:/admin/services", result);

        verify(catalogService).create(serviceDTO);
    }

    @Test
    void editFormShouldReturnEditServicePage() {
        when(catalogService.getById(serviceId)).thenReturn(serviceDTO);

        ExtendedModelMap model = new ExtendedModelMap();

        String result = controller.editForm(serviceId, model);

        assertEquals("edit-veterinary-service", result);
        assertEquals(serviceDTO, model.getAttribute("service"));

        verify(catalogService).getById(serviceId);
    }

    @Test
    void updateShouldReturnFormWhenBindingHasErrors() {
        BindingResult bindingResult =
                new BeanPropertyBindingResult(serviceDTO, "service");

        bindingResult.reject("invalid", "Invalid service");

        String result = controller.update(
                serviceId,
                serviceDTO,
                bindingResult
        );

        assertEquals("edit-veterinary-service", result);

        verify(catalogService, never()).update(any(), any());
    }

    @Test
    void updateShouldUpdateServiceSuccessfully() {
        BindingResult bindingResult =
                new BeanPropertyBindingResult(serviceDTO, "service");

        String result = controller.update(
                serviceId,
                serviceDTO,
                bindingResult
        );

        assertEquals("redirect:/admin/services", result);

        verify(catalogService).update(serviceId, serviceDTO);
    }

    @Test
    void deleteShouldDeleteServiceSuccessfully() {
        String result = controller.delete(serviceId);

        assertEquals("redirect:/admin/services", result);

        verify(catalogService).delete(serviceId);
    }
}
package bg.softuni.vetcare.service;

import bg.softuni.vetcare.dto.VeterinaryServiceDTO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class VeterinaryCatalogServiceTest {

    @Mock
    private VeterinaryServiceClient veterinaryServiceClient;

    @InjectMocks
    private VeterinaryCatalogService veterinaryCatalogService;

    private VeterinaryServiceDTO serviceDTO;
    private UUID serviceId;

    @BeforeEach
    void setUp() {
        serviceId = UUID.randomUUID();

        serviceDTO = new VeterinaryServiceDTO(
                serviceId,
                "Vaccination",
                "Annual vaccination",
                new BigDecimal("45.00"),
                30,
                true
        );
    }

    @Test
    void getActiveServicesShouldReturnServices() {
        when(veterinaryServiceClient.getActiveServices())
                .thenReturn(List.of(serviceDTO));

        List<VeterinaryServiceDTO> result =
                veterinaryCatalogService.getActiveServices();

        assertEquals(1, result.size());
        assertEquals("Vaccination", result.get(0).name());

        verify(veterinaryServiceClient).getActiveServices();
    }

    @Test
    void getByIdShouldReturnService() {
        when(veterinaryServiceClient.getById(serviceId))
                .thenReturn(serviceDTO);

        VeterinaryServiceDTO result =
                veterinaryCatalogService.getById(serviceId);

        assertNotNull(result);
        assertEquals(serviceId, result.id());

        verify(veterinaryServiceClient).getById(serviceId);
    }

    @Test
    void createShouldReturnCreatedService() {
        when(veterinaryServiceClient.create(serviceDTO))
                .thenReturn(serviceDTO);

        VeterinaryServiceDTO result =
                veterinaryCatalogService.create(serviceDTO);

        assertNotNull(result);
        assertEquals("Vaccination", result.name());

        verify(veterinaryServiceClient).create(serviceDTO);
    }

    @Test
    void updateShouldReturnUpdatedService() {
        when(veterinaryServiceClient.update(serviceId, serviceDTO))
                .thenReturn(serviceDTO);

        VeterinaryServiceDTO result =
                veterinaryCatalogService.update(serviceId, serviceDTO);

        assertNotNull(result);
        assertEquals(serviceId, result.id());

        verify(veterinaryServiceClient).update(serviceId, serviceDTO);
    }

    @Test
    void deleteShouldCallClient() {
        doNothing().when(veterinaryServiceClient).delete(serviceId);

        assertDoesNotThrow(() ->
                veterinaryCatalogService.delete(serviceId));

        verify(veterinaryServiceClient).delete(serviceId);
    }
}
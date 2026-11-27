package bg.softuni.vetcare.service;

import bg.softuni.vetcare.dto.VeterinaryServiceDTO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class VeterinaryCatalogService {

    private static final Logger logger =
            LoggerFactory.getLogger(VeterinaryCatalogService.class);

    private final VeterinaryServiceClient veterinaryServiceClient;

    public VeterinaryCatalogService(
            VeterinaryServiceClient veterinaryServiceClient) {
        this.veterinaryServiceClient = veterinaryServiceClient;
    }

    public List<VeterinaryServiceDTO> getActiveServices() {
        return veterinaryServiceClient.getActiveServices();
    }

    public VeterinaryServiceDTO getById(UUID id) {
        return veterinaryServiceClient.getById(id);
    }

    public VeterinaryServiceDTO create(VeterinaryServiceDTO service) {
        VeterinaryServiceDTO created = veterinaryServiceClient.create(service);
        logger.info("Veterinary service created: {}", created.name());
        return created;
    }

    public VeterinaryServiceDTO update(
            UUID id,
            VeterinaryServiceDTO service) {

        VeterinaryServiceDTO updated =
                veterinaryServiceClient.update(id, service);

        logger.info("Veterinary service updated: {}", id);
        return updated;
    }

    public void delete(UUID id) {
        veterinaryServiceClient.delete(id);
        logger.info("Veterinary service deleted: {}", id);
    }
}
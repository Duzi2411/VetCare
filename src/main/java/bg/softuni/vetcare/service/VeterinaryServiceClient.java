package bg.softuni.vetcare.service;

import bg.softuni.vetcare.dto.VeterinaryServiceDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;
import java.util.UUID;

@FeignClient(
        name = "veterinaryServiceClient",
        url = "${vetcare.service.url}"
)
public interface VeterinaryServiceClient {

    @GetMapping("/api/services/active")
    List<VeterinaryServiceDTO> getActiveServices();

    @GetMapping("/api/services/{id}")
    VeterinaryServiceDTO getById(@PathVariable("id") UUID id);

    @PostMapping("/api/services")
    VeterinaryServiceDTO create(@RequestBody VeterinaryServiceDTO service);

    @PutMapping("/api/services/{id}")
    VeterinaryServiceDTO update(
            @PathVariable("id") UUID id,
            @RequestBody VeterinaryServiceDTO service
    );

    @DeleteMapping("/api/services/{id}")
    void delete(@PathVariable("id") UUID id);
}
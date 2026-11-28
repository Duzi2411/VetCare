package bg.softuni.vetcare;

import bg.softuni.vetcare.service.VeterinaryServiceClient;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

@SpringBootTest
@ActiveProfiles("test")
class VetcareMainApplicationTests {

    @MockitoBean
    private VeterinaryServiceClient veterinaryServiceClient;

    @Test
    void contextLoads() {
    }
}
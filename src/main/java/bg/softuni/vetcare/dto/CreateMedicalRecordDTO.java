package bg.softuni.vetcare.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.util.UUID;

public record CreateMedicalRecordDTO(

        @NotNull
        UUID petId,

        @NotBlank
        @Size(max = 1000)
        String diagnosis,

        @Size(max = 1000)
        String treatment,

        @NotNull
        @PastOrPresent
        LocalDate visitDate
) {
}
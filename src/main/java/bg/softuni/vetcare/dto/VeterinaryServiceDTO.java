package bg.softuni.vetcare.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.util.UUID;

public record VeterinaryServiceDTO(

        UUID id,

        @NotBlank(message = "Името на услугата е задължително.")
        @Size(max = 100)
        String name,

        @Size(max = 1000)
        String description,

        @NotNull(message = "Цената е задължителна.")
        @DecimalMin(value = "0.01")
        BigDecimal price,

        @NotNull(message = "Продължителността е задължителна.")
        @Positive
        Integer durationMinutes,

        @NotNull
        Boolean active

) {
}
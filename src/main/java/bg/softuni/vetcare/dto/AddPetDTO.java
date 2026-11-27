package bg.softuni.vetcare.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

public record AddPetDTO(

        @NotBlank
        @Size(min = 2, max = 50)
        String name,

        @NotBlank
        @Size(min = 2, max = 50)
        String species,

        String breed,

        @NotNull
        @PositiveOrZero
        Integer age
) {
}
package bg.softuni.vetcare.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UpdateProfileDTO(

        @NotBlank(message = "Името е задължително.")
        @Size(max = 50)
        String firstName,

        @NotBlank(message = "Фамилията е задължителна.")
        @Size(max = 50)
        String lastName,

        @NotBlank(message = "Имейлът е задължителен.")
        @Email(message = "Въведете валиден имейл.")
        String email

) {
}
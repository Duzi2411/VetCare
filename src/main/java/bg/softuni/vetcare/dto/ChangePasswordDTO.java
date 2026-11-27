package bg.softuni.vetcare.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ChangePasswordDTO(

        @NotBlank(message = "Въведи старата парола.")
        String oldPassword,

        @NotBlank(message = "Въведи нова парола.")
        @Size(min = 8, max = 100, message = "Новата парола трябва да е поне 8 символа.")
        String newPassword,

        @NotBlank(message = "Потвърди новата парола.")
        String confirmPassword

) {
}
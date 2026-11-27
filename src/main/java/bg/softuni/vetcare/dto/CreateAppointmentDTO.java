package bg.softuni.vetcare.dto;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;
import java.util.UUID;

public record CreateAppointmentDTO(

        @NotNull
        UUID petId,

        @NotNull
        @Future
        LocalDateTime appointmentDate,

        @Size(max = 500)
        String description
) {
}
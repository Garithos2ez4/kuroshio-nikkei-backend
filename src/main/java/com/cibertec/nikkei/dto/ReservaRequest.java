package com.cibertec.nikkei.dto;

import com.cibertec.nikkei.model.EstadoReserva;
import jakarta.validation.constraints.*;

import java.time.LocalDate;
import java.time.LocalTime;

public record ReservaRequest(
        @NotBlank(message = "El nombre del cliente es obligatorio")
        @Size(min = 3, max = 120, message = "El nombre debe tener entre 3 y 120 caracteres")
        String clienteNombre,

        @NotBlank(message = "El teléfono del cliente es obligatorio")
        @Pattern(regexp = "^[0-9+\\-\\s]{7,20}$", message = "Ingrese un teléfono válido de 7 a 20 dígitos")
        String clienteTelefono,

        @NotBlank(message = "El correo del cliente es obligatorio")
        @jakarta.validation.constraints.Size(max = 120, message = "El correo no puede superar 120 caracteres")
        @Email(message = "El correo del cliente no tiene un formato válido")
        String clienteEmail,

        @NotNull(message = "La fecha de reserva es obligatoria")
        LocalDate fechaReserva,

        LocalTime horaReserva,

        @NotNull(message = "Debe seleccionar un horario de 2 horas")
        Long horarioId,

        @NotNull(message = "El número de personas es obligatorio")
        @Min(value = 1, message = "Debe reservar para al menos 1 persona")
        @Max(value = 20, message = "El máximo por reserva es 20 personas")
        Integer numeroPersonas,

        @NotBlank(message = "La experiencia Nikkei es obligatoria")
        @Size(max = 80, message = "La experiencia no puede superar 80 caracteres")
        String experienciaNikkei,

        @Size(max = 300, message = "Las notas especiales no pueden superar 300 caracteres")
        String notasEspeciales,

        EstadoReserva estado,

        @NotNull(message = "Debe seleccionar una mesa")
        Long mesaId,

        Long platoId
) {
}

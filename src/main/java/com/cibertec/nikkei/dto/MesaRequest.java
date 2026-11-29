package com.cibertec.nikkei.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record MesaRequest(
        @NotBlank(message = "El código de mesa es obligatorio")
        @Size(max = 25, message = "El código no puede superar 25 caracteres")
        String codigo,

        @NotBlank(message = "El ambiente Nikkei es obligatorio")
        @Size(max = 60, message = "El ambiente no puede superar 60 caracteres")
        String ambiente,

        @NotNull(message = "La capacidad es obligatoria")
        @Min(value = 1, message = "La capacidad mínima es 1 comensal")
        @Max(value = 20, message = "La capacidad máxima es 20 comensales")
        Integer capacidad,

        @NotBlank(message = "La ubicación de la mesa es obligatoria")
        @Size(max = 120, message = "La ubicación no puede superar 120 caracteres")
        String ubicacion,

        Boolean disponible
) {
}

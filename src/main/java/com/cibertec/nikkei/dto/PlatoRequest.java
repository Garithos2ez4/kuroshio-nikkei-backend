package com.cibertec.nikkei.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record PlatoRequest(
        @NotBlank(message = "El código del plato es obligatorio")
        @Size(max = 20, message = "El código no puede superar 20 caracteres")
        String codigo,

        @NotBlank(message = "El nombre del plato es obligatorio")
        @Size(max = 100, message = "El nombre no puede superar 100 caracteres")
        String nombre,

        @NotBlank(message = "La descripción del plato es obligatoria")
        @Size(max = 300, message = "La descripción no puede superar 300 caracteres")
        String descripcion,

        @NotNull(message = "La cantidad de piezas es obligatoria")
        @Min(value = 1, message = "Debe indicar al menos 1 pieza")
        @Max(value = 50, message = "Máximo 50 piezas por plato")
        Integer piezas,

        @NotNull(message = "El precio es obligatorio")
        @Digits(integer = 8, fraction = 2, message = "El precio admite hasta 8 enteros y 2 decimales")
        @DecimalMin(value = "0.10", message = "El precio debe ser mayor a 0")
        BigDecimal precio,

        @NotBlank(message = "La categoría es obligatoria")
        @Size(max = 60, message = "La categoría no puede superar 60 caracteres")
        String categoria,

        Boolean disponible
) {
}

package com.cibertec.nikkei.dto;

import java.math.BigDecimal;

public record PlatoResponse(
        Long id,
        String codigo,
        String nombre,
        String descripcion,
        Integer piezas,
        BigDecimal precio,
        String categoria,
        boolean disponible
) {
}

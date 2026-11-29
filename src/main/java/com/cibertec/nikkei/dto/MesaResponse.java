package com.cibertec.nikkei.dto;

public record MesaResponse(
        Long id,
        String codigo,
        String ambiente,
        Integer capacidad,
        String ubicacion,
        boolean disponible
) {
}

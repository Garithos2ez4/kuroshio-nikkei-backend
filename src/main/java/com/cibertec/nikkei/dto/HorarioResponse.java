package com.cibertec.nikkei.dto;

import java.time.LocalTime;

public record HorarioResponse(
        Long id,
        String codigo,
        String turno,
        LocalTime horaInicio,
        LocalTime horaFin,
        Integer duracionHoras,
        boolean activo
) {
}

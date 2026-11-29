package com.cibertec.nikkei.dto;

import com.cibertec.nikkei.model.EstadoReserva;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

public record ReservaResponse(
        Long id,
        String codigoReserva,
        Long clienteId,
        String clienteNombre,
        String clienteTelefono,
        String clienteEmail,
        LocalDate fechaReserva,
        LocalTime horaReserva,
        LocalTime horaFin,
        Long horarioId,
        String horarioCodigo,
        String horarioTurno,
        Integer duracionHoras,
        Long detalleReservaId,
        Integer numeroPersonas,
        String experienciaNikkei,
        String notasEspeciales,
        EstadoReserva estado,
        Long mesaId,
        String mesaCodigo,
        String mesaAmbiente,
        Integer mesaCapacidad,
        Long platoId,
        String platoCodigo,
        String platoNombre,
        BigDecimal platoPrecio,
        String registradoPor,
        LocalDateTime creadoEn
) {
}

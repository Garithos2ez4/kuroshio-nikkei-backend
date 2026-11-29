package com.cibertec.nikkei.service;

import com.cibertec.nikkei.dto.ReservaRequest;
import com.cibertec.nikkei.dto.ReservaResponse;
import com.cibertec.nikkei.model.EstadoReserva;

import java.util.List;

public interface ReservaService {

    List<ReservaResponse> listar(EstadoReserva estado, String filtroTexto);

    ReservaResponse obtenerPorId(Long id);

    ReservaResponse crear(ReservaRequest request, String emailUsuario);

    ReservaResponse actualizar(Long id, ReservaRequest request);

    void eliminar(Long id);
}

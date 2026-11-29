package com.cibertec.nikkei.service;

import com.cibertec.nikkei.dto.PlatoRequest;
import com.cibertec.nikkei.dto.PlatoResponse;

import java.util.List;

public interface PlatoService {

    List<PlatoResponse> listarTodos(boolean soloDisponibles);

    PlatoResponse obtenerPorId(Long id);

    PlatoResponse crear(PlatoRequest request);

    PlatoResponse actualizar(Long id, PlatoRequest request);

    void eliminar(Long id);
}

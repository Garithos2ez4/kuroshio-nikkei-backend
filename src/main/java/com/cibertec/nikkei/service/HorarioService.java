package com.cibertec.nikkei.service;

import com.cibertec.nikkei.dto.HorarioResponse;

import java.util.List;

public interface HorarioService {

    List<HorarioResponse> listarTodos(boolean soloActivos);

    HorarioResponse obtenerPorId(Long id);
}

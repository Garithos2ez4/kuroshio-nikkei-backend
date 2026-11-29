package com.cibertec.nikkei.service;

import com.cibertec.nikkei.dto.MesaRequest;
import com.cibertec.nikkei.dto.MesaResponse;

import java.util.List;

public interface MesaService {

    List<MesaResponse> listarTodas(boolean soloDisponibles);

    MesaResponse obtenerPorId(Long id);

    MesaResponse crear(MesaRequest request);

    MesaResponse actualizar(Long id, MesaRequest request);

    void eliminar(Long id);
}

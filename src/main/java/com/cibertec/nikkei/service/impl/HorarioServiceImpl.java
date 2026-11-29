package com.cibertec.nikkei.service.impl;

import com.cibertec.nikkei.dto.HorarioResponse;
import com.cibertec.nikkei.exception.ResourceNotFoundException;
import com.cibertec.nikkei.model.Horario;
import com.cibertec.nikkei.repository.HorarioRepository;
import com.cibertec.nikkei.service.HorarioService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class HorarioServiceImpl implements HorarioService {

    private final HorarioRepository horarioRepository;

    @Override
    @Transactional(readOnly = true)
    public List<HorarioResponse> listarTodos(boolean soloActivos) {
        List<Horario> lista = soloActivos
                ? horarioRepository.findByActivoTrueOrderByHoraInicioAsc()
                : horarioRepository.findAllByOrderByHoraInicioAsc();
        return lista.stream().map(this::toResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public HorarioResponse obtenerPorId(Long id) {
        Horario horario = horarioRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("No se encontró el horario con ID: " + id));
        return toResponse(horario);
    }

    private HorarioResponse toResponse(Horario h) {
        return new HorarioResponse(
                h.getId(),
                h.getCodigo(),
                h.getTurno(),
                h.getHoraInicio(),
                h.getHoraFin(),
                h.getDuracionHoras(),
                h.isActivo()
        );
    }
}

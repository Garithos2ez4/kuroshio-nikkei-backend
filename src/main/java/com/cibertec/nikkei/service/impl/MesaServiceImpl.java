package com.cibertec.nikkei.service.impl;

import com.cibertec.nikkei.dto.MesaRequest;
import com.cibertec.nikkei.dto.MesaResponse;
import com.cibertec.nikkei.exception.BusinessException;
import com.cibertec.nikkei.exception.ResourceNotFoundException;
import com.cibertec.nikkei.model.Mesa;
import com.cibertec.nikkei.repository.MesaRepository;
import com.cibertec.nikkei.repository.ReservaRepository;
import com.cibertec.nikkei.service.MesaService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class MesaServiceImpl implements MesaService {

    private final MesaRepository mesaRepository;
    private final ReservaRepository reservaRepository;

    @Override
    @Transactional(readOnly = true)
    public List<MesaResponse> listarTodas(boolean soloDisponibles) {
        List<Mesa> mesas = soloDisponibles
                ? mesaRepository.findByDisponibleTrueOrderByCodigoAsc()
                : mesaRepository.findAllByOrderByCodigoAsc();
        return mesas.stream().map(this::toResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public MesaResponse obtenerPorId(Long id) {
        Mesa mesa = findMesaOrThrow(id);
        return toResponse(mesa);
    }

    @Override
    @Transactional
    public MesaResponse crear(MesaRequest request) {
        String codigoNormalizado = request.codigo().trim().toUpperCase();
        if (mesaRepository.existsByCodigo(codigoNormalizado)) {
            throw new BusinessException("Ya existe una mesa registrada con el código: " + codigoNormalizado);
        }

        Mesa mesa = new Mesa();
        applyRequest(mesa, request, codigoNormalizado);
        return toResponse(mesaRepository.save(mesa));
    }

    @Override
    @Transactional
    public MesaResponse actualizar(Long id, MesaRequest request) {
        Mesa mesa = findMesaOrThrow(id);
        String codigoNormalizado = request.codigo().trim().toUpperCase();
        if (mesaRepository.existsByCodigoAndIdNot(codigoNormalizado, id)) {
            throw new BusinessException("El código " + codigoNormalizado + " pertenece a otra mesa.");
        }

        applyRequest(mesa, request, codigoNormalizado);
        return toResponse(mesaRepository.save(mesa));
    }

    @Override
    @Transactional
    public void eliminar(Long id) {
        Mesa mesa = findMesaOrThrow(id);
        if (reservaRepository.existsByMesaId(id)) {
            throw new BusinessException(
                    "No se puede eliminar la mesa " + mesa.getCodigo() + " porque tiene reservas asociadas.");
        }
        mesaRepository.delete(mesa);
    }

    private Mesa findMesaOrThrow(Long id) {
        return mesaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("No se encontró la mesa con ID: " + id));
    }

    private void applyRequest(Mesa mesa, MesaRequest request, String codigoNormalizado) {
        mesa.setCodigo(codigoNormalizado);
        mesa.setAmbiente(request.ambiente().trim());
        mesa.setCapacidad(request.capacidad());
        mesa.setUbicacion(request.ubicacion().trim());
        mesa.setDisponible(request.disponible() == null || request.disponible());
    }

    private MesaResponse toResponse(Mesa mesa) {
        return new MesaResponse(
                mesa.getId(),
                mesa.getCodigo(),
                mesa.getAmbiente(),
                mesa.getCapacidad(),
                mesa.getUbicacion(),
                mesa.isDisponible()
        );
    }
}

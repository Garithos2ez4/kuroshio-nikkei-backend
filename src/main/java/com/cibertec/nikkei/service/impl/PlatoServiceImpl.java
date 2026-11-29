package com.cibertec.nikkei.service.impl;

import com.cibertec.nikkei.dto.PlatoRequest;
import com.cibertec.nikkei.dto.PlatoResponse;
import com.cibertec.nikkei.exception.BusinessException;
import com.cibertec.nikkei.exception.ResourceNotFoundException;
import com.cibertec.nikkei.model.Plato;
import com.cibertec.nikkei.repository.DetalleReservaRepository;
import com.cibertec.nikkei.repository.PlatoRepository;
import com.cibertec.nikkei.service.PlatoService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PlatoServiceImpl implements PlatoService {

    private final PlatoRepository platoRepository;
    private final DetalleReservaRepository detalleReservaRepository;

    @Override
    @Transactional(readOnly = true)
    public List<PlatoResponse> listarTodos(boolean soloDisponibles) {
        List<Plato> platos = soloDisponibles
                ? platoRepository.findByDisponibleTrueOrderByCodigoAsc()
                : platoRepository.findAllByOrderByCodigoAsc();
        return platos.stream().map(this::toResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public PlatoResponse obtenerPorId(Long id) {
        return toResponse(findPlatoOrThrow(id));
    }

    @Override
    @Transactional
    public PlatoResponse crear(PlatoRequest request) {
        String codigo = request.codigo().trim().toUpperCase();
        String nombre = request.nombre().trim();

        if (platoRepository.existsByCodigo(codigo)) {
            throw new BusinessException("Ya existe un plato con el código: " + codigo);
        }
        if (platoRepository.existsByNombreIgnoreCase(nombre)) {
            throw new BusinessException("Ya existe un plato registrado con el nombre: " + nombre);
        }

        Plato plato = new Plato();
        applyRequest(plato, request, codigo, nombre);
        return toResponse(platoRepository.save(plato));
    }

    @Override
    @Transactional
    public PlatoResponse actualizar(Long id, PlatoRequest request) {
        Plato plato = findPlatoOrThrow(id);
        String codigo = request.codigo().trim().toUpperCase();
        String nombre = request.nombre().trim();

        if (platoRepository.existsByCodigoAndIdNot(codigo, id)) {
            throw new BusinessException("El código " + codigo + " pertenece a otro plato.");
        }
        if (platoRepository.existsByNombreIgnoreCaseAndIdNot(nombre, id)) {
            throw new BusinessException("El nombre " + nombre + " ya pertenece a otro plato.");
        }

        applyRequest(plato, request, codigo, nombre);
        return toResponse(platoRepository.save(plato));
    }

    @Override
    @Transactional
    public void eliminar(Long id) {
        Plato plato = findPlatoOrThrow(id);
        if (detalleReservaRepository.existsByPlatoSugeridoId(id)) {
            throw new BusinessException(
                    "No se puede eliminar el plato " + plato.getNombre() + " porque está asociado a reservas.");
        }
        platoRepository.delete(plato);
    }

    private Plato findPlatoOrThrow(Long id) {
        return platoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("No se encontró el plato con ID: " + id));
    }

    private void applyRequest(Plato plato, PlatoRequest request, String codigo, String nombre) {
        plato.setCodigo(codigo);
        plato.setNombre(nombre);
        plato.setDescripcion(request.descripcion().trim());
        plato.setPiezas(request.piezas());
        plato.setPrecio(request.precio());
        plato.setCategoria(request.categoria().trim());
        plato.setDisponible(request.disponible() == null || request.disponible());
    }

    private PlatoResponse toResponse(Plato plato) {
        return new PlatoResponse(
                plato.getId(),
                plato.getCodigo(),
                plato.getNombre(),
                plato.getDescripcion(),
                plato.getPiezas(),
                plato.getPrecio(),
                plato.getCategoria(),
                plato.isDisponible()
        );
    }
}

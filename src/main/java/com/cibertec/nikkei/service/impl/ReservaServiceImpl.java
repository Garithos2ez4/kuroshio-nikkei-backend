package com.cibertec.nikkei.service.impl;

import com.cibertec.nikkei.dto.ReservaRequest;
import com.cibertec.nikkei.dto.ReservaResponse;
import com.cibertec.nikkei.exception.BusinessException;
import com.cibertec.nikkei.exception.ResourceNotFoundException;
import com.cibertec.nikkei.model.*;
import com.cibertec.nikkei.repository.*;
import com.cibertec.nikkei.service.ReservaService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ReservaServiceImpl implements ReservaService {

    private final ReservaRepository reservaRepository;
    private final ClienteRepository clienteRepository;
    private final MesaRepository mesaRepository;
    private final HorarioRepository horarioRepository;
    private final PlatoRepository platoRepository;
    private final UsuarioRepository usuarioRepository;

    @Override
    @Transactional(readOnly = true)
    public List<ReservaResponse> listar(EstadoReserva estado, String filtroTexto) {
        List<Reserva> reservas = estado != null
                ? reservaRepository.findByDetalleEstadoOrderByFechaReservaDescHorarioHoraInicioDesc(estado)
                : reservaRepository.findAllByOrderByFechaReservaDescHorarioHoraInicioDesc();

        if (filtroTexto != null && !filtroTexto.isBlank()) {
            String term = filtroTexto.trim().toLowerCase(Locale.ROOT);
            reservas = reservas.stream()
                    .filter(r -> matchesSearch(r, term))
                    .toList();
        }
        return reservas.stream().map(this::toResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public ReservaResponse obtenerPorId(Long id) {
        Reserva reserva = reservaRepository.findWithDetailsById(id)
                .orElseThrow(() -> new ResourceNotFoundException("No se encontró la reserva con ID: " + id));
        return toResponse(reserva);
    }

    @Override
    @Transactional
    public ReservaResponse crear(ReservaRequest request, String emailUsuario) {
        Mesa mesa = findMesaOrThrow(request.mesaId());
        if (!mesa.isDisponible()) {
            throw new BusinessException("La mesa " + mesa.getCodigo() + " no se encuentra disponible actualmente.");
        }

        Horario horario = findHorarioOrThrow(request.horarioId());
        if (!horario.isActivo()) {
            throw new BusinessException("El horario seleccionado (" + horario.getTurno() + ") no está activo.");
        }

        Plato platoSugerido = resolvePlato(request.platoId());

        EstadoReserva estadoInicial = request.estado() != null ? request.estado() : EstadoReserva.PENDIENTE;
        validateBusinessRules(request, mesa, horario, estadoInicial, null);

        Cliente cliente = resolveOrUpdateCliente(request);
        Usuario usuarioRegistro = emailUsuario != null
                ? usuarioRepository.findByEmail(emailUsuario.trim().toLowerCase()).orElse(null)
                : null;

        Reserva reserva = Reserva.builder()
                .codigoReserva(generateBookingCode())
                .fechaReserva(request.fechaReserva())
                .cliente(cliente)
                .mesa(mesa)
                .horario(horario)
                .usuarioRegistro(usuarioRegistro)
                .build();

        DetalleReserva detalle = DetalleReserva.builder()
                .platoSugerido(platoSugerido)
                .numeroPersonas(request.numeroPersonas())
                .experienciaNikkei(request.experienciaNikkei().trim())
                .notasEspeciales(request.notasEspeciales() != null ? request.notasEspeciales().trim() : null)
                .estado(estadoInicial)
                .build();
        reserva.asignarDetalle(detalle);

        Reserva guardada = reservaRepository.saveAndFlush(reserva);
        return toResponse(guardada);
    }

    @Override
    @Transactional
    public ReservaResponse actualizar(Long id, ReservaRequest request) {
        Reserva reserva = reservaRepository.findWithDetailsById(id)
                .orElseThrow(() -> new ResourceNotFoundException("No se encontró la reserva con ID: " + id));

        Mesa mesa = findMesaOrThrow(request.mesaId());
        boolean cambioDeMesa = !reserva.getMesa().getId().equals(mesa.getId());
        if (cambioDeMesa && !mesa.isDisponible()) {
            throw new BusinessException("La mesa seleccionada " + mesa.getCodigo() + " está deshabilitada.");
        }

        Horario horario = findHorarioOrThrow(request.horarioId());
        if (!horario.isActivo() && !reserva.getHorario().getId().equals(horario.getId())) {
            throw new BusinessException("El horario seleccionado no está activo.");
        }
        Plato platoSugerido = resolvePlato(request.platoId());

        DetalleReserva detalleActual = reserva.getDetalle();
        EstadoReserva estadoFinal = request.estado() != null
                ? request.estado()
                : (detalleActual != null ? detalleActual.getEstado() : EstadoReserva.PENDIENTE);

        validateBusinessRules(request, mesa, horario, estadoFinal, id);

        Cliente cliente = resolveOrUpdateCliente(request);
        reserva.setFechaReserva(request.fechaReserva());
        reserva.setCliente(cliente);
        reserva.setMesa(mesa);
        reserva.setHorario(horario);

        if (detalleActual == null) {
            detalleActual = new DetalleReserva();
            reserva.asignarDetalle(detalleActual);
        }
        detalleActual.setPlatoSugerido(platoSugerido);
        detalleActual.setNumeroPersonas(request.numeroPersonas());
        detalleActual.setExperienciaNikkei(request.experienciaNikkei().trim());
        detalleActual.setNotasEspeciales(request.notasEspeciales() != null ? request.notasEspeciales().trim() : null);
        detalleActual.setEstado(estadoFinal);

        reserva.sincronizarBloque();
        Reserva actualizada = reservaRepository.saveAndFlush(reserva);
        return toResponse(actualizada);
    }

    @Override
    @Transactional
    public void eliminar(Long id) {
        Reserva reserva = reservaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("No se encontró la reserva con ID: " + id));
        reservaRepository.delete(reserva);
    }

    private Plato resolvePlato(Long platoId) {
        if (platoId == null || platoId <= 0) {
            return null;
        }
        return platoRepository.findById(platoId)
                .orElseThrow(() -> new ResourceNotFoundException("No se encontró el plato con ID: " + platoId));
    }

    private Cliente resolveOrUpdateCliente(ReservaRequest request) {
        String emailNormalizado = request.clienteEmail().trim().toLowerCase(Locale.ROOT);
        Cliente cliente = clienteRepository.findByEmail(emailNormalizado)
                .orElseGet(Cliente::new);
        cliente.setNombreCompleto(request.clienteNombre().trim());
        cliente.setTelefono(request.clienteTelefono().trim());
        cliente.setEmail(emailNormalizado);
        return clienteRepository.save(cliente);
    }

    private Mesa findMesaOrThrow(Long mesaId) {
        return mesaRepository.findById(mesaId)
                .orElseThrow(() -> new ResourceNotFoundException("No se encontró la mesa con ID: " + mesaId));
    }

    private Horario findHorarioOrThrow(Long horarioId) {
        return horarioRepository.findById(horarioId)
                .orElseThrow(() -> new ResourceNotFoundException("No se encontró el horario con ID: " + horarioId));
    }

    private void validateBusinessRules(
            ReservaRequest request, Mesa mesa, Horario horario, EstadoReserva estadoDestino, Long currentReservaId) {
        if (request.numeroPersonas() > mesa.getCapacidad()) {
            throw new BusinessException(String.format(
                    "La mesa %s (%s) tiene capacidad máxima para %d comensales.",
                    mesa.getCodigo(), mesa.getAmbiente(), mesa.getCapacidad()));
        }

        if (estadoDestino != EstadoReserva.CANCELADA) {
            boolean ocupado = currentReservaId == null
                    ? reservaRepository.existsByMesaIdAndFechaReservaAndHorarioIdAndDetalleEstadoNot(
                            mesa.getId(), request.fechaReserva(), horario.getId(), EstadoReserva.CANCELADA)
                    : reservaRepository.existsByMesaIdAndFechaReservaAndHorarioIdAndDetalleEstadoNotAndIdNot(
                            mesa.getId(), request.fechaReserva(), horario.getId(),
                            EstadoReserva.CANCELADA, currentReservaId);

            if (ocupado) {
                throw new BusinessException(String.format(
                        "La mesa %s ya está reservada el %s en el bloque de 2 horas [%s]. Seleccione otra mesa u otro horario.",
                        mesa.getCodigo(), request.fechaReserva(), horario.getTurno()));
            }
        }
    }

    private boolean matchesSearch(Reserva reserva, String term) {
        Cliente cliente = reserva.getCliente();
        DetalleReserva detalle = reserva.getDetalle();
        Plato plato = detalle != null ? detalle.getPlatoSugerido() : null;
        return containsIgnoreCase(reserva.getCodigoReserva(), term)
                || containsIgnoreCase(cliente.getNombreCompleto(), term)
                || containsIgnoreCase(cliente.getEmail(), term)
                || (detalle != null && containsIgnoreCase(detalle.getExperienciaNikkei(), term))
                || (plato != null && containsIgnoreCase(plato.getNombre(), term))
                || containsIgnoreCase(reserva.getMesa().getCodigo(), term)
                || containsIgnoreCase(reserva.getMesa().getAmbiente(), term)
                || containsIgnoreCase(reserva.getHorario().getTurno(), term);
    }

    private boolean containsIgnoreCase(String value, String term) {
        return value != null && value.toLowerCase(Locale.ROOT).contains(term);
    }

    private String generateBookingCode() {
        String suffix = UUID.randomUUID().toString().substring(0, 6).toUpperCase(Locale.ROOT);
        return "NIK-" + LocalDate.now().getYear() + "-" + suffix;
    }

    private ReservaResponse toResponse(Reserva reserva) {
        Cliente cliente = reserva.getCliente();
        Mesa mesa = reserva.getMesa();
        Horario horario = reserva.getHorario();
        DetalleReserva detalle = reserva.getDetalle();
        Plato plato = detalle != null ? detalle.getPlatoSugerido() : null;
        String registradoPor = reserva.getUsuarioRegistro() != null
                ? reserva.getUsuarioRegistro().getNombreCompleto()
                : "Sistema";

        return new ReservaResponse(
                reserva.getId(),
                reserva.getCodigoReserva(),
                cliente.getId(),
                cliente.getNombreCompleto(),
                cliente.getTelefono(),
                cliente.getEmail(),
                reserva.getFechaReserva(),
                horario.getHoraInicio(),
                horario.getHoraFin(),
                horario.getId(),
                horario.getCodigo(),
                horario.getTurno(),
                horario.getDuracionHoras(),
                detalle != null ? detalle.getId() : null,
                detalle != null ? detalle.getNumeroPersonas() : 1,
                detalle != null ? detalle.getExperienciaNikkei() : "Carta Nikkei",
                detalle != null ? detalle.getNotasEspeciales() : null,
                detalle != null ? detalle.getEstado() : EstadoReserva.PENDIENTE,
                mesa.getId(),
                mesa.getCodigo(),
                mesa.getAmbiente(),
                mesa.getCapacidad(),
                plato != null ? plato.getId() : null,
                plato != null ? plato.getCodigo() : null,
                plato != null ? plato.getNombre() : null,
                plato != null ? plato.getPrecio() : null,
                registradoPor,
                reserva.getCreadoEn()
        );
    }
}

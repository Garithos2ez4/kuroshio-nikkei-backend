package com.cibertec.nikkei.repository;

import com.cibertec.nikkei.model.EstadoReserva;
import com.cibertec.nikkei.model.Reserva;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface ReservaRepository extends JpaRepository<Reserva, Long> {

    @EntityGraph(attributePaths = {"cliente", "mesa", "horario", "detalle", "usuarioRegistro"})
    List<Reserva> findAllByOrderByFechaReservaDescHorarioHoraInicioDesc();

    @EntityGraph(attributePaths = {"cliente", "mesa", "horario", "detalle", "usuarioRegistro"})
    List<Reserva> findByDetalleEstadoOrderByFechaReservaDescHorarioHoraInicioDesc(EstadoReserva estado);

    @EntityGraph(attributePaths = {"cliente", "mesa", "horario", "detalle", "usuarioRegistro"})
    Optional<Reserva> findWithDetailsById(Long id);

    boolean existsByMesaIdAndFechaReservaAndHorarioIdAndDetalleEstadoNot(
            Long mesaId, LocalDate fechaReserva, Long horarioId, EstadoReserva estadoExcluido);

    boolean existsByMesaIdAndFechaReservaAndHorarioIdAndDetalleEstadoNotAndIdNot(
            Long mesaId, LocalDate fechaReserva, Long horarioId, EstadoReserva estadoExcluido, Long id);

    boolean existsByMesaId(Long mesaId);
}

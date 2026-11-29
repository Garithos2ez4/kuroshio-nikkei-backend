package com.cibertec.nikkei.repository;

import com.cibertec.nikkei.model.DetalleReserva;
import com.cibertec.nikkei.model.EstadoReserva;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface DetalleReservaRepository extends JpaRepository<DetalleReserva, Long> {

    Optional<DetalleReserva> findByReservaId(Long reservaId);

    List<DetalleReserva> findByEstado(EstadoReserva estado);

    boolean existsByPlatoSugeridoId(Long platoId);
}

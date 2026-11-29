package com.cibertec.nikkei.repository;

import com.cibertec.nikkei.model.Horario;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

public interface HorarioRepository extends JpaRepository<Horario, Long> {

    Optional<Horario> findByCodigo(String codigo);

    Optional<Horario> findByHoraInicio(LocalTime horaInicio);

    boolean existsByCodigo(String codigo);

    List<Horario> findAllByOrderByHoraInicioAsc();

    List<Horario> findByActivoTrueOrderByHoraInicioAsc();
}

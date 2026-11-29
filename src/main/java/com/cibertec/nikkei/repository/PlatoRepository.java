package com.cibertec.nikkei.repository;

import com.cibertec.nikkei.model.Plato;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PlatoRepository extends JpaRepository<Plato, Long> {

    Optional<Plato> findByCodigo(String codigo);

    boolean existsByCodigo(String codigo);

    boolean existsByCodigoAndIdNot(String codigo, Long id);

    boolean existsByNombreIgnoreCase(String nombre);

    boolean existsByNombreIgnoreCaseAndIdNot(String nombre, Long id);

    List<Plato> findAllByOrderByCodigoAsc();

    List<Plato> findByDisponibleTrueOrderByCodigoAsc();
}

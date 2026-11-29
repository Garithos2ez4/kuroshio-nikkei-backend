package com.cibertec.nikkei.repository;

import com.cibertec.nikkei.model.Mesa;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface MesaRepository extends JpaRepository<Mesa, Long> {

    Optional<Mesa> findByCodigo(String codigo);

    boolean existsByCodigo(String codigo);

    boolean existsByCodigoAndIdNot(String codigo, Long id);

    List<Mesa> findByDisponibleTrueOrderByCodigoAsc();

    List<Mesa> findAllByOrderByCodigoAsc();
}

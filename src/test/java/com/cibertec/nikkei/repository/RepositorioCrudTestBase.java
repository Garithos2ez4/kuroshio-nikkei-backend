package com.cibertec.nikkei.repository;

import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;
import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
abstract class RepositorioCrudTestBase<T> {
    @Autowired EntityManager em;
    abstract JpaRepository<T, Long> repositorio();
    abstract T nuevo(String sufijo);
    abstract Long id(T entidad);
    abstract String valor(T entidad);
    abstract void modificar(T entidad);
    abstract String valorModificado();

    T persistir(String sufijo) {
        T entidad = repositorio().saveAndFlush(nuevo(sufijo));
        em.clear();
        return entidad;
    }

    @Test void insertar() {
        T nuevo = nuevo("A");
        String esperado = valor(nuevo);
        T guardado = repositorio().saveAndFlush(nuevo);
        assertThat(id(guardado)).isNotNull();
        em.clear();
        assertThat(valor(repositorio().findById(id(guardado)).orElseThrow())).isEqualTo(esperado);
    }

    @Test void listar() {
        long antes = repositorio().count();
        Long primero = id(persistir("A"));
        Long segundo = id(persistir("B"));
        assertThat(repositorio().findAll()).hasSize((int) antes + 2)
                .extracting(this::id).contains(primero, segundo);
    }

    @Test void actualizar() {
        Long clave = id(persistir("A"));
        T entidad = repositorio().findById(clave).orElseThrow();
        modificar(entidad);
        repositorio().saveAndFlush(entidad);
        em.clear();
        assertThat(valor(repositorio().findById(clave).orElseThrow())).isEqualTo(valorModificado());
    }

    @Test void eliminar() {
        Long clave = id(persistir("A"));
        repositorio().deleteById(clave);
        repositorio().flush();
        em.clear();
        assertThat(repositorio().findById(clave)).isEmpty();
    }
}

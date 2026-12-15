package com.cibertec.nikkei.repository;
import com.cibertec.nikkei.model.Plato;
import org.springframework.beans.factory.annotation.Autowired;
import java.time.LocalTime;
import java.math.BigDecimal;


class PlatoRepositoryTest extends RepositorioCrudTestBase<Plato> {
    @Autowired PlatoRepository repo;
    @Override PlatoRepository repositorio() { return repo; }
    @Override Plato nuevo(String s) { return Plato.builder().codigo("P-" + s).nombre("Plato " + s).descripcion("Descripción de prueba").precio(new BigDecimal("25.90")).build(); }
    @Override Long id(Plato entidad) { return entidad.getId(); }
    @Override String valor(Plato entidad) { return entidad.getNombre(); }
    @Override void modificar(Plato entidad) { entidad.setNombre("Plato editado"); }
    @Override String valorModificado() { return "Plato editado"; }
}

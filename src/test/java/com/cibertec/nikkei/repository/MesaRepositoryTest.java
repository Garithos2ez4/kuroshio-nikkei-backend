package com.cibertec.nikkei.repository;
import com.cibertec.nikkei.model.Mesa;
import org.springframework.beans.factory.annotation.Autowired;
import java.time.LocalTime;
import java.math.BigDecimal;


class MesaRepositoryTest extends RepositorioCrudTestBase<Mesa> {
    @Autowired MesaRepository repo;
    @Override MesaRepository repositorio() { return repo; }
    @Override Mesa nuevo(String s) { return Mesa.builder().codigo("M-" + s).ambiente("Salón " + s).capacidad(4).ubicacion("Zona de prueba").build(); }
    @Override Long id(Mesa entidad) { return entidad.getId(); }
    @Override String valor(Mesa entidad) { return entidad.getAmbiente(); }
    @Override void modificar(Mesa entidad) { entidad.setAmbiente("Salón editado"); }
    @Override String valorModificado() { return "Salón editado"; }
}

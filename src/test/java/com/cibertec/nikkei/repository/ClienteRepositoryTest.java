package com.cibertec.nikkei.repository;
import com.cibertec.nikkei.model.Cliente;
import org.springframework.beans.factory.annotation.Autowired;
import java.time.LocalTime;
import java.math.BigDecimal;


class ClienteRepositoryTest extends RepositorioCrudTestBase<Cliente> {
    @Autowired ClienteRepository repo;
    @Override ClienteRepository repositorio() { return repo; }
    @Override Cliente nuevo(String s) { return Cliente.builder().nombreCompleto("Cliente " + s).telefono("900000001").email("cliente" + s + "@example.test").build(); }
    @Override Long id(Cliente entidad) { return entidad.getId(); }
    @Override String valor(Cliente entidad) { return entidad.getNombreCompleto(); }
    @Override void modificar(Cliente entidad) { entidad.setNombreCompleto("Cliente editado"); }
    @Override String valorModificado() { return "Cliente editado"; }
}

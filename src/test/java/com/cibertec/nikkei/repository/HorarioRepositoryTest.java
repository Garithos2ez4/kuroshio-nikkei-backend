package com.cibertec.nikkei.repository;
import com.cibertec.nikkei.model.Horario;
import org.springframework.beans.factory.annotation.Autowired;
import java.time.LocalTime;
import java.math.BigDecimal;


class HorarioRepositoryTest extends RepositorioCrudTestBase<Horario> {
    @Autowired HorarioRepository repo;
    @Override HorarioRepository repositorio() { return repo; }
    @Override Horario nuevo(String s) { return Horario.builder().codigo("H-" + s).turno("Turno " + s).horaInicio(LocalTime.of(12, 0)).horaFin(LocalTime.of(14, 0)).build(); }
    @Override Long id(Horario entidad) { return entidad.getId(); }
    @Override String valor(Horario entidad) { return entidad.getTurno(); }
    @Override void modificar(Horario entidad) { entidad.setTurno("Turno editado"); }
    @Override String valorModificado() { return "Turno editado"; }
}

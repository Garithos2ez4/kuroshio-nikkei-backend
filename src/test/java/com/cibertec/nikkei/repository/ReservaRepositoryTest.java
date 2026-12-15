package com.cibertec.nikkei.repository;

import com.cibertec.nikkei.model.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.math.BigDecimal;
import static org.assertj.core.api.Assertions.*;

class ReservaRepositoryTest extends RepositorioCrudTestBase<Reserva> {
    @Autowired ReservaRepository repo;
    @Autowired ClienteRepository clientes;
    @Autowired MesaRepository mesas;
    @Autowired HorarioRepository horarios;
    @Autowired PlatoRepository platos;

    @Override ReservaRepository repositorio() { return repo; }
    @Override Reserva nuevo(String s) {
        Cliente cliente = clientes.save(Cliente.builder().nombreCompleto("Cliente " + s)
                .email("reserva" + s + "@example.test").telefono("900000001").build());
        Mesa mesa = mesas.save(Mesa.builder().codigo("R-" + s).ambiente("Salón").capacidad(4).ubicacion("Prueba").build());
        Horario horario = horarios.save(Horario.builder().codigo("R-" + s).turno("Turno")
                .horaInicio(LocalTime.NOON).horaFin(LocalTime.of(14,0)).build());
        Plato plato = platos.save(Plato.builder().codigo("R-" + s).nombre("Roll " + s)
                .descripcion("Prueba").precio(new BigDecimal("10.00")).build());
        Reserva reserva = Reserva.builder().codigoReserva("RES-" + s).fechaReserva(LocalDate.now().plusDays(1))
                .cliente(cliente).mesa(mesa).horario(horario).build();
        reserva.asignarDetalle(DetalleReserva.builder().numeroPersonas(2).experienciaNikkei("Carta Nikkei")
                .platoSugerido(plato).notasEspeciales("Nota inicial").build());
        return reserva;
    }
    @Override Long id(Reserva entidad) { return entidad.getId(); }
    @Override String valor(Reserva entidad) { return entidad.getDetalle().getNotasEspeciales(); }
    @Override void modificar(Reserva entidad) { entidad.getDetalle().setNotasEspeciales("Nota editada"); }
    @Override String valorModificado() { return "Nota editada"; }

    private Reserva mismoBloque(Reserva original, String codigo) {
        Reserva otra = Reserva.builder().codigoReserva(codigo).fechaReserva(original.getFechaReserva())
                .cliente(original.getCliente()).mesa(original.getMesa()).horario(original.getHorario()).build();
        otra.asignarDetalle(DetalleReserva.builder().numeroPersonas(2).experienciaNikkei("Carta Nikkei").build());
        return otra;
    }
    @Test void noPermiteDobleReservaActiva() {
        Reserva primera = repo.saveAndFlush(nuevo("A"));
        assertThat(repo.existsByMesaIdAndFechaReservaAndHorarioIdAndDetalleEstadoNot(primera.getMesa().getId(),
                primera.getFechaReserva(), primera.getHorario().getId(), EstadoReserva.CANCELADA)).isTrue();
        assertThatThrownBy(() -> repo.saveAndFlush(mismoBloque(primera, "RES-DUP")))
                .isInstanceOf(DataIntegrityViolationException.class);
    }
    @Test void cancelarLiberaBloqueSinBorrarHistorial() {
        Reserva primera = repo.saveAndFlush(nuevo("A"));
        primera.getDetalle().setEstado(EstadoReserva.CANCELADA);
        primera.sincronizarBloque();
        repo.saveAndFlush(primera);
        assertThat(repo.existsByMesaIdAndFechaReservaAndHorarioIdAndDetalleEstadoNot(primera.getMesa().getId(),
                primera.getFechaReserva(), primera.getHorario().getId(), EstadoReserva.CANCELADA)).isFalse();
        Long segunda = repo.saveAndFlush(mismoBloque(primera, "RES-NUEVA")).getId();
        em.clear();
        assertThat(repo.findById(segunda)).isPresent();
        assertThat(repo.findWithDetailsById(primera.getId()).orElseThrow().getDetalle().getEstado())
                .isEqualTo(EstadoReserva.CANCELADA);
    }
    @Test void eliminaDetalleEnCascada() {
        Reserva reserva = repo.saveAndFlush(nuevo("A"));
        Long detalle = reserva.getDetalle().getId();
        repo.delete(reserva); repo.flush(); em.clear();
        assertThat(em.find(DetalleReserva.class, detalle)).isNull();
    }
}

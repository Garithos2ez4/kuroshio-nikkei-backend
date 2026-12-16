package com.cibertec.nikkei.config;

import com.cibertec.nikkei.model.*;
import com.cibertec.nikkei.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

/**
 * Inicializa datos de demostración (perfil demo) normalizados en Tercera Forma Normal (3FN):
 * usuarios (BCrypt), clientes, horarios (6 turnos de 2h de 12:00 PM a 12:00 AM),
 * mesas Nikkei, los 11 platos de la Carta Nikkei, reservas y detalle_reservas.
 */
@Component
@Profile("demo & !test")
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {

    private final UsuarioRepository usuarioRepository;
    private final ClienteRepository clienteRepository;
    private final HorarioRepository horarioRepository;
    private final MesaRepository mesaRepository;
    private final PlatoRepository platoRepository;
    private final ReservaRepository reservaRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        Usuario admin = seedUsuarios();
        List<Horario> horarios = seedHorarios();
        List<Mesa> mesas = seedMesas();
        List<Plato> platos = seedPlatos();
        List<Cliente> clientes = seedClientes();
        seedReservas3FN(admin, clientes, mesas, horarios, platos);
    }

    private Usuario seedUsuarios() {
        if (usuarioRepository.count() == 0) {
            Usuario admin = Usuario.builder()
                    .nombreCompleto("Kenji Takahashi")
                    .email("admin@kuroshio.pe")
                    .password(passwordEncoder.encode("admin123"))
                    .rol("ADMIN")
                    .activo(true)
                    .build();

            Usuario anfitrion = Usuario.builder()
                    .nombreCompleto("Valeria Mendoza")
                    .email("anfitrion@kuroshio.pe")
                    .password(passwordEncoder.encode("nikkei123"))
                    .rol("ANFITRION")
                    .activo(true)
                    .build();

            usuarioRepository.saveAll(List.of(admin, anfitrion));
            return admin;
        }
        return usuarioRepository.findByEmail("admin@kuroshio.pe")
                .orElseGet(() -> usuarioRepository.findAll().getFirst());
    }

    private List<Horario> seedHorarios() {
        if (horarioRepository.count() == 0) {
            List<Horario> turnos = List.of(
                    Horario.builder()
                            .codigo("TURNO-01")
                            .turno("12:00 PM - 02:00 PM (Almuerzo Turno 1)")
                            .horaInicio(LocalTime.of(12, 0))
                            .horaFin(LocalTime.of(14, 0))
                            .duracionHoras(2)
                            .activo(true)
                            .build(),
                    Horario.builder()
                            .codigo("TURNO-02")
                            .turno("02:00 PM - 04:00 PM (Almuerzo Turno 2)")
                            .horaInicio(LocalTime.of(14, 0))
                            .horaFin(LocalTime.of(16, 0))
                            .duracionHoras(2)
                            .activo(true)
                            .build(),
                    Horario.builder()
                            .codigo("TURNO-03")
                            .turno("04:00 PM - 06:00 PM (Tarde Nikkei / Sunset)")
                            .horaInicio(LocalTime.of(16, 0))
                            .horaFin(LocalTime.of(18, 0))
                            .duracionHoras(2)
                            .activo(true)
                            .build(),
                    Horario.builder()
                            .codigo("TURNO-04")
                            .turno("06:00 PM - 08:00 PM (Cena Turno 1)")
                            .horaInicio(LocalTime.of(18, 0))
                            .horaFin(LocalTime.of(20, 0))
                            .duracionHoras(2)
                            .activo(true)
                            .build(),
                    Horario.builder()
                            .codigo("TURNO-05")
                            .turno("08:00 PM - 10:00 PM (Cena Estelar Omakase)")
                            .horaInicio(LocalTime.of(20, 0))
                            .horaFin(LocalTime.of(22, 0))
                            .duracionHoras(2)
                            .activo(true)
                            .build(),
                    Horario.builder()
                            .codigo("TURNO-06")
                            .turno("10:00 PM - 12:00 AM (Cena Nocturna)")
                            .horaInicio(LocalTime.of(22, 0))
                            .horaFin(LocalTime.of(0, 0))
                            .duracionHoras(2)
                            .activo(true)
                            .build()
            );
            return horarioRepository.saveAll(turnos);
        }
        return horarioRepository.findAllByOrderByHoraInicioAsc();
    }

    private List<Mesa> seedMesas() {
        if (mesaRepository.count() == 0) {
            List<Mesa> iniciales = List.of(
                    Mesa.builder().codigo("OMAKASE-01").ambiente("Barra Omakase").capacidad(2)
                            .ubicacion("Frente al Itamae — Zona Central").disponible(true).build(),
                    Mesa.builder().codigo("OMAKASE-02").ambiente("Barra Omakase").capacidad(4)
                            .ubicacion("Esquina Barra Fría").disponible(true).build(),
                    Mesa.builder().codigo("SALON-01").ambiente("Salón Principal").capacidad(4)
                            .ubicacion("Ventanal Miraflores").disponible(true).build(),
                    Mesa.builder().codigo("SALON-02").ambiente("Salón Principal").capacidad(6)
                            .ubicacion("Salón Central").disponible(true).build(),
                    Mesa.builder().codigo("TERRAZA-01").ambiente("Terraza Nikkei").capacidad(4)
                            .ubicacion("Jardín Zen Exterior").disponible(true).build(),
                    Mesa.builder().codigo("TATAMI-01").ambiente("Privado Tatami").capacidad(8)
                            .ubicacion("Salón Privado Segundo Nivel").disponible(true).build()
            );
            return mesaRepository.saveAll(iniciales);
        }
        return mesaRepository.findAllByOrderByCodigoAsc();
    }

    private List<Plato> seedPlatos() {
        if (platoRepository.count() == 0) {
            List<Plato> carta = List.of(
                    Plato.builder().codigo("NIK-01").nombre("Roll Acevichados")
                            .descripcion("Envuelto en panko, relleno de palta, queso crema y camote en topping acevichado.")
                            .piezas(10).precio(new BigDecimal("85.90")).categoria("Rolls Nikkei").disponible(true).build(),
                    Plato.builder().codigo("NIK-02").nombre("Norteño Roll")
                            .descripcion("Arroz verde relleno de queso crema, pimientos salteados y cebollín, envuelto en panko.")
                            .piezas(10).precio(new BigDecimal("69.90")).categoria("Rolls Nikkei").disponible(true).build(),
                    Plato.builder().codigo("NIK-03").nombre("Asaltado Roll")
                            .descripcion("Relleno de queso crema, cebollín y pimentón, envuelto en sésamo tostado acompañado de topping de lomo saltado y papas al hilo.")
                            .piezas(10).precio(new BigDecimal("75.90")).categoria("Rolls Nikkei").disponible(true).build(),
                    Plato.builder().codigo("NIK-04").nombre("Pepe Roll")
                            .descripcion("Envuelto en sésamo tostado, relleno de camarón Furai, champiñón y cebollín con lomo a las 4 pimientas.")
                            .piezas(10).precio(new BigDecimal("71.90")).categoria("Rolls Nikkei").disponible(true).build(),
                    Plato.builder().codigo("NIK-05").nombre("Avocado Tori")
                            .descripcion("Envuelto en palta, relleno de queso crema, pollo teriyaki y cebollín.")
                            .piezas(10).precio(new BigDecimal("74.90")).categoria("Rolls Nikkei").disponible(true).build(),
                    Plato.builder().codigo("NIK-06").nombre("Macho Roll")
                            .descripcion("Envuelto en salmón flambeado, relleno de camarón, palta y cebollín.")
                            .piezas(10).precio(new BigDecimal("78.90")).categoria("Rolls Nikkei").disponible(true).build(),
                    Plato.builder().codigo("NIK-07").nombre("Carretillero Acevichado")
                            .descripcion("Envuelto en salmón, relleno de camarón al panko, palta y cebolla crocante, bañado en salsa acevichada.")
                            .piezas(10).precio(new BigDecimal("79.90")).categoria("Rolls Nikkei").disponible(true).build(),
                    Plato.builder().codigo("NIK-08").nombre("Tar Tar Roll")
                            .descripcion("Envuelto en palta, relleno de queso crema, cebolla crocante y pimentón, acompañado de topping tar-tar de salmón.")
                            .piezas(10).precio(new BigDecimal("68.90")).categoria("Rolls Nikkei").disponible(true).build(),
                    Plato.builder().codigo("NIK-09").nombre("Furai Champ")
                            .descripcion("Envuelto en panko, relleno de camarón Furai, champiñón y queso crema.")
                            .piezas(10).precio(new BigDecimal("76.90")).categoria("Rolls Nikkei").disponible(true).build(),
                    Plato.builder().codigo("NIK-10").nombre("Apasionado Roll")
                            .descripcion("Envuelto en panko, relleno de salmón, queso crema y cebollín, bañado en salsa de maracuyá.")
                            .piezas(10).precio(new BigDecimal("79.90")).categoria("Rolls Nikkei").disponible(true).build(),
                    Plato.builder().codigo("NIK-11").nombre("Olivar Roll")
                            .descripcion("Envuelto en palta, relleno de cebolla crocante, queso crema y camarón acompañado en salsa al olivo.")
                            .piezas(10).precio(new BigDecimal("75.90")).categoria("Rolls Nikkei").disponible(true).build()
            );
            return platoRepository.saveAll(carta);
        }
        return platoRepository.findAllByOrderByCodigoAsc();
    }

    private List<Cliente> seedClientes() {
        if (clienteRepository.count() == 0) {
            List<Cliente> clientes = List.of(
                    Cliente.builder()
                            .nombreCompleto("Cliente Demo 1")
                            .telefono("900000001")
                            .email("cliente1@example.test")
                            .build(),
                    Cliente.builder()
                            .nombreCompleto("Cliente Demo 2")
                            .telefono("900000002")
                            .email("cliente2@example.test")
                            .build(),
                    Cliente.builder()
                            .nombreCompleto("Cliente Demo 3")
                            .telefono("900000003")
                            .email("cliente3@example.test")
                            .build(),
                    Cliente.builder()
                            .nombreCompleto("Cliente Demo 4")
                            .telefono("900000004")
                            .email("cliente4@example.test")
                            .build()
            );
            return clienteRepository.saveAll(clientes);
        }
        return clienteRepository.findAllByOrderByNombreCompletoAsc();
    }

    private void seedReservas3FN(
            Usuario admin, List<Cliente> clientes, List<Mesa> mesas, List<Horario> horarios, List<Plato> platos) {
        if (reservaRepository.count() == 0 && clientes.size() >= 4 && mesas.size() >= 4
                && horarios.size() >= 6 && platos.size() >= 7) {
            LocalDate hoy = LocalDate.now();

            Reserva r1 = construirReserva3FN(
                    "NIK-2026-1001", hoy.plusDays(1), clientes.get(0), mesas.get(0), horarios.get(4), platos.get(0), admin,
                    2, "Menú Omakase", "Aniversario, sin mariscos crudos para uno de los comensales.", EstadoReserva.CONFIRMADA);

            Reserva r2 = construirReserva3FN(
                    "NIK-2026-1002", hoy.plusDays(1), clientes.get(1), mesas.get(2), horarios.get(0), platos.get(2), admin,
                    4, "Carta Nikkei", "Almuerzo ejecutivo, mesa cerca del ventanal.", EstadoReserva.PENDIENTE);

            Reserva r3 = construirReserva3FN(
                    "NIK-2026-1003", hoy.plusDays(2), clientes.get(2), mesas.get(3), horarios.get(5), platos.get(6), admin,
                    6, "Degustación Tiraditos", "Celebración de cumpleaños con maridaje de pisco y sake.", EstadoReserva.CONFIRMADA);

            Reserva r4 = construirReserva3FN(
                    "NIK-2026-1004", hoy.minusDays(1), clientes.get(3), mesas.get(1), horarios.get(3), platos.get(5), admin,
                    4, "Sushi Bar", "Cliente frecuente, preferencia por nigiris flambeados.", EstadoReserva.COMPLETADA);

            reservaRepository.saveAll(List.of(r1, r2, r3, r4));
        }
    }

    private Reserva construirReserva3FN(
            String codigo, LocalDate fecha, Cliente cliente, Mesa mesa, Horario horario, Plato plato, Usuario admin,
            int personas, String experiencia, String notas, EstadoReserva estado) {
        Reserva reserva = Reserva.builder()
                .codigoReserva(codigo)
                .fechaReserva(fecha)
                .cliente(cliente)
                .mesa(mesa)
                .horario(horario)
                .usuarioRegistro(admin)
                .build();

        DetalleReserva detalle = DetalleReserva.builder()
                .platoSugerido(plato)
                .numeroPersonas(personas)
                .experienciaNikkei(experiencia)
                .notasEspeciales(notas)
                .estado(estado)
                .build();

        reserva.asignarDetalle(detalle);
        return reserva;
    }
}

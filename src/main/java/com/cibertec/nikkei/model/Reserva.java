package com.cibertec.nikkei.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Cabecera de Reserva normalizada en Tercera Forma Normal (3FN).
 * Solo contiene datos propios del evento de reserva y llaves foráneas hacia
 * Cliente, Mesa, Horario (turno de 2 horas) y Usuario, mientras los invitados,
 * notas especiales y estado residen en DetalleReserva.
 * bloqueActivo libera el horario al cancelar una reserva, sin borrar su historial.
 */
@Entity
@Table(
        name = "reservas",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_reserva_bloque_activo",
                        columnNames = {"mesa_id", "fecha_reserva", "horario_id", "bloque_activo"}
                )
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Reserva {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "codigo_reserva", nullable = false, unique = true, length = 25)
    private String codigoReserva;

    @Column(name = "fecha_reserva", nullable = false)
    private LocalDate fechaReserva;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "cliente_id", nullable = false)
    private Cliente cliente;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "mesa_id", nullable = false)
    private Mesa mesa;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "horario_id", nullable = false)
    private Horario horario;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "usuario_id")
    private Usuario usuarioRegistro;

    @OneToOne(mappedBy = "reserva", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private DetalleReserva detalle;

    @Column(name = "bloque_activo")
    @Builder.Default
    private Boolean bloqueActivo = true;

    public void sincronizarBloque() {
        bloqueActivo = detalle != null && detalle.getEstado() == EstadoReserva.CANCELADA ? null : Boolean.TRUE;
    }

    @Column(name = "creado_en", nullable = false, updatable = false)
    private LocalDateTime creadoEn;

    public void asignarDetalle(DetalleReserva detalleReserva) {
        this.detalle = detalleReserva;
        if (detalleReserva != null) {
            detalleReserva.setReserva(this);
        }
        sincronizarBloque();
    }

    @PrePersist
    void prePersist() {
        sincronizarBloque();
        if (creadoEn == null) {
            creadoEn = LocalDateTime.now();
        }
    }
}

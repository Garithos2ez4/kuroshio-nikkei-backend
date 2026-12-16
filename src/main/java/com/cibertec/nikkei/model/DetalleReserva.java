package com.cibertec.nikkei.model;

import jakarta.persistence.*;
import lombok.*;

/**
 * Entidad JPA en 3FN que representa el detalle de la reserva:
 * cantidad de invitados (numero_personas), experiencia gastronómica,
 * plato sugerido de la Carta Nikkei, notas especiales y estado de la reserva.
 */
@Entity
@Table(name = "detalle_reservas")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DetalleReserva {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "reserva_id", nullable = false, unique = true)
    private Reserva reserva;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "plato_id")
    private Plato platoSugerido;

    @Column(name = "numero_personas", nullable = false)
    private Integer numeroPersonas;

    @Column(name = "experiencia_nikkei", nullable = false, length = 80)
    private String experienciaNikkei;

    @Column(name = "notas_especiales", length = 300)
    private String notasEspeciales;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private EstadoReserva estado = EstadoReserva.PENDIENTE;

    @PrePersist
    void prePersist() {
        if (estado == null) {
            estado = EstadoReserva.PENDIENTE;
        }
    }
}

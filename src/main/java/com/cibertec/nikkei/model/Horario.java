package com.cibertec.nikkei.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalTime;

/**
 * Entidad JPA que representa los bloques horarios de atención del restaurante Nikkei.
 * Cada bloque tiene una duración fija de 2 horas desde las 12:00 PM hasta las 12:00 AM.
 */
@Entity
@Table(name = "horarios")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Horario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 25)
    private String codigo;

    @Column(nullable = false, length = 80)
    private String turno;

    @Column(name = "hora_inicio", nullable = false)
    private LocalTime horaInicio;

    @Column(name = "hora_fin", nullable = false)
    private LocalTime horaFin;

    @Column(name = "duracion_horas", nullable = false)
    @Builder.Default
    private Integer duracionHoras = 2;

    @Column(nullable = false)
    @Builder.Default
    private boolean activo = true;
}

package com.cibertec.nikkei.model;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

/**
 * Entidad JPA en 3FN que representa los platos de la Carta Nikkei
 * (Rolls Nikkei y especialidades peruano-japonesas).
 */
@Entity
@Table(name = "platos")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Plato {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 20)
    private String codigo;

    @Column(nullable = false, unique = true, length = 100)
    private String nombre;

    @Column(nullable = false, length = 300)
    private String descripcion;

    @Column(nullable = false)
    @Builder.Default
    private Integer piezas = 10;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal precio;

    @Column(nullable = false, length = 60)
    @Builder.Default
    private String categoria = "Rolls Nikkei";

    @Column(nullable = false)
    @Builder.Default
    private boolean disponible = true;
}

package com.cibertec.nikkei.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Entidad JPA que representa una mesa o espacio del restaurante Nikkei
 * (Barra Omakase, Salón Principal, Terraza Nikkei, Privado Tatami).
 */
@Entity
@Table(name = "mesas")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Mesa {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 25)
    private String codigo;

    @Column(nullable = false, length = 60)
    private String ambiente;

    @Column(nullable = false)
    private Integer capacidad;

    @Column(nullable = false, length = 120)
    private String ubicacion;

    @Column(nullable = false)
    @Builder.Default
    private boolean disponible = true;
}

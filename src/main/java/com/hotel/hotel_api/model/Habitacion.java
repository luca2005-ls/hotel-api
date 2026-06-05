package com.hotel.hotel_api.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "habitacion")
@Data
@NoArgsConstructor
public class Habitacion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Integer numero;

    @Column(nullable = false, length = 50)
    private String tipo;

    @Column(name = "precio_por_noche", nullable = false)
    private Double precioPorNoche;

    @Column(length = 200)
    private String descripcion;

    @Column(nullable = false)
    private Boolean disponible = true;
}

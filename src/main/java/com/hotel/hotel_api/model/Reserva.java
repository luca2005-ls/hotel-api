package com.hotel.hotel_api.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "reserva")
@Data
@NoArgsConstructor
public class Reserva {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "habitacion_id", nullable = false)
    private Habitacion habitacion;

    @Column(name = "nombre_huesped", nullable = false, length = 100)
    private String nombreHuesped;

    @Column(name = "email_huesped", nullable = false, length = 100)
    private String emailHuesped;

    @Column(name = "fecha_entrada", nullable = false, length = 20)
    private String fechaEntrada;

    @Column(name = "fecha_salida", nullable = false, length = 20)
    private String fechaSalida;

    @Column(name = "total_pagado", nullable = false)
    private Double totalPagado;

    @Column(nullable = false, length = 30)
    private String estado = "CONFIRMADA";
}
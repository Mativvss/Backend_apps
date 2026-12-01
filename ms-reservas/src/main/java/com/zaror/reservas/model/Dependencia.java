package com.zaror.reservas.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "dependencia")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Dependencia {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 80)
    private String nombre;

    @Column(length = 300)
    private String descripcion;

    @Column(length = 120)
    private String ubicacion;

    @Column(name = "capacidad_referencial")
    private Integer capacidadReferencial;

    @Column(nullable = false)
    private boolean activa = true;
}

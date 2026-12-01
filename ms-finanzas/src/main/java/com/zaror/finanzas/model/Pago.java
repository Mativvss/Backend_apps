package com.zaror.finanzas.model;

import java.time.LocalDate;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

/** Pago informativo de un arriendo. No procesa transacciones reales. */
@Entity
@Table(name = "pago")
@Data
@NoArgsConstructor
public class Pago {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "reserva_id", nullable = false)
    private Long reservaId;

    /** Movimiento de ingreso que se genera al informar el pago. */
    @Column(name = "movimiento_id")
    private Long movimientoId;

    @Column(nullable = false)
    private long monto;

    @Column(name = "fecha_pago", nullable = false)
    private LocalDate fechaPago;

    @Column(name = "medio_informado", nullable = false, length = 40)
    private String medioInformado;

    @Column(length = 60)
    private String referencia;

    @Column(nullable = false, length = 20)
    private String estado = "INFORMADO";

    @Column(length = 300)
    private String observacion;
}

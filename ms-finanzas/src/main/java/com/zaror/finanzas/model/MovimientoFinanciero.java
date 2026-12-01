package com.zaror.finanzas.model;

import java.time.LocalDate;
import java.time.LocalDateTime;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "movimiento_financiero")
@Data
@NoArgsConstructor
public class MovimientoFinanciero {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private TipoMovimiento tipo;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "categoria_id")
    private CategoriaMovimiento categoria;

    /** Id de la reserva en ms-reservas (opcional, sin llave foránea entre servicios). */
    @Column(name = "reserva_id")
    private Long reservaId;

    @Column(nullable = false, length = 200)
    private String descripcion;

    /** Monto en pesos chilenos, siempre positivo; el tipo define si suma o resta. */
    @Column(nullable = false)
    private long monto;

    @Column(name = "fecha_movimiento", nullable = false)
    private LocalDate fechaMovimiento;

    @Column(name = "usuario_registro_id", nullable = false)
    private Long usuarioRegistroId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private EstadoMovimiento estado = EstadoMovimiento.VIGENTE;

    @Column(name = "fecha_creacion", nullable = false)
    private LocalDateTime fechaCreacion = LocalDateTime.now();
}

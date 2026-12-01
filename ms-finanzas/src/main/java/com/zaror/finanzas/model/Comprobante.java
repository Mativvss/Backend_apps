package com.zaror.finanzas.model;

import java.time.LocalDateTime;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

/** Referencia al respaldo (boleta/foto) de un movimiento. Se usan archivos ficticios. */
@Entity
@Table(name = "comprobante")
@Data
@NoArgsConstructor
public class Comprobante {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "movimiento_id", nullable = false)
    private Long movimientoId;

    @Column(name = "nombre_archivo", nullable = false, length = 120)
    private String nombreArchivo;

    @Column(name = "ruta_referencia", nullable = false, length = 300)
    private String rutaReferencia;

    @Column(name = "tipo_archivo", length = 40)
    private String tipoArchivo;

    @Column(name = "fecha_adjunto", nullable = false)
    private LocalDateTime fechaAdjunto = LocalDateTime.now();
}

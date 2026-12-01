package com.zaror.finanzas.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import com.zaror.finanzas.model.EstadoMovimiento;
import com.zaror.finanzas.model.TipoMovimiento;

import jakarta.validation.constraints.*;

public final class Dtos {
    private Dtos() {}

    public record CategoriaRequest(
            @NotBlank(message = "El nombre es obligatorio") @Size(max = 60) String nombre,
            @NotNull(message = "El tipo es obligatorio") TipoMovimiento tipo,
            @Size(max = 200) String descripcion,
            Boolean activa) {}

    public record MovimientoRequest(
            @NotNull(message = "El tipo es obligatorio") TipoMovimiento tipo,
            @NotNull(message = "La categoría es obligatoria") Long categoriaId,
            Long reservaId,
            @NotBlank(message = "La descripción es obligatoria") @Size(max = 200) String descripcion,
            @NotNull(message = "El monto es obligatorio") @Positive(message = "El monto debe ser mayor a cero")
            @Max(value = 100000000, message = "El monto es demasiado alto") Long monto,
            @NotNull(message = "La fecha es obligatoria") LocalDate fechaMovimiento) {}

    public record MovimientoDto(Long id, TipoMovimiento tipo, Long categoriaId, String categoriaNombre,
            Long reservaId, String descripcion, long monto, LocalDate fechaMovimiento, Long usuarioRegistroId,
            EstadoMovimiento estado, LocalDateTime fechaCreacion) {}

    public record PagoRequest(
            @NotNull(message = "La reserva es obligatoria") Long reservaId,
            @NotNull(message = "El monto es obligatorio") @Positive(message = "El monto debe ser mayor a cero")
            @Max(value = 100000000, message = "El monto es demasiado alto") Long monto,
            @NotNull(message = "La fecha de pago es obligatoria") LocalDate fechaPago,
            @NotBlank(message = "El medio informado es obligatorio") @Size(max = 40) String medioInformado,
            @Size(max = 60) String referencia,
            @Size(max = 300) String observacion) {}

    public record PagoDto(Long id, Long reservaId, Long movimientoId, long monto, LocalDate fechaPago,
            String medioInformado, String referencia, String estado, String observacion) {}

    public record ComprobanteRequest(
            @NotBlank(message = "El nombre del archivo es obligatorio") @Size(max = 120) String nombreArchivo,
            @NotBlank(message = "La referencia es obligatoria") @Size(max = 300) String rutaReferencia,
            @Size(max = 40) String tipoArchivo) {}

    public record ComprobanteDto(Long id, Long movimientoId, String nombreArchivo, String rutaReferencia,
            String tipoArchivo, LocalDateTime fechaAdjunto) {}

    public record ItemCategoria(String categoria, TipoMovimiento tipo, long total) {}

    public record ResumenDto(LocalDate desde, LocalDate hasta, long ingresos, long gastos, long saldo,
            List<ItemCategoria> porCategoria) {}

    /** Vista para vecinos: solo totales, sin detalle ni datos personales. */
    public record TransparenciaDto(LocalDate desde, LocalDate hasta, long ingresos, long gastos, long saldo) {}
}

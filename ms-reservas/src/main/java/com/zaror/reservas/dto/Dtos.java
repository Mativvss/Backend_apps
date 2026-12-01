package com.zaror.reservas.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

import com.zaror.reservas.model.EstadoReserva;

import jakarta.validation.constraints.*;

public final class Dtos {
    private Dtos() {}

    public record ReservaRequest(
            @NotNull(message = "Debe elegir una dependencia") Long dependenciaId,
            @NotNull(message = "La fecha es obligatoria") LocalDate fecha,
            @NotNull(message = "La hora de inicio es obligatoria") LocalTime horaInicio,
            @NotNull(message = "La hora de término es obligatoria") LocalTime horaFin,
            @NotBlank(message = "El motivo es obligatorio") @Size(max = 200) String motivo) {}

    public record EstadoRequest(
            @NotNull(message = "El estado es obligatorio") EstadoReserva estado,
            @Size(max = 300) String observacion) {}

    public record CancelarRequest(@Size(max = 300) String observacion) {}

    public record DependenciaRequest(
            @NotBlank(message = "El nombre es obligatorio") @Size(max = 80) String nombre,
            @Size(max = 300) String descripcion,
            @Size(max = 120) String ubicacion,
            @Positive(message = "La capacidad debe ser positiva") Integer capacidadReferencial,
            Boolean activa) {}

    public record ReservaDto(Long id, Long usuarioId, String usuarioNombre, Long dependenciaId,
            String dependenciaNombre, LocalDate fecha, LocalTime horaInicio, LocalTime horaFin, String motivo,
            EstadoReserva estado, String observacion, LocalDateTime fechaCreacion,
            LocalDateTime fechaActualizacion) {}

    /** Vista pública del calendario: sin nombres ni motivos. */
    public record CalendarioDto(Long dependenciaId, String dependenciaNombre, LocalDate fecha, LocalTime horaInicio,
            LocalTime horaFin, EstadoReserva estado) {}

    public record HistorialDto(Long id, Long reservaId, String estadoAnterior, String estadoNuevo,
            String usuarioResponsable, String observacion, LocalDateTime fechaCambio) {}
}

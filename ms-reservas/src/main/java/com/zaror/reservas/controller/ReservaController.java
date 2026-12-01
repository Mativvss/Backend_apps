package com.zaror.reservas.controller;

import java.time.LocalDate;
import java.util.List;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import com.zaror.reservas.config.Actor;
import com.zaror.reservas.dto.Dtos.*;
import com.zaror.reservas.model.EstadoReserva;
import com.zaror.reservas.service.ReservaService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/reservas")
public class ReservaController {

    private final ReservaService service;

    public ReservaController(ReservaService service) {
        this.service = service;
    }

    /** Público (sin token): disponibilidad por fecha y hora. */
    @GetMapping("/calendario")
    public List<CalendarioDto> calendario(
            @RequestParam(required = false) Long dependenciaId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta) {
        return service.calendario(dependenciaId, desde, hasta);
    }

    @GetMapping
    public List<ReservaDto> listar(@AuthenticationPrincipal Jwt jwt,
            @RequestParam(required = false) EstadoReserva estado) {
        return service.listar(Actor.de(jwt), estado);
    }

    @GetMapping("/{id}")
    public ReservaDto obtener(@PathVariable Long id, @AuthenticationPrincipal Jwt jwt) {
        return service.obtener(id, Actor.de(jwt));
    }

    /** Lo usa ms-finanzas para validar que la reserva existe antes de registrar un pago. */
    @GetMapping("/{id}/exists")
    public boolean existe(@PathVariable Long id) {
        return service.existe(id);
    }

    @GetMapping("/{id}/historial")
    public List<HistorialDto> historial(@PathVariable Long id, @AuthenticationPrincipal Jwt jwt) {
        return service.historial(id, Actor.de(jwt));
    }

    @PostMapping
    public ResponseEntity<ReservaDto> crear(@Valid @RequestBody ReservaRequest req,
            @AuthenticationPrincipal Jwt jwt) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.crear(req, Actor.de(jwt)));
    }

    @PutMapping("/{id}")
    public ReservaDto actualizar(@PathVariable Long id, @Valid @RequestBody ReservaRequest req,
            @AuthenticationPrincipal Jwt jwt) {
        return service.actualizar(id, req, Actor.de(jwt));
    }

    @PutMapping("/{id}/estado")
    public ReservaDto cambiarEstado(@PathVariable Long id, @Valid @RequestBody EstadoRequest req,
            @AuthenticationPrincipal Jwt jwt) {
        return service.cambiarEstado(id, req, Actor.de(jwt));
    }

    @PutMapping("/{id}/cancelar")
    public ReservaDto cancelar(@PathVariable Long id, @RequestBody(required = false) CancelarRequest req,
            @AuthenticationPrincipal Jwt jwt) {
        return service.cancelar(id, req, Actor.de(jwt));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        service.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}

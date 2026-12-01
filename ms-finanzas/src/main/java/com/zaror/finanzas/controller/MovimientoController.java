package com.zaror.finanzas.controller;

import java.time.LocalDate;
import java.util.List;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import com.zaror.finanzas.config.Actor;
import com.zaror.finanzas.dto.Dtos.*;
import com.zaror.finanzas.model.TipoMovimiento;
import com.zaror.finanzas.service.MovimientoService;

import jakarta.validation.Valid;

@RestController
public class MovimientoController {

    private final MovimientoService service;

    public MovimientoController(MovimientoService service) {
        this.service = service;
    }

    @GetMapping("/movimientos")
    public List<MovimientoDto> listar(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta,
            @RequestParam(required = false) TipoMovimiento tipo) {
        return service.listar(desde, hasta, tipo);
    }

    @GetMapping("/movimientos/{id}")
    public MovimientoDto obtener(@PathVariable Long id) {
        return service.obtener(id);
    }

    @PostMapping("/movimientos")
    public ResponseEntity<MovimientoDto> crear(@Valid @RequestBody MovimientoRequest req,
            @AuthenticationPrincipal Jwt jwt, @RequestHeader(HttpHeaders.AUTHORIZATION) String auth) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.crear(req, Actor.de(jwt), auth));
    }

    @PutMapping("/movimientos/{id}")
    public MovimientoDto actualizar(@PathVariable Long id, @Valid @RequestBody MovimientoRequest req,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String auth) {
        return service.actualizar(id, req, auth);
    }

    @PutMapping("/movimientos/{id}/anular")
    public MovimientoDto anular(@PathVariable Long id) {
        return service.anular(id);
    }

    @DeleteMapping("/movimientos/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        service.eliminar(id);
        return ResponseEntity.noContent().build();
    }

    // ----- comprobantes (respaldo de un movimiento) -----

    @GetMapping("/movimientos/{id}/comprobantes")
    public List<ComprobanteDto> comprobantes(@PathVariable Long id) {
        return service.comprobantes(id);
    }

    @PostMapping("/movimientos/{id}/comprobantes")
    public ResponseEntity<ComprobanteDto> adjuntar(@PathVariable Long id,
            @Valid @RequestBody ComprobanteRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.adjuntar(id, req));
    }

    @DeleteMapping("/comprobantes/{id}")
    public ResponseEntity<Void> eliminarComprobante(@PathVariable Long id) {
        service.eliminarComprobante(id);
        return ResponseEntity.noContent().build();
    }
}

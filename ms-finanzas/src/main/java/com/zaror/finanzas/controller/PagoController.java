package com.zaror.finanzas.controller;

import java.util.List;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import com.zaror.finanzas.config.Actor;
import com.zaror.finanzas.dto.Dtos.*;
import com.zaror.finanzas.service.PagoService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/pagos")
public class PagoController {

    private final PagoService service;

    public PagoController(PagoService service) {
        this.service = service;
    }

    @GetMapping
    public List<PagoDto> listar(@RequestParam(required = false) Long reservaId) {
        return service.listar(reservaId);
    }

    @GetMapping("/{id}")
    public PagoDto obtener(@PathVariable Long id) {
        return service.obtener(id);
    }

    @PostMapping
    public ResponseEntity<PagoDto> crear(@Valid @RequestBody PagoRequest req, @AuthenticationPrincipal Jwt jwt,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String auth) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.crear(req, Actor.de(jwt), auth));
    }

    @PutMapping("/{id}")
    public PagoDto actualizar(@PathVariable Long id, @Valid @RequestBody PagoRequest req) {
        return service.actualizar(id, req);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        service.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}

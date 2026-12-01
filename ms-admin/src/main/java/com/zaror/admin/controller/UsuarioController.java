package com.zaror.admin.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.zaror.admin.dto.Dtos.*;
import com.zaror.admin.service.UsuarioService;

import jakarta.validation.Valid;

/** Administración de cuentas y roles. Solo ADMIN (ver SecurityConfig). */
@RestController
public class UsuarioController {

    private final UsuarioService service;

    public UsuarioController(UsuarioService service) {
        this.service = service;
    }

    @GetMapping("/usuarios")
    public List<UsuarioDto> listar() {
        return service.listar();
    }

    @GetMapping("/usuarios/{id}")
    public UsuarioDto obtener(@PathVariable Long id) {
        return service.obtener(id);
    }

    @PostMapping("/usuarios")
    public ResponseEntity<UsuarioDto> crear(@Valid @RequestBody UsuarioRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.crearAdmin(req));
    }

    @PutMapping("/usuarios/{id}")
    public UsuarioDto actualizar(@PathVariable Long id, @Valid @RequestBody UsuarioRequest req) {
        return service.actualizar(id, req);
    }

    @DeleteMapping("/usuarios/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        service.eliminar(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/roles")
    public List<RolDto> roles() {
        return service.listarRoles();
    }
}

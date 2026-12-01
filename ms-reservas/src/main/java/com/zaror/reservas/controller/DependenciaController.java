package com.zaror.reservas.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.zaror.reservas.dto.Dtos.DependenciaRequest;
import com.zaror.reservas.exception.ApiException;
import com.zaror.reservas.model.Dependencia;
import com.zaror.reservas.repository.DependenciaRepository;
import com.zaror.reservas.repository.ReservaRepository;

import jakarta.validation.Valid;

/** Catálogo de dependencias. Lectura pública; crear/editar/eliminar solo ADMIN. */
@RestController
@RequestMapping("/dependencias")
public class DependenciaController {

    private final DependenciaRepository repo;
    private final ReservaRepository reservas;

    public DependenciaController(DependenciaRepository repo, ReservaRepository reservas) {
        this.repo = repo;
        this.reservas = reservas;
    }

    @GetMapping
    public List<Dependencia> listar() {
        return repo.findByActivaTrueOrderByNombre();
    }

    @GetMapping("/{id}")
    public Dependencia obtener(@PathVariable Long id) {
        return buscar(id);
    }

    @PostMapping
    public ResponseEntity<Dependencia> crear(@Valid @RequestBody DependenciaRequest req) {
        Dependencia d = new Dependencia();
        aplicar(d, req);
        return ResponseEntity.status(HttpStatus.CREATED).body(repo.save(d));
    }

    @PutMapping("/{id}")
    public Dependencia actualizar(@PathVariable Long id, @Valid @RequestBody DependenciaRequest req) {
        Dependencia d = buscar(id);
        aplicar(d, req);
        return repo.save(d);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        Dependencia d = buscar(id);
        boolean usada = reservas.findAll().stream().anyMatch(r -> r.getDependencia().getId().equals(id));
        if (usada) {
            // no se borra si tiene reservas: se desactiva para conservar el historial
            d.setActiva(false);
            repo.save(d);
        } else {
            repo.delete(d);
        }
        return ResponseEntity.noContent().build();
    }

    private void aplicar(Dependencia d, DependenciaRequest req) {
        d.setNombre(req.nombre().trim());
        d.setDescripcion(req.descripcion());
        d.setUbicacion(req.ubicacion());
        d.setCapacidadReferencial(req.capacidadReferencial());
        if (req.activa() != null) d.setActiva(req.activa());
    }

    private Dependencia buscar(Long id) {
        return repo.findById(id).orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Dependencia no encontrada"));
    }
}

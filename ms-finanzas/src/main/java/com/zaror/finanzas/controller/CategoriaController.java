package com.zaror.finanzas.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.zaror.finanzas.dto.Dtos.CategoriaRequest;
import com.zaror.finanzas.exception.ApiException;
import com.zaror.finanzas.model.CategoriaMovimiento;
import com.zaror.finanzas.repository.CategoriaRepository;
import com.zaror.finanzas.repository.MovimientoRepository;

import jakarta.validation.Valid;

/** Catálogo de categorías. Lectura: Tesorería/Directiva/Admin. Escritura: Admin. */
@RestController
@RequestMapping("/categorias")
public class CategoriaController {

    private final CategoriaRepository repo;
    private final MovimientoRepository movimientos;

    public CategoriaController(CategoriaRepository repo, MovimientoRepository movimientos) {
        this.repo = repo;
        this.movimientos = movimientos;
    }

    @GetMapping
    public List<CategoriaMovimiento> listar() {
        return repo.findByActivaTrueOrderByTipoAscNombreAsc();
    }

    @PostMapping
    public ResponseEntity<CategoriaMovimiento> crear(@Valid @RequestBody CategoriaRequest req) {
        CategoriaMovimiento c = new CategoriaMovimiento();
        aplicar(c, req);
        return ResponseEntity.status(HttpStatus.CREATED).body(repo.save(c));
    }

    @PutMapping("/{id}")
    public CategoriaMovimiento actualizar(@PathVariable Long id, @Valid @RequestBody CategoriaRequest req) {
        CategoriaMovimiento c = buscar(id);
        aplicar(c, req);
        return repo.save(c);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        CategoriaMovimiento c = buscar(id);
        if (movimientos.existsByCategoriaId(id)) {
            c.setActiva(false); // se conserva por los movimientos ya registrados
            repo.save(c);
        } else {
            repo.delete(c);
        }
        return ResponseEntity.noContent().build();
    }

    private void aplicar(CategoriaMovimiento c, CategoriaRequest req) {
        c.setNombre(req.nombre().trim());
        c.setTipo(req.tipo());
        c.setDescripcion(req.descripcion());
        if (req.activa() != null) c.setActiva(req.activa());
    }

    private CategoriaMovimiento buscar(Long id) {
        return repo.findById(id).orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Categoría no encontrada"));
    }
}

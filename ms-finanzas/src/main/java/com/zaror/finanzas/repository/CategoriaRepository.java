package com.zaror.finanzas.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.zaror.finanzas.model.CategoriaMovimiento;
import com.zaror.finanzas.model.TipoMovimiento;

public interface CategoriaRepository extends JpaRepository<CategoriaMovimiento, Long> {
    List<CategoriaMovimiento> findByActivaTrueOrderByTipoAscNombreAsc();

    Optional<CategoriaMovimiento> findFirstByNombreIgnoreCaseAndTipo(String nombre, TipoMovimiento tipo);
}

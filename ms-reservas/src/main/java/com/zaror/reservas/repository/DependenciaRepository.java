package com.zaror.reservas.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.zaror.reservas.model.Dependencia;

public interface DependenciaRepository extends JpaRepository<Dependencia, Long> {
    List<Dependencia> findByActivaTrueOrderByNombre();
}

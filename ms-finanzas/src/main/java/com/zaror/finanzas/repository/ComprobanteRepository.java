package com.zaror.finanzas.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.zaror.finanzas.model.Comprobante;

public interface ComprobanteRepository extends JpaRepository<Comprobante, Long> {
    List<Comprobante> findByMovimientoIdOrderByFechaAdjuntoDesc(Long movimientoId);

    void deleteByMovimientoId(Long movimientoId);
}

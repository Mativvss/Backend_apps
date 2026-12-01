package com.zaror.finanzas.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.zaror.finanzas.model.Pago;

public interface PagoRepository extends JpaRepository<Pago, Long> {
    List<Pago> findAllByOrderByFechaPagoDescIdDesc();

    List<Pago> findByReservaIdOrderByFechaPagoDescIdDesc(Long reservaId);

    boolean existsByReservaIdAndReferenciaAndMonto(Long reservaId, String referencia, long monto);

    boolean existsByMovimientoId(Long movimientoId);
}

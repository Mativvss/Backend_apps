package com.zaror.finanzas.repository;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.zaror.finanzas.model.MovimientoFinanciero;
import com.zaror.finanzas.model.TipoMovimiento;

public interface MovimientoRepository extends JpaRepository<MovimientoFinanciero, Long> {

    List<MovimientoFinanciero> findByFechaMovimientoBetweenOrderByFechaMovimientoDescIdDesc(LocalDate desde,
            LocalDate hasta);

    boolean existsByCategoriaId(Long categoriaId);

    /** Solo movimientos vigentes: los anulados no cuentan en ningún total. */
    @Query("select coalesce(sum(m.monto), 0L) from MovimientoFinanciero m where m.tipo = :tipo "
            + "and m.estado = com.zaror.finanzas.model.EstadoMovimiento.VIGENTE "
            + "and m.fechaMovimiento between :desde and :hasta")
    long sumar(@Param("tipo") TipoMovimiento tipo, @Param("desde") LocalDate desde, @Param("hasta") LocalDate hasta);

    @Query("select m from MovimientoFinanciero m where m.estado = com.zaror.finanzas.model.EstadoMovimiento.VIGENTE "
            + "and m.fechaMovimiento between :desde and :hasta")
    List<MovimientoFinanciero> vigentes(@Param("desde") LocalDate desde, @Param("hasta") LocalDate hasta);
}

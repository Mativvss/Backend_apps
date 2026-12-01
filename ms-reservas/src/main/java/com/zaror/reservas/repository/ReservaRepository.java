package com.zaror.reservas.repository;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Collection;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.zaror.reservas.model.EstadoReserva;
import com.zaror.reservas.model.Reserva;

public interface ReservaRepository extends JpaRepository<Reserva, Long> {

    List<Reserva> findAllByOrderByFechaDescHoraInicioDesc();

    List<Reserva> findByUsuarioIdOrderByFechaDescHoraInicioDesc(Long usuarioId);

    List<Reserva> findByFechaBetweenAndEstadoInOrderByFechaAscHoraInicioAsc(
            LocalDate desde, LocalDate hasta, Collection<EstadoReserva> estados);

    List<Reserva> findByDependenciaIdAndFechaBetweenAndEstadoInOrderByFechaAscHoraInicioAsc(
            Long dependenciaId, LocalDate desde, LocalDate hasta, Collection<EstadoReserva> estados);

    /** Cuenta reservas CONFIRMADAS que se superponen con el tramo pedido (se excluye la propia reserva). */
    @Query("select count(r) from Reserva r where r.dependencia.id = :dep and r.fecha = :fecha "
            + "and r.estado = com.zaror.reservas.model.EstadoReserva.CONFIRMADA "
            + "and r.horaInicio < :fin and r.horaFin > :ini and r.id <> :excluir")
    long contarSolapadas(@Param("dep") Long dep, @Param("fecha") LocalDate fecha,
            @Param("ini") LocalTime ini, @Param("fin") LocalTime fin, @Param("excluir") Long excluir);
}

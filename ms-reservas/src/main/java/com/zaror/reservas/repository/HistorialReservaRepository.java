package com.zaror.reservas.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.zaror.reservas.model.HistorialReserva;

public interface HistorialReservaRepository extends JpaRepository<HistorialReserva, Long> {
    List<HistorialReserva> findByReservaIdOrderByFechaCambioAsc(Long reservaId);

    void deleteByReservaId(Long reservaId);
}

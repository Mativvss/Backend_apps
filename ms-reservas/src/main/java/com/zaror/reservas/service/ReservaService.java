package com.zaror.reservas.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.EnumSet;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.zaror.reservas.config.Actor;
import com.zaror.reservas.dto.Dtos.*;
import com.zaror.reservas.exception.ApiException;
import com.zaror.reservas.model.Dependencia;
import com.zaror.reservas.model.EstadoReserva;
import com.zaror.reservas.model.HistorialReserva;
import com.zaror.reservas.model.Reserva;
import com.zaror.reservas.repository.DependenciaRepository;
import com.zaror.reservas.repository.HistorialReservaRepository;
import com.zaror.reservas.repository.ReservaRepository;

@Service
public class ReservaService {

    private final ReservaRepository reservas;
    private final DependenciaRepository dependencias;
    private final HistorialReservaRepository historial;

    public ReservaService(ReservaRepository reservas, DependenciaRepository dependencias,
            HistorialReservaRepository historial) {
        this.reservas = reservas;
        this.dependencias = dependencias;
        this.historial = historial;
    }

    // ---------------- consultas ----------------

    /** Vecino: solo las suyas. Directiva/Tesorería/Admin: todas (con filtro opcional por estado). */
    public List<ReservaDto> listar(Actor actor, EstadoReserva estado) {
        List<Reserva> lista = actor.esPersonal()
                ? reservas.findAllByOrderByFechaDescHoraInicioDesc()
                : reservas.findByUsuarioIdOrderByFechaDescHoraInicioDesc(actor.id());
        return lista.stream()
                .filter(r -> estado == null || r.getEstado() == estado)
                .map(this::aDto)
                .toList();
    }

    public ReservaDto obtener(Long id, Actor actor) {
        Reserva r = buscar(id);
        verPermitido(r, actor);
        return aDto(r);
    }

    public List<HistorialDto> historial(Long id, Actor actor) {
        Reserva r = buscar(id);
        verPermitido(r, actor);
        return historial.findByReservaIdOrderByFechaCambioAsc(id).stream()
                .map(h -> new HistorialDto(h.getId(), h.getReservaId(), h.getEstadoAnterior(), h.getEstadoNuevo(),
                        h.getUsuarioResponsable(), h.getObservacion(), h.getFechaCambio()))
                .toList();
    }

    public boolean existe(Long id) {
        return reservas.existsById(id);
    }

    /** Calendario público: solo fecha, horas y estado. Los rechazados y cancelados no ocupan horario. */
    public List<CalendarioDto> calendario(Long dependenciaId, LocalDate desde, LocalDate hasta) {
        LocalDate d = desde != null ? desde : LocalDate.now();
        LocalDate h = hasta != null ? hasta : d.plusDays(60);
        var estados = EnumSet.of(EstadoReserva.CONFIRMADA, EstadoReserva.PENDIENTE, EstadoReserva.AJUSTE_SOLICITADO);
        List<Reserva> lista = dependenciaId == null
                ? reservas.findByFechaBetweenAndEstadoInOrderByFechaAscHoraInicioAsc(d, h, estados)
                : reservas.findByDependenciaIdAndFechaBetweenAndEstadoInOrderByFechaAscHoraInicioAsc(
                        dependenciaId, d, h, estados);
        return lista.stream()
                .map(r -> new CalendarioDto(r.getDependencia().getId(), r.getDependencia().getNombre(),
                        r.getFecha(), r.getHoraInicio(), r.getHoraFin(), r.getEstado()))
                .toList();
    }

    // ---------------- escritura ----------------

    @Transactional
    public ReservaDto crear(ReservaRequest req, Actor actor) {
        Dependencia dep = dependenciaActiva(req.dependenciaId());
        validarTramo(req, null);
        Reserva r = new Reserva();
        r.setUsuarioId(actor.id());
        r.setUsuarioNombre(actor.nombre());
        copiar(r, req, dep);
        r.setEstado(EstadoReserva.PENDIENTE);
        r = reservas.save(r);
        registrar(r, null, EstadoReserva.PENDIENTE, actor, "Solicitud creada");
        return aDto(r);
    }

    /** El solicitante puede corregir su solicitud mientras no esté resuelta. */
    @Transactional
    public ReservaDto actualizar(Long id, ReservaRequest req, Actor actor) {
        Reserva r = buscar(id);
        if (!r.getUsuarioId().equals(actor.id()) && !"ADMIN".equals(actor.rol())) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Solo el solicitante puede modificar la reserva");
        }
        if (r.getEstado() != EstadoReserva.PENDIENTE && r.getEstado() != EstadoReserva.AJUSTE_SOLICITADO) {
            throw new ApiException(HttpStatus.CONFLICT, "La reserva ya fue resuelta y no se puede modificar");
        }
        Dependencia dep = dependenciaActiva(req.dependenciaId());
        validarTramo(req, r.getId());
        EstadoReserva anterior = r.getEstado();
        copiar(r, req, dep);
        r.setEstado(EstadoReserva.PENDIENTE);
        r = reservas.save(r);
        registrar(r, anterior, EstadoReserva.PENDIENTE, actor, "Solicitud modificada por el solicitante");
        return aDto(r);
    }

    /** Directiva/Admin: confirma, rechaza o pide ajustes. */
    @Transactional
    public ReservaDto cambiarEstado(Long id, EstadoRequest req, Actor actor) {
        Reserva r = buscar(id);
        EstadoReserva nuevo = req.estado();
        if (nuevo != EstadoReserva.CONFIRMADA && nuevo != EstadoReserva.RECHAZADA
                && nuevo != EstadoReserva.AJUSTE_SOLICITADO) {
            throw new ApiException(HttpStatus.BAD_REQUEST,
                    "Estado no permitido. Use CONFIRMADA, RECHAZADA o AJUSTE_SOLICITADO");
        }
        if (r.getEstado() != EstadoReserva.PENDIENTE && r.getEstado() != EstadoReserva.AJUSTE_SOLICITADO) {
            throw new ApiException(HttpStatus.CONFLICT, "La solicitud ya fue resuelta");
        }
        boolean pideObservacion = nuevo != EstadoReserva.CONFIRMADA;
        if (pideObservacion && (req.observacion() == null || req.observacion().isBlank())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Debe indicar una observación");
        }
        if (nuevo == EstadoReserva.CONFIRMADA) {
            // la disponibilidad definitiva siempre se valida en el servidor
            long choques = reservas.contarSolapadas(r.getDependencia().getId(), r.getFecha(), r.getHoraInicio(),
                    r.getHoraFin(), r.getId());
            if (choques > 0) {
                throw new ApiException(HttpStatus.CONFLICT,
                        "No se puede confirmar: ya existe una reserva confirmada en ese horario");
            }
        }
        EstadoReserva anterior = r.getEstado();
        r.setEstado(nuevo);
        r.setObservacion(req.observacion());
        r.setFechaActualizacion(LocalDateTime.now());
        r = reservas.save(r);
        registrar(r, anterior, nuevo, actor, req.observacion());
        return aDto(r);
    }

    @Transactional
    public ReservaDto cancelar(Long id, CancelarRequest req, Actor actor) {
        Reserva r = buscar(id);
        if (!r.getUsuarioId().equals(actor.id()) && !actor.puedeGestionar()) {
            throw new ApiException(HttpStatus.FORBIDDEN, "No puede cancelar esta reserva");
        }
        if (r.getEstado() == EstadoReserva.CANCELADA || r.getEstado() == EstadoReserva.RECHAZADA) {
            throw new ApiException(HttpStatus.CONFLICT, "La reserva ya está cerrada");
        }
        EstadoReserva anterior = r.getEstado();
        r.setEstado(EstadoReserva.CANCELADA);
        String obs = req != null ? req.observacion() : null;
        if (obs != null && !obs.isBlank()) r.setObservacion(obs);
        r.setFechaActualizacion(LocalDateTime.now());
        r = reservas.save(r);
        registrar(r, anterior, EstadoReserva.CANCELADA, actor, obs);
        return aDto(r);
    }

    @Transactional
    public void eliminar(Long id) {
        Reserva r = buscar(id);
        historial.deleteByReservaId(id);
        reservas.delete(r);
    }

    // ---------------- helpers ----------------

    private void validarTramo(ReservaRequest req, Long excluirId) {
        if (req.fecha().isBefore(LocalDate.now())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "La fecha no puede ser anterior a hoy");
        }
        if (!req.horaInicio().isBefore(req.horaFin())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "La hora de término debe ser posterior a la de inicio");
        }
        long choques = reservas.contarSolapadas(req.dependenciaId(), req.fecha(), req.horaInicio(), req.horaFin(),
                excluirId != null ? excluirId : -1L);
        if (choques > 0) {
            throw new ApiException(HttpStatus.CONFLICT, "Ese horario ya está reservado para la dependencia");
        }
    }

    private Dependencia dependenciaActiva(Long id) {
        Dependencia d = dependencias.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "La dependencia no existe"));
        if (!d.isActiva()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "La dependencia no está disponible");
        }
        return d;
    }

    private void copiar(Reserva r, ReservaRequest req, Dependencia dep) {
        r.setDependencia(dep);
        r.setFecha(req.fecha());
        r.setHoraInicio(req.horaInicio());
        r.setHoraFin(req.horaFin());
        r.setMotivo(req.motivo().trim());
        r.setFechaActualizacion(LocalDateTime.now());
    }

    private void verPermitido(Reserva r, Actor actor) {
        if (!actor.esPersonal() && !r.getUsuarioId().equals(actor.id())) {
            throw new ApiException(HttpStatus.FORBIDDEN, "No tiene acceso a esta reserva");
        }
    }

    private Reserva buscar(Long id) {
        return reservas.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Reserva no encontrada"));
    }

    private void registrar(Reserva r, EstadoReserva anterior, EstadoReserva nuevo, Actor actor, String obs) {
        HistorialReserva h = new HistorialReserva();
        h.setReservaId(r.getId());
        h.setEstadoAnterior(anterior == null ? null : anterior.name());
        h.setEstadoNuevo(nuevo.name());
        h.setUsuarioResponsable(actor.nombre());
        h.setObservacion(obs);
        historial.save(h);
    }

    private ReservaDto aDto(Reserva r) {
        return new ReservaDto(r.getId(), r.getUsuarioId(), r.getUsuarioNombre(), r.getDependencia().getId(),
                r.getDependencia().getNombre(), r.getFecha(), r.getHoraInicio(), r.getHoraFin(), r.getMotivo(),
                r.getEstado(), r.getObservacion(), r.getFechaCreacion(), r.getFechaActualizacion());
    }
}

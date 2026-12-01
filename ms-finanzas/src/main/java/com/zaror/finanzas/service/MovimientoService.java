package com.zaror.finanzas.service;

import java.time.LocalDate;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.zaror.finanzas.client.ReservaClient;
import com.zaror.finanzas.config.Actor;
import com.zaror.finanzas.dto.Dtos.*;
import com.zaror.finanzas.exception.ApiException;
import com.zaror.finanzas.model.*;
import com.zaror.finanzas.repository.*;

@Service
public class MovimientoService {

    private static final LocalDate MIN = LocalDate.of(2000, 1, 1);
    private static final LocalDate MAX = LocalDate.of(2100, 12, 31);

    private final MovimientoRepository movimientos;
    private final CategoriaRepository categorias;
    private final ComprobanteRepository comprobantes;
    private final PagoRepository pagos;
    private final ReservaClient reservaClient;

    public MovimientoService(MovimientoRepository movimientos, CategoriaRepository categorias,
            ComprobanteRepository comprobantes, PagoRepository pagos, ReservaClient reservaClient) {
        this.movimientos = movimientos;
        this.categorias = categorias;
        this.comprobantes = comprobantes;
        this.pagos = pagos;
        this.reservaClient = reservaClient;
    }

    public List<MovimientoDto> listar(LocalDate desde, LocalDate hasta, TipoMovimiento tipo) {
        return movimientos
                .findByFechaMovimientoBetweenOrderByFechaMovimientoDescIdDesc(desde != null ? desde : MIN,
                        hasta != null ? hasta : MAX)
                .stream()
                .filter(m -> tipo == null || m.getTipo() == tipo)
                .map(this::aDto)
                .toList();
    }

    public MovimientoDto obtener(Long id) {
        return aDto(buscar(id));
    }

    @Transactional
    public MovimientoDto crear(MovimientoRequest req, Actor actor, String authorization) {
        CategoriaMovimiento cat = categoriaValida(req);
        if (req.reservaId() != null && !reservaClient.existe(req.reservaId(), authorization)) {
            throw new ApiException(HttpStatus.NOT_FOUND, "La reserva indicada no existe");
        }
        MovimientoFinanciero m = new MovimientoFinanciero();
        copiar(m, req, cat);
        m.setUsuarioRegistroId(actor.id());
        return aDto(movimientos.save(m));
    }

    @Transactional
    public MovimientoDto actualizar(Long id, MovimientoRequest req, String authorization) {
        MovimientoFinanciero m = buscar(id);
        if (m.getEstado() == EstadoMovimiento.ANULADO) {
            throw new ApiException(HttpStatus.CONFLICT, "El movimiento está anulado y no se puede modificar");
        }
        if (pagos.existsByMovimientoId(id)) {
            throw new ApiException(HttpStatus.CONFLICT,
                    "El movimiento nace de un pago informado: modifique el pago");
        }
        CategoriaMovimiento cat = categoriaValida(req);
        if (req.reservaId() != null && !reservaClient.existe(req.reservaId(), authorization)) {
            throw new ApiException(HttpStatus.NOT_FOUND, "La reserva indicada no existe");
        }
        copiar(m, req, cat);
        return aDto(movimientos.save(m));
    }

    @Transactional
    public MovimientoDto anular(Long id) {
        MovimientoFinanciero m = buscar(id);
        m.setEstado(EstadoMovimiento.ANULADO);
        return aDto(movimientos.save(m));
    }

    @Transactional
    public void eliminar(Long id) {
        MovimientoFinanciero m = buscar(id);
        if (pagos.existsByMovimientoId(id)) {
            throw new ApiException(HttpStatus.CONFLICT, "Elimine primero el pago asociado a este movimiento");
        }
        comprobantes.deleteByMovimientoId(id);
        movimientos.delete(m);
    }

    // ---------------- comprobantes ----------------

    public List<ComprobanteDto> comprobantes(Long movimientoId) {
        buscar(movimientoId);
        return comprobantes.findByMovimientoIdOrderByFechaAdjuntoDesc(movimientoId).stream()
                .map(this::aDto).toList();
    }

    @Transactional
    public ComprobanteDto adjuntar(Long movimientoId, ComprobanteRequest req) {
        buscar(movimientoId);
        Comprobante c = new Comprobante();
        c.setMovimientoId(movimientoId);
        c.setNombreArchivo(req.nombreArchivo().trim());
        c.setRutaReferencia(req.rutaReferencia());
        c.setTipoArchivo(req.tipoArchivo());
        return aDto(comprobantes.save(c));
    }

    @Transactional
    public void eliminarComprobante(Long id) {
        Comprobante c = comprobantes.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Comprobante no encontrado"));
        comprobantes.delete(c);
    }

    // ---------------- helpers ----------------

    private CategoriaMovimiento categoriaValida(MovimientoRequest req) {
        CategoriaMovimiento cat = categorias.findById(req.categoriaId())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "La categoría no existe"));
        if (!cat.isActiva()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "La categoría no está activa");
        }
        // integridad: el tipo del movimiento debe coincidir con el de su categoría
        if (cat.getTipo() != req.tipo()) {
            throw new ApiException(HttpStatus.BAD_REQUEST,
                    "La categoría '" + cat.getNombre() + "' es de tipo " + cat.getTipo());
        }
        return cat;
    }

    private void copiar(MovimientoFinanciero m, MovimientoRequest req, CategoriaMovimiento cat) {
        m.setTipo(req.tipo());
        m.setCategoria(cat);
        m.setReservaId(req.reservaId());
        m.setDescripcion(req.descripcion().trim());
        m.setMonto(req.monto());
        m.setFechaMovimiento(req.fechaMovimiento());
    }

    private MovimientoFinanciero buscar(Long id) {
        return movimientos.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Movimiento no encontrado"));
    }

    MovimientoDto aDto(MovimientoFinanciero m) {
        return new MovimientoDto(m.getId(), m.getTipo(), m.getCategoria().getId(), m.getCategoria().getNombre(),
                m.getReservaId(), m.getDescripcion(), m.getMonto(), m.getFechaMovimiento(),
                m.getUsuarioRegistroId(), m.getEstado(), m.getFechaCreacion());
    }

    private ComprobanteDto aDto(Comprobante c) {
        return new ComprobanteDto(c.getId(), c.getMovimientoId(), c.getNombreArchivo(), c.getRutaReferencia(),
                c.getTipoArchivo(), c.getFechaAdjunto());
    }
}

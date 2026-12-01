package com.zaror.finanzas.service;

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
public class PagoService {

    private final PagoRepository pagos;
    private final MovimientoRepository movimientos;
    private final CategoriaRepository categorias;
    private final ComprobanteRepository comprobantes;
    private final ReservaClient reservaClient;

    public PagoService(PagoRepository pagos, MovimientoRepository movimientos, CategoriaRepository categorias,
            ComprobanteRepository comprobantes, ReservaClient reservaClient) {
        this.pagos = pagos;
        this.movimientos = movimientos;
        this.categorias = categorias;
        this.comprobantes = comprobantes;
        this.reservaClient = reservaClient;
    }

    public List<PagoDto> listar(Long reservaId) {
        List<Pago> lista = reservaId == null ? pagos.findAllByOrderByFechaPagoDescIdDesc()
                : pagos.findByReservaIdOrderByFechaPagoDescIdDesc(reservaId);
        return lista.stream().map(this::aDto).toList();
    }

    public PagoDto obtener(Long id) {
        return aDto(buscar(id));
    }

    /** Registra el pago informativo y genera su ingreso (categoría "Arriendo"). */
    @Transactional
    public PagoDto crear(PagoRequest req, Actor actor, String authorization) {
        if (!reservaClient.existe(req.reservaId(), authorization)) {
            throw new ApiException(HttpStatus.NOT_FOUND, "La reserva indicada no existe");
        }
        String ref = limpiar(req.referencia());
        if (pagos.existsByReservaIdAndReferenciaAndMonto(req.reservaId(), ref, req.monto())) {
            throw new ApiException(HttpStatus.CONFLICT, "Este pago ya fue registrado (misma reserva, monto y referencia)");
        }
        CategoriaMovimiento cat = categorias.findFirstByNombreIgnoreCaseAndTipo("Arriendo", TipoMovimiento.INGRESO)
                .orElseThrow(() -> new ApiException(HttpStatus.INTERNAL_SERVER_ERROR,
                        "Falta la categoría de ingreso 'Arriendo'"));

        MovimientoFinanciero m = new MovimientoFinanciero();
        m.setTipo(TipoMovimiento.INGRESO);
        m.setCategoria(cat);
        m.setReservaId(req.reservaId());
        m.setDescripcion("Pago de arriendo, reserva #" + req.reservaId());
        m.setMonto(req.monto());
        m.setFechaMovimiento(req.fechaPago());
        m.setUsuarioRegistroId(actor.id());
        m = movimientos.save(m);

        Pago p = new Pago();
        p.setReservaId(req.reservaId());
        p.setMovimientoId(m.getId());
        p.setMonto(req.monto());
        p.setFechaPago(req.fechaPago());
        p.setMedioInformado(req.medioInformado().trim());
        p.setReferencia(ref);
        p.setObservacion(req.observacion());
        return aDto(pagos.save(p));
    }

    @Transactional
    public PagoDto actualizar(Long id, PagoRequest req) {
        Pago p = buscar(id);
        if (!p.getReservaId().equals(req.reservaId())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "No se puede cambiar la reserva de un pago");
        }
        p.setMonto(req.monto());
        p.setFechaPago(req.fechaPago());
        p.setMedioInformado(req.medioInformado().trim());
        p.setReferencia(limpiar(req.referencia()));
        p.setObservacion(req.observacion());
        // el ingreso asociado se mantiene sincronizado con el pago
        if (p.getMovimientoId() != null) {
            movimientos.findById(p.getMovimientoId()).ifPresent(m -> {
                m.setMonto(req.monto());
                m.setFechaMovimiento(req.fechaPago());
                movimientos.save(m);
            });
        }
        return aDto(pagos.save(p));
    }

    @Transactional
    public void eliminar(Long id) {
        Pago p = buscar(id);
        Long movId = p.getMovimientoId();
        pagos.delete(p);
        if (movId != null) {
            comprobantes.deleteByMovimientoId(movId);
            movimientos.deleteById(movId);
        }
    }

    private String limpiar(String s) {
        return s == null || s.isBlank() ? null : s.trim();
    }

    private Pago buscar(Long id) {
        return pagos.findById(id).orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Pago no encontrado"));
    }

    private PagoDto aDto(Pago p) {
        return new PagoDto(p.getId(), p.getReservaId(), p.getMovimientoId(), p.getMonto(), p.getFechaPago(),
                p.getMedioInformado(), p.getReferencia(), p.getEstado(), p.getObservacion());
    }
}

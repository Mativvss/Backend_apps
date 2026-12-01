package com.zaror.finanzas.service;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import com.zaror.finanzas.dto.Dtos.*;
import com.zaror.finanzas.exception.ApiException;
import com.zaror.finanzas.model.MovimientoFinanciero;
import com.zaror.finanzas.model.TipoMovimiento;
import com.zaror.finanzas.repository.MovimientoRepository;

/** Los informes se calculan desde los movimientos VIGENTES; no duplican montos ni cuentan dos veces un pago. */
@Service
public class InformeService {

    private final MovimientoRepository movimientos;

    public InformeService(MovimientoRepository movimientos) {
        this.movimientos = movimientos;
    }

    public TransparenciaDto transparencia(LocalDate desde, LocalDate hasta) {
        LocalDate d = desde != null ? desde : LocalDate.now().withDayOfMonth(1);
        LocalDate h = hasta != null ? hasta : LocalDate.now();
        validar(d, h);
        long ing = movimientos.sumar(TipoMovimiento.INGRESO, d, h);
        long gas = movimientos.sumar(TipoMovimiento.GASTO, d, h);
        return new TransparenciaDto(d, h, ing, gas, ing - gas);
    }

    public ResumenDto resumen(LocalDate desde, LocalDate hasta) {
        LocalDate d = desde != null ? desde : LocalDate.now().withDayOfMonth(1);
        LocalDate h = hasta != null ? hasta : LocalDate.now();
        validar(d, h);
        List<MovimientoFinanciero> lista = movimientos.vigentes(d, h);
        Map<String, Long> totales = new TreeMap<>();
        long ing = 0;
        long gas = 0;
        for (MovimientoFinanciero m : lista) {
            if (m.getTipo() == TipoMovimiento.INGRESO) ing += m.getMonto();
            else gas += m.getMonto();
            totales.merge(m.getTipo() + "|" + m.getCategoria().getNombre(), m.getMonto(), Long::sum);
        }
        List<ItemCategoria> items = totales.entrySet().stream()
                .map(e -> {
                    String[] partes = e.getKey().split("\\|", 2);
                    return new ItemCategoria(partes[1], TipoMovimiento.valueOf(partes[0]), e.getValue());
                })
                .sorted(Comparator.comparingLong(ItemCategoria::total).reversed())
                .toList();
        return new ResumenDto(d, h, ing, gas, ing - gas, items);
    }

    private void validar(LocalDate d, LocalDate h) {
        if (h.isBefore(d)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "La fecha final no puede ser anterior a la inicial");
        }
    }
}

package com.zaror.finanzas.config;

import java.time.LocalDate;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import com.zaror.finanzas.model.*;
import com.zaror.finanzas.repository.CategoriaRepository;
import com.zaror.finanzas.repository.MovimientoRepository;

/** Categorías base y algunos movimientos ficticios para que los informes no partan vacíos. */
@Component
public class DataLoader implements CommandLineRunner {

    private final CategoriaRepository categorias;
    private final MovimientoRepository movimientos;

    public DataLoader(CategoriaRepository categorias, MovimientoRepository movimientos) {
        this.categorias = categorias;
        this.movimientos = movimientos;
    }

    @Override
    public void run(String... args) {
        if (categorias.count() > 0) return;
        CategoriaMovimiento arriendo = cat("Arriendo", TipoMovimiento.INGRESO, "Ingresos por arriendo de dependencias");
        cat("Aporte voluntario", TipoMovimiento.INGRESO, "Aportes de vecinos para la sede");
        CategoriaMovimiento luz = cat("Consumo eléctrico", TipoMovimiento.GASTO, "Cuenta de electricidad de la sede");
        CategoriaMovimiento agua = cat("Agua", TipoMovimiento.GASTO, "Cuenta de agua de la sede");
        cat("Gas", TipoMovimiento.GASTO, "Gas de la sede");
        CategoriaMovimiento mant = cat("Mantención", TipoMovimiento.GASTO, "Reparaciones y mantención");
        cat("Otros gastos", TipoMovimiento.GASTO, "Gastos varios");

        LocalDate hoy = LocalDate.now();
        mov(TipoMovimiento.INGRESO, arriendo, "Arriendo salón (dato ficticio)", 60000, hoy.minusDays(20));
        mov(TipoMovimiento.GASTO, luz, "Cuenta de luz (dato ficticio)", 28500, hoy.minusDays(15));
        mov(TipoMovimiento.GASTO, agua, "Cuenta de agua (dato ficticio)", 14200, hoy.minusDays(14));
        mov(TipoMovimiento.GASTO, mant, "Reparación de chapa (dato ficticio)", 9900, hoy.minusDays(5));
    }

    private CategoriaMovimiento cat(String nombre, TipoMovimiento tipo, String descripcion) {
        return categorias.save(new CategoriaMovimiento(null, nombre, tipo, descripcion, true));
    }

    private void mov(TipoMovimiento tipo, CategoriaMovimiento cat, String desc, long monto, LocalDate fecha) {
        MovimientoFinanciero m = new MovimientoFinanciero();
        m.setTipo(tipo);
        m.setCategoria(cat);
        m.setDescripcion(desc);
        m.setMonto(monto);
        m.setFechaMovimiento(fecha);
        m.setUsuarioRegistroId(0L);
        movimientos.save(m);
    }
}

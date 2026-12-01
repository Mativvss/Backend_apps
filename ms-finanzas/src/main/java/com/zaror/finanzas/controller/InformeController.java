package com.zaror.finanzas.controller;

import java.time.LocalDate;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import com.zaror.finanzas.dto.Dtos.*;
import com.zaror.finanzas.service.InformeService;

@RestController
@RequestMapping("/informes")
public class InformeController {

    private final InformeService service;

    public InformeController(InformeService service) {
        this.service = service;
    }

    /** Público: solo totales del período. */
    @GetMapping("/transparencia")
    public TransparenciaDto transparencia(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta) {
        return service.transparencia(desde, hasta);
    }

    /** Tesorería/Directiva/Admin: totales con desglose por categoría. */
    @GetMapping("/resumen")
    public ResumenDto resumen(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta) {
        return service.resumen(desde, hasta);
    }
}

package com.zaror.reservas.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import com.zaror.reservas.model.Dependencia;
import com.zaror.reservas.repository.DependenciaRepository;

/** Dependencias de ejemplo (datos ficticios). */
@Component
public class DataLoader implements CommandLineRunner {

    private final DependenciaRepository repo;

    public DataLoader(DependenciaRepository repo) {
        this.repo = repo;
    }

    @Override
    public void run(String... args) {
        if (repo.count() > 0) return;
        repo.save(new Dependencia(null, "Salón multiuso", "Salón principal para eventos y reuniones",
                "Sede social, primer piso", 80, true));
        repo.save(new Dependencia(null, "Sala de reuniones", "Sala pequeña para talleres y comités",
                "Sede social, segundo piso", 20, true));
        repo.save(new Dependencia(null, "Patio techado", "Espacio abierto cubierto para actividades comunitarias",
                "Sede social, patio", 50, true));
    }
}

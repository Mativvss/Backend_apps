package com.zaror.admin.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

import com.zaror.admin.model.Rol;
import com.zaror.admin.model.Usuario;
import com.zaror.admin.repository.RolRepository;
import com.zaror.admin.repository.UsuarioRepository;

/** Carga los 4 roles y una cuenta demo por rol la primera vez que arranca el servicio. */
@Component
public class DataLoader implements CommandLineRunner {

    private final RolRepository roles;
    private final UsuarioRepository usuarios;

    public DataLoader(RolRepository roles, UsuarioRepository usuarios) {
        this.roles = roles;
        this.usuarios = usuarios;
    }

    @Override
    public void run(String... args) {
        Rol vecino = rol("VECINO", "Vecino/a", "Consulta sedes, solicita arriendos y revisa su reserva");
        Rol directiva = rol("DIRECTIVA", "Directiva / Secretaría", "Revisa, aprueba o rechaza solicitudes");
        Rol tesoreria = rol("TESORERIA", "Tesorería", "Registra pagos, ingresos, gastos y comprobantes");
        Rol admin = rol("ADMIN", "Administrador del sistema", "Administra cuentas, roles y catálogos");

        if (usuarios.count() > 0) return;
        BCryptPasswordEncoder enc = new BCryptPasswordEncoder();
        demo(enc, "Vecina Demo", "vecino@zaror.cl", "Vecino1234", vecino);
        demo(enc, "Directiva Demo", "directiva@zaror.cl", "Directiva123", directiva);
        demo(enc, "Tesorero Demo", "tesoreria@zaror.cl", "Tesoreria123", tesoreria);
        demo(enc, "Admin Demo", "admin@zaror.cl", "Admin1234", admin);
    }

    private Rol rol(String codigo, String nombre, String descripcion) {
        return roles.findByCodigo(codigo).orElseGet(() -> roles.save(new Rol(null, codigo, nombre, descripcion)));
    }

    private void demo(BCryptPasswordEncoder enc, String nombre, String email, String clave, Rol rol) {
        Usuario u = new Usuario();
        u.setNombre(nombre);
        u.setEmail(email);
        u.setPasswordHash(enc.encode(clave));
        u.setRol(rol);
        usuarios.save(u);
    }
}

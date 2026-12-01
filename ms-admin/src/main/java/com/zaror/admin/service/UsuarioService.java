package com.zaror.admin.service;

import java.util.List;
import java.util.regex.Pattern;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import com.zaror.admin.dto.Dtos;
import com.zaror.admin.dto.Dtos.*;
import com.zaror.admin.exception.ApiException;
import com.zaror.admin.model.Rol;
import com.zaror.admin.model.Usuario;
import com.zaror.admin.repository.RolRepository;
import com.zaror.admin.repository.UsuarioRepository;

@Service
public class UsuarioService {

    private static final Pattern CLAVE = Pattern.compile(Dtos.CLAVE_REGEX);

    private final UsuarioRepository usuarios;
    private final RolRepository roles;
    private final JwtService jwt;
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    public UsuarioService(UsuarioRepository usuarios, RolRepository roles, JwtService jwt) {
        this.usuarios = usuarios;
        this.roles = roles;
        this.jwt = jwt;
    }

    // ---------- autenticación ----------

    public AuthResponse login(LoginRequest req) {
        Usuario u = usuarios.findByEmail(normalizar(req.email()))
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Correo o clave incorrectos"));
        if (!u.isActivo() || !encoder.matches(req.password(), u.getPasswordHash())) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Correo o clave incorrectos");
        }
        return new AuthResponse(jwt.generarToken(u), aDto(u));
    }

    /** El autorregistro siempre crea un VECINO. */
    public AuthResponse registrar(RegistroRequest req) {
        Usuario u = crear(req.nombre(), req.email(), req.password(), req.telefono(), "VECINO", true);
        return new AuthResponse(jwt.generarToken(u), aDto(u));
    }

    // ---------- CRUD (solo ADMIN) ----------

    public List<UsuarioDto> listar() {
        return usuarios.findAll().stream().map(this::aDto).toList();
    }

    public UsuarioDto obtener(Long id) {
        return aDto(buscar(id));
    }

    public UsuarioDto crearAdmin(UsuarioRequest req) {
        Usuario u = crear(req.nombre(), req.email(), req.password(), req.telefono(), req.rol(),
                req.activo() == null || req.activo());
        return aDto(u);
    }

    public UsuarioDto actualizar(Long id, UsuarioRequest req) {
        Usuario u = buscar(id);
        String email = normalizar(req.email());
        if (!email.equals(u.getEmail()) && usuarios.existsByEmail(email)) {
            throw new ApiException(HttpStatus.CONFLICT, "Ya existe un usuario con ese correo");
        }
        u.setNombre(req.nombre().trim());
        u.setEmail(email);
        u.setTelefono(req.telefono());
        u.setRol(buscarRol(req.rol()));
        if (req.activo() != null) u.setActivo(req.activo());
        if (req.password() != null && !req.password().isBlank()) {
            validarClave(req.password());
            u.setPasswordHash(encoder.encode(req.password()));
        }
        return aDto(usuarios.save(u));
    }

    public void eliminar(Long id) {
        usuarios.delete(buscar(id));
    }

    public List<RolDto> listarRoles() {
        return roles.findAll().stream()
                .map(r -> new RolDto(r.getId(), r.getCodigo(), r.getNombre(), r.getDescripcion()))
                .toList();
    }

    // ---------- helpers ----------

    private Usuario crear(String nombre, String email, String password, String telefono, String rolCodigo,
            boolean activo) {
        String correo = normalizar(email);
        if (usuarios.existsByEmail(correo)) {
            throw new ApiException(HttpStatus.CONFLICT, "Ya existe un usuario con ese correo");
        }
        validarClave(password);
        Usuario u = new Usuario();
        u.setNombre(nombre.trim());
        u.setEmail(correo);
        u.setTelefono(telefono);
        u.setPasswordHash(encoder.encode(password));
        u.setRol(buscarRol(rolCodigo));
        u.setActivo(activo);
        return usuarios.save(u);
    }

    private void validarClave(String clave) {
        if (clave == null || !CLAVE.matcher(clave).matches()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, Dtos.CLAVE_MSG);
        }
    }

    private Rol buscarRol(String codigo) {
        return roles.findByCodigo(codigo.toUpperCase())
                .orElseThrow(() -> new ApiException(HttpStatus.BAD_REQUEST, "El rol no existe: " + codigo));
    }

    private Usuario buscar(Long id) {
        return usuarios.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Usuario no encontrado"));
    }

    private String normalizar(String email) {
        return email == null ? "" : email.trim().toLowerCase();
    }

    private UsuarioDto aDto(Usuario u) {
        return new UsuarioDto(u.getId(), u.getNombre(), u.getEmail(), u.getTelefono(), u.getRol().getCodigo(),
                u.isActivo());
    }
}

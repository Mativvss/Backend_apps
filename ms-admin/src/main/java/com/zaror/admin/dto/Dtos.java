package com.zaror.admin.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** Objetos de entrada/salida de la API (records). */
public final class Dtos {
    private Dtos() {}

    public static final String CLAVE_REGEX = "^(?=.*[A-Za-z])(?=.*\\d).{8,}$";
    public static final String CLAVE_MSG = "La clave debe tener al menos 8 caracteres, con letras y números";

    public record LoginRequest(
            @NotBlank(message = "El correo es obligatorio") String email,
            @NotBlank(message = "La clave es obligatoria") String password) {}

    public record RegistroRequest(
            @NotBlank(message = "El nombre es obligatorio") @Size(max = 100) String nombre,
            @NotBlank(message = "El correo es obligatorio") @Email(message = "Correo no válido") String email,
            @Pattern(regexp = CLAVE_REGEX, message = CLAVE_MSG) String password,
            @Size(max = 20) String telefono) {}

    /** Alta de usuario por el administrador (puede elegir el rol). */
    public record UsuarioRequest(
            @NotBlank(message = "El nombre es obligatorio") @Size(max = 100) String nombre,
            @NotBlank(message = "El correo es obligatorio") @Email(message = "Correo no válido") String email,
            String password,
            @Size(max = 20) String telefono,
            @NotBlank(message = "El rol es obligatorio") String rol,
            Boolean activo) {}

    public record UsuarioDto(Long id, String nombre, String email, String telefono, String rol, boolean activo) {}

    public record AuthResponse(String token, UsuarioDto usuario) {}

    public record RolDto(Long id, String codigo, String nombre, String descripcion) {}
}

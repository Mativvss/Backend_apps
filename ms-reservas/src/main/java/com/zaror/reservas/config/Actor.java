package com.zaror.reservas.config;

import org.springframework.security.oauth2.jwt.Jwt;

/** Quién hace la llamada, según los claims del JWT. */
public record Actor(Long id, String nombre, String rol) {

    public static Actor de(Jwt jwt) {
        return new Actor(Long.valueOf(jwt.getClaimAsString("uid")), jwt.getClaimAsString("nombre"),
                jwt.getClaimAsString("rol"));
    }

    /** Directiva, Tesorería o Admin (todo lo que no sea vecino). */
    public boolean esPersonal() {
        return !"VECINO".equals(rol);
    }

    public boolean puedeGestionar() {
        return "DIRECTIVA".equals(rol) || "ADMIN".equals(rol);
    }
}

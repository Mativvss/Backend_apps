package com.zaror.finanzas.config;

import org.springframework.security.oauth2.jwt.Jwt;

public record Actor(Long id, String nombre, String rol) {
    public static Actor de(Jwt jwt) {
        return new Actor(Long.valueOf(jwt.getClaimAsString("uid")), jwt.getClaimAsString("nombre"),
                jwt.getClaimAsString("rol"));
    }
}

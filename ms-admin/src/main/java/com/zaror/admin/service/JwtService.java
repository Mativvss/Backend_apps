package com.zaror.admin.service;

import java.nio.charset.StandardCharsets;
import java.util.Date;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.zaror.admin.model.Usuario;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

/** Genera el JWT que luego validan el gateway y los demás microservicios. */
@Service
public class JwtService {

    private final SecretKey key;
    private final long horas;

    public JwtService(@Value("${jwt.secret}") String secret, @Value("${jwt.horas}") long horas) {
        this.key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.horas = horas;
    }

    public String generarToken(Usuario u) {
        Date ahora = new Date();
        Date expira = new Date(ahora.getTime() + horas * 60 * 60 * 1000);
        return Jwts.builder()
                .subject(u.getEmail())
                .claim("uid", String.valueOf(u.getId()))
                .claim("nombre", u.getNombre())
                .claim("rol", u.getRol().getCodigo())
                .issuedAt(ahora)
                .expiration(expira)
                .signWith(key)
                .compact();
    }
}

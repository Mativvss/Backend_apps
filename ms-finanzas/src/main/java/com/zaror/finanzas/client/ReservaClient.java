package com.zaror.finanzas.client;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import com.zaror.finanzas.exception.ApiException;

/** Consulta a ms-reservas a través del gateway, reenviando el token del usuario. */
@Component
public class ReservaClient {

    private final RestClient client;

    public ReservaClient(@Value("${api.base-url}") String baseUrl) {
        this.client = RestClient.builder().baseUrl(baseUrl).build();
    }

    public boolean existe(Long reservaId, String authorization) {
        try {
            Boolean r = client.get()
                    .uri("/reservas/{id}/exists", reservaId)
                    .header(HttpHeaders.AUTHORIZATION, authorization)
                    .retrieve()
                    .body(Boolean.class);
            return Boolean.TRUE.equals(r);
        } catch (RestClientException e) {
            throw new ApiException(HttpStatus.SERVICE_UNAVAILABLE,
                    "No se pudo validar la reserva (ms-reservas no responde)");
        }
    }
}

package org.openapitools.security;

import jakarta.servlet.http.HttpServletRequest;
import java.util.UUID;
import org.openapitools.exception.UnauthenticatedException;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;

/**
 * Identidad del usuario de la petición en curso: el token es su id
 * enviado como {@code Authorization: Bearer <userId>}.
 */
@Component
public class AuthenticatedUser {

    private static final String PREFIX = "Bearer ";

    private final HttpServletRequest request;

    public AuthenticatedUser(HttpServletRequest request) {
        this.request = request;
    }

    /** @throws UnauthenticatedException si falta la cabecera o no contiene un id válido (  401) */
    public UUID id() {
        String header = request.getHeader(HttpHeaders.AUTHORIZATION);
        if (header != null && header.startsWith(PREFIX)) {
            try {
                return UUID.fromString(header.substring(PREFIX.length()).strip());
            } catch (IllegalArgumentException e) {
                // cae al 401
            }
        }
        throw new UnauthenticatedException("Unauthorized.");
    }
}

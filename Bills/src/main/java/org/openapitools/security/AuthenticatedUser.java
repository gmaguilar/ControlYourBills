package org.openapitools.security;

import jakarta.servlet.http.HttpServletRequest;
import org.openapitools.exception.UnauthenticatedException;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import java.util.UUID;

@Component
public class AuthenticatedUser {
    private static final String PREFIX = "Bearer ";
    private final HttpServletRequest request;

    public AuthenticatedUser(HttpServletRequest request){
        this.request = request;
    }

    public UUID id() {
        String header = request.getHeader(HttpHeaders.AUTHORIZATION);
        if (header != null && header.startsWith(PREFIX)) {
            try {
                return UUID.fromString(header.substring(PREFIX.length()).strip());
            } catch (IllegalArgumentException e){

            }
        }
        throw new UnauthenticatedException("Unauthorized");
    }
}

package org.openapitools.client;

import java.math.BigDecimal;
import java.util.Map;
import java.util.UUID;
import org.openapitools.exception.DependencyUnavailableException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.openapitools.security.AuthenticatedUser;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

/**
 * Sincroniza qtyWasted con Users
 */
@Component
public class UsersClient {

    private static final Logger log = LoggerFactory.getLogger(UsersClient.class);

    private final RestClient client;
    private final AuthenticatedUser authenticatedUser;

    public UsersClient(@Qualifier("usersRestClient") RestClient client, AuthenticatedUser authenticatedUser) {
        this.client = client;
        this.authenticatedUser = authenticatedUser;
    }

    public void replaceQtyWasted(UUID userId, BigDecimal qtyWasted) {
        try {
            client.patch().uri("/users/{id}/qty-wasted", userId)
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + authenticatedUser.id())
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(Map.of("qtyWasted", qtyWasted))
                    .retrieve()
                    .toBodilessEntity();
        } catch (RestClientException e) {
            log.warn("Users service unavailable: {}", e.getClass().getSimpleName());
            throw new DependencyUnavailableException("The Users service is unavailable.");
        }
    }
}

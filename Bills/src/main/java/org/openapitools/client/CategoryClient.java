package org.openapitools.client;

import java.util.UUID;
import org.openapitools.exception.CategoryNotUsableException;
import org.openapitools.exception.DependencyBadResponseException;
import org.openapitools.exception.DependencyUnavailableException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.openapitools.security.AuthenticatedUser;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

/**
 * Valida una categoría con Category
 */
@Component
public class CategoryClient {

    private static final Logger log = LoggerFactory.getLogger(CategoryClient.class);

    private final RestClient client;
    private final AuthenticatedUser authenticatedUser;

    public CategoryClient(@Qualifier("categoryRestClient") RestClient client, AuthenticatedUser authenticatedUser) {
        this.client = client;
        this.authenticatedUser = authenticatedUser;
    }

    /**
     * Comprueba si está disponible
     * @param categoryId
     */
    public void ensureUsable(UUID categoryId) {
        try {
            client.get().uri("/category/{id}", categoryId)
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + authenticatedUser.id())
                    .retrieve()
                    .toBodilessEntity();
        } catch (HttpClientErrorException e) {
            HttpStatus status = HttpStatus.resolve(e.getStatusCode().value());
            if (status == HttpStatus.NOT_FOUND) {
                throw new CategoryNotUsableException("The category does not exist or is not available.");
            }
            if (status == HttpStatus.UNAUTHORIZED || status == HttpStatus.FORBIDDEN) {
                log.error("Category rejected the forwarded token ({})", e.getStatusCode());
                throw new IllegalStateException("Category rejected the forwarded token", e);
            }
            throw new DependencyBadResponseException("Unexpected response from the Category service.");
        } catch (RestClientException e) {
            log.warn("Category service unavailable: {}", e.getClass().getSimpleName());
            throw new DependencyUnavailableException("The Category service is unavailable.");
        }
    }
}

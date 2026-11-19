package org.openapitools.client;

import java.util.List;
import java.util.UUID;
import org.openapitools.exception.DependencyBadResponseException;
import org.openapitools.exception.DependencyUnavailableException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.openapitools.security.AuthenticatedUser;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

/**
 * Consulta los gastos activos de una categoría a Bills.
 * Bills aplica su propia regla de propiedad y solo devuelve los gastos de ese usuario.
 */
@Component
public class BillsClient {

    private static final Logger log = LoggerFactory.getLogger(BillsClient.class);
    private static final String TOTAL_COUNT = "X-Total-Count";

    private final RestClient client;
    private final AuthenticatedUser authenticatedUser;

    public BillsClient(@Qualifier("billsRestClient") RestClient client, AuthenticatedUser authenticatedUser) {
        this.client = client;
        this.authenticatedUser = authenticatedUser;
    }

    public boolean hasActiveBills(UUID categoryId) {
        return listBills(categoryId, 0, 1).total() > 0;
    }

    public BillsPage listBills(UUID categoryId, int page, int size) {
        ResponseEntity<List<BillSummaryView>> response;
        try {
            response = client.get()
                    .uri(u -> u.path("/bill").queryParam("categoryId", categoryId).queryParam("page", page).queryParam("size", size).build())
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + authenticatedUser.id())
                    .retrieve()
                    .toEntity(new ParameterizedTypeReference<List<BillSummaryView>>() { });
        } catch (HttpClientErrorException e) {
            if (e.getStatusCode().value() == HttpStatus.UNAUTHORIZED.value()
                    || e.getStatusCode().value() == HttpStatus.FORBIDDEN.value()) {
                log.error("Bills rejected the forwarded token ({})", e.getStatusCode());
                throw new IllegalStateException("Bills rejected the forwarded token", e);
            }
            log.warn("Bills answered with an unexpected client error: {}", e.getStatusCode());
            throw new DependencyBadResponseException("Unexpected response from the Bills service.");
        } catch (HttpServerErrorException | ResourceAccessException e) {
            log.warn("Bills service unavailable: {}", e.getClass().getSimpleName());
            throw new DependencyUnavailableException("The Bills service is unavailable.");
        } catch (RestClientException e) {
            log.warn("Invalid response from Bills: {}", e.getClass().getSimpleName());
            throw new DependencyBadResponseException("Invalid response from the Bills service.");
        }
        return toPage(response);
    }

    private static BillsPage toPage(ResponseEntity<List<BillSummaryView>> response) {
        String total = response.getHeaders().getFirst(TOTAL_COUNT);
        List<BillSummaryView> body = response.getBody();
        if (body == null || total == null) {
            throw new DependencyBadResponseException("Invalid response from the Bills service.");
        }
        try {
            long count = Long.parseLong(total.strip());
            if (count < 0) {
                throw new NumberFormatException(total);
            }
            return new BillsPage(body, count);
        } catch (NumberFormatException e) {
            throw new DependencyBadResponseException("Invalid response from the Bills service.");
        }
    }
}

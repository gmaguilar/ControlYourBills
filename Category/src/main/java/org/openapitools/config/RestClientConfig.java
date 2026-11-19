package org.openapitools.config;

import java.net.http.HttpClient;
import org.slf4j.MDC;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.ClientHttpRequestInterceptor;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

/** RestClient hacia Bills, con timeouts de conexión y lectura y el X-Request-Id reenviado. */
@Configuration
@EnableConfigurationProperties(ClientProperties.class)
public class RestClientConfig {

    @Bean
    public RestClient billsRestClient(ClientProperties properties) {
        HttpClient httpClient = HttpClient.newBuilder().connectTimeout(properties.connectTimeout()).build();
        JdkClientHttpRequestFactory factory = new JdkClientHttpRequestFactory(httpClient);
        factory.setReadTimeout(properties.readTimeout());
        ClientHttpRequestInterceptor requestId = (request, body, execution) -> {
            String id = MDC.get(RequestIdFilter.MDC_KEY);
            if (id != null) {
                request.getHeaders().set(RequestIdFilter.HEADER, id);
            }
            return execution.execute(request, body);
        };
        return RestClient.builder().baseUrl(properties.bills().baseUrl()).requestFactory(factory)
                .requestInterceptor(requestId).build();
    }
}

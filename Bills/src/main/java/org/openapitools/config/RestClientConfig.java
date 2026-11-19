package org.openapitools.config;

import java.net.http.HttpClient;
import org.slf4j.MDC;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.ClientHttpRequestInterceptor;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.web.client.RestClient;


@Configuration
@EnableConfigurationProperties(ClientProperties.class)
public class RestClientConfig {

    @Bean
    public RestClient usersRestClient(ClientProperties properties) {
        return build(properties.users().baseUrl(), properties);
    }

    @Bean
    public RestClient categoryRestClient(ClientProperties properties) {
        return build(properties.category().baseUrl(), properties);
    }

    private static RestClient build(String baseUrl, ClientProperties properties) {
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
        return RestClient.builder().baseUrl(baseUrl).requestFactory(factory).requestInterceptor(requestId).build();
    }
}

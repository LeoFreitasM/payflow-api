package com.payflow.integration.juntossefaz;

import com.payflow.exception.PaymentIntegrationException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import java.math.BigDecimal;
import java.util.Map;

@Component
public class JuntosSeFazClient {
    private final RestClient restClient;

    public JuntosSeFazClient(
            RestClient.Builder builder,
            @Value("${juntos-se-faz.base-url}") String baseUrl,
            @Value("${juntos-se-faz.token}") String token) {
        this.restClient = builder.baseUrl(baseUrl)
                .defaultHeader(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                .defaultHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                .build();
    }

    public JuntosSeFazResponse createPix(BigDecimal amount, String description, String reference) {
        if (reference == null || reference.isBlank()) {
            throw new PaymentIntegrationException("Referência do pagamento não informada.");
        }
        try {
            return restClient.post()
                    .uri("/payments")
                    .body(Map.of("amount", amount, "currency", "BRL",
                            "description", description, "reference", reference, "method", "pix"))
                    .retrieve()
                    .body(JuntosSeFazResponse.class);
        } catch (RestClientException ex) {
            throw new PaymentIntegrationException("Não foi possível criar o pagamento no gateway.", ex);
        }
    }
}

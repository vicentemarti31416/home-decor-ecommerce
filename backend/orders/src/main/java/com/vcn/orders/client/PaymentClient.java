package com.vcn.orders.client;

import com.vcn.orders.model.IntentRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatusCode;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class PaymentClient {

    @Value("${urls.payments}")
    private String paymentsUrl;

    @Value("${urls.products}")
    private String productsUrl;

    private final RestClient restClient;

    public PaymentClient(RestClient restClient) {
        this.restClient = restClient;
    }

    public String intentPayment(IntentRequest intentRequest, Jwt jwt) {
        return restClient
                .post()
                .uri(paymentsUrl + "/payments/restclient/intent-payment")
                .headers(httpHeaders -> httpHeaders.setBearerAuth(jwt.getTokenValue()))
                .body(intentRequest)
                .retrieve()
                .onStatus(HttpStatusCode::is4xxClientError, (request, response) -> {
                    throw new RuntimeException("Error de solicitud");
                })
                .onStatus(HttpStatusCode::is5xxServerError, (request, response) -> {
                    throw new RuntimeException("Servidor no disponible");
                })
                .body(String.class);
    }
}

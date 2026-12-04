package com.vcn.payments.client;

import com.vcn.payments.exception.NotFoundException;
import com.vcn.payments.model.StatusRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class OrderClient {

    @Value("${urls.orders}")
    private String ordersUrl;

    private final RestClient restClient;

    public OrderClient(RestClient restClient) {
        this.restClient = restClient;
    }

    public void updateOrderStatus(StatusRequest statusRequest) {
        restClient
                .patch()
                .uri(ordersUrl + "/orders/restclient/update-status")
                .body(statusRequest)
                .retrieve()
                .onStatus(httpStatusCode -> httpStatusCode.value() == 404, (request, response) -> {
                    throw new NotFoundException("Pedido no encontrado");
                })
                .onStatus(HttpStatusCode::is4xxClientError, (request, response) -> {
                            throw new RuntimeException("Pedido no encontrado");
                        }
                )
                .onStatus(HttpStatusCode::is5xxServerError, (request, response) -> {
                            throw new RuntimeException("Servidor no disponible");
                        }
                )
                .toBodilessEntity();
    }
}

package com.vcn.orders.client;

import com.vcn.orders.exception.NotFoundException;
import com.vcn.orders.model.ProductRecord;
import com.vcn.orders.model.ProductResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpStatusCode;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.List;

@Component
public class ProductClient {

    @Value("${urls.payments}")
    private String paymentsUrl;

    @Value("${urls.products}")
    private String productsUrl;

    private final RestClient restClient;

    public ProductClient(RestClient restClient) {
        this.restClient = restClient;
    }

    public ProductRecord findProductById(Long id, Jwt jwt) {
        String token = jwt.getTokenValue();
        return restClient
                .get()
                .uri(productsUrl + "/products/restclient/{id}", id)
                .headers(httpHeaders -> httpHeaders.setBearerAuth(token))
                .retrieve()
                .onStatus(httpStatusCode -> httpStatusCode.value() == 404, (request, response) -> {
                    throw new NotFoundException("Producto no encontrado");
                })
                .onStatus(HttpStatusCode::is4xxClientError, (request, response) -> {
                            throw new RuntimeException("Error de solicitud");
                        }
                )
                .onStatus(HttpStatusCode::is5xxServerError, (request, response) -> {
                            throw new RuntimeException("Servidor no disponible");
                        }
                )
                .body(ProductRecord.class);
    }

    public List<ProductResponse> findProductsById(List<Long> ids, Jwt jwt) {
        return restClient
                .post()
                .uri(productsUrl + "/products/restclient/product-response")
                .headers(httpHeaders -> httpHeaders.setBearerAuth(jwt.getTokenValue()))
                .body(ids)
                .retrieve()
                .onStatus(httpStatusCode -> httpStatusCode.value() == 404, (request, response) -> {
                    throw new NotFoundException("Producto no encontrado");
                })
                .onStatus(HttpStatusCode::is4xxClientError, (request, response) -> {
                            throw new NotFoundException("Error de solicitud");
                        }
                )
                .onStatus(HttpStatusCode::is5xxServerError, (request, response) -> {
                            throw new RuntimeException("Servidor no disponible");
                        }
                )
                .body(new ParameterizedTypeReference<List<ProductResponse>>() {
                });
    }
}

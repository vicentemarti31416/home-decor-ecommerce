package com.vcn.products.client;

import com.vcn.products.exception.NotFoundException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatusCode;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class UserClient {

    @Value("${urls.users}")
    private String usersUrl;

    private final RestClient restClient;

    public UserClient(RestClient restClient) {
        this.restClient = restClient;
    }

    public String getCustomerName(Jwt jwt) {
        return restClient
                .get()
                .uri(usersUrl + "/users/restclient/customer")
                .headers(httpHeaders -> httpHeaders.setBearerAuth(jwt.getTokenValue()))
                .retrieve()
                .onStatus(httpStatusCode -> httpStatusCode.value() == 404, (request, response) -> {
                    throw new NotFoundException("Usuario no encontrado");
                })
                .onStatus(HttpStatusCode::is4xxClientError, (request, response) -> {
                            throw new RuntimeException("Error de solicitud");
                        }
                )
                .onStatus(HttpStatusCode::is5xxServerError, (request, response) -> {
                            throw new RuntimeException("Servidor no disponible");
                        }
                )
                .body(String.class);
    }
}

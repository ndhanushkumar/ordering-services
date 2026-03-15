package com.dhanush.orderingservices.webClient;


import com.dhanush.orderingservices.exception.ErrorBlock;
import com.dhanush.orderingservices.exception.InventoryException;
import com.dhanush.orderingservices.modal.InventoryRequestDTO;
import com.dhanush.orderingservices.modal.InventoryResponseDTO;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatusCode;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;

@Configuration
public class InventoryClient {
    private WebClient webClient;

    public InventoryClient(@Value("${inventory.url}") String baseUrl){

        this.webClient=WebClient.builder().baseUrl(baseUrl).build();

    }

    public Mono<InventoryResponseDTO> inventoryBlock(InventoryRequestDTO requestDTO){

        return webClient.post()
                .uri("/inventory-block")
                .bodyValue(requestDTO)
                .retrieve()
                .bodyToMono(InventoryResponseDTO.class);





    }
    public Mono<InventoryResponseDTO> inventoryCheck(List<InventoryRequestDTO> requestDTO){

        return webClient.post()
                .uri("/inventory-check")
                .body(Flux.fromIterable(requestDTO), InventoryRequestDTO.class)
                .retrieve()
                .onStatus(HttpStatusCode::is5xxServerError, clientResponse ->
                        clientResponse.bodyToMono(String.class)
                                .flatMap(body -> {
                                    ErrorBlock errorBlock = new ErrorBlock(
                                            "sap-inventory-service",
                                            body != null ? body : "Inventory service error",
                                            "1001"
                                    );
                                    return Mono.error(new InventoryException(errorBlock));
                                })
                )
                .bodyToMono(InventoryResponseDTO.class);





    }
    public Mono<InventoryResponseDTO> voidItems(InventoryRequestDTO requestDTO){

        return webClient.post()
                .uri("/void-sap-items")
                .bodyValue(requestDTO)
                .retrieve()
                .bodyToMono(InventoryResponseDTO.class)
                .onErrorComplete();





    }
}

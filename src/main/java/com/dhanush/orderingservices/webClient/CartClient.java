package com.dhanush.orderingservices.webClient;

import com.dhanush.orderingservices.modal.Cart;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.client.loadbalancer.reactive.LoadBalancedExchangeFilterFunction;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.Duration;

@Configuration
public class CartClient {

    private WebClient webClient;


    public CartClient(@Value("${cart.url}") String baseUrl){

        this.webClient=WebClient.builder().baseUrl(baseUrl)
                .build();

    }

    public Mono<Cart> retrieveCart(String cartId){

        return webClient.get()
                .uri("/retrieve-cart/{cartId}",cartId)
                .retrieve()
                .bodyToMono(Cart.class);





    }



}

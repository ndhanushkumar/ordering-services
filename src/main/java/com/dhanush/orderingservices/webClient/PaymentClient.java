package com.dhanush.orderingservices.webClient;

import com.dhanush.orderingservices.exception.ErrorBlock;
import com.dhanush.orderingservices.exception.PaymentException;
import com.dhanush.orderingservices.modal.PaymentRequest;
import com.dhanush.orderingservices.modal.PaymentResponse;
import com.dhanush.orderingservices.modal.Status;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatusCode;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

@Configuration
public class PaymentClient {
    private WebClient webClient;

    public PaymentClient(@Value("${payment.url}") String baseUrl){

        this.webClient=WebClient.builder().baseUrl(baseUrl).build();

    }

    public Mono<PaymentResponse> submitPayment(PaymentRequest request){

        return webClient.post()
                .uri("/submit-payment")
                .bodyValue(request)
                .retrieve()
                .onStatus(HttpStatusCode::is5xxServerError, clientResponse ->
                        clientResponse.bodyToMono(String.class)
                                .flatMap(body -> {
                                    ErrorBlock errorBlock = new ErrorBlock(
                                            "cxp-payment-service",
                                            body != null ? body : "Payment service error",
                                            "2001"
                                    );
                                    return Mono.error(new PaymentException(errorBlock));
                                })
                )
                .bodyToMono(PaymentResponse.class);
 }

    public void voidPayment(String orderId){

         webClient.get()
                .uri("/void-payment/{orderId}", orderId)
                .retrieve()
                .onStatus(HttpStatusCode::is5xxServerError, clientResponse ->
                        clientResponse.bodyToMono(String.class)
                                .flatMap(body -> {
                                    ErrorBlock errorBlock = new ErrorBlock(
                                            "cxp-payment-service",
                                            body != null ? body : "Void payment error",
                                            "2002"
                                    );
                                    return Mono.error(new PaymentException(errorBlock));
                                })
                )
                .bodyToMono(Status.class)
                .subscribe();
    }

}

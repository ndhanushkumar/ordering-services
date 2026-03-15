package com.dhanush.orderingservices.service;

import com.dhanush.orderingservices.Entity.Order;
import com.dhanush.orderingservices.modal.*;
import com.dhanush.orderingservices.repository.OrderRepository;
import com.dhanush.orderingservices.webClient.InventoryClient;
import com.dhanush.orderingservices.webClient.PaymentClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;

@Service
public class PaymentService {
    @Autowired
    private PaymentClient paymentClient;

    @Autowired
    private OrderRepository orderRepository;
    @Autowired
    private InventoryClient inventoryClient;
    @Autowired
    private OrderCancellationService orderCancellationService;

    public Mono<Order> submitPayment(PaymentRequest request) {
        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
        return orderRepository.findByCartId(request.getCartId())
                .flatMap(order -> this.helperFunction(order, order.getOrderItems()))

                .flatMap(order -> {
                        if(order.getInventoryStatus().equals(Status.SUCCESS))
                        { return paymentClient.submitPayment(request);}
                        else{
                        return Mono.error(new Exception("Some Items Went Out of Stock Please Restart the Order"));
                        }
                //return Mono.just(order);
                }
                )
                .flatMap(
                        i -> orderRepository.findByCartId(request.getCartId())
                ).doOnNext(this::postOrderProcess)
                .next()
                .switchIfEmpty(Mono.error(new Exception("Order Not Found")));


    }

    private Mono<CartItem> callInventoryBlock(CartItem cartItem) {

        InventoryRequestDTO requestDTO = new InventoryRequestDTO(cartItem.getId(), cartItem.getQuantity());
        if (cartItem.getStatus() != null && cartItem.getStatus().equals(Status.SUCCESS)) {
            return Mono.just(cartItem);
        }
        return inventoryClient
                .inventoryBlock(requestDTO)
                .map(responseDTO -> {
                    cartItem.setStatus(responseDTO.getStatus());
                    return cartItem;
                });
    }

    private Mono<Order> helperFunction(Order order, List<CartItem> items) {
        return Flux.fromIterable(items)
                .flatMap(this::callInventoryBlock)
                .collectList()
                .map(cartItems -> this.setResponse(cartItems, order))
                .flatMap(orderRepository::save);


    }


    private Order setResponse(List<CartItem> cartItems, Order orderResponse) {

        orderResponse.setInventoryStatus(Status.SUCCESS);
        orderResponse.setOrderStatus(Status.SUCCESS);
        orderResponse.setOrderItems(cartItems);


        for (CartItem i : cartItems) {
            if (i.getStatus().equals(Status.FAILURE)) {
                orderResponse.setInventoryStatus(Status.FAILURE);
                orderResponse.setOrderStatus(Status.FAILURE);
                break;
            }
        }
return  orderResponse;

    }
    private void postOrderProcess(Order order){
        if(order.getInventoryStatus().equals(Status.FAILURE)){
            orderCancellationService.cancelOrder(order);
        }
    }
}


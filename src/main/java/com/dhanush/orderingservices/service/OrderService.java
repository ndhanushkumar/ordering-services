package com.dhanush.orderingservices.service;

import com.dhanush.orderingservices.Entity.Order;
import com.dhanush.orderingservices.modal.CartItem;
import com.dhanush.orderingservices.modal.InventoryRequestDTO;
import com.dhanush.orderingservices.modal.InventoryResponseDTO;
import com.dhanush.orderingservices.modal.OrderRequest;
import com.dhanush.orderingservices.repository.OrderRepository;
import com.dhanush.orderingservices.webClient.CartClient;
import com.dhanush.orderingservices.webClient.InventoryClient;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class OrderService {

    private CartClient cartClient;
    private InventoryClient inventoryClient;

    private OrderRepository orderRepository;
    private OrderCancellationService orderCancellationService;

    public OrderService(CartClient cartClient, InventoryClient inventoryClient, OrderRepository orderRepository, OrderCancellationService orderCancellationService) {
        this.cartClient = cartClient;
        this.inventoryClient = inventoryClient;
        this.orderRepository = orderRepository;
        this.orderCancellationService = orderCancellationService;
    }

    public Mono<Order> proceedToOrder(OrderRequest orderRequest){
        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
        Order orderResponse=new Order();
        orderResponse.setTotalAmount(orderRequest.getTotalAmount());
        orderResponse.setBalanceAmount(orderRequest.getTotalAmount());
        return orderRepository.findByCartId(orderRequest.getCartId()).next()
                .flatMap(order -> {

                        order.setBalanceAmount(orderRequest.getTotalAmount());
                        order.setTotalAmount(orderRequest.getTotalAmount());
                       return orderSubmit(orderRequest.getCartId(),order);
                })
                .switchIfEmpty(
                        orderSubmit(orderRequest.getCartId(),orderResponse));



 }

 private Mono<Order> orderSubmit(String cartId,Order orderResponse){
        return cartClient.retrieveCart(cartId)
             .doOnNext(cart -> {orderResponse.setCartId(cart.getCartId());
               orderResponse.setUserId(cart.getUserId());
                orderResponse.setOrderItems(cart.getCartItems());})
             .flatMap(cart -> this.callInventoryCheck(cart.getCartItems()))
             .map(response -> {
                 orderResponse.setOrderStatus(response.getStatus());
                 orderResponse.setInventoryCheckStatus(response.getStatus());
                 orderResponse.setOrderDateTime(LocalDateTime.now());
                 return orderResponse;
             })
             .flatMap(orderRepository::save)
                .switchIfEmpty(Mono.error(new Exception("Order Not Found")));




 }
    private Mono<InventoryResponseDTO> callInventoryCheck(List<CartItem> cartItem){
        System.out.println("Inside inventory");
        List<InventoryRequestDTO> requestDTO = cartItem.stream().map(item -> new InventoryRequestDTO(item.getId(), item.getQuantity())).collect(Collectors.toList());
        return  inventoryClient
                .inventoryCheck(requestDTO);

    }


    public Mono<List<Order>> getOrderByUserId(String userId) {
        return orderRepository.findByUserId(userId)
                .filter(o->o.getOrderDateTime()!=null)
                .collectList().map(list-> {Collections.reverse(list);
                    return list;});

    }

}

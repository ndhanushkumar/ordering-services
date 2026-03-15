package com.dhanush.orderingservices.controller;

import com.dhanush.orderingservices.Entity.Order;
import com.dhanush.orderingservices.modal.OrderRequest;
import com.dhanush.orderingservices.modal.PaymentRequest;
import com.dhanush.orderingservices.modal.Status;
import com.dhanush.orderingservices.service.OrderCancellationService;
import com.dhanush.orderingservices.service.OrderService;
import com.dhanush.orderingservices.service.PaymentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

import java.util.List;

@RestController
@RequestMapping("ordering")
@CrossOrigin
public class OrderController {

    @Autowired
    private OrderService orderService;
    @Autowired
    private PaymentService paymentService;
    @Autowired
    private OrderCancellationService cancellationService;


    @GetMapping("/my-orders")
    public Mono<List<Order>> myOrders(@RequestParam String userId){
        return orderService.getOrderByUserId(userId);

    }
    @PostMapping("/cart-to-order")
    public Mono<Order> proceedToOrder(@RequestBody OrderRequest orderRequest){

        return orderService.proceedToOrder(orderRequest);
    }
    @PostMapping("/submit-payment-2")
    public Mono<Order> submitPayment(@RequestBody PaymentRequest paymentRequest){

        return paymentService.submitPayment(paymentRequest);
    }
    @GetMapping("/cancel-order/{orderId}")
    public Mono<Status> cancelOrder(@PathVariable String orderId){
        try {
            Thread.sleep(5000);
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
        cancellationService.cancelOrder(orderId);
    return Mono.just(Status.SUCCESS);

    }

}

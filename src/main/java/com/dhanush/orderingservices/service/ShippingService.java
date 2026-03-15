package com.dhanush.orderingservices.service;

import com.dhanush.orderingservices.Entity.Order;
import com.dhanush.orderingservices.modal.Status;
import com.dhanush.orderingservices.repository.OrderRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Service;
import reactor.core.Disposable;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.Duration;
import java.time.LocalDateTime;

@Service
public class ShippingService {
    @Autowired
    private OrderRepository orderRepository;

    @Bean
    public Disposable updateShipmentStatus(){
        return Flux.interval(Duration.ofDays(1))
                .flatMap(i -> orderRepository.findByOrderStatus(Status.ORDERED))
                .flatMap(this::shippingImpl)
                .subscribe(System.out::println);


    }

    private Mono<Order> shippingImpl(Order order){
        // 11.30.45 < 11.30.15
        if(order.getOrderDateTime().plusDays(3).isBefore(LocalDateTime.now())){
            order.setOrderStatus(Status.SHIPPED);
            return orderRepository.save(order);
        }
        return Mono.just(order);


    }
}

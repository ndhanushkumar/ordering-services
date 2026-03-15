package com.dhanush.orderingservices.repository;

import com.dhanush.orderingservices.Entity.Order;
import com.dhanush.orderingservices.modal.Status;
import org.springframework.data.mongodb.repository.ReactiveMongoRepository;
import reactor.core.publisher.Flux;

public interface OrderRepository extends ReactiveMongoRepository<Order,String> {

    Flux<Order> findByCartId(String cartId);
    Flux<Order> findByUserId(String userId);

    Flux<Order> findByOrderStatus(Status status);
}

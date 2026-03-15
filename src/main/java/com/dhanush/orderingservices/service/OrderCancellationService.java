package com.dhanush.orderingservices.service;

import com.dhanush.orderingservices.Entity.Order;
import com.dhanush.orderingservices.modal.CartItem;
import com.dhanush.orderingservices.modal.InventoryRequestDTO;
import com.dhanush.orderingservices.modal.Status;
import com.dhanush.orderingservices.repository.OrderRepository;
import com.dhanush.orderingservices.webClient.InventoryClient;
import com.dhanush.orderingservices.webClient.PaymentClient;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Sinks;
import reactor.core.scheduler.Schedulers;

import java.time.Duration;

@Service
public class OrderCancellationService {
    private Sinks.Many<Order> sink;
    private Flux<Order> flux;
    @Autowired
    private InventoryClient inventoryClient;
    @Autowired
    private OrderRepository orderRepository;
    @Autowired
    private PaymentClient paymentClient;


    @PostConstruct
    public void  init(){
        this.sink = Sinks.many().multicast().onBackpressureBuffer();
        this.flux = this.sink.asFlux().publishOn(Schedulers.boundedElastic());
        flux.map(i->Flux.fromIterable(i.getOrderItems()))
                .subscribe(this::voidItems);

    }
    public void cancelOrder(String orderId) {

        orderRepository.findById(orderId)

               .flatMap(order -> {
                   order.setOrderStatus(Status.CANCELLED);
                   order.setPaymentStatus(Status.CANCELLED);
                   return orderRepository.save(order);
               })
                .flux()
                .publishOn(Schedulers.boundedElastic())
                .delayElements(Duration.ofMillis(5000))
                .map(o-> {paymentClient.voidPayment(o.getOrderId());
                        return o;
                     })
                .map(i->Flux.fromIterable(i.getOrderItems()))
                .subscribe(this::voidItems);



    }
    public void cancelOrder(Order order) {
         sink.tryEmitNext(order);
    }

    private void voidItems(Flux<CartItem> items){
            items.filter(item -> item.getStatus()!=null && item.getStatus().equals(Status.SUCCESS))
                    .flatMap(item -> inventoryClient.voidItems(new InventoryRequestDTO(item.getId(), item.getQuantity())))
                    .subscribe();
    }
}

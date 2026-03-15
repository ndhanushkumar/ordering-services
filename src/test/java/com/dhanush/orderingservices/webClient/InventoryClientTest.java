package com.dhanush.orderingservices.webClient;

import com.dhanush.orderingservices.modal.InventoryRequestDTO;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import reactor.core.publisher.Flux;
import reactor.test.StepVerifier;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
@SpringBootTest
class InventoryClientTest {
    @Autowired
    private InventoryClient inventoryClient;
    @Test
    void inventoryCheck() {
        List<InventoryRequestDTO> list=new ArrayList<>();
        list.add(new InventoryRequestDTO(1,1));
        list.add(new InventoryRequestDTO(2,3));


        StepVerifier.create(inventoryClient.inventoryCheck(list).log())
                .expectNextCount(1)
                .verifyComplete();
    }
}
package com.dhanush.orderingservices.webClient;

import lombok.experimental.Accessors;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;
@SpringBootTest
class CartClientTest {
    @Autowired
    private CartClient cartClient;

    @Test
    public void clientTest(){
        this.cartClient.retrieveCart("64b25461461f98217c59dfd2")
                .subscribe(s-> System.out.println(s));
    }

}
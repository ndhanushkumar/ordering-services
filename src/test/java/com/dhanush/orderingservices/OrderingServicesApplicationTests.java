package com.dhanush.orderingservices;

import com.dhanush.orderingservices.repository.OrderRepository;
import com.dhanush.orderingservices.service.OrderService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import reactor.core.Disposable;
import reactor.test.StepVerifier;

@SpringBootTest
class OrderingServicesApplicationTests {
	@Autowired
	private OrderService orderService;
	@Autowired
	private OrderRepository orderRepository;
	@Test
	void contextLoads() {
	}
	@Test
	void test1(){
		StepVerifier.create(orderRepository.deleteAll())
				.verifyComplete();

	}
}

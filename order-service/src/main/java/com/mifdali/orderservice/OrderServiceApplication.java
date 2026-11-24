package com.mifdali.orderservice;

import com.mifdali.orderservice.entities.Order;
import com.mifdali.orderservice.entities.OrderState;
import com.mifdali.orderservice.entities.ProductItem;
import com.mifdali.orderservice.repository.OrderRepository;
import com.mifdali.orderservice.repository.ProductItemRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.Bean;

import java.time.LocalDate;
import java.util.List;
import java.util.Random;
import java.util.UUID;

@SpringBootApplication
@EnableFeignClients
public class OrderServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(OrderServiceApplication.class, args);
    }

    @Bean
    CommandLineRunner commandLineRunner(OrderRepository orderRepository, ProductItemRepository productItemRepository) {
        return args -> {
            // no call to inventory-service here: at startup there is no user, so no token to send
            List<String> productIds = List.of("P01", "P02", "P03");
            Random random = new Random();
            for (int i = 0; i < 5; i++) {
                Order order = orderRepository.save(Order.builder()
                        .id(UUID.randomUUID().toString())
                        .date(LocalDate.now())
                        .state(OrderState.PENDING)
                        .build());
                productIds.forEach(productId -> productItemRepository.save(ProductItem.builder()
                        .productId(productId)
                        .price(1000 + random.nextInt(6000))
                        .quantity(1 + random.nextInt(20))
                        .order(order)
                        .build()));
            }
        };
    }
}

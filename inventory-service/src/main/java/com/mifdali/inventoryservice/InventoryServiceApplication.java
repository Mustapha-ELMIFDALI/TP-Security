package com.mifdali.inventoryservice;

import com.mifdali.inventoryservice.entities.Product;
import com.mifdali.inventoryservice.repository.ProductRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class InventoryServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(InventoryServiceApplication.class, args);
    }

    @Bean
    CommandLineRunner commandLineRunner(ProductRepository productRepository) {
        return args -> {
            // fixed ids: order-service refers to the same ones in its sample data
            productRepository.save(Product.builder().id("P01").name("Computer").price(12000).quantity(34).build());
            productRepository.save(Product.builder().id("P02").name("Printer").price(4000).quantity(10).build());
            productRepository.save(Product.builder().id("P03").name("Smartphone").price(1200).quantity(5).build());
        };
    }
}

package com.mifdali.orderservice.entities;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.mifdali.orderservice.model.Product;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor @Builder
public class ProductItem {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String productId;
    private double price;
    private int quantity;
    @ManyToOne
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY) // avoids the infinite loop order -> items -> order
    private Order order;
    @Transient // filled from inventory-service
    private Product product;
}

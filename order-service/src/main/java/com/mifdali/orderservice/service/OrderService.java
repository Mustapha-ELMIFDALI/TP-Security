package com.mifdali.orderservice.service;

import com.mifdali.orderservice.entities.Order;
import com.mifdali.orderservice.repository.OrderRepository;
import com.mifdali.orderservice.restclients.InventoryRestClient;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class OrderService {
    private final OrderRepository orderRepository;
    private final InventoryRestClient inventoryRestClient;

    public OrderService(OrderRepository orderRepository, InventoryRestClient inventoryRestClient) {
        this.orderRepository = orderRepository;
        this.inventoryRestClient = inventoryRestClient;
    }

    public List<Order> findAllOrders() {
        List<Order> orders = orderRepository.findAll();
        orders.forEach(this::loadProducts);
        return orders;
    }

    public Optional<Order> findOrderById(String id) {
        Optional<Order> order = orderRepository.findById(id);
        order.ifPresent(this::loadProducts);
        return order;
    }

    private void loadProducts(Order order) {
        order.getProductItems().forEach(item ->
                item.setProduct(inventoryRestClient.findProductById(item.getProductId())));
    }
}

package com.example.order.service;

import com.example.order.entity.Order;
import com.example.order.repository.OrderRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Service
public class OrderService {

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private RestClient userServiceClient;

    public Order createOrder(String productName, Integer quantity) {
        String username = SecurityContextHolder.getContext()
            .getAuthentication().getName();

        Map userProfile = userServiceClient.get()
            .uri("/api/users/{username}/profile", username)
            .retrieve()
            .body(Map.class);

        String shippingAddress = (String) userProfile.get("address");

        Order order = new Order();
        order.setUsername(username);
        order.setProductName(productName);
        order.setQuantity(quantity);
        order.setShippingAddress(shippingAddress);
        order.setCreatedAt(LocalDateTime.now());

        return orderRepository.save(order);
    }

    public List<Order> getOrder(){
        return orderRepository.findAll();
    }
}

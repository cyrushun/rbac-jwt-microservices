package com.example.order.controller;

import com.example.order.entity.Order;
import com.example.order.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    @Autowired
    private OrderService orderService;

    @PreAuthorize("hasPermission(null,'order:create')")
    @PostMapping
    public ResponseEntity<Order> createOrder(@RequestBody Map<String, Object> request) {
        String productName = (String) request.get("productName");
        Integer quantity = (Integer) request.get("quantity");

        Order order = orderService.createOrder(productName, quantity);
        return ResponseEntity.ok(order);
    }

    @PreAuthorize("hasPermission(null,'order:read')")
    @GetMapping("/getOrders")
    public ResponseEntity<List<Order>> getOrders() {
        List<Order> order = orderService.getOrder();
        return ResponseEntity.ok(order);
    }
}

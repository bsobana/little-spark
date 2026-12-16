package com.earringboutique.controller;

import com.earringboutique.dto.CheckoutResponse;
import com.earringboutique.service.OrderService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
public class AdminOrderController {
    private final OrderService orderService;

    public AdminOrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @GetMapping("/orders")
    @PreAuthorize("hasRole('ADMIN')")
    public List<CheckoutResponse> getOrders() {
        return orderService.getAllOrders();
    }

    @GetMapping("/orders/{orderNumber}")
    @PreAuthorize("hasRole('ADMIN')")
    public CheckoutResponse getOrder(@PathVariable String orderNumber) {
        return orderService.getOrder(orderNumber);
    }
}

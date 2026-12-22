package com.tdb.prasadam_backend.controller;


import org.springframework.web.bind.annotation.PutMapping;
import com.tdb.prasadam.dto.CreateOrderRequest;
import com.tdb.prasadam.dto.OrderResponse;
import com.tdb.prasadam.service.OrderService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import com.tdb.prasadam.dto.OrderPageResponse;
import com.tdb.prasadam.entity.OrderStatus;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.RequestParam;
import java.time.LocalDate;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public OrderResponse placeOrder(
            @Valid @RequestBody CreateOrderRequest request) {

        return orderService.placeOrder(request);
    }

    @GetMapping("/{id}")
    public OrderResponse getOrderById(
            @PathVariable Long id) {

        return orderService.getOrderById(id);
    }

    @GetMapping
    public ResponseEntity<OrderPageResponse> searchOrders(

            @RequestParam(required = false)
            String phoneNumber,

            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate collectionDate,

            @RequestParam(required = false)
            OrderStatus status,

            @RequestParam(defaultValue = "0")
            int page,

            @RequestParam(defaultValue = "10")
            int size
    ) {

        OrderPageResponse response =
                orderService.searchOrders(
                        phoneNumber,
                        collectionDate,
                        status,
                        page,
                        size
                );

        return ResponseEntity.ok(response);
    }
    @PutMapping("/{orderId}/cancel")
    public ResponseEntity<Void> cancelOrder(
            @PathVariable Long orderId) {

        orderService.cancelOrder(orderId);

        return ResponseEntity.noContent().build();
    }
}

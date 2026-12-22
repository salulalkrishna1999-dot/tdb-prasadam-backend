package com.tdb.prasadam_backend.service;


import com.tdb.prasadam.dto.*;
import com.tdb.prasadam.entity.*;
import com.tdb.prasadam.exception.ResourceNotFoundException;
import com.tdb.prasadam.repository.*;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
public class OrderService {

    private final CustomerOrderRepository orderRepository;
    private final PrasadamItemRepository itemRepository;

    public OrderService(
            CustomerOrderRepository orderRepository,
            PrasadamItemRepository itemRepository) {

        this.orderRepository = orderRepository;
        this.itemRepository = itemRepository;
    }

    @Transactional
    public OrderResponse placeOrder(CreateOrderRequest request) {

        CustomerOrder order = new CustomerOrder();

        order.setDevoteeName(request.devoteeName().trim());
        order.setPhoneNumber(request.phoneNumber());
        order.setCollectionDate(request.collectionDate());
        order.setCollectionCounter(request.collectionCounter().trim());
        order.setStatus(OrderStatus.PLACED);

        BigDecimal total = BigDecimal.ZERO;

        Set<Long> requestedItemIds = new HashSet<>();

        for (OrderItemRequest itemRequest : request.items()) {

            if (!requestedItemIds.add(itemRequest.itemId())) {
                throw new IllegalArgumentException(
                        "Duplicate item ID: " + itemRequest.itemId()
                );
            }

            PrasadamItem item = itemRepository
                    .findById(itemRequest.itemId())
                    .orElseThrow(() ->
                            new ResourceNotFoundException(
                                    "Item not found: " + itemRequest.itemId()
                            )
                    );

            if (!item.isActive()) {
                throw new IllegalArgumentException(
                        "Item is inactive: " + item.getName()
                );
            }

            BigDecimal subtotal = item.getPrice()
                    .multiply(BigDecimal.valueOf(itemRequest.quantity()));

            OrderLine line = new OrderLine();

            line.setPrasadamItem(item);
            line.setItemName(item.getName());
            line.setQuantity(itemRequest.quantity());
            line.setUnitPrice(item.getPrice());
            line.setSubtotal(subtotal);

            order.addItem(line);

            total = total.add(subtotal);
        }

        order.setTotalAmount(total);

        CustomerOrder savedOrder = orderRepository.save(order);

        return convertToResponse(savedOrder);
    }

    @Transactional(readOnly = true)
    public OrderResponse getOrderById(Long id) {

        CustomerOrder order = orderRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Order not found: " + id)
                );

        return convertToResponse(order);
    }

    private OrderResponse convertToResponse(CustomerOrder order) {

        List<OrderItemResponse> items = order.getItems()
                .stream()
                .map(item -> new OrderItemResponse(
                        item.getPrasadamItem().getId(),
                        item.getItemName(),
                        item.getQuantity(),
                        item.getUnitPrice(),
                        item.getSubtotal()
                ))
                .toList();

        return new OrderResponse(
                order.getId(),
                order.getDevoteeName(),
                order.getPhoneNumber(),
                order.getCollectionDate(),
                order.getCollectionCounter(),
                order.getStatus().name(),
                order.getTotalAmount(),
                items
        );
    }
}

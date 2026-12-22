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

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import java.time.LocalDate;
import com.tdb.prasadam.dto.OrderPageResponse;

@Service
public class OrderService {

    private final CustomerOrderRepository orderRepository;
    private final PrasadamItemRepository itemRepository;
    private final DailyLimitService dailyLimitService;
    public OrderService(
            CustomerOrderRepository orderRepository,
            PrasadamItemRepository itemRepository) {

        this.orderRepository = orderRepository;
        this.itemRepository = itemRepository;
    }

    public OrderService(
            CustomerOrderRepository orderRepository,
            PrasadamItemRepository itemRepository,
            DailyLimitService dailyLimitService) {

        this.orderRepository = orderRepository;
        this.itemRepository = itemRepository;
        this.dailyLimitService = dailyLimitService;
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

            PrasadamItem item = dailyLimitService.reserveQuantity(
                    itemRequest.itemId(),
                    request.collectionDate(),
                    itemRequest.quantity()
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


    public OrderPageResponse searchOrders(
            String phoneNumber,
            LocalDate collectionDate,
            OrderStatus status,
            int page,
            int size) {

        if (page < 0) {
            throw new IllegalArgumentException(
                    "Page number cannot be negative"
            );
        }

        if (size < 1 || size > 100) {
            throw new IllegalArgumentException(
                    "Page size must be between 1 and 100"
            );
        }

        // ID ASC provides a stable ordering.
        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by(Sort.Direction.ASC, "id")
        );

        Page<CustomerOrder> orderPage =
                orderRepository.searchOrders(
                        phoneNumber,
                        collectionDate,
                        status,
                        pageable
                );

        List<OrderResponse> orders = orderPage.getContent()
                .stream()
                .map(this::toOrderResponse)
                .toList();

        return new OrderPageResponse(
                orders,
                orderPage.getNumber(),
                orderPage.getSize(),
                orderPage.getTotalElements(),
                orderPage.getTotalPages(),
                orderPage.isFirst(),
                orderPage.isLast()
        );
    }

    @Transactional
    public void cancelOrder(Long orderId) {

        CustomerOrder order = orderRepository.findByIdForUpdate(orderId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Order not found: " + orderId
                        )
                );

        if (order.getStatus() == OrderStatus.CANCELLED) {
            throw new IllegalArgumentException(
                    "Order is already cancelled"
            );
        }

        if (order.getStatus() != OrderStatus.PLACED) {
            throw new IllegalArgumentException(
                    "Only placed orders can be cancelled"
            );
        }

        // Release every reserved item quantity.
        for (OrderLine line : order.getItems()) {

            Long itemId = line.getPrasadamItem().getId();

            DailyLimitUsage usage = usageRepository
                    .findByItemIdAndCollectionDateForUpdate(
                            itemId,
                            order.getCollectionDate()
                    )
                    .orElse(null);

            if (usage != null) {

                int updatedQuantity =
                        usage.getReservedQuantity() - line.getQuantity();

                if (updatedQuantity < 0) {
                    throw new IllegalStateException(
                            "Reserved quantity cannot become negative"
                    );
                }

                usage.setReservedQuantity(updatedQuantity);
            }
        }

        order.setStatus(OrderStatus.CANCELLED);

        orderRepository.save(order);
    }

}

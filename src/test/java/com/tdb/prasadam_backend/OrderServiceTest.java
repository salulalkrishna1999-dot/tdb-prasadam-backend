package com.tdb.prasadam_backend;

import com.tdb.prasadam.dto.*;
import com.tdb.prasadam.entity.PrasadamItem;
import com.tdb.prasadam.repository.PrasadamItemRepository;
import com.tdb.prasadam.service.OrderService;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
class OrderServiceTest {

    @Autowired
    private OrderService orderService;

    @Autowired
    private PrasadamItemRepository itemRepository;

    @Test
    void shouldCalculateCorrectOrderTotal() {

        PrasadamItem aravana = new PrasadamItem();
        aravana.setName("Aravana");
        aravana.setPrice(new BigDecimal("100"));
        aravana.setActive(true);

        itemRepository.save(aravana);

        PrasadamItem appam = new PrasadamItem();
        appam.setName("Appam");
        appam.setPrice(new BigDecimal("50"));
        appam.setActive(true);

        itemRepository.save(appam);

        CreateOrderRequest request = new CreateOrderRequest(
                "Anu",
                "9876543210",
                LocalDate.of(2026, 12, 25),
                "Pamba",
                List.of(
                        new OrderItemRequest(aravana.getId(), 2),
                        new OrderItemRequest(appam.getId(), 1)
                )
        );

        OrderResponse response = orderService.placeOrder(request);

        assertEquals(
                new BigDecimal("250.00"),
                response.totalAmount()
        );

        assertEquals(2, response.items().size());
    }
}

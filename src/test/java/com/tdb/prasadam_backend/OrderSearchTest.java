package com.tdb.prasadam_backend;


package com.tdb.prasadam;

import com.tdb.prasadam.entity.CustomerOrder;
import com.tdb.prasadam.entity.OrderStatus;
import com.tdb.prasadam.repository.CustomerOrderRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
class OrderSearchTest {

    @Autowired
    private CustomerOrderRepository orderRepository;

    @Test
    void shouldReturnOnlyOrdersForRequestedPhoneNumber() {

        CustomerOrder first = createOrder("9876543210");
        CustomerOrder second = createOrder("9123456780");

        orderRepository.save(first);
        orderRepository.save(second);

        var result = orderRepository.searchOrders(
                "9876543210",
                null,
                null,
                org.springframework.data.domain.PageRequest.of(
                        0, 10,
                        org.springframework.data.domain.Sort
                                .by("id").ascending()
                )
        );

        assertEquals(1, result.getTotalElements());
        assertEquals(
                "9876543210",
                result.getContent().get(0).getPhoneNumber()
        );
    }

    private CustomerOrder createOrder(String phone) {
        CustomerOrder order = new CustomerOrder();

        order.setDevoteeName("Test Devotee");
        order.setPhoneNumber(phone);
        order.setCollectionDate(LocalDate.of(2026, 12, 25));
        order.setCollectionCounter("Pamba");
        order.setTotalAmount(new BigDecimal("100.00"));
        order.setStatus(OrderStatus.PLACED);

        return order;
    }
}


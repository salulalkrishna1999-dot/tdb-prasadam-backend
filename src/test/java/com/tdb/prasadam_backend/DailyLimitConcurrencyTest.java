package com.tdb.prasadam_backend;


import com.tdb.prasadam.entity.PrasadamItem;
import com.tdb.prasadam.repository.PrasadamItemRepository;
import com.tdb.prasadam.service.DailyLimitService;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest
class DailyLimitConcurrencyTest {

    @Autowired
    private PrasadamItemRepository itemRepository;

    @Autowired
    private DailyLimitService dailyLimitService;

    @Test
    void exactlyFiveOfTwentyConcurrentReservationsShouldSucceed()
            throws Exception {

        PrasadamItem item = new PrasadamItem();
        item.setName("Test Aravana");
        item.setPrice(new java.math.BigDecimal("100.00"));
        item.setActive(true);
        item.setDailyLimit(5);

        item = itemRepository.saveAndFlush(item);

        Long itemId = item.getId();
        LocalDate date = LocalDate.of(2026, 12, 25);

        int numberOfRequests = 20;

        ExecutorService executor =
                Executors.newFixedThreadPool(numberOfRequests);

        CountDownLatch ready =
                new CountDownLatch(numberOfRequests);

        CountDownLatch start =
                new CountDownLatch(1);

        List<Future<Boolean>> futures = new ArrayList<>();

        try {
            for (int i = 0; i < numberOfRequests; i++) {

                futures.add(executor.submit(() -> {
                    ready.countDown();
                    start.await();

                    try {
                        dailyLimitService.reserveQuantity(
                                itemId, date, 1
                        );
                        return true;
                    } catch (IllegalArgumentException ex) {
                        return false;
                    }
                }));
            }

            ready.await();
            start.countDown();

            int successCount = 0;

            for (Future<Boolean> future : futures) {
                if (future.get()) {
                    successCount++;
                }
            }

            assertEquals(5, successCount);

        } finally {
            executor.shutdownNow();
        }
    }
}

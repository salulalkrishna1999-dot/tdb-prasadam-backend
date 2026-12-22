package com.tdb.prasadam_backend.service;


import com.tdb.prasadam.entity.DailyLimitUsage;
import com.tdb.prasadam.entity.PrasadamItem;
import com.tdb.prasadam.exception.ResourceNotFoundException;
import com.tdb.prasadam.repository.DailyLimitUsageRepository;
import com.tdb.prasadam.repository.PrasadamItemRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

@Service
public class DailyLimitService {

    private final PrasadamItemRepository itemRepository;
    private final DailyLimitUsageRepository usageRepository;

    public DailyLimitService(
            PrasadamItemRepository itemRepository,
            DailyLimitUsageRepository usageRepository) {
        this.itemRepository = itemRepository;
        this.usageRepository = usageRepository;
    }

    @Transactional
    public PrasadamItem reserveQuantity(
            Long itemId,
            LocalDate collectionDate,
            int requestedQuantity) {

        // Lock the item row until the surrounding transaction completes.
        PrasadamItem item = itemRepository.findByIdForUpdate(itemId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Prasadam item not found: " + itemId
                        )
                );

        // Null means this item has no daily limit.
        if (item.getDailyLimit() == null) {
            return item;
        }

        DailyLimitUsage usage = usageRepository
                .findByItemIdAndCollectionDate(itemId, collectionDate)
                .orElseGet(() -> {
                    DailyLimitUsage newUsage = new DailyLimitUsage();
                    newUsage.setItem(item);
                    newUsage.setCollectionDate(collectionDate);
                    newUsage.setReservedQuantity(0);
                    return newUsage;
                });

        int alreadyReserved = usage.getReservedQuantity();

        if (alreadyReserved + requestedQuantity > item.getDailyLimit()) {
            throw new IllegalArgumentException(
                    "Daily limit exceeded for item: " + item.getName()
            );
        }

        usage.setReservedQuantity(
                alreadyReserved + requestedQuantity
        );

        usageRepository.save(usage);

        return item;
    }
}


package com.tdb.prasadam_backend.service;


import com.tdb.prasadam.dto.CreateItemRequest;
import com.tdb.prasadam.entity.PrasadamItem;
import com.tdb.prasadam.repository.PrasadamItemRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.tdb.prasadam.exception.ResourceNotFoundException;

import java.util.List;

@Service
public class ItemService {

    private final PrasadamItemRepository itemRepository;

    public ItemService(PrasadamItemRepository itemRepository) {
        this.itemRepository = itemRepository;
    }

    public PrasadamItem createItem(CreateItemRequest request) {

        if (itemRepository.existsByNameIgnoreCase(request.name().trim())) {
            throw new IllegalArgumentException("Item name already exists");
        }

        PrasadamItem item = new PrasadamItem();

        item.setName(request.name().trim());
        item.setPrice(request.price());
        item.setActive(
                request.active() == null || request.active()
        );

        return itemRepository.save(item);
    }

    public List<PrasadamItem> getAllItems() {
        return itemRepository.findAll();
    }

    @Transactional
    public PrasadamItem updateItem(Long id, CreateItemRequest request) {

        PrasadamItem item = itemRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Item not found: " + id)
                );

        if (!item.getName().equalsIgnoreCase(request.name().trim())
                && itemRepository.existsByNameIgnoreCase(request.name().trim())) {
            throw new IllegalArgumentException("Item name already exists");
        }

        item.setName(request.name().trim());
        item.setPrice(request.price());

        if (request.active() != null) {
            item.setActive(request.active());
        }

        return item;
    }
}

package com.tdb.prasadam_backend.controller;


import com.tdb.prasadam.dto.CreateItemRequest;
import com.tdb.prasadam.entity.PrasadamItem;
import com.tdb.prasadam.service.ItemService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/items")
public class ItemController {

    private final ItemService itemService;

    public ItemController(ItemService itemService) {
        this.itemService = itemService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PrasadamItem createItem(
            @Valid @RequestBody CreateItemRequest request) {

        return itemService.createItem(request);
    }

    @GetMapping
    public List<PrasadamItem> getAllItems() {
        return itemService.getAllItems();
    }

    @PutMapping("/{id}")
    public PrasadamItem updateItem(
            @PathVariable Long id,
            @Valid @RequestBody CreateItemRequest request) {

        return itemService.updateItem(id, request);
    }
}

package com.inventory.tracker.inf;

import com.inventory.tracker.dtos.InventoryItemDto;

import java.util.List;

public interface InventoryService {

    List<InventoryItemDto> findAll();

    InventoryItemDto findById(Long id);

    InventoryItemDto save(InventoryItemDto dto);

    InventoryItemDto update(Long id, InventoryItemDto dto);

    void delete(Long id);

    List<InventoryItemDto> search(String productName, String category, boolean lowStockOnly);

    List<String> findAllCategories();

    long countAll();

    long countLowStock();

    long countOutOfStock();
}

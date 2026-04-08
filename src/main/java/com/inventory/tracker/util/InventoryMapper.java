package com.inventory.tracker.util;

import com.inventory.tracker.dtos.InventoryItemDto;
import com.inventory.tracker.entities.InventoryItem;

public final class InventoryMapper {

    private InventoryMapper() {
    }

    public static InventoryItemDto toDto(InventoryItem entity) {
        if (entity == null) {
            return null;
        }
        return new InventoryItemDto(
                entity.getId(),
                entity.getProductName(),
                entity.getSku(),
                entity.getCategory(),
                entity.getQuantityInStock(),
                entity.getReorderLevel(),
                entity.getUnitPrice(),
                entity.getStatus()
        );
    }

    public static InventoryItem toEntity(InventoryItemDto dto) {
        if (dto == null) {
            return null;
        }
        InventoryItem entity = new InventoryItem();
        entity.setId(dto.getId());
        entity.setProductName(dto.getProductName());
        entity.setSku(dto.getSku());
        entity.setCategory(dto.getCategory());
        entity.setQuantityInStock(dto.getQuantityInStock());
        entity.setReorderLevel(dto.getReorderLevel());
        entity.setUnitPrice(dto.getUnitPrice());
        entity.setStatus(dto.getStatus());
        return entity;
    }

    public static void updateEntity(InventoryItem entity, InventoryItemDto dto) {
        entity.setProductName(dto.getProductName());
        entity.setSku(dto.getSku());
        entity.setCategory(dto.getCategory());
        entity.setQuantityInStock(dto.getQuantityInStock());
        entity.setReorderLevel(dto.getReorderLevel());
        entity.setUnitPrice(dto.getUnitPrice());
        entity.setStatus(dto.getStatus());
    }
}

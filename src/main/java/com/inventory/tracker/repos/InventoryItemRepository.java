package com.inventory.tracker.repos;

import com.inventory.tracker.entities.InventoryItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface InventoryItemRepository extends JpaRepository<InventoryItem, Long> {

    List<InventoryItem> findByProductNameContainingIgnoreCase(String productName);

    List<InventoryItem> findByCategory(String category);

    List<InventoryItem> findByQuantityInStockLessThanEqual(int threshold);

    boolean existsBySku(String sku);

    boolean existsBySkuAndIdNot(String sku, Long id);
}

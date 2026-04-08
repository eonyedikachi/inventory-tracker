package com.inventory.tracker.services;

import com.inventory.tracker.dtos.InventoryItemDto;
import com.inventory.tracker.entities.InventoryItem;
import com.inventory.tracker.inf.InventoryService;
import com.inventory.tracker.repos.InventoryItemRepository;
import com.inventory.tracker.util.InventoryMapper;
import com.inventory.tracker.util.StatusUtil;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class InventoryServiceImpl implements InventoryService {

    private final InventoryItemRepository repository;

    public InventoryServiceImpl(InventoryItemRepository repository) {
        this.repository = repository;
    }

    @Override
    public List<InventoryItemDto> findAll() {
        return repository.findAll().stream()
                .map(InventoryMapper::toDto)
                .collect(Collectors.toList());
    }

    @Override
    public InventoryItemDto findById(Long id) {
        return repository.findById(id)
                .map(InventoryMapper::toDto)
                .orElse(null);
    }

    @Override
    public InventoryItemDto save(InventoryItemDto dto) {
        dto.setStatus(StatusUtil.computeStatus(dto.getQuantityInStock(), dto.getReorderLevel()));
        InventoryItem entity = InventoryMapper.toEntity(dto);
        entity.setId(null);
        InventoryItem saved = repository.save(entity);
        return InventoryMapper.toDto(saved);
    }

    @Override
    public InventoryItemDto update(Long id, InventoryItemDto dto) {
        InventoryItem existing = repository.findById(id).orElse(null);
        if (existing == null) {
            return null;
        }
        dto.setStatus(StatusUtil.computeStatus(dto.getQuantityInStock(), dto.getReorderLevel()));
        InventoryMapper.updateEntity(existing, dto);
        InventoryItem saved = repository.save(existing);
        return InventoryMapper.toDto(saved);
    }

    @Override
    public void delete(Long id) {
        repository.deleteById(id);
    }

    @Override
    public List<InventoryItemDto> search(String productName, String category, boolean lowStockOnly) {
        List<InventoryItem> items = repository.findAll();

        return items.stream()
                .filter(item -> {
                    boolean matches = true;
                    if (productName != null && !productName.isBlank()) {
                        matches = item.getProductName().toLowerCase()
                                .contains(productName.toLowerCase());
                    }
                    if (matches && category != null && !category.isBlank()) {
                        matches = item.getCategory().equalsIgnoreCase(category);
                    }
                    if (matches && lowStockOnly) {
                        matches = item.getQuantityInStock() <= item.getReorderLevel();
                    }
                    return matches;
                })
                .map(InventoryMapper::toDto)
                .collect(Collectors.toList());
    }

    @Override
    public List<String> findAllCategories() {
        return repository.findAll().stream()
                .map(InventoryItem::getCategory)
                .distinct()
                .sorted()
                .collect(Collectors.toList());
    }

    @Override
    public long countAll() {
        return repository.count();
    }

    @Override
    public long countLowStock() {
        return repository.findAll().stream()
                .filter(item -> item.getQuantityInStock() > 0
                        && item.getQuantityInStock() <= item.getReorderLevel())
                .count();
    }

    @Override
    public long countOutOfStock() {
        return repository.findAll().stream()
                .filter(item -> item.getQuantityInStock() == 0)
                .count();
    }
}

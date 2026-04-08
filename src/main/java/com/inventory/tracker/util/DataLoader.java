package com.inventory.tracker.util;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.inventory.tracker.entities.InventoryItem;
import com.inventory.tracker.repos.InventoryItemRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import java.io.InputStream;
import java.util.List;

@Component
public class DataLoader implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataLoader.class);

    private final InventoryItemRepository repository;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public DataLoader(InventoryItemRepository repository) {
        this.repository = repository;
    }

    @Override
    public void run(String... args) throws Exception {
        if (repository.count() > 0) {
            log.info("Inventory data already exists, skipping seed.");
            return;
        }

        try (InputStream is = new ClassPathResource("data/items.json").getInputStream()) {
            List<InventoryItem> items = objectMapper.readValue(is, new TypeReference<>() {});
            for (InventoryItem item : items) {
                item.setStatus(StatusUtil.computeStatus(item.getQuantityInStock(), item.getReorderLevel()));
            }
            repository.saveAll(items);
            log.info("Loaded {} seed inventory items.", items.size());
        } catch (Exception e) {
            log.error("Failed to load seed data: {}", e.getMessage(), e);
        }
    }
}

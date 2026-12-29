
package com.coldchain360.service;

import com.coldchain360.entity.Inventory;
import com.coldchain360.repository.InventoryRepository;

import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class InventoryService {

    private final InventoryRepository inventoryRepository;

    public InventoryService(InventoryRepository inventoryRepository) {
        this.inventoryRepository = inventoryRepository;
    }

    // Get all inventory records
    public List<Inventory> getAllInventory() {
        return inventoryRepository.findAll();
    }

    // Get inventory by ID
    public Optional<Inventory> getInventoryById(Long id) {
        return inventoryRepository.findById(id);
    }

    // Get inventory by warehouse
    public List<Inventory> getInventoryByWarehouse(Long warehouseId) {
        return inventoryRepository.findByWarehouseId(warehouseId);
    }

    // Get inventory by batch
    public List<Inventory> getInventoryByBatch(Long batchId) {
        return inventoryRepository.findByBatchId(batchId);
    }

    // Get inventory by warehouse and batch
    public List<Inventory> getInventoryByWarehouseAndBatch(
            Long warehouseId, Long batchId) {

        return inventoryRepository
                .findByWarehouseIdAndBatchId(warehouseId, batchId);
    }

    // Save inventory
    public Inventory saveInventory(Inventory inventory) {
        return inventoryRepository.save(inventory);
    }

    // Delete inventory
    public void deleteInventory(Long id) {
        inventoryRepository.deleteById(id);
    }
}

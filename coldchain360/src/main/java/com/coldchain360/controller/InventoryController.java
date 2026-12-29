
package com.coldchain360.controller;

import com.coldchain360.entity.Inventory;
import com.coldchain360.service.InventoryService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/inventory")
@CrossOrigin(origins = "${app.cors.allowed-origins:http://localhost:5173}")
public class InventoryController {

    private final InventoryService inventoryService;

    public InventoryController(InventoryService inventoryService) {
        this.inventoryService = inventoryService;
    }

    // GET: Get all inventory
    @GetMapping
    public List<Inventory> getAllInventory() {
        return inventoryService.getAllInventory();
    }

    // GET: Get inventory by ID
    @GetMapping("/{id}")
    public ResponseEntity<Inventory> getInventoryById(@PathVariable Long id) {
        return inventoryService.getInventoryById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // GET: Get inventory by warehouse
    @GetMapping("/warehouse/{warehouseId}")
    public List<Inventory> getInventoryByWarehouse(
            @PathVariable Long warehouseId) {
        return inventoryService.getInventoryByWarehouse(warehouseId);
    }

    // GET: Get inventory by batch
    @GetMapping("/batch/{batchId}")
    public List<Inventory> getInventoryByBatch(@PathVariable Long batchId) {
        return inventoryService.getInventoryByBatch(batchId);
    }

    // GET: Get inventory by warehouse and batch
    @GetMapping("/warehouse/{warehouseId}/batch/{batchId}")
    public List<Inventory> getInventoryByWarehouseAndBatch(
            @PathVariable Long warehouseId,
            @PathVariable Long batchId) {

        return inventoryService.getInventoryByWarehouseAndBatch(
                warehouseId, batchId);
    }

    // POST: Add inventory
    @PostMapping
    public ResponseEntity<Inventory> saveInventory(
            @RequestBody Inventory inventory) {

        Inventory savedInventory = inventoryService.saveInventory(inventory);
        return ResponseEntity.ok(savedInventory);
    }

    // DELETE: Delete inventory
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteInventory(@PathVariable Long id) {
        inventoryService.deleteInventory(id);
        return ResponseEntity.noContent().build();
    }
}

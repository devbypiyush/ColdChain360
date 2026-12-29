
package com.coldchain360.controller;

import com.coldchain360.entity.Warehouse;
import com.coldchain360.service.WarehouseService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/warehouses")
@CrossOrigin(origins = "${app.cors.allowed-origins:http://localhost:5173}")
public class WarehouseController {

    private final WarehouseService warehouseService;

    public WarehouseController(WarehouseService warehouseService) {
        this.warehouseService = warehouseService;
    }

    // GET: Get all warehouses
    @GetMapping
    public List<Warehouse> getAllWarehouses() {
        return warehouseService.getAllWarehouses();
    }

    // GET: Get warehouse by ID
    @GetMapping("/{id}")
    public ResponseEntity<Warehouse> getWarehouseById(@PathVariable Long id) {
        return warehouseService.getWarehouseById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // GET: Get active warehouses
    @GetMapping("/active")
    public List<Warehouse> getActiveWarehouses() {
        return warehouseService.getActiveWarehouses();
    }

    // POST: Add warehouse
    @PostMapping
    public ResponseEntity<Warehouse> saveWarehouse(@RequestBody Warehouse warehouse) {
        Warehouse savedWarehouse = warehouseService.saveWarehouse(warehouse);
        return ResponseEntity.ok(savedWarehouse);
    }

    // DELETE: Delete warehouse
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteWarehouse(@PathVariable Long id) {
        warehouseService.deleteWarehouse(id);
        return ResponseEntity.noContent().build();
    }

    // GET: Search warehouse by name
    @GetMapping("/search")
    public List<Warehouse> searchWarehouses(@RequestParam String name) {
        return warehouseService.searchWarehouses(name);
    }
}

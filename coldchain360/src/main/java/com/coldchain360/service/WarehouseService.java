
package com.coldchain360.service;

import com.coldchain360.entity.Warehouse;
import com.coldchain360.repository.WarehouseRepository;

import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class WarehouseService {

    private final WarehouseRepository warehouseRepository;

    public WarehouseService(WarehouseRepository warehouseRepository) {
        this.warehouseRepository = warehouseRepository;
    }

    // Get all warehouses
    public List<Warehouse> getAllWarehouses() {
        return warehouseRepository.findAll();
    }

    // Get warehouse by ID
    public Optional<Warehouse> getWarehouseById(Long id) {
        return warehouseRepository.findById(id);
    }

    // Get active warehouses
    public List<Warehouse> getActiveWarehouses() {
        return warehouseRepository.findByActiveTrue();
    }

    // Save warehouse
    public Warehouse saveWarehouse(Warehouse warehouse) {
        return warehouseRepository.save(warehouse);
    }

    // Delete warehouse
    public void deleteWarehouse(Long id) {
        warehouseRepository.deleteById(id);
    }

    // Search warehouse by name
    public List<Warehouse> searchWarehouses(String name) {
        return warehouseRepository.findByWarehouseNameContainingIgnoreCase(name);
    }
}

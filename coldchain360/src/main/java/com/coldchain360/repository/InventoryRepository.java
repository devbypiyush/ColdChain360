
package com.coldchain360.repository;

import com.coldchain360.entity.Inventory;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface InventoryRepository extends JpaRepository<Inventory, Long> {

    List<Inventory> findByWarehouseId(Long warehouseId);

    List<Inventory> findByBatchId(Long batchId);

    List<Inventory> findByWarehouseIdAndBatchId(
        Long warehouseId,
        Long batchId
    );
}


package com.coldchain360.repository;

import com.coldchain360.entity.Warehouse;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface WarehouseRepository extends JpaRepository<Warehouse, Long> {

    List<Warehouse> findByActiveTrue();

    List<Warehouse> findByWarehouseNameContainingIgnoreCase(String name);
}

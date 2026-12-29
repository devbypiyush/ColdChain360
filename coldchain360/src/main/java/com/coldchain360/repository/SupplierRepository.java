
package com.coldchain360.repository;

import com.coldchain360.entity.Supplier;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface SupplierRepository extends JpaRepository<Supplier, Long> {

    List<Supplier> findByActiveTrue();

    List<Supplier> findBySupplierNameContainingIgnoreCase(String name);
}

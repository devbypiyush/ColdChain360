
package com.coldchain360.repository;

import com.coldchain360.entity.Batch;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface BatchRepository extends JpaRepository<Batch, Long> {

    Optional<Batch> findByBatchNumber(String batchNumber);

    List<Batch> findByStatus(String status);

    boolean existsByBatchNumber(String batchNumber);
}

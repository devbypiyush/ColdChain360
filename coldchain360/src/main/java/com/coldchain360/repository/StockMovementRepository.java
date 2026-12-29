package com.coldchain360.repository;
import com.coldchain360.entity.StockMovement; import org.springframework.data.jpa.repository.JpaRepository; import java.util.List;
public interface StockMovementRepository extends JpaRepository<StockMovement,Long>{ List<StockMovement> findTop100ByOrderByCreatedAtDesc(); }

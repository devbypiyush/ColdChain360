package com.coldchain360.repository;
import com.coldchain360.entity.TemperatureReading; import org.springframework.data.jpa.repository.JpaRepository; import java.util.List;
public interface TemperatureReadingRepository extends JpaRepository<TemperatureReading,Long>{ List<TemperatureReading> findTop100ByOrderByRecordedAtDesc(); List<TemperatureReading> findByWithinRangeFalseOrderByRecordedAtDesc(); }

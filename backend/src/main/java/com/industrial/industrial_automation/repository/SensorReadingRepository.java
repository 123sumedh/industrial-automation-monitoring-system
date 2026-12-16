
package com.industrial.industrial_automation.repository;

import com.industrial.industrial_automation.entity.SensorReading;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface SensorReadingRepository
        extends JpaRepository<SensorReading, Long> {

    // Retrieve sensor readings within a date/time range
    List<SensorReading> findByTimestampBetweenOrderByTimestampAsc(
            LocalDateTime start,
            LocalDateTime end
    );

}

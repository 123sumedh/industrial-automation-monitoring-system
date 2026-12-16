
package com.industrial.industrial_automation.repository;

import com.industrial.industrial_automation.entity.Alarm;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface AlarmRepository extends JpaRepository<Alarm, Long> {

    // Find all active alarms
    List<Alarm> findByActiveTrue();

    // Find active alarm by its type
    Optional<Alarm> findByAlarmTypeAndActiveTrue(String alarmType);

}

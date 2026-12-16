
package com.industrial.industrial_automation.repository;

import com.industrial.industrial_automation.entity.Machine;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface MachineRepository extends JpaRepository<Machine, Long> {

    // Find machine using its unique machine code
    Optional<Machine> findByMachineCode(String machineCode);

    // Check whether machine code already exists
    boolean existsByMachineCode(String machineCode);
}

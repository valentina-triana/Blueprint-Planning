package com.example.demo.repository;

import com.example.demo.model.PlanningCycle;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface PlanningCycleRepository extends JpaRepository<PlanningCycle, Long> {
    Optional<PlanningCycle> findByIsActive(Boolean isActive);
}

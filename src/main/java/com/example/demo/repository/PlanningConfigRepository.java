package com.example.demo.repository;

import com.example.demo.model.PlanningConfig;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface PlanningConfigRepository extends JpaRepository<PlanningConfig, Long> {
    Optional<PlanningConfig> findByConfigKey(String configKey);
}

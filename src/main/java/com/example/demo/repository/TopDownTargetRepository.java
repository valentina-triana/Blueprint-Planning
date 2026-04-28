package com.example.demo.repository;

import com.example.demo.model.TopDownTarget;
import com.example.demo.model.Country;
import com.example.demo.model.Vertical;
import com.example.demo.model.PlanningCycle;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface TopDownTargetRepository extends JpaRepository<TopDownTarget, Long> {
    
    // Find all targets for a planning cycle
    List<TopDownTarget> findByPlanningCycle(PlanningCycle planningCycle);
    
    // Find targets for a specific country in a planning cycle
    List<TopDownTarget> findByCountryAndPlanningCycle(Country country, PlanningCycle planningCycle);
    
    // Find target for a specific country, vertical, month, and cycle
    Optional<TopDownTarget> findByCountryAndVerticalAndMonthYearAndPlanningCycle(
        Country country, 
        Vertical vertical, 
        String monthYear, 
        PlanningCycle planningCycle
    );
    
    // Find all targets for a country and vertical across all cycles
    List<TopDownTarget> findByCountryAndVertical(Country country, Vertical vertical);
}

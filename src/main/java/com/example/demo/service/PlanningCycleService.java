package com.example.demo.service;

import com.example.demo.model.PlanningCycle;
import com.example.demo.repository.PlanningCycleRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

@Service
public class PlanningCycleService {

    @Autowired
    private PlanningCycleRepository planningCycleRepository;

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM");

    /**
     * Get the currently active planning cycle
     */
    public PlanningCycle getActiveCycle() {
        return planningCycleRepository.findByIsActive(true)
            .orElseGet(this::createDefaultCycle);
    }

    /**
     * Get list of months in the active planning cycle
     */
    public List<String> getPlanningMonths() {
        PlanningCycle cycle = getActiveCycle();
        return generateMonthList(cycle.getStartMonth(), cycle.getMonthCount());
    }

    /**
     * Create a new planning cycle and set it as active
     */
    @Transactional
    public PlanningCycle createAndActivateCycle(String cycleName, String startMonth, Integer monthCount) {
        // Deactivate current active cycle
        planningCycleRepository.findByIsActive(true).ifPresent(cycle -> {
            cycle.setIsActive(false);
            planningCycleRepository.save(cycle);
        });

        // Calculate end month
        YearMonth start = YearMonth.parse(startMonth, FORMATTER);
        YearMonth end = start.plusMonths(monthCount - 1);

        // Create new cycle
        PlanningCycle newCycle = new PlanningCycle();
        newCycle.setCycleName(cycleName);
        newCycle.setStartMonth(startMonth);
        newCycle.setEndMonth(end.format(FORMATTER));
        newCycle.setMonthCount(monthCount);
        newCycle.setIsActive(true);

        return planningCycleRepository.save(newCycle);
    }

    /**
     * Get all planning cycles (for historical view)
     */
    public List<PlanningCycle> getAllCycles() {
        return planningCycleRepository.findAll();
    }

    /**
     * Set a specific cycle as active
     */
    @Transactional
    public PlanningCycle setActiveCycle(Long cycleId) {
        // Deactivate all
        planningCycleRepository.findAll().forEach(cycle -> {
            cycle.setIsActive(false);
            planningCycleRepository.save(cycle);
        });

        // Activate the selected one
        PlanningCycle cycle = planningCycleRepository.findById(cycleId)
            .orElseThrow(() -> new RuntimeException("Cycle not found"));
        cycle.setIsActive(true);
        return planningCycleRepository.save(cycle);
    }

    /**
     * Create default cycle if none exists
     */
    private PlanningCycle createDefaultCycle() {
        PlanningCycle defaultCycle = new PlanningCycle();
        defaultCycle.setCycleName("Q2 2025");
        defaultCycle.setStartMonth("2025-04");
        defaultCycle.setEndMonth("2025-06");
        defaultCycle.setMonthCount(3);
        defaultCycle.setIsActive(true);
        return planningCycleRepository.save(defaultCycle);
    }

    /**
     * Generate list of months from start month + count
     */
    private List<String> generateMonthList(String startMonth, int count) {
        List<String> months = new ArrayList<>();
        YearMonth current = YearMonth.parse(startMonth, FORMATTER);

        for (int i = 0; i < count; i++) {
            months.add(current.format(FORMATTER));
            current = current.plusMonths(1);
        }

        return months;
    }
}

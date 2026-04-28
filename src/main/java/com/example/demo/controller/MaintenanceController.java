package com.example.demo.controller;

import com.example.demo.model.Initiative;
import com.example.demo.repository.InitiativeRepository;
import com.example.demo.service.CalculationEngineService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
public class MaintenanceController {

    private final InitiativeRepository      initiativeRepository;
    private final CalculationEngineService  calculationEngineService;

    public MaintenanceController(InitiativeRepository initiativeRepository,
                                 CalculationEngineService calculationEngineService) {
        this.initiativeRepository     = initiativeRepository;
        this.calculationEngineService = calculationEngineService;
    }

    /**
     * Re-runs the calculation engine over every initiative in the database.
     * Use this after fixing data or updating cannibalization rules without restarting.
     */
    @PostMapping("/recalculate")
    public Map<String, Object> recalculateAll() {
        List<Initiative> initiatives = initiativeRepository.findAll();

        int success = 0;
        int failed  = 0;

        for (Initiative initiative : initiatives) {
            try {
                calculationEngineService.recalculate(initiative.getId());
                success++;
            } catch (Exception e) {
                failed++;
            }
        }

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("total",   initiatives.size());
        result.put("success", success);
        result.put("failed",  failed);
        return result;
    }
}

package com.example.demo.controller;

import com.example.demo.model.PlanningCycle;
import com.example.demo.service.PlanningCycleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/planning-cycle")
@CrossOrigin(origins = "*")
public class PlanningCycleController {

    @Autowired
    private PlanningCycleService planningCycleService;

    @GetMapping("/active")
    public PlanningCycle getActiveCycle() {
        return planningCycleService.getActiveCycle();
    }

    @GetMapping("/months")
    public List<String> getPlanningMonths() {
        return planningCycleService.getPlanningMonths();
    }

    @GetMapping("/all")
    public List<PlanningCycle> getAllCycles() {
        return planningCycleService.getAllCycles();
    }

    @PostMapping("/create")
    public PlanningCycle createCycle(@RequestBody Map<String, Object> payload) {
        String cycleName = (String) payload.get("cycleName");
        String startMonth = (String) payload.get("startMonth");
        Integer monthCount = (Integer) payload.get("monthCount");

        return planningCycleService.createAndActivateCycle(cycleName, startMonth, monthCount);
    }

    @PutMapping("/activate/{cycleId}")
    public PlanningCycle activateCycle(@PathVariable Long cycleId) {
        return planningCycleService.setActiveCycle(cycleId);
    }
}

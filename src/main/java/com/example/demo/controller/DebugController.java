package com.example.demo.controller;

import com.example.demo.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import com.example.demo.model.TopDownTarget;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/debug")
public class DebugController {

    @Autowired
    private VerticalRepository verticalRepository;
    
    @Autowired
    private CountryRepository countryRepository;
    
    @Autowired
    private CcsOrdersRepository ccsOrdersRepository;
    
    @Autowired
    private TopDownTargetRepository topDownTargetRepository;

    @Autowired
    private CannibalizationRuleRepository cannibalizationRuleRepository;
    
    @Autowired
    private InitiativeVerticalSplitRepository initiativeVerticalSplitRepository;

    @GetMapping("/status")
    public Map<String, Object> getStatus() {
        Map<String, Object> status = new HashMap<>();
        
        status.put("verticals_count", verticalRepository.count());
        status.put("verticals", verticalRepository.findAll().stream().map(v -> v.getName()).toList());
        
        status.put("countries_count", countryRepository.count());
        status.put("countries", countryRepository.findAll().stream().map(c -> c.getName()).toList());
        
        status.put("ccs_orders_count", ccsOrdersRepository.count());
        status.put("targets_count", topDownTargetRepository.count());
        
        return status;
    }

    @GetMapping("/cannib-rules")
    public Map<String, Object> getCannibRules() {
        Map<String, Object> result = new HashMap<>();
        result.put("count", cannibalizationRuleRepository.count());
        result.put("rules", cannibalizationRuleRepository.findAll());
        return result;
    }
    
    @GetMapping("/vertical-splits")
    public Map<String, Object> getVerticalSplits() {
        Map<String, Object> result = new HashMap<>();
        result.put("count", initiativeVerticalSplitRepository.count());
        return result;
    }

    @GetMapping("/targets")
    public Map<String, Object> getTargets() {
        Map<String, Object> result = new HashMap<>();
        result.put("count", topDownTargetRepository.count());
        List<TopDownTarget> targets = topDownTargetRepository.findAll();
        result.put("first5", targets.stream().limit(5).map(t -> 
            Map.of(
                "country", t.getCountry().getName(),
                "vertical", t.getVertical().getName(),
                "monthYear", t.getMonthYear(),
                "target", t.getTargetOrders(),
                "cycleId", t.getPlanningCycle() != null ? t.getPlanningCycle().getId() : null
            )
        ).toList());
        return result;
    }
}

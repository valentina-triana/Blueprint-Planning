package com.example.demo.controller;

import com.example.demo.model.*;
import com.example.demo.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/cannibalization")
public class CannibalizationController {

    @Autowired private CannibalizationRuleRepository cannibalizationRuleRepository;
    @Autowired private CountryRepository countryRepository;
    @Autowired private VerticalRepository verticalRepository;
    @Autowired private MetricRepository metricRepository;

    @GetMapping("/all")
    public ResponseEntity<Map<String, Object>> getAllRules() {
        Map<String, Object> response = new HashMap<>();
        response.put("rules", cannibalizationRuleRepository.findAll());
        response.put("countries", countryRepository.findAll());
        response.put("verticals", verticalRepository.findAll());
        response.put("metrics", metricRepository.findAll());
        return ResponseEntity.ok(response);
    }

    @PostMapping
    public ResponseEntity<CannibalizationRule> createRule(@RequestBody Map<String, Object> payload) {
        CannibalizationRule rule = new CannibalizationRule();
        
        Long countryId = Long.valueOf(payload.get("countryId").toString());
        Long verticalId = Long.valueOf(payload.get("verticalId").toString());
        Long metricId = Long.valueOf(payload.get("metricId").toString());
        Double pct = Double.valueOf(payload.get("cannibalizationPct").toString());
        
        rule.setCountry(countryRepository.findById(countryId).orElseThrow());
        rule.setVertical(verticalRepository.findById(verticalId).orElseThrow());
        rule.setMetric(metricRepository.findById(metricId).orElseThrow());
        rule.setCannibalizationPct(pct);
        
        return ResponseEntity.ok(cannibalizationRuleRepository.save(rule));
    }

    @PutMapping("/{id}")
    public ResponseEntity<CannibalizationRule> updateRule(@PathVariable Long id, @RequestBody Map<String, Object> payload) {
        CannibalizationRule rule = cannibalizationRuleRepository.findById(id).orElseThrow();
        
        if (payload.containsKey("countryId")) {
            Long countryId = Long.valueOf(payload.get("countryId").toString());
            rule.setCountry(countryRepository.findById(countryId).orElseThrow());
        }
        
        if (payload.containsKey("verticalId")) {
            Long verticalId = Long.valueOf(payload.get("verticalId").toString());
            rule.setVertical(verticalRepository.findById(verticalId).orElseThrow());
        }
        
        if (payload.containsKey("metricId")) {
            Long metricId = Long.valueOf(payload.get("metricId").toString());
            rule.setMetric(metricRepository.findById(metricId).orElseThrow());
        }
        
        if (payload.containsKey("cannibalizationPct")) {
            Double pct = Double.valueOf(payload.get("cannibalizationPct").toString());
            rule.setCannibalizationPct(pct);
        }
        
        return ResponseEntity.ok(cannibalizationRuleRepository.save(rule));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteRule(@PathVariable Long id) {
        cannibalizationRuleRepository.deleteById(id);
        return ResponseEntity.ok().build();
    }
}

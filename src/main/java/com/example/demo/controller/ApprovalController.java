package com.example.demo.controller;

import com.example.demo.model.*;
import com.example.demo.repository.*;
import com.example.demo.service.CalculationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/approval")
public class ApprovalController {

    @Autowired
    private InitiativeRepository initiativeRepository;

    @Autowired
    private MonthlyProjectionRepository monthlyProjectionRepository;

    @Autowired
    private CountryRepository countryRepository;

    @Autowired
    private CalculationService calculationService;

    @GetMapping("/countries")
    public List<Map<String, Object>> getCountries() {
        return countryRepository.findAll().stream()
            .map(country -> {
                Map<String, Object> map = new HashMap<>();
                map.put("id", country.getId());
                map.put("name", country.getName());
                return map;
            })
            .collect(Collectors.toList());
    }

    @GetMapping("/initiatives")
    public List<Map<String, Object>> getInitiativesByCountry(@RequestParam Long countryId) {
        Country country = countryRepository.findById(countryId)
            .orElseThrow(() -> new RuntimeException("Country not found"));

        List<Initiative> initiatives = initiativeRepository.findByCountry(country);

        return initiatives.stream().map(initiative -> {
            Map<String, Object> map = new HashMap<>();
            map.put("id", initiative.getId());
            map.put("name", initiative.getName());
            map.put("pod", initiative.getPod() != null ? 
                Map.of("id", initiative.getPod().getId(), "name", initiative.getPod().getName()) : null);
            map.put("initiativeType", initiative.getInitiativeType() != null ? 
                Map.of("id", initiative.getInitiativeType().getId(), "name", initiative.getInitiativeType().getName()) : null);
            map.put("metric", initiative.getMetric() != null ? 
                Map.of("id", initiative.getMetric().getId(), "name", initiative.getMetric().getName()) : null);
            map.put("pnLLine", initiative.getPnLLine() != null ? 
                Map.of("id", initiative.getPnLLine().getId(), "name", initiative.getPnLLine().getName()) : null);
            map.put("status", initiative.getStatus());

            List<MonthlyProjection> projections = monthlyProjectionRepository.findByInitiative(initiative);
            Map<String, Map<String, Object>> monthlyData = new HashMap<>();
            
            for (MonthlyProjection mp : projections) {
                Map<String, Object> monthData = new HashMap<>();
                Map<String, Double> metrics = calculationService.calculateProjectionMetrics(mp, initiative);
                
                monthData.put("ordersRequested", mp.getIncrementalOrders());
                monthData.put("approvalPct", mp.getApprovalPct() != null ? mp.getApprovalPct() : 100.0);
                monthData.put("investmentRequested", mp.getIncrementalCost());
                monthData.put("investmentApproved", mp.getApprovedCost());
                monthData.put("ordersApproved", mp.getApprovedOrders());
                monthData.put("netOrdersApproved", metrics.get("net"));
                
                monthlyData.put(mp.getMonthYear(), monthData);
            }
            
            map.put("monthlyData", monthlyData);
            return map;
        }).collect(Collectors.toList());
    }

    @PostMapping("/update")
    public Map<String, Object> updateApproval(@RequestBody Map<String, Object> payload) {
        Long initiativeId = Long.parseLong(payload.get("initiativeId").toString());
        String monthYear = (String) payload.get("monthYear");
        Double approvalPct = payload.get("approvalPct") != null ? 
            Double.parseDouble(payload.get("approvalPct").toString()) : null;

        Initiative initiative = initiativeRepository.findById(initiativeId)
            .orElseThrow(() -> new RuntimeException("Initiative not found"));

        List<MonthlyProjection> projections = monthlyProjectionRepository.findByInitiative(initiative);
        MonthlyProjection projection = projections.stream()
            .filter(p -> p.getMonthYear().equals(monthYear))
            .findFirst()
            .orElseThrow(() -> new RuntimeException("Projection not found"));

        if (approvalPct != null) {
            projection.setApprovalPct(approvalPct);
        }

        monthlyProjectionRepository.save(projection);
        Map<String, Double> metrics = calculationService.calculateProjectionMetrics(projection, initiative);

        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("netOrdersApproved", metrics.get("net"));
        return result;
    }
}

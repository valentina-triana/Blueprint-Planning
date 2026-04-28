package com.example.demo.controller;

import com.example.demo.model.*;
import com.example.demo.repository.*;
import com.example.demo.service.PlanningCycleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/config")
@CrossOrigin(origins = "*")
public class ConfigController {

    @Autowired private PodRepository podRepository;
    @Autowired private InitiativeTypeRepository initiativeTypeRepository;
    @Autowired private InitiativeCategoryRepository initiativeCategoryRepository;
    @Autowired private CountryRepository countryRepository;
    @Autowired private MetricRepository metricRepository;
    @Autowired private PnLLineRepository pnLLineRepository;
    @Autowired private VerticalRepository verticalRepository;
    @Autowired private PlanningCycleService planningCycleService;

    @GetMapping("/all")
    public Map<String, Object> getAllConfig() {
        Map<String, Object> config = new HashMap<>();
        config.put("pods", podRepository.findAll());
        config.put("initiativeTypes", initiativeTypeRepository.findAll());
        config.put("initiativeCategories", initiativeCategoryRepository.findAll());
        config.put("countries", countryRepository.findAll());
        config.put("metrics", metricRepository.findAll());
        config.put("pnlLines", pnLLineRepository.findAll());
        config.put("verticals", verticalRepository.findAll());
        
        // Planning Cycle info
        PlanningCycle activeCycle = planningCycleService.getActiveCycle();
        Map<String, Object> planning = new HashMap<>();
        planning.put("cycleName", activeCycle.getCycleName());
        planning.put("startMonth", activeCycle.getStartMonth());
        planning.put("monthCount", activeCycle.getMonthCount());
        config.put("planning", planning);
        
        return config;
    }

    // CRUD endpoints para Pods
    @PostMapping("/pods")
    public Pod createPod(@RequestBody Map<String, String> payload) {
        Pod pod = new Pod();
        pod.setName(payload.get("name"));
        return podRepository.save(pod);
    }

    @PutMapping("/pods/{id}")
    public Pod updatePod(@PathVariable Long id, @RequestBody Map<String, String> payload) {
        Pod pod = podRepository.findById(id).orElseThrow();
        pod.setName(payload.get("name"));
        return podRepository.save(pod);
    }

    @DeleteMapping("/pods/{id}")
    public void deletePod(@PathVariable Long id) {
        podRepository.deleteById(id);
    }

    // CRUD endpoints para Initiative Types
    @PostMapping("/initiative-types")
    public InitiativeType createInitiativeType(@RequestBody Map<String, String> payload) {
        InitiativeType type = new InitiativeType();
        type.setName(payload.get("name"));
        return initiativeTypeRepository.save(type);
    }

    @PutMapping("/initiative-types/{id}")
    public InitiativeType updateInitiativeType(@PathVariable Long id, @RequestBody Map<String, String> payload) {
        InitiativeType type = initiativeTypeRepository.findById(id).orElseThrow();
        type.setName(payload.get("name"));
        return initiativeTypeRepository.save(type);
    }

    @DeleteMapping("/initiative-types/{id}")
    public void deleteInitiativeType(@PathVariable Long id) {
        initiativeTypeRepository.deleteById(id);
    }

    // CRUD endpoints para Initiative Categories
    @PostMapping("/initiative-categories")
    public InitiativeCategory createInitiativeCategory(@RequestBody Map<String, String> payload) {
        InitiativeCategory category = new InitiativeCategory();
        category.setName(payload.get("name"));
        return initiativeCategoryRepository.save(category);
    }

    @PutMapping("/initiative-categories/{id}")
    public InitiativeCategory updateInitiativeCategory(@PathVariable Long id, @RequestBody Map<String, String> payload) {
        InitiativeCategory category = initiativeCategoryRepository.findById(id).orElseThrow();
        category.setName(payload.get("name"));
        return initiativeCategoryRepository.save(category);
    }

    @DeleteMapping("/initiative-categories/{id}")
    public void deleteInitiativeCategory(@PathVariable Long id) {
        initiativeCategoryRepository.deleteById(id);
    }

    // CRUD endpoints para Countries
    @PostMapping("/countries")
    public Country createCountry(@RequestBody Map<String, String> payload) {
        Country country = new Country();
        country.setName(payload.get("name"));
        return countryRepository.save(country);
    }

    @PutMapping("/countries/{id}")
    public Country updateCountry(@PathVariable Long id, @RequestBody Map<String, String> payload) {
        Country country = countryRepository.findById(id).orElseThrow();
        country.setName(payload.get("name"));
        return countryRepository.save(country);
    }

    @DeleteMapping("/countries/{id}")
    public void deleteCountry(@PathVariable Long id) {
        countryRepository.deleteById(id);
    }

    // CRUD endpoints para Metrics
    @PostMapping("/metrics")
    public Metric createMetric(@RequestBody Map<String, String> payload) {
        Metric metric = new Metric();
        metric.setName(payload.get("name"));
        return metricRepository.save(metric);
    }

    @PutMapping("/metrics/{id}")
    public Metric updateMetric(@PathVariable Long id, @RequestBody Map<String, String> payload) {
        Metric metric = metricRepository.findById(id).orElseThrow();
        metric.setName(payload.get("name"));
        return metricRepository.save(metric);
    }

    @DeleteMapping("/metrics/{id}")
    public void deleteMetric(@PathVariable Long id) {
        metricRepository.deleteById(id);
    }

    // CRUD endpoints para P&L Lines
    @PostMapping("/pnl-lines")
    public PnLLine createPnLLine(@RequestBody Map<String, String> payload) {
        PnLLine pnlLine = new PnLLine();
        pnlLine.setName(payload.get("name"));
        return pnLLineRepository.save(pnlLine);
    }

    @PutMapping("/pnl-lines/{id}")
    public PnLLine updatePnLLine(@PathVariable Long id, @RequestBody Map<String, String> payload) {
        PnLLine pnlLine = pnLLineRepository.findById(id).orElseThrow();
        pnlLine.setName(payload.get("name"));
        return pnLLineRepository.save(pnlLine);
    }

    @DeleteMapping("/pnl-lines/{id}")
    public void deletePnLLine(@PathVariable Long id) {
        pnLLineRepository.deleteById(id);
    }

    // CRUD endpoints para Verticals
    @PostMapping("/verticals")
    public Vertical createVertical(@RequestBody Map<String, String> payload) {
        Vertical vertical = new Vertical();
        vertical.setName(payload.get("name"));
        return verticalRepository.save(vertical);
    }

    @PutMapping("/verticals/{id}")
    public Vertical updateVertical(@PathVariable Long id, @RequestBody Map<String, String> payload) {
        Vertical vertical = verticalRepository.findById(id).orElseThrow();
        vertical.setName(payload.get("name"));
        return verticalRepository.save(vertical);
    }

    @DeleteMapping("/verticals/{id}")
    public void deleteVertical(@PathVariable Long id) {
        verticalRepository.deleteById(id);
    }
}

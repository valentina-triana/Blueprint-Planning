package com.example.demo.controller;

import com.example.demo.service.CannibalizationSeeder;
import com.example.demo.service.CsvSeederService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/seed")
public class SeederController {

    private final CannibalizationSeeder cannibalizationSeeder;
    private final CsvSeederService csvSeederService;

    public SeederController(CannibalizationSeeder cannibalizationSeeder,
                            CsvSeederService csvSeederService) {
        this.cannibalizationSeeder = cannibalizationSeeder;
        this.csvSeederService = csvSeederService;
    }

    @PostMapping("/cannibalization")
    public Map<String, String> seedCannibalization(
            @RequestParam(defaultValue = "model_append - Sheet2.csv") String filePath) {
        try {
            cannibalizationSeeder.seed(filePath);
            return Map.of("status", "success", "message", "Cannibalization rules loaded successfully");
        } catch (Exception e) {
            return Map.of("status", "error", "message", e.getMessage());
        }
    }

    @PostMapping("/initiatives")
    public Map<String, String> seedInitiatives(
            @RequestParam(defaultValue = "model_append - Sheet1.csv") String filePath) {
        try {
            csvSeederService.seed(filePath);
            return Map.of("status", "success", "message", "Initiatives loaded successfully");
        } catch (Exception e) {
            return Map.of("status", "error", "message", e.getMessage());
        }
    }

    @PostMapping("/all")
    public Map<String, String> seedAll(
            @RequestParam(defaultValue = "model_append - Sheet2.csv") String sheet2Path,
            @RequestParam(defaultValue = "model_append - Sheet1.csv") String sheet1Path) {
        try {
            cannibalizationSeeder.seed(sheet2Path);
            csvSeederService.seed(sheet1Path);
            return Map.of("status", "success", "message", "All data loaded successfully");
        } catch (Exception e) {
            return Map.of("status", "error", "message", e.getMessage());
        }
    }
}

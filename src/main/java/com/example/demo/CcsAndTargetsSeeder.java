package com.example.demo;

import com.example.demo.model.*;
import com.example.demo.repository.*;
import com.opencsv.CSVReader;
import com.opencsv.exceptions.CsvException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.io.FileReader;
import java.io.IOException;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Component
@Order(3)
public class CcsAndTargetsSeeder implements CommandLineRunner {

    @Autowired
    private CcsOrdersRepository ccsOrdersRepository;

    @Autowired
    private TopDownTargetRepository topDownTargetRepository;

    @Autowired
    private CountryRepository countryRepository;

    @Autowired
    private VerticalRepository verticalRepository;

    @Autowired
    private PlanningCycleRepository planningCycleRepository;

    // Country code to name mapping
    private static final Map<String, String> COUNTRY_MAPPING = new HashMap<>();
    static {
        COUNTRY_MAPPING.put("MX", "Mexico");
        COUNTRY_MAPPING.put("CO", "Colombia");
        COUNTRY_MAPPING.put("AR", "Argentina");
        COUNTRY_MAPPING.put("PE", "Peru");
        COUNTRY_MAPPING.put("CL", "Chile");
        COUNTRY_MAPPING.put("BR", "Brazil");
        COUNTRY_MAPPING.put("EC", "Ecuador");
        COUNTRY_MAPPING.put("CR", "Costa Rica");
        COUNTRY_MAPPING.put("UY", "Uruguay");
    }
    // Vertical name mapping (CSV → DB)
    // Vertical name mapping (CSV → DB)
    private static final Map<String, String> VERTICAL_MAPPING = new HashMap<>();
    static {
        VERTICAL_MAPPING.put("Restaurants", "Restaurants");
        VERTICAL_MAPPING.put("Retail", "Retail");
        VERTICAL_MAPPING.put("Turbo", "Turbo");
        VERTICAL_MAPPING.put("E-commerce", "E-commerce");
        VERTICAL_MAPPING.put("Other Verticals", "Others");
    }
    public void run(String... args) throws Exception {
        System.out.println("=== Starting CC&S and Targets data loading ===");
        
        // Clean existing data
        ccsOrdersRepository.deleteAll();
        topDownTargetRepository.deleteAll();
        System.out.println("Cleaned existing CC&S and Targets data");
        
        if (false) {
            System.out.println("⚠️ CC&S and Targets data already exists. Skipping.");
            return;
        }

        loadCcsOrders();
        loadTopDownTargets();
        
        System.out.println("=== CC&S and Targets data loading completed! ===");
    }

    private void loadCcsOrders() throws IOException, CsvException {
        String filePath = "./src/main/resources/AVE_daily_orders_real_and_ccs_clean.csv";
        int loaded = 0;
        int skipped = 0;
        
        try (CSVReader reader = new CSVReader(new FileReader(filePath))) {
            List<String[]> rows = reader.readAll();
            
            for (int i = 1; i < rows.size(); i++) {
                String[] row = rows.get(i);
                
                if (row.length < 4) {
                    skipped++;
                    continue;
                }
                
                String dateStr = row[0].trim();
                String countryCode = row[1].trim();
                String verticalName = row[2].trim();
                String ordersStr = row[3].trim();
                
                // Map country code to name
                String countryName = COUNTRY_MAPPING.get(countryCode);
                if (countryName == null) {
                    if (i < 10) System.out.println("Unknown country code: " + countryCode);
                    skipped++;
                    continue;
                }
                
                // Map vertical name
                String mappedVertical = VERTICAL_MAPPING.getOrDefault(verticalName, verticalName);
                
                // Parse date
                LocalDate date;
                try {
                    date = LocalDate.parse(dateStr);
                } catch (Exception e) {
                    if (i < 10) System.out.println("Invalid date: " + dateStr);
                    skipped++;
                    continue;
                }
                
                // Find country
                Optional<Country> countryOpt = countryRepository.findByName(countryName);
                if (!countryOpt.isPresent()) {
                    if (i < 10) System.out.println("Country not found in DB: " + countryName);
                    skipped++;
                    continue;
                }
                
                // Find vertical
                Optional<Vertical> verticalOpt = verticalRepository.findByName(mappedVertical);
                if (!verticalOpt.isPresent()) {
                    if (i < 10) System.out.println("Vertical not found in DB: " + mappedVertical + " (from " + verticalName + ")");
                    skipped++;
                    continue;
                }
                
                // Parse orders
                double orders;
                try {
                    orders = Double.parseDouble(ordersStr);
                } catch (NumberFormatException e) {
                    skipped++;
                    continue;
                }
                
                // Create record
                CcsOrders ccs = new CcsOrders();
                ccs.setCountry(countryOpt.get());
                ccs.setVertical(verticalOpt.get());
                ccs.setDate(date);
                ccs.setOrders(orders);
                
                ccsOrdersRepository.save(ccs);
                loaded++;
                
                if (loaded % 5000 == 0) {
                    System.out.println("   Loaded " + loaded + " CC&S records...");
                }
            }
            
            System.out.println("✅ Loaded " + loaded + " CC&S records (skipped " + skipped + ")");
        }
    }

    private void loadTopDownTargets() throws IOException, CsvException {
        String filePath = "./src/main/resources/AVE_monthly_target_orders_clean.csv";
        int loaded = 0;
        int skipped = 0;
        
        Optional<PlanningCycle> cycleOpt = planningCycleRepository.findByIsActive(true);
        if (!cycleOpt.isPresent()) {
            System.out.println("⚠️ No active planning cycle found - skipping targets");
            return;
        }
        PlanningCycle cycle = cycleOpt.get();
        System.out.println("Using planning cycle: " + cycle.getCycleName());
        
        try (CSVReader reader = new CSVReader(new FileReader(filePath))) {
            List<String[]> rows = reader.readAll();
            
            for (int i = 1; i < rows.size(); i++) {
                String[] row = rows.get(i);
                
                if (row.length < 4) {
                    skipped++;
                    continue;
                }
                
                String dateStr = row[0].trim();
                String monthYear;
                try {
                    java.time.LocalDate date = java.time.LocalDate.parse(dateStr);
                    monthYear = String.format("%d-%02d", date.getYear(), date.getMonthValue());
                } catch (Exception e) {
                    skipped++;
                    continue;
                }
                String countryCode = row[1].trim();
                String verticalName = row[2].trim();
                String ordersStr = row[3].trim();
                
                // Map country code to name
                String countryName = COUNTRY_MAPPING.get(countryCode);
                if (countryName == null) {
                    if (i < 10) System.out.println("Unknown country code: " + countryCode);
                    skipped++;
                    continue;
                }
                
                // Map vertical name
                String mappedVertical = VERTICAL_MAPPING.getOrDefault(verticalName, verticalName);
                
                // Find country
                Optional<Country> countryOpt = countryRepository.findByName(countryName);
                if (!countryOpt.isPresent()) {
                    if (i < 10) System.out.println("Country not found in DB: " + countryName);
                    skipped++;
                    continue;
                }
                
                // Find vertical
                Optional<Vertical> verticalOpt = verticalRepository.findByName(mappedVertical);
                if (!verticalOpt.isPresent()) {
                    if (i < 10) System.out.println("Vertical not found in DB: " + mappedVertical + " (from " + verticalName + ")");
                    skipped++;
                    continue;
                }
                
                // Parse orders
                double targetOrders;
                try {
                    targetOrders = Double.parseDouble(ordersStr);
                } catch (NumberFormatException e) {
                    skipped++;
                    continue;
                }
                
                // Create record
                TopDownTarget target = new TopDownTarget();
                target.setCountry(countryOpt.get());
                target.setVertical(verticalOpt.get());
                target.setPlanningCycle(cycle);
                target.setMonthYear(monthYear);
                target.setTargetOrders(targetOrders);
                
                topDownTargetRepository.save(target);
                loaded++;
            }
            
            System.out.println("✅ Loaded " + loaded + " Target records (skipped " + skipped + ")");
        }
    }
}

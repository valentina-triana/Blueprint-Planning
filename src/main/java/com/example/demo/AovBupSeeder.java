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
@Order(4)
public class AovBupSeeder implements CommandLineRunner {

    @Autowired
    private AovBupRepository aovPlanRepository;

    @Autowired
    private CountryRepository countryRepository;

    @Autowired
    private VerticalRepository verticalRepository;

    // Country code mapping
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

    // Vertical mapping (CSV → DB)
    private static final Map<String, String> VERTICAL_MAPPING = new HashMap<>();
    static {
        VERTICAL_MAPPING.put("Restaurants", "Restaurants");
        VERTICAL_MAPPING.put("CPGs", "Retail");
        VERTICAL_MAPPING.put("Turbo", "Turbo");
        VERTICAL_MAPPING.put("Ecommerce", "E-commerce");
        VERTICAL_MAPPING.put("Other Verticals", "Others");
    }

    // Month name mapping
    private static final Map<String, String> MONTH_MAPPING = new HashMap<>();
    static {
        MONTH_MAPPING.put("Apr-2026", "2026-04");
        MONTH_MAPPING.put("May-2026", "2026-05");
        MONTH_MAPPING.put("Jun-2026", "2026-06");
        MONTH_MAPPING.put("Jan-2026", "2026-01");
        MONTH_MAPPING.put("Feb-2026", "2026-02");
        MONTH_MAPPING.put("Mar-2026", "2026-03");
        MONTH_MAPPING.put("Jul-2026", "2026-07");
        MONTH_MAPPING.put("Aug-2026", "2026-08");
        MONTH_MAPPING.put("Sep-2026", "2026-09");
        MONTH_MAPPING.put("Oct-2026", "2026-10");
        MONTH_MAPPING.put("Nov-2026", "2026-11");
        MONTH_MAPPING.put("Dec-2026", "2026-12");
    }

    @Override
    public void run(String... args) throws Exception {
        System.out.println("=== Starting AOV BUP data loading ===");
        
        // Clean existing data
        aovPlanRepository.deleteAll();
        System.out.println("Cleaned existing AOV BUP data");

        loadAovBup();
        
        System.out.println("=== AOV BUP data loading completed! ===");
    }

    private void loadAovBup() throws IOException, CsvException {
        String filePath = "./src/main/resources/AVE_AOV_plan.csv";
        int loaded = 0;
        int skipped = 0;

        try (CSVReader reader = new CSVReader(new FileReader(filePath))) {
            List<String[]> rows = reader.readAll();
            
            // Get month headers from first row
            String[] headers = rows.get(0);
            String[] monthHeaders = new String[headers.length - 3]; // Skip Country, Metric, Vertical
            for (int i = 3; i < headers.length; i++) {
                monthHeaders[i - 3] = headers[i];
            }

            for (int i = 1; i < rows.size(); i++) {
                String[] row = rows.get(i);
                
                if (row.length < 4) {
                    skipped++;
                    continue;
                }

                String countryCode = row[0].trim();
                String metric = row[1].trim();
                String verticalName = row[2].trim();

                // Only process AOV rows
                if (!metric.equals("AOV")) {
                    skipped++;
                    continue;
                }

                // Map country
                String countryName = COUNTRY_MAPPING.get(countryCode);
                if (countryName == null) {
                    skipped++;
                    continue;
                }

                // Map vertical
                String mappedVertical = VERTICAL_MAPPING.getOrDefault(verticalName, verticalName);

                // Find country
                Optional<Country> countryOpt = countryRepository.findByName(countryName);
                if (!countryOpt.isPresent()) {
                    skipped++;
                    continue;
                }

                // Find vertical
                Optional<Vertical> verticalOpt = verticalRepository.findByName(mappedVertical);
                if (!verticalOpt.isPresent()) {
                    skipped++;
                    continue;
                }

                // Process each month column
                for (int m = 0; m < monthHeaders.length && (m + 3) < row.length; m++) {
                    String monthHeader = monthHeaders[m].trim();
                    String monthYear = MONTH_MAPPING.get(monthHeader);
                    
                    if (monthYear == null) {
                        continue;
                    }

                    String aovStr = row[m + 3].trim();
                    double aov;
                    try {
                        aov = Double.parseDouble(aovStr);
                    } catch (NumberFormatException e) {
                        continue;
                    }

                    // Create AOV record
                    AovBup aovPlan = new AovBup();
                    aovPlan.setCountry(countryOpt.get());
                    aovPlan.setVertical(verticalOpt.get());
                    aovPlan.setMonthYear(monthYear);
                    aovPlan.setAov(aov);

                    aovPlanRepository.save(aovPlan);
                    loaded++;
                }
            }

            System.out.println("✅ Loaded " + loaded + " AOV BUP records (skipped " + skipped + ")");
        }
    }
}

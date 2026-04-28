package com.example.demo.service;

import com.example.demo.model.*;
import com.example.demo.repository.*;
import com.opencsv.CSVReader;
import com.opencsv.exceptions.CsvException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.io.InputStreamReader;
import java.util.*;

@Service
public class CsvSeederService {

    @Autowired private PodRepository podRepository;
    @Autowired private InitiativeTypeRepository initiativeTypeRepository;
    @Autowired private InitiativeCategoryRepository initiativeCategoryRepository;
    @Autowired private CountryRepository countryRepository;
    @Autowired private MetricRepository metricRepository;
    @Autowired private PnLLineRepository pnLLineRepository;
    @Autowired private VerticalRepository verticalRepository;
    @Autowired private InitiativeRepository initiativeRepository;
    @Autowired private MonthlyProjectionRepository monthlyProjectionRepository;
    @Autowired private InitiativeVerticalSplitRepository initiativeVerticalSplitRepository;
    @Autowired private CannibalizationRuleRepository cannibalizationRuleRepository;

    public void seed(String csvPath) throws IOException, CsvException {
        seedFromCsv();
    }

    public void seedFromCsv() throws IOException, CsvException {
        Map<String, Pod> pods = new HashMap<>();
        Map<String, InitiativeType> types = new HashMap<>();
        Map<String, InitiativeCategory> categories = new HashMap<>();
        Map<String, Country> countries = new HashMap<>();
        Map<String, Metric> metrics = new HashMap<>();
        Map<String, PnLLine> pnlLines = new HashMap<>();
        Map<String, Vertical> verticals = new HashMap<>();

        loadInitiativesFromCSV(pods, types, categories, countries, metrics, pnlLines, verticals);
        loadCannibalizationRulesFromCSV(countries, verticals, metrics);
    }

    private void loadInitiativesFromCSV(
            Map<String, Pod> pods,
            Map<String, InitiativeType> types,
            Map<String, InitiativeCategory> categories,
            Map<String, Country> countries,
            Map<String, Metric> metrics,
            Map<String, PnLLine> pnlLines,
            Map<String, Vertical> verticals) throws IOException, CsvException {

        ClassPathResource resource = new ClassPathResource("model_append - Sheet1.csv");
        CSVReader reader = new CSVReader(new InputStreamReader(resource.getInputStream()));
        List<String[]> rows = reader.readAll();
        reader.close();

        if (rows.isEmpty()) return;

        String[] header = rows.get(0);
        List<String> monthCols = new ArrayList<>();
        for (String col : header) {
            if (col.matches("(Jan|Feb|Mar|Apr|May|Jun|Jul|Aug|Sep|Oct|Nov|Dec)\\s+\\d{4}")) {
                monthCols.add(col);
            }
        }

        for (int i = 1; i < rows.size(); i++) {
            String[] row = rows.get(i);
            Map<String, String> data = new HashMap<>();
            for (int j = 0; j < header.length && j < row.length; j++) {
                data.put(header[j].trim(), row[j].trim());
            }

            String categoryName = data.getOrDefault("Initiative Category", "");
            if ("CC&S Adjustment".equalsIgnoreCase(categoryName)) {
                continue;
            }

            String name = data.getOrDefault("Initiative Name", "");
            if (name.isEmpty()) continue;

            Pod pod = getOrCreatePod(data.getOrDefault("Pod", ""), pods);
            InitiativeType type = getOrCreateInitiativeType(data.getOrDefault("Initiative Type", ""), types);
            InitiativeCategory category = getOrCreateInitiativeCategory(categoryName, categories);
            Country country = getOrCreateCountry(data.getOrDefault("Country", ""), countries);
            Metric metric = getOrCreateMetric(data.getOrDefault("Metric", ""), metrics);
            PnLLine pnlLine = getOrCreatePnLLine(data.getOrDefault("P&L line", ""), pnlLines);

            Initiative initiative = new Initiative();
            initiative.setName(name);
            initiative.setPod(pod);
            initiative.setInitiativeType(type);
            initiative.setInitiativeCategory(category);
            initiative.setCountry(country);
            initiative.setMetric(metric);
            initiative.setPnLLine(pnlLine);
            initiative.setApprovalPct(100.0);
            initiative.setStatus("PENDING_REVIEW");

            initiative = initiativeRepository.save(initiative);

            for (String monthCol : monthCols) {
                String monthValue = data.getOrDefault(monthCol, "0");
                double orders = parseDouble(monthValue);

                if (orders == 0) continue;

                String monthYear = convertMonthToYearMonth(monthCol);

                MonthlyProjection mp = new MonthlyProjection();
                mp.setInitiative(initiative);
                mp.setMonthYear(monthYear);
                mp.setIncrementalOrders(orders);
                mp.setIncrementalCost(orders * 2.5);
                mp.setApprovalPct(100.0);

                monthlyProjectionRepository.save(mp);
            }

            createVerticalSplits(initiative, data, verticals);
        }
    }

    private void loadCannibalizationRulesFromCSV(
            Map<String, Country> countries,
            Map<String, Vertical> verticals,
            Map<String, Metric> metrics) throws IOException, CsvException {

        ClassPathResource resource = new ClassPathResource("model_append - Sheet2.csv");
        CSVReader reader = new CSVReader(new InputStreamReader(resource.getInputStream()));
        List<String[]> rows = reader.readAll();
        reader.close();

        if (rows.isEmpty()) return;

        String[] header = rows.get(0);

        for (int i = 1; i < rows.size(); i++) {
            String[] row = rows.get(i);
            Map<String, String> data = new HashMap<>();
            for (int j = 0; j < header.length && j < row.length; j++) {
                data.put(header[j].trim(), row[j].trim());
            }

            String countryName = data.getOrDefault("Country", "");
            String verticalName = data.getOrDefault("Vertical", "");
            String metricName = data.getOrDefault("Metric", "");
            String pctStr = data.getOrDefault("Cannibalization %", "0");

            if (countryName.isEmpty() || verticalName.isEmpty() || metricName.isEmpty()) continue;

            Country country = getOrCreateCountry(countryName, countries);
            Vertical vertical = getOrCreateVertical(verticalName, verticals);
            Metric metric = getOrCreateMetric(metricName, metrics);

            double pct = parseDouble(pctStr);

            CannibalizationRule rule = new CannibalizationRule();
            rule.setCountry(country);
            rule.setVertical(vertical);
            rule.setMetric(metric);
            rule.setCannibalizationPct(pct);

            cannibalizationRuleRepository.save(rule);
        }
    }

    private void createVerticalSplits(Initiative initiative, Map<String, String> data, Map<String, Vertical> verticals) {
        String[] verticalNames = {"Restaurants", "Turbo", "CPGs", "Ecom", "Others", "B2B"};
        
        for (String vName : verticalNames) {
            String pctStr = data.getOrDefault(vName, "0");
            double pct = parseDouble(pctStr);
            
            if (pct == 0) continue;

            Vertical vertical = getOrCreateVertical(vName, verticals);

            InitiativeVerticalSplit split = new InitiativeVerticalSplit();
            split.setInitiative(initiative);
            split.setVertical(vertical);
            split.setPercentage(pct);

            initiativeVerticalSplitRepository.save(split);
        }
    }

    private String convertMonthToYearMonth(String monthCol) {
        String[] parts = monthCol.split("\\s+");
        if (parts.length != 2) return "2025-01";
        
        String month = parts[0];
        String year = parts[1];
        
        Map<String, String> monthMap = Map.ofEntries(
            Map.entry("Jan", "01"), Map.entry("Feb", "02"), Map.entry("Mar", "03"),
            Map.entry("Apr", "04"), Map.entry("May", "05"), Map.entry("Jun", "06"),
            Map.entry("Jul", "07"), Map.entry("Aug", "08"), Map.entry("Sep", "09"),
            Map.entry("Oct", "10"), Map.entry("Nov", "11"), Map.entry("Dec", "12")
        );
        
        return year + "-" + monthMap.getOrDefault(month, "01");
    }

    private Pod getOrCreatePod(String name, Map<String, Pod> cache) {
        if (name.isEmpty()) name = "Unknown";
        return cache.computeIfAbsent(name, k -> {
            Pod p = new Pod();
            p.setName(k);
            return podRepository.save(p);
        });
    }

    private InitiativeType getOrCreateInitiativeType(String name, Map<String, InitiativeType> cache) {
        if (name.isEmpty()) name = "Unknown";
        return cache.computeIfAbsent(name, k -> {
            InitiativeType t = new InitiativeType();
            t.setName(k);
            return initiativeTypeRepository.save(t);
        });
    }

    private InitiativeCategory getOrCreateInitiativeCategory(String name, Map<String, InitiativeCategory> cache) {
        if (name.isEmpty()) name = "Unknown";
        return cache.computeIfAbsent(name, k -> {
            InitiativeCategory c = new InitiativeCategory();
            c.setName(k);
            return initiativeCategoryRepository.save(c);
        });
    }

    private Country getOrCreateCountry(String name, Map<String, Country> cache) {
        if (name.isEmpty()) name = "Unknown";
        return cache.computeIfAbsent(name, k -> {
            Country c = new Country();
            c.setName(k);
            return countryRepository.save(c);
        });
    }

    private Metric getOrCreateMetric(String name, Map<String, Metric> cache) {
        if (name.isEmpty()) name = "Unknown";
        return cache.computeIfAbsent(name, k -> {
            Metric m = new Metric();
            m.setName(k);
            return metricRepository.save(m);
        });
    }

    private PnLLine getOrCreatePnLLine(String name, Map<String, PnLLine> cache) {
        if (name.isEmpty()) name = "Unknown";
        return cache.computeIfAbsent(name, k -> {
            PnLLine p = new PnLLine();
            p.setName(k);
            return pnLLineRepository.save(p);
        });
    }

    private Vertical getOrCreateVertical(String name, Map<String, Vertical> cache) {
        if (name.isEmpty()) name = "Unknown";
        return cache.computeIfAbsent(name, k -> {
            Vertical v = new Vertical();
            v.setName(k);
            return verticalRepository.save(v);
        });
    }

    private double parseDouble(String value) {
        if (value == null || value.trim().isEmpty()) return 0.0;
        try {
            return Double.parseDouble(value.replace(",", ""));
        } catch (NumberFormatException e) {
            return 0.0;
        }
    }
}

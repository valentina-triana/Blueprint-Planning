package com.example.demo;

import com.example.demo.model.*;
import com.example.demo.repository.*;
import com.opencsv.CSVReader;
import com.opencsv.exceptions.CsvException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.InputStreamReader;
import java.util.*;

@Component
public class DataSeeder implements CommandLineRunner {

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

    private static final String[] MONTHS = {
        "2026-01", "2026-02", "2026-03", "2026-04", "2026-05", "2026-06",
        "2026-07", "2026-08", "2026-09", "2026-10", "2026-11", "2026-12"
    };

    @Override
    public void run(String... args) throws Exception {
        if (initiativeRepository.count() > 0) {
            System.out.println("✅ Data already seeded. Skipping.");
            return;
        }

        System.out.println("🌱 Seeding data from CSVs...");

        Map<String, Pod> pods = new HashMap<>();
        Map<String, InitiativeType> types = new HashMap<>();
        Map<String, InitiativeCategory> categories = new HashMap<>();
        Map<String, Country> countries = new HashMap<>();
        Map<String, Metric> metrics = new HashMap<>();
        Map<String, PnLLine> pnlLines = new HashMap<>();
        Map<String, Vertical> verticals = new HashMap<>();

        loadInitiativesFromCSV(pods, types, categories, countries, metrics, pnlLines, verticals);
        loadCannibalizationRulesFromCSV(countries, verticals, metrics);

        System.out.println("✅ Data seeding complete!");
    }

    private void loadInitiativesFromCSV(
            Map<String, Pod> pods,
            Map<String, InitiativeType> types,
            Map<String, InitiativeCategory> categories,
            Map<String, Country> countries,
            Map<String, Metric> metrics,
            Map<String, PnLLine> pnlLines,
            Map<String, Vertical> verticals) throws IOException, CsvException {

        ClassPathResource resource = new ClassPathResource("v2_-_model_append_-_Sheet1.csv");
        CSVReader reader = new CSVReader(new InputStreamReader(resource.getInputStream()));
        List<String[]> rows = reader.readAll();
        reader.close();

        if (rows.size() < 3) return;

        int loadedCount = 0;
        for (int i = 2; i < rows.size(); i++) {
            String[] row = rows.get(i);
            
            if (row.length < 82) {
                System.out.println("⚠️ Row " + i + " has only " + row.length + " columns, skipping");
                continue;
            }

            String leverCategory = get(row, 0);
            String podName = get(row, 1);
            String initiativeType = get(row, 2);
            String initiativeName = get(row, 3);
            String inputMetric = get(row, 5);
            String country = get(row, 7);
            String pnlLine = get(row, 10);
            String status = get(row, 11);

            if (initiativeName.isEmpty()) {
                continue;
            }
            
            if ("CC&S Adjustment".equalsIgnoreCase(leverCategory)) {
                continue;
            }

            Pod pod = getOrCreatePod(podName, pods);
            InitiativeType type = getOrCreateInitiativeType(initiativeType, types);
            InitiativeCategory category = getOrCreateInitiativeCategory(leverCategory, categories);
            Country countryObj = getOrCreateCountry(country, countries);
            Metric metricObj = getOrCreateMetric(inputMetric, metrics);
            PnLLine pnlLineObj = getOrCreatePnLLine(pnlLine, pnlLines);

            Initiative initiative = new Initiative();
            initiative.setName(initiativeName);
            initiative.setPod(pod);
            initiative.setInitiativeType(type);
            initiative.setInitiativeCategory(category);
            initiative.setCountry(countryObj);
            initiative.setMetric(metricObj);
            initiative.setPnLLine(pnlLineObj);
            initiative.setStatus(status.isEmpty() ? "PENDING_REVIEW" : status.toUpperCase().replace(" ", "_"));
            
            initiative = initiativeRepository.save(initiative);

            String[] verticalNames = {"Restaurants", "Turbo", "CPGs", "Ecom", "Others", "B2B"};
            for (int v = 0; v < 6; v++) {
                double pct = parseDouble(get(row, 12 + v));
                if (pct > 0) {
                    Vertical vertical = getOrCreateVertical(verticalNames[v], verticals);
                    InitiativeVerticalSplit split = new InitiativeVerticalSplit();
                    split.setInitiative(initiative);
                    split.setVertical(vertical);
                    split.setPercentage(pct);
                    initiativeVerticalSplitRepository.save(split);
                }
            }

            int monthsSaved = 0;
            // Load ALL 12 months regardless of values
            for (int m = 0; m < 12; m++) {
                double orders = parseDouble(get(row, 32 + m));
                double cost = parseDouble(get(row, 45 + m));
                double approvalPct = parseDouble(get(row, 70 + m));

                MonthlyProjection mp = new MonthlyProjection();
                mp.setInitiative(initiative);
                mp.setMonthYear(MONTHS[m]);
                mp.setIncrementalOrders(orders);
                mp.setIncrementalCost(cost);
                mp.setApprovalPct(approvalPct != 0 ? approvalPct : 100.0);
                // Calculate net orders with cannibalization
                double netOrders = calculateNetIncrementalOrders(initiative, orders);

                monthlyProjectionRepository.save(mp);
                monthsSaved++;
            }

            if (monthsSaved > 0) {
                loadedCount++;
            }
        }
        
        System.out.println("✅ Loaded " + loadedCount + " initiatives");
    }


    private double calculateNetIncrementalOrders(Initiative initiative, double grossOrders) {
        List<InitiativeVerticalSplit> splits = initiativeVerticalSplitRepository.findByInitiative(initiative);
        
        if (splits.isEmpty()) {
            return grossOrders;
        }
        
        double totalNet = 0.0;
        
        for (InitiativeVerticalSplit split : splits) {
            double grossForVertical = grossOrders * (split.getPercentage() / 100.0);
            
            Optional<CannibalizationRule> ruleOpt = cannibalizationRuleRepository
                .findByCountryAndVerticalAndMetric(
                    initiative.getCountry(),
                    split.getVertical(),
                    initiative.getMetric()
                );
            
            double cannibPct = ruleOpt.map(CannibalizationRule::getCannibalizationPct).orElse(0.0);
            double netForVertical = grossForVertical * (1.0 - cannibPct / 100.0);
            
            totalNet += netForVertical;
        }
        
        return totalNet;
    }
    private void loadCannibalizationRulesFromCSV(
            Map<String, Country> countries,
            Map<String, Vertical> verticals,
            Map<String, Metric> metrics) throws IOException, CsvException {

        ClassPathResource resource = new ClassPathResource("model_append - Sheet2.csv");
        CSVReader reader = new CSVReader(new InputStreamReader(resource.getInputStream()));
        List<String[]> rows = reader.readAll();
        reader.close();

        if (rows.size() < 3) return;

        String[] countryRow = rows.get(0);
        String[] verticalRow = rows.get(1);

        Map<Integer, String[]> colMap = new HashMap<>();
        for (int i = 1; i < countryRow.length; i++) {
            String countryName = countryRow[i].trim();
            String verticalName = verticalRow[i].trim();
            if (!countryName.isEmpty() && !verticalName.isEmpty()) {
                colMap.put(i, new String[]{countryName, verticalName});
            }
        }

        for (int i = 2; i < rows.size(); i++) {
            String[] row = rows.get(i);
            if (row.length == 0) continue;

            String metricName = row[0].trim();
            if (metricName.isEmpty()) continue;

            Metric metric = getOrCreateMetric(metricName, metrics);

            for (Map.Entry<Integer, String[]> entry : colMap.entrySet()) {
                int colIdx = entry.getKey();
                if (colIdx >= row.length) continue;

                String[] countryVertical = entry.getValue();
                String countryName = countryVertical[0];
                String verticalName = countryVertical[1];

                double pct = parseDouble(row[colIdx]);

                Country country = getOrCreateCountry(countryName, countries);
                Vertical vertical = getOrCreateVertical(verticalName, verticals);

                CannibalizationRule rule = new CannibalizationRule();
                rule.setCountry(country);
                rule.setVertical(vertical);
                rule.setMetric(metric);
                rule.setCannibalizationPct(pct);

                cannibalizationRuleRepository.save(rule);
            }
        }

        System.out.println("✓ Loaded cannibalization rules");
    }

    private String get(String[] row, int idx) {
        if (idx >= row.length) return "";
        return row[idx].trim();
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
        value = value.replace(",", "").replace("$", "").replace("%", "").trim();
        try {
            return Double.parseDouble(value);
        } catch (NumberFormatException e) {
            return 0.0;
        }
    }
}

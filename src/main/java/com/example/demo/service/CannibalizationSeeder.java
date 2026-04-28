package com.example.demo.service;

import com.example.demo.model.CannibalizationRule;
import com.example.demo.model.Country;
import com.example.demo.model.Metric;
import com.example.demo.model.Vertical;
import com.example.demo.repository.CannibalizationRuleRepository;
import com.example.demo.repository.CountryRepository;
import com.example.demo.repository.MetricRepository;
import com.example.demo.repository.VerticalRepository;
import com.opencsv.CSVReader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.io.FileReader;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
public class CannibalizationSeeder {

    private static final Logger log = LoggerFactory.getLogger(CannibalizationSeeder.class);

    // Each country occupies 6 consecutive columns; first country starts at col 1
    private static final int BLOCK_SIZE        = 6;
    private static final int FIRST_COUNTRY_COL = 1;

    // Normalize Sheet2 vertical names → Sheet1 vertical names (used by CsvSeederService)
    private static final Map<String, String> VERTICAL_NAME_MAP = Map.of(
            "Restaurants", "Rest",
            "E-commerce",  "Ecom"
    );

    private final CountryRepository           countryRepository;
    private final VerticalRepository          verticalRepository;
    private final MetricRepository            metricRepository;
    private final CannibalizationRuleRepository cannibalizationRuleRepository;

    public CannibalizationSeeder(CountryRepository countryRepository,
                                 VerticalRepository verticalRepository,
                                 MetricRepository metricRepository,
                                 CannibalizationRuleRepository cannibalizationRuleRepository) {
        this.countryRepository            = countryRepository;
        this.verticalRepository           = verticalRepository;
        this.metricRepository             = metricRepository;
        this.cannibalizationRuleRepository = cannibalizationRuleRepository;
    }

    public List<String> seed(String filePath) {
        List<String> errors = new ArrayList<>();
        int successCount    = 0;
        int failureCount    = 0;

        try (CSVReader reader = new CSVReader(new FileReader(filePath))) {
            List<String[]> rows = reader.readAll();

            // Row 0: country names at cols 1, 7, 13, 19, 25, 31, 37, 43, 49
            String[] countryRow = rows.get(0);
            List<String> countryNames = new ArrayList<>();
            for (int col = FIRST_COUNTRY_COL; col < countryRow.length; col += BLOCK_SIZE) {
                countryNames.add(countryRow[col].trim());
            }

            // Row 1: vertical names (same 6 repeat per country block)
            String[] verticalRow = rows.get(1);
            List<String> verticalNames = new ArrayList<>();
            for (int i = 0; i < BLOCK_SIZE; i++) {
                String raw = verticalRow[FIRST_COUNTRY_COL + i].trim();
                verticalNames.add(VERTICAL_NAME_MAP.getOrDefault(raw, raw));
            }

            // Data rows start at index 2
            for (int rowIdx = 2; rowIdx < rows.size(); rowIdx++) {
                String[] cols      = rows.get(rowIdx);
                String metricName  = cols[0].trim();

                if (metricName.isEmpty()) continue; // skip blank-metric trailing rows

                Metric metric = findOrCreateMetric(metricName);

                for (int countryIdx = 0; countryIdx < countryNames.size(); countryIdx++) {
                    int blockStart = FIRST_COUNTRY_COL + (countryIdx * BLOCK_SIZE);
                    Country country = findOrCreateCountry(countryNames.get(countryIdx));

                    for (int vi = 0; vi < BLOCK_SIZE; vi++) {
                        int colIdx = blockStart + vi;
                        if (colIdx >= cols.length) continue;

                        try {
                            double pct       = parsePercentage(cols[colIdx]);
                            Vertical vertical = findOrCreateVertical(verticalNames.get(vi));

                            // Upsert: update existing rule if present
                            CannibalizationRule rule = cannibalizationRuleRepository
                                    .findByCountryAndVerticalAndMetric(country, vertical, metric)
                                    .orElseGet(CannibalizationRule::new);

                            rule.setCountry(country);
                            rule.setVertical(vertical);
                            rule.setMetric(metric);
                            rule.setCannibalizationPct(pct);
                            cannibalizationRuleRepository.save(rule);
                            successCount++;

                        } catch (Exception e) {
                            failureCount++;
                            String msg = String.format("Row %d [%s / %s] skipped — %s",
                                    rowIdx, countryNames.get(countryIdx), verticalNames.get(vi), e.getMessage());
                            errors.add(msg);
                            log.warn(msg);
                        }
                    }
                }
            }

        } catch (Exception e) {
            String msg = "Fatal error reading CSV: " + e.getMessage();
            errors.add(msg);
            log.error(msg, e);
        }

        log.info("");
        log.info("╔══════════════════════════════════════════════════════╗");
        log.info("║       CANNIBALIZATION RULES — LOAD SUMMARY          ║");
        log.info("╠══════════════════════════════════════════════════════╣");
        log.info("║  Rules Created/Updated : {:>6}                      ║", successCount);
        log.info("║  Rules Failed          : {:>6}                      ║", failureCount);
        log.info("╚══════════════════════════════════════════════════════╝");
        log.info("");

        return errors;
    }

    // -------------------------------------------------------------------------
    // Catalog helpers (find or create)
    // -------------------------------------------------------------------------

    private Country findOrCreateCountry(String name) {
        return countryRepository.findByName(name)
                .orElseGet(() -> { Country c = new Country(); c.setName(name); return countryRepository.save(c); });
    }

    private Vertical findOrCreateVertical(String name) {
        return verticalRepository.findByName(name)
                .orElseGet(() -> { Vertical v = new Vertical(); v.setName(name); return verticalRepository.save(v); });
    }

    private Metric findOrCreateMetric(String name) {
        return metricRepository.findByName(name)
                .orElseGet(() -> { Metric m = new Metric(); m.setName(name); return metricRepository.save(m); });
    }

    // -------------------------------------------------------------------------
    // Parsing
    // -------------------------------------------------------------------------

    private double parsePercentage(String raw) {
        if (raw == null || raw.trim().isEmpty() || raw.trim().equalsIgnoreCase("NaN")) return 0.0;
        String cleaned = raw.replaceAll("[%\"\\s]", "");
        if (cleaned.isEmpty()) return 0.0;
        try {
            return Double.parseDouble(cleaned) / 100.0;
        } catch (NumberFormatException e) {
            return 0.0;
        }
    }
}

package com.example.demo.service;

import com.example.demo.model.*;
import com.example.demo.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class CalculationService {

    @Autowired
    private InitiativeVerticalSplitRepository verticalSplitRepository;

    @Autowired
    private CannibalizationRuleRepository cannibalizationRuleRepository;

    @Autowired
    private AovBupRepository aovBupRepository;

    @Autowired
    private MonthlyProjectionRepository monthlyProjectionRepository;

    // Original method without filter
    public Map<String, Double> calculateProjectionMetrics(MonthlyProjection projection, Initiative initiative) {
        return calculateProjectionMetrics(projection, initiative, new ArrayList<>());
    }

    // Method with vertical filter
    public Map<String, Double> calculateProjectionMetrics(MonthlyProjection projection, Initiative initiative, List<Vertical> verticalFilter) {
        Map<String, Double> result = new HashMap<>();
        
        double grossOrders = projection.getIncrementalOrders() != null ? projection.getIncrementalOrders() : 0.0;
        double approvalPct = projection.getApprovalPct() != null ? projection.getApprovalPct() : 100.0;
        double approvedGross = grossOrders * (approvalPct / 100.0);
        
        List<InitiativeVerticalSplit> splits = verticalSplitRepository.findByInitiative(initiative);
        
        // Filter splits if vertical filter is provided
        if (verticalFilter != null && !verticalFilter.isEmpty()) {
            splits = splits.stream()
                .filter(s -> verticalFilter.contains(s.getVertical()))
                .collect(Collectors.toList());
        }
        
        double totalNet = 0.0;
        double totalGmvGross = 0.0;
        double totalGmvNet = 0.0;
        
        for (InitiativeVerticalSplit split : splits) {
            double splitPct = split.getPercentage() / 100.0;
            double grossForVertical = approvedGross * splitPct;
            
            Optional<CannibalizationRule> cannibOpt = cannibalizationRuleRepository
                .findByCountryAndVerticalAndMetric(initiative.getCountry(), split.getVertical(), initiative.getMetric());
            double cannibPct = cannibOpt.map(c -> c.getCannibalizationPct() / 100.0).orElse(0.0);
            
            double cannibForVertical = grossForVertical * cannibPct;
            double netForVertical = grossForVertical - cannibForVertical;
            
            totalNet += netForVertical;
            
            Optional<AovBup> aovOpt = aovBupRepository.findByCountryAndVerticalAndMonthYear(
                initiative.getCountry(), split.getVertical(), projection.getMonthYear()
            );
            double aov = aovOpt.map(AovBup::getAov).orElse(0.0);
            
            if (aov > 0) {
                totalGmvGross += grossForVertical * aov;
                totalGmvNet += netForVertical * aov;
            }
        }
        
        result.put("gross", approvedGross);
        result.put("net", totalNet);
        result.put("cannib", approvedGross - totalNet);
        result.put("gmvGross", totalGmvGross);
        result.put("gmvNet", totalGmvNet);
        result.put("gmvCannib", totalGmvGross - totalGmvNet);
        
        return result;
    }

    public Map<String, Double> calculateCountryMonthMetrics(
        List<Initiative> initiatives,
        String monthYear,
        Vertical verticalFilter
    ) {
        Map<String, Double> totals = new HashMap<>();
        totals.put("gross", 0.0);
        totals.put("net", 0.0);
        totals.put("cannib", 0.0);
        totals.put("gmvGross", 0.0);
        totals.put("gmvNet", 0.0);
        totals.put("gmvCannib", 0.0);
        
        for (Initiative init : initiatives) {
            List<MonthlyProjection> projections = monthlyProjectionRepository.findByInitiative(init);
            MonthlyProjection projection = projections.stream()
                .filter(p -> p.getMonthYear().equals(monthYear))
                .findFirst()
                .orElse(null);
            
            if (projection == null) continue;
            
            if (verticalFilter != null) {
                List<InitiativeVerticalSplit> splits = verticalSplitRepository.findByInitiative(init);
                boolean hasVertical = splits.stream()
                    .anyMatch(s -> s.getVertical().getId().equals(verticalFilter.getId()));
                if (!hasVertical) continue;
            }
            
            Map<String, Double> metrics = calculateProjectionMetrics(projection, init);
            
            totals.put("gross", totals.get("gross") + metrics.get("gross"));
            totals.put("net", totals.get("net") + metrics.get("net"));
            totals.put("cannib", totals.get("cannib") + metrics.get("cannib"));
            totals.put("gmvGross", totals.get("gmvGross") + metrics.get("gmvGross"));
            totals.put("gmvNet", totals.get("gmvNet") + metrics.get("gmvNet"));
            totals.put("gmvCannib", totals.get("gmvCannib") + metrics.get("gmvCannib"));
        }
        
        return totals;
    }

    public double getCcsGmv(Country country, String monthYear, Vertical vertical, double ccsOrders) {
        Optional<AovCcs> aovOpt = aovCcsRepository.findByCountryAndVerticalAndMonthYear(country, vertical, monthYear);
        double aov = aovOpt.map(AovCcs::getAov).orElse(0.0);
        return ccsOrders * aov;
    }

    public double getTargetGmv(Country country, String monthYear, Vertical vertical, double targetOrders) {
        Optional<AovTarget> aovOpt = aovTargetRepository.findByCountryAndVerticalAndMonthYear(country, vertical, monthYear);
        double aov = aovOpt.map(AovTarget::getAov).orElse(0.0);
        return targetOrders * aov;
    }

    @Autowired
    private AovCcsRepository aovCcsRepository;

    @Autowired
    private AovTargetRepository aovTargetRepository;
}

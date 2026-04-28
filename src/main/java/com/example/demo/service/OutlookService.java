package com.example.demo.service;

import com.example.demo.model.*;
import com.example.demo.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.*;

@Service
public class OutlookService {

    @Autowired
    private CcsOrdersRepository ccsOrdersRepository;

    @Autowired
    private InitiativeRepository initiativeRepository;

    @Autowired
    private MonthlyProjectionRepository monthlyProjectionRepository;

    @Autowired
    private TopDownTargetRepository topDownTargetRepository;

    @Autowired
    private PlanningCycleRepository planningCycleRepository;

    @Autowired
    private CountryRepository countryRepository;

    @Autowired
    private VerticalRepository verticalRepository;
    
    @Autowired
    private CalculationService calculationService;

    public Map<String, Object> calculateOutlook(Long countryId) {
        Optional<Country> countryOpt = countryRepository.findById(countryId);
        if (!countryOpt.isPresent()) {
            throw new RuntimeException("Country not found");
        }
        Country country = countryOpt.get();

        Optional<PlanningCycle> cycleOpt = planningCycleRepository.findByIsActive(true);
        if (!cycleOpt.isPresent()) {
            throw new RuntimeException("No active planning cycle");
        }
        PlanningCycle cycle = cycleOpt.get();

        List<String> months = getMonthsFromCycle(cycle);
        
        Map<String, Object> result = new HashMap<>();
        result.put("country", country.getName());
        result.put("planningCycle", cycle.getCycleName());
        result.put("months", months);
        
        Map<String, Object> totalData = calculateTotalOutlook(country, months, cycle);
        
        result.put("total", totalData);
        
        return result;
    }

    private Map<String, Object> calculateTotalOutlook(Country country, List<String> months, PlanningCycle cycle) {
        Map<String, Object> data = new HashMap<>();
        data.put("vertical", "TOTAL");
        
        Map<String, Double> ccsMonthly = new HashMap<>();
        Map<String, Double> initiativesGrossMonthly = new HashMap<>();
        Map<String, Double> cannibalizationMonthly = new HashMap<>();
        Map<String, Double> initiativesNetMonthly = new HashMap<>();
        Map<String, Double> outlookMonthly = new HashMap<>();
        Map<String, Double> targetMonthly = new HashMap<>();
        Map<String, Double> gapMonthly = new HashMap<>();
        
        Map<String, Double> ccsGmvMonthly = new HashMap<>();
        Map<String, Double> initiativesGrossGmvMonthly = new HashMap<>();
        Map<String, Double> cannibalizationGmvMonthly = new HashMap<>();
        Map<String, Double> initiativesNetGmvMonthly = new HashMap<>();
        Map<String, Double> outlookGmvMonthly = new HashMap<>();
        Map<String, Double> targetGmvMonthly = new HashMap<>();
        Map<String, Double> gapGmvMonthly = new HashMap<>();
        
        double totalCcs = 0;
        double totalInitiativesGross = 0;
        double totalCannibalization = 0;
        double totalInitiativesNet = 0;
        double totalOutlook = 0;
        double totalTarget = 0;
        
        double totalCcsGmv = 0;
        double totalInitiativesGrossGmv = 0;
        double totalCannibalizationGmv = 0;
        double totalInitiativesNetGmv = 0;
        double totalOutlookGmv = 0;
        double totalTargetGmv = 0;
        
        List<Initiative> initiatives = initiativeRepository.findByCountry(country);
        
        for (String monthYear : months) {
            // Calculate initiatives using CalculationService
            Map<String, Double> initMetrics = calculationService.calculateCountryMonthMetrics(
                initiatives, monthYear, null
            );
            
            double monthInitGross = initMetrics.get("gross");
            double monthInitNet = initMetrics.get("net");
            double monthCannib = initMetrics.get("cannib");
            double monthInitGrossGmv = initMetrics.get("gmvGross");
            double monthInitNetGmv = initMetrics.get("gmvNet");
            double monthCannibGmv = initMetrics.get("gmvCannib");
            
            // Get CC&S across all verticals
            double monthCcs = getAllCcsForMonth(country, monthYear);
            
            // Get CC&S GMV across all verticals
            double monthCcsGmv = 0.0;
            List<Vertical> verticals = verticalRepository.findAll();
            for (Vertical vertical : verticals) {
                double ccsForVertical = getCcsForVertical(country, monthYear, vertical);
                monthCcsGmv += calculationService.getCcsGmv(country, monthYear, vertical, ccsForVertical);
            }
            
            // Get targets
            double monthTarget = getAllTargets(country, monthYear, cycle);
            
            // Get target GMV
            double monthTargetGmv = 0.0;
            for (Vertical vertical : verticals) {
                double targetForVertical = getTargetForVertical(country, monthYear, vertical, cycle);
                monthTargetGmv += calculationService.getTargetGmv(country, monthYear, vertical, targetForVertical);
            }
            
            double monthOutlook = monthCcs + monthInitNet;
            double monthGap = monthTarget - monthOutlook;
            
            double monthOutlookGmv = monthCcsGmv + monthInitNetGmv;
            double monthGapGmv = monthTargetGmv - monthOutlookGmv;
            
            ccsMonthly.put(monthYear, monthCcs);
            initiativesGrossMonthly.put(monthYear, monthInitGross);
            cannibalizationMonthly.put(monthYear, monthCannib);
            initiativesNetMonthly.put(monthYear, monthInitNet);
            outlookMonthly.put(monthYear, monthOutlook);
            targetMonthly.put(monthYear, monthTarget);
            gapMonthly.put(monthYear, monthGap);
            
            ccsGmvMonthly.put(monthYear, monthCcsGmv);
            initiativesGrossGmvMonthly.put(monthYear, monthInitGrossGmv);
            cannibalizationGmvMonthly.put(monthYear, monthCannibGmv);
            initiativesNetGmvMonthly.put(monthYear, monthInitNetGmv);
            outlookGmvMonthly.put(monthYear, monthOutlookGmv);
            targetGmvMonthly.put(monthYear, monthTargetGmv);
            gapGmvMonthly.put(monthYear, monthGapGmv);
            
            totalCcs += monthCcs;
            totalInitiativesGross += monthInitGross;
            totalCannibalization += monthCannib;
            totalInitiativesNet += monthInitNet;
            totalOutlook += monthOutlook;
            totalTarget += monthTarget;
            
            totalCcsGmv += monthCcsGmv;
            totalInitiativesGrossGmv += monthInitGrossGmv;
            totalCannibalizationGmv += monthCannibGmv;
            totalInitiativesNetGmv += monthInitNetGmv;
            totalOutlookGmv += monthOutlookGmv;
            totalTargetGmv += monthTargetGmv;
        }
        
        data.put("ccs", ccsMonthly);
        data.put("initiativesGross", initiativesGrossMonthly);
        data.put("cannibalization", cannibalizationMonthly);
        data.put("initiativesNet", initiativesNetMonthly);
        data.put("outlook", outlookMonthly);
        data.put("target", targetMonthly);
        data.put("gap", gapMonthly);
        
        data.put("totalCcs", totalCcs);
        data.put("totalInitiativesGross", totalInitiativesGross);
        data.put("totalCannibalization", totalCannibalization);
        data.put("totalInitiativesNet", totalInitiativesNet);
        data.put("totalOutlook", totalOutlook);
        data.put("totalTarget", totalTarget);
        data.put("totalGap", totalTarget - totalOutlook);
        
        data.put("ccsGmv", ccsGmvMonthly);
        data.put("initiativesGrossGmv", initiativesGrossGmvMonthly);
        data.put("cannibalizationGmv", cannibalizationGmvMonthly);
        data.put("initiativesNetGmv", initiativesNetGmvMonthly);
        data.put("outlookGmv", outlookGmvMonthly);
        data.put("targetGmv", targetGmvMonthly);
        data.put("gapGmv", gapGmvMonthly);
        
        data.put("totalCcsGmv", totalCcsGmv);
        data.put("totalInitiativesGrossGmv", totalInitiativesGrossGmv);
        data.put("totalCannibalizationGmv", totalCannibalizationGmv);
        data.put("totalInitiativesNetGmv", totalInitiativesNetGmv);
        data.put("totalOutlookGmv", totalOutlookGmv);
        data.put("totalTargetGmv", totalTargetGmv);
        data.put("totalGapGmv", totalTargetGmv - totalOutlookGmv);
        
        return data;
    }

    public List<Map<String, Object>> getInitiativeDetail(Long countryId, String monthYear) {
        Optional<Country> countryOpt = countryRepository.findById(countryId);
        if (!countryOpt.isPresent()) {
            throw new RuntimeException("Country not found");
        }
        Country country = countryOpt.get();
        
        List<Map<String, Object>> result = new ArrayList<>();
        List<Initiative> initiatives = initiativeRepository.findByCountry(country);
        
        for (Initiative init : initiatives) {
            List<MonthlyProjection> projections = monthlyProjectionRepository.findByInitiative(init);
            
            for (MonthlyProjection proj : projections) {
                if (proj.getMonthYear().equals(monthYear)) {
                    // Calculate using CalculationService
                    Map<String, Double> metrics = calculationService.calculateProjectionMetrics(proj, init);
                    
                    Map<String, Object> detail = new HashMap<>();
                    detail.put("initiative", init.getName());
                    detail.put("metric", init.getMetric().getName());
                    detail.put("gross", metrics.get("gross"));
                    detail.put("cannibalization", metrics.get("cannib"));
                    detail.put("net", metrics.get("net"));
                    detail.put("gmvGross", metrics.get("gmvGross"));
                    detail.put("gmvCannibalization", metrics.get("gmvCannib"));
                    detail.put("gmvNet", metrics.get("gmvNet"));
                    
                    result.add(detail);
                }
            }
        }
        
        return result;
    }

    private List<String> getMonthsFromCycle(PlanningCycle cycle) {
        List<String> months = new ArrayList<>();
        YearMonth start = YearMonth.parse(cycle.getStartMonth());
        for (int i = 0; i < cycle.getMonthCount(); i++) {
            months.add(start.plusMonths(i).toString());
        }
        return months;
    }

    private double getAllCcsForMonth(Country country, String monthYear) {
        YearMonth ym = YearMonth.parse(monthYear);
        LocalDate startDate = ym.atDay(1);
        LocalDate endDate = ym.atEndOfMonth();
        
        List<CcsOrders> records = ccsOrdersRepository.findByCountry(country);
        
        return records.stream()
            .filter(r -> !r.getDate().isBefore(startDate) && !r.getDate().isAfter(endDate))
            .mapToDouble(CcsOrders::getOrders)
            .sum();
    }

    private double getCcsForVertical(Country country, String monthYear, Vertical vertical) {
        YearMonth ym = YearMonth.parse(monthYear);
        LocalDate startDate = ym.atDay(1);
        LocalDate endDate = ym.atEndOfMonth();
        
        List<CcsOrders> records = ccsOrdersRepository.findByCountryAndVertical(country, vertical);
        
        return records.stream()
            .filter(r -> !r.getDate().isBefore(startDate) && !r.getDate().isAfter(endDate))
            .mapToDouble(CcsOrders::getOrders)
            .sum();
    }

    private double getAllTargets(Country country, String monthYear, PlanningCycle cycle) {
        List<Vertical> verticals = verticalRepository.findAll();
        double total = 0.0;
        
        for (Vertical vertical : verticals) {
            Optional<TopDownTarget> targetOpt = topDownTargetRepository
                .findByCountryAndVerticalAndMonthYearAndPlanningCycle(country, vertical, monthYear, cycle);
            total += targetOpt.map(TopDownTarget::getTargetOrders).orElse(0.0);
        }
        
        return total;
    }

    private double getTargetForVertical(Country country, String monthYear, Vertical vertical, PlanningCycle cycle) {
        Optional<TopDownTarget> targetOpt = topDownTargetRepository
            .findByCountryAndVerticalAndMonthYearAndPlanningCycle(country, vertical, monthYear, cycle);
        return targetOpt.map(TopDownTarget::getTargetOrders).orElse(0.0);
    }
}

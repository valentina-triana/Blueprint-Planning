package com.example.demo.service;

import com.example.demo.model.*;
import com.example.demo.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class GrowthWalkService {

    @Autowired
    private InitiativeRepository initiativeRepository;

    @Autowired
    private MonthlyProjectionRepository monthlyProjectionRepository;

    @Autowired
    private CountryRepository countryRepository;

    @Autowired
    private CcsOrdersRepository ccsOrdersRepository;

    @Autowired
    private TopDownTargetRepository topDownTargetRepository;

    @Autowired
    private PlanningCycleRepository planningCycleRepository;
    
    @Autowired
    private CalculationService calculationService;
    
    @Autowired
    private VerticalRepository verticalRepository;

    public Map<String, Object> buildGrowthWalk(String quarter, String country, String walkBy, List<String> verticalNames) {
        return getGrowthWalkData(quarter, country, walkBy, verticalNames);
    }

    public Map<String, Object> getGrowthWalkData(String quarter, String country, String walkBy, List<String> verticalNames) {
        List<String> months = getMonthsForQuarter(quarter);
        
        List<Initiative> initiatives;
        Country countryObj = null;
        if (country != null && !country.isEmpty()) {
            countryObj = countryRepository.findByName(country)
                .orElseThrow(() -> new RuntimeException("Country not found: " + country));
            initiatives = initiativeRepository.findByCountry(countryObj);
        } else {
            initiatives = initiativeRepository.findAll();
        }

        // Get vertical filter objects
        List<Vertical> verticalFilter = new ArrayList<>();
        if (verticalNames != null && !verticalNames.isEmpty()) {
            verticalFilter = verticalRepository.findAll().stream()
                .filter(v -> verticalNames.contains(v.getName()))
                .collect(Collectors.toList());
        }

        Map<String, Map<String, Object>> groupedData = new HashMap<>();
        
        for (Initiative init : initiatives) {
            String groupKey = walkBy.equals("pod") 
                ? (init.getPod() != null ? init.getPod().getName() : "Unknown")
                : (init.getInitiativeCategory() != null ? init.getInitiativeCategory().getName() : "Unknown");

            if (!groupedData.containsKey(groupKey)) {
                Map<String, Object> group = new HashMap<>();
                group.put("name", groupKey);
                group.put("types", new HashMap<String, Map<String, Object>>());
                groupedData.put(groupKey, group);
            }

            Map<String, Map<String, Object>> types = 
                (Map<String, Map<String, Object>>) groupedData.get(groupKey).get("types");

            String typeKey = init.getInitiativeType() != null 
                ? init.getInitiativeType().getName() 
                : "Unknown";

            if (!types.containsKey(typeKey)) {
                Map<String, Object> type = new HashMap<>();
                type.put("name", typeKey);
                type.put("initiatives", new ArrayList<Map<String, Object>>());
                types.put(typeKey, type);
            }

            List<Map<String, Object>> initiativesList = 
                (List<Map<String, Object>>) types.get(typeKey).get("initiatives");

            Map<String, Object> initiativeData = new HashMap<>();
            initiativeData.put("name", init.getName());

            List<MonthlyProjection> projections = monthlyProjectionRepository.findByInitiative(init);

            Map<String, Double> grossByMonth = new HashMap<>();
            Map<String, Double> netByMonth = new HashMap<>();
            double grossQuarterTotal = 0.0;
            double netQuarterTotal = 0.0;

            for (MonthlyProjection proj : projections) {
                if (months.contains(proj.getMonthYear())) {
                    Map<String, Double> metrics = calculationService.calculateProjectionMetrics(proj, init, verticalFilter);
                    
                    double gross = metrics.get("gross");
                    double net = metrics.get("net");

                    grossByMonth.put(proj.getMonthYear(), gross);
                    netByMonth.put(proj.getMonthYear(), net);

                    grossQuarterTotal += gross;
                    netQuarterTotal += net;
                }
            }

            initiativeData.put("grossByMonth", grossByMonth);
            initiativeData.put("netByMonth", netByMonth);
            initiativeData.put("grossQuarterTotal", grossQuarterTotal);
            initiativeData.put("netQuarterTotal", netQuarterTotal);

            initiativesList.add(initiativeData);
        }

        List<Map<String, Object>> leverCategories = new ArrayList<>();
        Map<String, Double> totalGrossByMonth = new HashMap<>();
        Map<String, Double> totalNetByMonth = new HashMap<>();
        double totalGrossQuarter = 0.0;
        double totalNetQuarter = 0.0;

        for (String month : months) {
            totalGrossByMonth.put(month, 0.0);
            totalNetByMonth.put(month, 0.0);
        }

        for (Map.Entry<String, Map<String, Object>> groupEntry : groupedData.entrySet()) {
            Map<String, Object> group = groupEntry.getValue();
            Map<String, Map<String, Object>> types = (Map<String, Map<String, Object>>) group.get("types");

            List<Map<String, Object>> initiativeTypes = new ArrayList<>();

            for (Map.Entry<String, Map<String, Object>> typeEntry : types.entrySet()) {
                Map<String, Object> type = typeEntry.getValue();
                List<Map<String, Object>> inits = (List<Map<String, Object>>) type.get("initiatives");

                for (Map<String, Object> init : inits) {
                    Map<String, Double> grossByMonth = (Map<String, Double>) init.get("grossByMonth");
                    Map<String, Double> netByMonth = (Map<String, Double>) init.get("netByMonth");

                    for (String month : months) {
                        totalGrossByMonth.put(month, totalGrossByMonth.get(month) + grossByMonth.getOrDefault(month, 0.0));
                        totalNetByMonth.put(month, totalNetByMonth.get(month) + netByMonth.getOrDefault(month, 0.0));
                    }

                    totalGrossQuarter += (Double) init.get("grossQuarterTotal");
                    totalNetQuarter += (Double) init.get("netQuarterTotal");
                }

                initiativeTypes.add(type);
            }

            group.put("initiativeTypes", initiativeTypes);
            leverCategories.add(group);
        }

        Map<String, Object> result = new HashMap<>();
        result.put("leverCategories", leverCategories);
        result.put("months", months);
        result.put("totalGrossByMonth", totalGrossByMonth);
        result.put("totalNetByMonth", totalNetByMonth);
        result.put("totalGrossQuarter", totalGrossQuarter);
        result.put("totalNetQuarter", totalNetQuarter);

        // Add chart data with vertical filter
        if (countryObj != null) {
            Optional<PlanningCycle> cycleOpt = planningCycleRepository.findByIsActive(true);
            if (cycleOpt.isPresent()) {
                PlanningCycle cycle = cycleOpt.get();

                List<String> historicalMonths = new ArrayList<>();
                YearMonth firstPlanMonth = YearMonth.parse(months.get(0));
                for (int i = 6; i > 0; i--) {
                    historicalMonths.add(firstPlanMonth.minusMonths(i).toString());
                }
                
                Map<String, Double> historicalCcsData = new HashMap<>();
                for (String month : historicalMonths) {
                    double ccs = getCcsForMonth(countryObj, month, verticalFilter);
                    historicalCcsData.put(month, ccs);
                }
                result.put("historicalMonths", historicalMonths);
                result.put("historicalCcsData", historicalCcsData);
                
                Map<String, Double> historicalYoY = new HashMap<>();
                for (String month : historicalMonths) {
                    YearMonth ym = YearMonth.parse(month);
                    YearMonth priorYm = ym.minusYears(1);
                    String priorMonth = priorYm.toString();
                    
                    double current = historicalCcsData.getOrDefault(month, 0.0);
                    double prior = getCcsForMonth(countryObj, priorMonth, verticalFilter);
                    
                    double yoy = prior > 0 ? ((current / prior - 1.0) * 100.0) : 0.0;
                    historicalYoY.put(month, yoy);
                }
                result.put("historicalYoY", historicalYoY);

                Map<String, Double> ccsData = new HashMap<>();
                for (String month : months) {
                    double ccs = getCcsForMonth(countryObj, month, verticalFilter);
                    ccsData.put(month, ccs);
                }
                result.put("ccsData", ccsData);

                Map<String, Double> targetData = new HashMap<>();
                for (String month : months) {
                    double target = getTargetForMonth(countryObj, month, cycle, verticalFilter);
                    targetData.put(month, target);
                }
                result.put("targetData", targetData);

                Map<String, Double> bottomsUpData = new HashMap<>();
                for (String month : months) {
                    double ccs = ccsData.getOrDefault(month, 0.0);
                    double netInit = totalNetByMonth.getOrDefault(month, 0.0);
                    bottomsUpData.put(month, ccs + netInit);
                }
                result.put("bottomsUpData", bottomsUpData);

                Map<String, Double> yoyCcsGrowth = new HashMap<>();
                Map<String, Double> yoyBupGrowth = new HashMap<>();
                Map<String, Double> yoyTargetGrowth = new HashMap<>();

                for (String month : months) {
                    YearMonth ym = YearMonth.parse(month);
                    YearMonth priorYm = ym.minusYears(1);
                    String priorMonth = priorYm.toString();
                    
                    double priorCcs = getCcsForMonth(countryObj, priorMonth, verticalFilter);
                    double currentCcs = ccsData.getOrDefault(month, 0.0);
                    double currentBup = bottomsUpData.getOrDefault(month, 0.0);
                    double currentTarget = targetData.getOrDefault(month, 0.0);

                    double yoyCcs = priorCcs > 0 ? ((currentCcs / priorCcs - 1.0) * 100.0) : 0.0;
                    double yoyBup = priorCcs > 0 ? ((currentBup / priorCcs - 1.0) * 100.0) : 0.0;
                    double yoyTarget = priorCcs > 0 ? ((currentTarget / priorCcs - 1.0) * 100.0) : 0.0;

                    yoyCcsGrowth.put(month, yoyCcs);
                    yoyBupGrowth.put(month, yoyBup);
                    yoyTargetGrowth.put(month, yoyTarget);
                }

                result.put("yoyCcsGrowth", yoyCcsGrowth);
                result.put("yoyBupGrowth", yoyBupGrowth);
                result.put("yoyTargetGrowth", yoyTargetGrowth);
            }
        }

        return result;
    }

    private double getCcsForMonth(Country country, String monthYear, List<Vertical> verticalFilter) {
        YearMonth ym = YearMonth.parse(monthYear);
        LocalDate startDate = ym.atDay(1);
        LocalDate endDate = ym.atEndOfMonth();
        
        List<CcsOrders> records = ccsOrdersRepository.findByCountry(country);
        
        return records.stream()
            .filter(r -> !r.getDate().isBefore(startDate) && !r.getDate().isAfter(endDate))
            .filter(r -> verticalFilter.isEmpty() || verticalFilter.contains(r.getVertical()))
            .mapToDouble(CcsOrders::getOrders)
            .sum();
    }

    private double getTargetForMonth(Country country, String monthYear, PlanningCycle cycle, List<Vertical> verticalFilter) {
        List<TopDownTarget> targets = topDownTargetRepository.findAll().stream()
            .filter(t -> t.getCountry().getId().equals(country.getId()))
            .filter(t -> t.getMonthYear().equals(monthYear))
            .filter(t -> t.getPlanningCycle().getId().equals(cycle.getId()))
            .filter(t -> verticalFilter.isEmpty() || verticalFilter.contains(t.getVertical()))
            .collect(Collectors.toList());
        
        return targets.stream()
            .mapToDouble(TopDownTarget::getTargetOrders)
            .sum();
    }

    private List<String> getMonthsForQuarter(String quarter) {
        switch (quarter) {
            case "Q1": return List.of("2026-01", "2026-02", "2026-03");
            case "Q2": return List.of("2026-04", "2026-05", "2026-06");
            case "Q3": return List.of("2026-07", "2026-08", "2026-09");
            case "Q4": return List.of("2026-10", "2026-11", "2026-12");
            default: return List.of("2026-01", "2026-02", "2026-03");
        }
    }
}

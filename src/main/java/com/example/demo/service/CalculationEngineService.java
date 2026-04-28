package com.example.demo.service;

import com.example.demo.model.*;
import com.example.demo.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class CalculationEngineService {

    @Autowired
    private CannibalizationRuleRepository cannibalizationRuleRepository;

    @Autowired
    private InitiativeVerticalSplitRepository initiativeVerticalSplitRepository;

    @Autowired
    private MonthlyProjectionRepository monthlyProjectionRepository;

    @Autowired
    private InitiativeRepository initiativeRepository;

    public void recalculate(Long initiativeId) {
        Initiative initiative = initiativeRepository.findById(initiativeId).orElse(null);
        if (initiative == null) return;
        
        recalculateNetOrders(initiative);
    }

    public void recalculateNetOrders(Initiative initiative) {
        List<MonthlyProjection> projections = monthlyProjectionRepository.findByInitiative(initiative);
        List<InitiativeVerticalSplit> splits = initiativeVerticalSplitRepository.findByInitiative(initiative);

        Map<Long, Double> splitMap = new HashMap<>();
        for (InitiativeVerticalSplit split : splits) {
            splitMap.put(split.getVertical().getId(), split.getPercentage());
        }

        for (MonthlyProjection projection : projections) {
            double grossOrders = projection.getIncrementalOrders() != null ? projection.getIncrementalOrders() : 0.0;
            double netOrders = grossOrders;

            for (Map.Entry<Long, Double> entry : splitMap.entrySet()) {
                Long verticalId = entry.getKey();
                Double splitPct = entry.getValue();

                Vertical vertical = new Vertical();
                vertical.setId(verticalId);

                Optional<CannibalizationRule> ruleOpt = cannibalizationRuleRepository.findByCountryAndVerticalAndMetric(
                        initiative.getCountry(), vertical, initiative.getMetric());

                if (ruleOpt.isPresent()) {
                    CannibalizationRule rule = ruleOpt.get();
                    double canibPct = rule.getCannibalizationPct() != null ? rule.getCannibalizationPct() : 0.0;
                    netOrders -= grossOrders * (splitPct / 100.0) * (canibPct / 100.0);
                }
            }

            monthlyProjectionRepository.save(projection);
        }
    }

    public void applyApprovalPercentage(Initiative initiative, Double approvalPct) {
        List<MonthlyProjection> projections = monthlyProjectionRepository.findByInitiative(initiative);

        for (MonthlyProjection projection : projections) {
            projection.setApprovalPct(approvalPct != null ? approvalPct : 100.0);
            monthlyProjectionRepository.save(projection);
        }
    }
}

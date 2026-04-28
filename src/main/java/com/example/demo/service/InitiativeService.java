package com.example.demo.service;

import com.example.demo.model.Initiative;
import com.example.demo.model.InitiativeVerticalSplit;
import com.example.demo.model.MonthlyProjection;
import com.example.demo.repository.InitiativeRepository;
import com.example.demo.repository.InitiativeVerticalSplitRepository;
import com.example.demo.repository.MonthlyProjectionRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class InitiativeService {

    private final InitiativeRepository initiativeRepository;
    private final MonthlyProjectionRepository monthlyProjectionRepository;
    private final InitiativeVerticalSplitRepository initiativeVerticalSplitRepository;
    private final CalculationEngineService calculationEngineService;

    public InitiativeService(InitiativeRepository initiativeRepository,
                             MonthlyProjectionRepository monthlyProjectionRepository,
                             InitiativeVerticalSplitRepository initiativeVerticalSplitRepository,
                             CalculationEngineService calculationEngineService) {
        this.initiativeRepository = initiativeRepository;
        this.monthlyProjectionRepository = monthlyProjectionRepository;
        this.initiativeVerticalSplitRepository = initiativeVerticalSplitRepository;
        this.calculationEngineService = calculationEngineService;
    }

    public List<Initiative> getAllInitiatives() {
        return initiativeRepository.findAll();
    }

    public List<MonthlyProjection> getAllProjections() {
        return monthlyProjectionRepository.findAll();
    }

    public Initiative saveInitiativeData(Initiative initiative) {
        Initiative saved = initiativeRepository.save(initiative);
        calculationEngineService.recalculate(saved.getId());
        return initiativeRepository.findById(saved.getId()).orElse(saved);
    }

    public MonthlyProjection saveInitiativeData(MonthlyProjection projection) {
        MonthlyProjection saved = monthlyProjectionRepository.save(projection);
        calculationEngineService.recalculate(saved.getInitiative().getId());
        return monthlyProjectionRepository.findById(saved.getId()).orElse(saved);
    }

    public InitiativeVerticalSplit saveInitiativeData(InitiativeVerticalSplit split) {
        InitiativeVerticalSplit saved = initiativeVerticalSplitRepository.save(split);
        calculationEngineService.recalculate(saved.getInitiative().getId());
        return initiativeVerticalSplitRepository.findById(saved.getId()).orElse(saved);
    }
}

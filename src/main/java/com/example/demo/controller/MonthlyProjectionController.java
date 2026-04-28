package com.example.demo.controller;

import com.example.demo.model.MonthlyProjection;
import com.example.demo.service.InitiativeService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/monthly-projections")
public class MonthlyProjectionController {

    private final InitiativeService initiativeService;

    public MonthlyProjectionController(InitiativeService initiativeService) {
        this.initiativeService = initiativeService;
    }

    @GetMapping
    public List<MonthlyProjection> getAll() {
        return initiativeService.getAllProjections();
    }

    @PostMapping
    public MonthlyProjection save(@RequestBody MonthlyProjection projection) {
        return initiativeService.saveInitiativeData(projection);
    }
}

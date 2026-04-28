package com.example.demo.controller;

import com.example.demo.model.Initiative;
import com.example.demo.service.InitiativeService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/initiatives")
public class InitiativeController {

    private final InitiativeService initiativeService;

    public InitiativeController(InitiativeService initiativeService) {
        this.initiativeService = initiativeService;
    }

    @GetMapping
    public List<Initiative> getAll() {
        return initiativeService.getAllInitiatives();
    }

    @PostMapping
    public Initiative save(@RequestBody Initiative initiative) {
        return initiativeService.saveInitiativeData(initiative);
    }
}

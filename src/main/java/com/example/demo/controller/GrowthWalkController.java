package com.example.demo.controller;

import com.example.demo.model.Country;
import com.example.demo.model.Vertical;
import com.example.demo.repository.CountryRepository;
import com.example.demo.repository.VerticalRepository;
import com.example.demo.service.GrowthWalkService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api")
public class GrowthWalkController {

    private final GrowthWalkService growthWalkService;
    private final CountryRepository countryRepository;
    private final VerticalRepository verticalRepository;

    public GrowthWalkController(GrowthWalkService growthWalkService,
                                CountryRepository countryRepository,
                                VerticalRepository verticalRepository) {
        this.growthWalkService = growthWalkService;
        this.countryRepository = countryRepository;
        this.verticalRepository = verticalRepository;
    }

    @GetMapping("/growth-walk")
    public Map<String, Object> getGrowthWalk(
            @RequestParam(required = false) String country,
            @RequestParam(required = false, defaultValue = "Q2") String quarter,
            @RequestParam(required = false, defaultValue = "category") String walkBy,
            @RequestParam(required = false) List<String> verticals) {
        return growthWalkService.buildGrowthWalk(quarter, country, walkBy, verticals);
    }

    @GetMapping("/countries")
    public List<String> getCountries() {
        return countryRepository.findAll().stream()
                .map(Country::getName)
                .filter(name -> name != null && !name.isBlank())
                .sorted(Comparator.naturalOrder())
                .collect(Collectors.toList());
    }

    @GetMapping("/verticals")
    public List<String> getVerticals() {
        return verticalRepository.findAll().stream()
                .map(Vertical::getName)
                .filter(name -> name != null && !name.isBlank())
                .sorted(Comparator.naturalOrder())
                .collect(Collectors.toList());
    }
}

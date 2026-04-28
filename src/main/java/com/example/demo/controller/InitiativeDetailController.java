package com.example.demo.controller;

import com.example.demo.service.OutlookService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/initiative-detail")
public class InitiativeDetailController {

    @Autowired
    private OutlookService outlookService;

    @GetMapping("/country/{countryId}/month/{monthYear}")
    public List<Map<String, Object>> getInitiativeDetail(
            @PathVariable Long countryId,
            @PathVariable String monthYear) {
        
        // SINGLE SOURCE OF TRUTH - delegate to OutlookService
        return outlookService.getInitiativeDetail(countryId, monthYear);
    }
}

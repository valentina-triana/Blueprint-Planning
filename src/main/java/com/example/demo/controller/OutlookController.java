package com.example.demo.controller;

import com.example.demo.service.OutlookService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/outlook")
public class OutlookController {

    @Autowired
    private OutlookService outlookService;

    @GetMapping("/country/{countryId}")
    public Map<String, Object> getOutlookByCountry(@PathVariable Long countryId) {
        return outlookService.calculateOutlook(countryId);
    }
}

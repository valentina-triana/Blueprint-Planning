package com.example.demo.dto;

import java.util.LinkedHashMap;
import java.util.Map;

public class InitiativeRowDto {

    private Long id;
    private String name;
    private Map<String, Double> grossByMonth = new LinkedHashMap<>();
    private Map<String, Double> netByMonth = new LinkedHashMap<>();
    private Double grossQuarterTotal;
    private Double netQuarterTotal;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public Map<String, Double> getGrossByMonth() { return grossByMonth; }
    public void setGrossByMonth(Map<String, Double> grossByMonth) { this.grossByMonth = grossByMonth; }

    public Map<String, Double> getNetByMonth() { return netByMonth; }
    public void setNetByMonth(Map<String, Double> netByMonth) { this.netByMonth = netByMonth; }

    public Double getGrossQuarterTotal() { return grossQuarterTotal; }
    public void setGrossQuarterTotal(Double grossQuarterTotal) { this.grossQuarterTotal = grossQuarterTotal; }

    public Double getNetQuarterTotal() { return netQuarterTotal; }
    public void setNetQuarterTotal(Double netQuarterTotal) { this.netQuarterTotal = netQuarterTotal; }
}

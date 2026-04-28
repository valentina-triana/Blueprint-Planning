package com.example.demo.dto;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class GrowthWalkResponseDto {

    private String quarterLabel;
    private List<String> months;
    private List<LeverCategoryRowDto> leverCategories;
    private Map<String, Double> totalGrossByMonth = new LinkedHashMap<>();
    private Map<String, Double> totalNetByMonth = new LinkedHashMap<>();
    private Map<String, Double> canibByMonth = new LinkedHashMap<>();
    private Double totalGrossQuarter;
    private Double totalNetQuarter;
    private Double canibQuarter;

    public String getQuarterLabel() { return quarterLabel; }
    public void setQuarterLabel(String quarterLabel) { this.quarterLabel = quarterLabel; }

    public List<String> getMonths() { return months; }
    public void setMonths(List<String> months) { this.months = months; }

    public List<LeverCategoryRowDto> getLeverCategories() { return leverCategories; }
    public void setLeverCategories(List<LeverCategoryRowDto> leverCategories) { this.leverCategories = leverCategories; }

    public Map<String, Double> getTotalGrossByMonth() { return totalGrossByMonth; }
    public void setTotalGrossByMonth(Map<String, Double> totalGrossByMonth) { this.totalGrossByMonth = totalGrossByMonth; }

    public Map<String, Double> getTotalNetByMonth() { return totalNetByMonth; }
    public void setTotalNetByMonth(Map<String, Double> totalNetByMonth) { this.totalNetByMonth = totalNetByMonth; }

    public Map<String, Double> getCanibByMonth() { return canibByMonth; }
    public void setCanibByMonth(Map<String, Double> canibByMonth) { this.canibByMonth = canibByMonth; }

    public Double getTotalGrossQuarter() { return totalGrossQuarter; }
    public void setTotalGrossQuarter(Double totalGrossQuarter) { this.totalGrossQuarter = totalGrossQuarter; }

    public Double getTotalNetQuarter() { return totalNetQuarter; }
    public void setTotalNetQuarter(Double totalNetQuarter) { this.totalNetQuarter = totalNetQuarter; }

    public Double getCanibQuarter() { return canibQuarter; }
    public void setCanibQuarter(Double canibQuarter) { this.canibQuarter = canibQuarter; }
}

package com.example.demo.model;

import jakarta.persistence.*;

@Entity
public class MonthlyProjection {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "initiative_id")
    private Initiative initiative;

    private String monthYear; // "2025-01"

    // GROSS - Lo que piden
    private Double incrementalOrders; // Orders requested
    private Double incrementalCost;   // Investment requested ($$$)

    // APPROVAL - Por mes
    private Double approvalPct; // 0-100, cada mes tiene su approval

    // NET - Después de canibalización

    // Cálculos adicionales
    private Double ebitdaImpact;


    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Initiative getInitiative() { return initiative; }
    public void setInitiative(Initiative initiative) { this.initiative = initiative; }

    public String getMonthYear() { return monthYear; }
    public void setMonthYear(String monthYear) { this.monthYear = monthYear; }

    public Double getIncrementalOrders() { return incrementalOrders; }
    public void setIncrementalOrders(Double incrementalOrders) { this.incrementalOrders = incrementalOrders; }

    public Double getIncrementalCost() { return incrementalCost; }
    public void setIncrementalCost(Double incrementalCost) { this.incrementalCost = incrementalCost; }

    public Double getApprovalPct() { return approvalPct; }
    public void setApprovalPct(Double approvalPct) { this.approvalPct = approvalPct; }


    public Double getEbitdaImpact() { return ebitdaImpact; }
    public void setEbitdaImpact(Double ebitdaImpact) { this.ebitdaImpact = ebitdaImpact; }



    // Calculated: Investment Approved
    public Double getApprovedCost() {
        if (incrementalCost == null || approvalPct == null) return 0.0;
        return incrementalCost * (approvalPct / 100.0);
    }

    // Calculated: Orders Approved (Gross)
    public Double getApprovedOrders() {
        if (incrementalOrders == null || approvalPct == null) return 0.0;
        return incrementalOrders * (approvalPct / 100.0);
    }

}

package com.example.demo.model;

import jakarta.persistence.*;

@Entity
public class TopDownTarget {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "country_id", nullable = false)
    private Country country;

    @ManyToOne
    @JoinColumn(name = "vertical_id", nullable = false)
    private Vertical vertical;

    @ManyToOne
    @JoinColumn(name = "planning_cycle_id", nullable = false)
    private PlanningCycle planningCycle;

    @Column(nullable = false)
    private String monthYear; // e.g., "2026-04"

    @Column(nullable = false)
    private Double targetOrders;

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Country getCountry() {
        return country;
    }

    public void setCountry(Country country) {
        this.country = country;
    }

    public Vertical getVertical() {
        return vertical;
    }

    public void setVertical(Vertical vertical) {
        this.vertical = vertical;
    }

    public PlanningCycle getPlanningCycle() {
        return planningCycle;
    }

    public void setPlanningCycle(PlanningCycle planningCycle) {
        this.planningCycle = planningCycle;
    }

    public String getMonthYear() {
        return monthYear;
    }

    public void setMonthYear(String monthYear) {
        this.monthYear = monthYear;
    }

    public Double getTargetOrders() {
        return targetOrders;
    }

    public void setTargetOrders(Double targetOrders) {
        this.targetOrders = targetOrders;
    }
}

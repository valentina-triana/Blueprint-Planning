package com.example.demo.model;

import jakarta.persistence.*;

@Entity
public class AovTarget {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    private Country country;

    @ManyToOne
    private Vertical vertical;

    private String monthYear; // "2026-04"

    private Double aov; // Average Order Value for Targets

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Country getCountry() { return country; }
    public void setCountry(Country country) { this.country = country; }

    public Vertical getVertical() { return vertical; }
    public void setVertical(Vertical vertical) { this.vertical = vertical; }

    public String getMonthYear() { return monthYear; }
    public void setMonthYear(String monthYear) { this.monthYear = monthYear; }

    public Double getAov() { return aov; }
    public void setAov(Double aov) { this.aov = aov; }
}

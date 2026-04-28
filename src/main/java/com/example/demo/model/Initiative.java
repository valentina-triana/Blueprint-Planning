package com.example.demo.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;

@Entity
public class Initiative {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    @ManyToOne
    private Country country;

    @ManyToOne
    private Pod pod;

    @ManyToOne
    private InitiativeType initiativeType;

    @ManyToOne
    private Metric metric;

    @ManyToOne
    private InitiativeCategory initiativeCategory;

    @ManyToOne
    private PnLLine pnLLine;

    private Double approvalPct;

    private String status;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Country getCountry() {
        return country;
    }

    public void setCountry(Country country) {
        this.country = country;
    }

    public Pod getPod() {
        return pod;
    }

    public void setPod(Pod pod) {
        this.pod = pod;
    }

    public InitiativeType getInitiativeType() {
        return initiativeType;
    }

    public void setInitiativeType(InitiativeType initiativeType) {
        this.initiativeType = initiativeType;
    }

    public Metric getMetric() {
        return metric;
    }

    public void setMetric(Metric metric) {
        this.metric = metric;
    }

    public InitiativeCategory getInitiativeCategory() { return initiativeCategory; }
    public void setInitiativeCategory(InitiativeCategory initiativeCategory) { this.initiativeCategory = initiativeCategory; }

    public PnLLine getPnLLine() {
        return pnLLine;
    }

    public void setPnLLine(PnLLine pnLLine) {
        this.pnLLine = pnLLine;
    }

    public Double getApprovalPct() {
        return approvalPct;
    }

    public void setApprovalPct(Double approvalPct) {
        this.approvalPct = approvalPct;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

}

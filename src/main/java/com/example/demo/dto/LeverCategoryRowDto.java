package com.example.demo.dto;

import java.util.List;

public class LeverCategoryRowDto {

    private String name;
    private List<InitiativeTypeRowDto> initiativeTypes;

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public List<InitiativeTypeRowDto> getInitiativeTypes() { return initiativeTypes; }
    public void setInitiativeTypes(List<InitiativeTypeRowDto> initiativeTypes) { this.initiativeTypes = initiativeTypes; }
}

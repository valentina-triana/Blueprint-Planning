package com.example.demo.dto;

import java.util.List;

public class InitiativeTypeRowDto {

    private String name;
    private List<InitiativeRowDto> initiatives;

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public List<InitiativeRowDto> getInitiatives() { return initiatives; }
    public void setInitiatives(List<InitiativeRowDto> initiatives) { this.initiatives = initiatives; }
}

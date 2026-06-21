package com.dogwalk.model;

import java.math.BigDecimal;

public class Walker {
    private int id;
    private String workExperience;
    private BigDecimal rate;
    private String freeHours;

    public Walker() {}

    public Walker(int id, String workExperience, BigDecimal rate, String freeHours) {
        this.id = id;
        this.workExperience = workExperience;
        this.rate = rate;
        this.freeHours = freeHours;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getWorkExperience() { return workExperience; }
    public void setWorkExperience(String workExperience) { this.workExperience = workExperience; }
    public BigDecimal getRate() { return rate; }
    public void setRate(BigDecimal rate) { this.rate = rate; }
    public String getFreeHours() { return freeHours; }
    public void setFreeHours(String freeHours) { this.freeHours = freeHours; }

    @Override
    public String toString() {
        return String.format("Выгульщик{id=%d, опыт='%s', ставка=%.2f₽/ч, свободен='%s'}",
                id, workExperience, rate, freeHours);
    }
}
package com.dogwalk.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;

public class Application {
    private int recordNumber;
    private int dogRegistrationNumber;
    private int walkerId;
    private LocalDate applicationDate;
    private LocalTime applicationTime;
    private int durationMinutes;
    private BigDecimal cost;
    private String dogName;
    private String walkerExperience;
    private String ownerName;

    public Application() {}

    public Application(int recordNumber, int dogRegistrationNumber, int walkerId,
                       LocalDate applicationDate, LocalTime applicationTime,
                       int durationMinutes, BigDecimal cost) {
        this.recordNumber = recordNumber;
        this.dogRegistrationNumber = dogRegistrationNumber;
        this.walkerId = walkerId;
        this.applicationDate = applicationDate;
        this.applicationTime = applicationTime;
        this.durationMinutes = durationMinutes;
        this.cost = cost;
    }

    public int getRecordNumber() { return recordNumber; }
    public void setRecordNumber(int recordNumber) { this.recordNumber = recordNumber; }
    public int getDogRegistrationNumber() { return dogRegistrationNumber; }
    public void setDogRegistrationNumber(int dogRegistrationNumber) { this.dogRegistrationNumber = dogRegistrationNumber; }
    public int getWalkerId() { return walkerId; }
    public void setWalkerId(int walkerId) { this.walkerId = walkerId; }
    public LocalDate getApplicationDate() { return applicationDate; }
    public void setApplicationDate(LocalDate applicationDate) { this.applicationDate = applicationDate; }
    public LocalTime getApplicationTime() { return applicationTime; }
    public void setApplicationTime(LocalTime applicationTime) { this.applicationTime = applicationTime; }
    public int getDurationMinutes() { return durationMinutes; }
    public void setDurationMinutes(int durationMinutes) { this.durationMinutes = durationMinutes; }
    public BigDecimal getCost() { return cost; }
    public void setCost(BigDecimal cost) { this.cost = cost; }
    public String getDogName() { return dogName; }
    public void setDogName(String dogName) { this.dogName = dogName; }
    public String getWalkerExperience() { return walkerExperience; }
    public void setWalkerExperience(String walkerExperience) { this.walkerExperience = walkerExperience; }
    public String getOwnerName() { return ownerName; }
    public void setOwnerName(String ownerName) { this.ownerName = ownerName; }

    @Override
    public String toString() {
        return String.format("Заявка{№%d, собака=%d, выгульщик=%d, %s %s, %d мин, %.2f₽}",
                recordNumber, dogRegistrationNumber, walkerId, applicationDate, applicationTime, durationMinutes, cost);
    }
}
package com.arbtin.example.sealedclasswithtests.vehicle;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;

import java.time.Instant;

@Entity
public class Vehicle {
    @Id
    private Long id;
    private String model;
    private String make;
    private Integer year;
    private Instant manufactureDate;
    private Boolean hasOperator;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getModel() {
        return model;
    }

    public void setModel(String model) {
        this.model = model;
    }

    public String getMake() {
        return make;
    }

    public void setMake(String make) {
        this.make = make;
    }

    public Integer getYear() {
        return year;
    }

    public void setYear(Integer year) {
        this.year = year;
    }

    public Instant getManufactureDate() {
        return manufactureDate;
    }

    public void setManufactureDate(Instant manufactureDate) {
        this.manufactureDate = manufactureDate;
    }

    public Boolean getHasOperator() {
        return hasOperator;
    }

    public void setHasOperator(Boolean hasOperator) {
        this.hasOperator = hasOperator;
    }

    public Vehicle() {
    }

    public Vehicle(Long id, String model, String make, Integer year, Boolean hasOperator, Instant manufactureDate) {
        this.id = id;
        this.model = model;
        this.make = make;
        this.year = year;
        this.hasOperator = hasOperator;
        this.manufactureDate = manufactureDate;
    }
}

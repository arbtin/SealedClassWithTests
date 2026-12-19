package com.arbtin.example.sealedclasswithtests.vehicle;

import java.time.Instant;

public class VehicleBuilder {
    private Long id;
    private String model;
    private String make;
    private Integer year;
    private Boolean hasOperator;
    private Instant manufactureDate;
    //private List<BaseActivity> activities = List.of();
    //private Set<Skill> skills = Set.of();

    public static VehicleBuilder vehicle() {
        return new VehicleBuilder();
    }

    public VehicleBuilder withId(Long id) {
        this.id = id;
        return this;
    }

    public VehicleBuilder withModel(String model) {
        this.model = model;
        return this;
    }

    public VehicleBuilder withMake(String make) {
        this.make = make;
        return this;
    }

    public VehicleBuilder withYear(Integer year) {
        this.year = year;
        return this;
    }

    public VehicleBuilder withHasOperator(Boolean hasOperator) {
        this.hasOperator = hasOperator;
        return this;
    }

    public VehicleBuilder withManufactureDate(Instant manufactureDate) {
        this.manufactureDate = manufactureDate;
        return this;
    }

    public Vehicle build() {
        return new Vehicle(
                this.id,
                this.model,
                this.make,
                this.year,
                this.hasOperator,
                this.manufactureDate
        );
    }
}

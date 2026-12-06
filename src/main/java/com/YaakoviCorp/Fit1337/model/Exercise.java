package com.YaakoviCorp.Fit1337.model;

import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonProperty;

public class Exercise {
    UUID id;

    String name;

    @JsonProperty("muscle_group")
    MuscleGroup muscleGroup;

    Equipment equipment;

    double weight;

    @JsonProperty("image_path")
    String imagePath;

    public Exercise(UUID id, String name, MuscleGroup muscleGroup, Equipment equipment, double weight,
            String imagePath) {
        this.id = id;
        this.name = name;
        this.muscleGroup = muscleGroup;
        this.equipment = equipment;
        this.weight = weight;
        this.imagePath = imagePath;
    }

    public UUID getId() {
        return this.id;
    }

    public String getName() {
        return this.name;
    }

    public MuscleGroup getMuscleGroup() {
        return this.muscleGroup;
    }

    public Equipment getEquipment() {
        return this.equipment;
    }

    public double getWeight() {
        return this.weight;
    }

    public String getImagePath() {
        return this.imagePath;
    }

}

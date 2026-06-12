package com.leleapp.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class Disease implements Serializable {
    private static final long serialVersionUID = 1L;

    private String id;
    private String code;
    private String name;
    private String description;
    private final List<String> symptomIds = new ArrayList<>();

    public Disease(String id, String code, String name, String description, List<String> symptomIds) {
        this.id = id;
        this.code = code;
        this.name = name;
        this.description = description;
        setSymptomIds(symptomIds);
    }

    public String getId() {
        return id;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public List<String> getSymptomIds() {
        return new ArrayList<>(symptomIds);
    }

    public void setSymptomIds(List<String> newSymptomIds) {
        symptomIds.clear();
        if (newSymptomIds != null) {
            symptomIds.addAll(newSymptomIds);
        }
    }

    @Override
    public String toString() {
        return code + " - " + name;
    }
}

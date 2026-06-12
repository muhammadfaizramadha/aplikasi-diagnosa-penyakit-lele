package com.leleapp.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class AppData implements Serializable {
    private static final long serialVersionUID = 1L;

    private final List<UserAccount> users = new ArrayList<>();
    private final List<Symptom> symptoms = new ArrayList<>();
    private final List<Disease> diseases = new ArrayList<>();
    private final List<Solution> solutions = new ArrayList<>();
    private final List<DiagnosisHistory> histories = new ArrayList<>();

    public List<UserAccount> getUsers() {
        return users;
    }

    public List<Symptom> getSymptoms() {
        return symptoms;
    }

    public List<Disease> getDiseases() {
        return diseases;
    }

    public List<Solution> getSolutions() {
        return solutions;
    }

    public List<DiagnosisHistory> getHistories() {
        return histories;
    }
}

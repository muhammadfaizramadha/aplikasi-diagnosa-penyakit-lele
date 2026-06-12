package com.leleapp.service;

import com.leleapp.model.Disease;
import com.leleapp.model.Solution;
import com.leleapp.model.Symptom;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class DiagnosisResult {
    private final Disease disease;
    private final Solution solution;
    private final List<Symptom> matchedSymptoms;
    private final double confidence;
    private final String summary;

    public DiagnosisResult(Disease disease, Solution solution, List<Symptom> matchedSymptoms, double confidence, String summary) {
        this.disease = disease;
        this.solution = solution;
        this.matchedSymptoms = new ArrayList<>(matchedSymptoms);
        this.confidence = confidence;
        this.summary = summary;
    }

    public Optional<Disease> disease() {
        return Optional.ofNullable(disease);
    }

    public Optional<Solution> solution() {
        return Optional.ofNullable(solution);
    }

    public List<Symptom> matchedSymptoms() {
        return new ArrayList<>(matchedSymptoms);
    }

    public double confidence() {
        return confidence;
    }

    public String summary() {
        return summary;
    }
}

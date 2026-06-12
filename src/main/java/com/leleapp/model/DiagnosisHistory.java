package com.leleapp.model;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class DiagnosisHistory implements Serializable {
    private static final long serialVersionUID = 1L;

    private String id;
    private LocalDateTime diagnosedAt;
    private String username;
    private String diseaseId;
    private double confidence;
    private final List<String> symptomIds = new ArrayList<>();
    private String summary;
    private String note;
    private String solutionTitle;
    private String solutionHandling;
    private String solutionPrevention;

    public DiagnosisHistory(
            String id,
            LocalDateTime diagnosedAt,
            String username,
            String diseaseId,
            double confidence,
            List<String> symptomIds,
            String summary,
            String note
    ) {
        this(id, diagnosedAt, username, diseaseId, confidence, symptomIds, summary, note, "", "", "");
    }

    public DiagnosisHistory(
            String id,
            LocalDateTime diagnosedAt,
            String username,
            String diseaseId,
            double confidence,
            List<String> symptomIds,
            String summary,
            String note,
            String solutionTitle,
            String solutionHandling,
            String solutionPrevention
    ) {
        this.id = id;
        this.diagnosedAt = diagnosedAt;
        this.username = username;
        this.diseaseId = diseaseId;
        this.confidence = confidence;
        this.summary = summary;
        this.note = note;
        this.solutionTitle = solutionTitle;
        this.solutionHandling = solutionHandling;
        this.solutionPrevention = solutionPrevention;
        setSymptomIds(symptomIds);
    }

    public String getId() {
        return id;
    }

    public LocalDateTime getDiagnosedAt() {
        return diagnosedAt;
    }

    public String getUsername() {
        return username;
    }

    public String getDiseaseId() {
        return diseaseId;
    }

    public double getConfidence() {
        return confidence;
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

    public String getSummary() {
        return summary;
    }

    public String getNote() {
        return note;
    }

    public String getSolutionTitle() {
        return solutionTitle == null ? "" : solutionTitle;
    }

    public String getSolutionHandling() {
        return solutionHandling == null ? "" : solutionHandling;
    }

    public String getSolutionPrevention() {
        return solutionPrevention == null ? "" : solutionPrevention;
    }
}

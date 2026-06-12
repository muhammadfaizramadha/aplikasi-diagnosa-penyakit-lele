package com.leleapp.service;

import com.leleapp.model.Disease;
import com.leleapp.model.Solution;
import com.leleapp.model.Symptom;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

public class DiagnosisEngine {
    public DiagnosisResult diagnose(
            List<String> selectedSymptomIds,
            List<Symptom> symptoms,
            List<Disease> diseases,
            List<Solution> solutions
    ) {
        Set<String> selected = new HashSet<>(selectedSymptomIds);
        if (selected.isEmpty()) {
            return new DiagnosisResult(null, null, List.of(), 0, "Pilih minimal satu gejala untuk melakukan diagnosa.");
        }

        Map<String, Symptom> symptomById = symptoms.stream()
                .collect(Collectors.toMap(Symptom::getId, Function.identity()));

        Optional<ScoredDisease> best = diseases.stream()
                .map(disease -> scoreDisease(disease, selected))
                .filter(scored -> scored.matchCount > 0)
                .max(Comparator
                        .comparingDouble((ScoredDisease scored) -> scored.confidence)
                        .thenComparingInt(scored -> scored.matchCount));

        if (best.isEmpty()) {
            return new DiagnosisResult(null, null, List.of(), 0, "Belum ada penyakit yang cocok dengan kombinasi gejala tersebut.");
        }

        ScoredDisease scoredDisease = best.get();
        Disease disease = scoredDisease.disease;
        Solution solution = solutions.stream()
                .filter(item -> item.getDiseaseId().equals(disease.getId()))
                .findFirst()
                .orElse(null);
        List<Symptom> matchedSymptoms = disease.getSymptomIds().stream()
                .filter(selected::contains)
                .map(symptomById::get)
                .filter(item -> item != null)
                .toList();
        String summary = buildSummary(disease, scoredDisease.confidence, matchedSymptoms);
        return new DiagnosisResult(disease, solution, matchedSymptoms, scoredDisease.confidence, summary);
    }

    private ScoredDisease scoreDisease(Disease disease, Set<String> selectedSymptomIds) {
        List<String> diseaseSymptomIds = new ArrayList<>(disease.getSymptomIds());
        if (diseaseSymptomIds.isEmpty()) {
            return new ScoredDisease(disease, 0, 0);
        }

        int matchCount = 0;
        for (String symptomId : diseaseSymptomIds) {
            if (selectedSymptomIds.contains(symptomId)) {
                matchCount++;
            }
        }

        double confidence = (matchCount * 100.0) / diseaseSymptomIds.size();
        return new ScoredDisease(disease, matchCount, confidence);
    }

    private String buildSummary(Disease disease, double confidence, List<Symptom> matchedSymptoms) {
        String gejala = matchedSymptoms.stream()
                .map(Symptom::getCode)
                .collect(Collectors.joining(", "));
        return String.format(
                "Kemungkinan penyakit: %s dengan tingkat kecocokan %.0f%%. Gejala yang cocok: %s.",
                disease.getName(),
                confidence,
                gejala.isBlank() ? "-" : gejala
        );
    }

    private static class ScoredDisease {
        private final Disease disease;
        private final int matchCount;
        private final double confidence;

        private ScoredDisease(Disease disease, int matchCount, double confidence) {
            this.disease = disease;
            this.matchCount = matchCount;
            this.confidence = confidence;
        }
    }
}

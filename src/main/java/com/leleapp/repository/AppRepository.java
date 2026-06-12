package com.leleapp.repository;

import com.leleapp.model.AppData;
import com.leleapp.model.DiagnosisHistory;
import com.leleapp.model.Disease;
import com.leleapp.model.Solution;
import com.leleapp.model.Symptom;
import com.leleapp.model.UserAccount;
import com.leleapp.service.DiagnosisEngine;
import com.leleapp.service.DiagnosisResult;
import com.leleapp.util.AppException;
import com.leleapp.util.IdGenerator;
import com.leleapp.util.PasswordUtil;
import com.leleapp.util.TextUtil;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

public class AppRepository {
    private final DataStore dataStore;
    private final DiagnosisEngine diagnosisEngine = new DiagnosisEngine();
    private final AppData data;

    public AppRepository(DataStore dataStore) {
        this.dataStore = dataStore;
        this.data = dataStore.load();
    }

    public synchronized Optional<UserAccount> authenticate(String username, char[] password) {
        String normalizedUsername = TextUtil.clean(username);
        return data.getUsers().stream()
                .filter(user -> user.getUsername().equalsIgnoreCase(normalizedUsername))
                .filter(user -> PasswordUtil.matches(password, user.getPasswordSalt(), user.getPasswordHash()))
                .findFirst();
    }

    public synchronized UserAccount register(String fullName, String username, char[] password) {
        String cleanFullName = TextUtil.clean(fullName);
        String cleanUsername = TextUtil.clean(username);
        if (cleanFullName.isBlank()) {
            throw new AppException("Nama lengkap wajib diisi.");
        }
        if (cleanUsername.length() < 4) {
            throw new AppException("Username minimal 4 karakter.");
        }
        if (password.length < 6) {
            throw new AppException("Password minimal 6 karakter.");
        }
        boolean exists = data.getUsers().stream()
                .anyMatch(user -> user.getUsername().equalsIgnoreCase(cleanUsername));
        if (exists) {
            throw new AppException("Username sudah digunakan.");
        }

        String salt = PasswordUtil.generateSalt();
        UserAccount user = new UserAccount(
                IdGenerator.nextId("USR"),
                cleanFullName,
                cleanUsername,
                salt,
                PasswordUtil.hash(password, salt)
        );
        data.getUsers().add(user);
        save();
        return user;
    }

    public synchronized List<Symptom> getSymptoms() {
        return data.getSymptoms().stream()
                .sorted(Comparator.comparing(Symptom::getCode))
                .toList();
    }

    public synchronized List<Disease> getDiseases() {
        return data.getDiseases().stream()
                .sorted(Comparator.comparing(Disease::getCode))
                .toList();
    }

    public synchronized List<Solution> getSolutions() {
        return new ArrayList<>(data.getSolutions());
    }

    public synchronized List<DiagnosisHistory> getHistories() {
        return data.getHistories().stream()
                .sorted(Comparator.comparing(DiagnosisHistory::getDiagnosedAt).reversed())
                .toList();
    }

    public synchronized Symptom addSymptom(String name, String description) {
        String cleanCode = nextSymptomCode();
        String cleanName = requireText(name, "Nama gejala wajib diisi.");
        Symptom symptom = new Symptom(IdGenerator.nextId("GJL"), cleanCode, cleanName, TextUtil.clean(description));
        data.getSymptoms().add(symptom);
        save();
        return symptom;
    }

    public synchronized void updateSymptom(String id, String name, String description) {
        Symptom symptom = findSymptomRequired(id);
        String cleanName = requireText(name, "Nama gejala wajib diisi.");
        symptom.setName(cleanName);
        symptom.setDescription(TextUtil.clean(description));
        save();
    }

    public synchronized void deleteSymptom(String id) {
        boolean usedByDisease = data.getDiseases().stream()
                .anyMatch(disease -> disease.getSymptomIds().contains(id));
        if (usedByDisease) {
            throw new AppException("Gejala masih digunakan pada data penyakit. Hapus relasinya terlebih dahulu.");
        }
        data.getSymptoms().removeIf(symptom -> symptom.getId().equals(id));
        save();
    }

    public synchronized Disease addDisease(String name, String description, List<String> symptomIds) {
        String cleanCode = nextDiseaseCode();
        String cleanName = requireText(name, "Nama penyakit wajib diisi.");
        if (symptomIds == null || symptomIds.isEmpty()) {
            throw new AppException("Pilih minimal satu gejala untuk penyakit.");
        }
        Disease disease = new Disease(IdGenerator.nextId("PNY"), cleanCode, cleanName, TextUtil.clean(description), symptomIds);
        data.getDiseases().add(disease);
        save();
        return disease;
    }

    public synchronized void updateDisease(String id, String name, String description, List<String> symptomIds) {
        Disease disease = findDiseaseRequired(id);
        String cleanName = requireText(name, "Nama penyakit wajib diisi.");
        if (symptomIds == null || symptomIds.isEmpty()) {
            throw new AppException("Pilih minimal satu gejala untuk penyakit.");
        }
        disease.setName(cleanName);
        disease.setDescription(TextUtil.clean(description));
        disease.setSymptomIds(symptomIds);
        save();
    }

    public synchronized void deleteDisease(String id) {
        data.getDiseases().removeIf(disease -> disease.getId().equals(id));
        data.getSolutions().removeIf(solution -> solution.getDiseaseId().equals(id));
        save();
    }

    public synchronized Solution saveSolution(String existingId, String diseaseId, String title, String handling, String prevention) {
        Disease disease = findDiseaseRequired(diseaseId);
        String cleanTitle = requireText(title, "Judul solusi wajib diisi.");
        String cleanHandling = requireText(handling, "Penanganan wajib diisi.");
        String cleanPrevention = requireText(prevention, "Pencegahan wajib diisi.");

        if (existingId == null || existingId.isBlank()) {
            boolean alreadyHasSolution = data.getSolutions().stream()
                    .anyMatch(solution -> solution.getDiseaseId().equals(disease.getId()));
            if (alreadyHasSolution) {
                throw new AppException("Solusi untuk penyakit ini sudah ada. Pilih data tersebut untuk mengubah.");
            }
            Solution solution = new Solution(
                    IdGenerator.nextId("SOL"),
                    disease.getId(),
                    cleanTitle,
                    cleanHandling,
                    cleanPrevention
            );
            data.getSolutions().add(solution);
            save();
            return solution;
        }

        Solution solution = findSolutionRequired(existingId);
        solution.setDiseaseId(disease.getId());
        solution.setTitle(cleanTitle);
        solution.setHandling(cleanHandling);
        solution.setPrevention(cleanPrevention);
        save();
        return solution;
    }

    public synchronized void deleteSolution(String id) {
        data.getSolutions().removeIf(solution -> solution.getId().equals(id));
        save();
    }

    public synchronized void deleteHistory(String id) {
        data.getHistories().removeIf(history -> history.getId().equals(id));
        save();
    }

    public synchronized void clearHistories() {
        data.getHistories().clear();
        save();
    }

    public synchronized DiagnosisResult diagnose(List<String> selectedSymptomIds, UserAccount user, String note) {
        DiagnosisResult result = diagnosisEngine.diagnose(selectedSymptomIds, getSymptoms(), getDiseases(), getSolutions());
        String diseaseId = result.disease().map(Disease::getId).orElse("");
        String solutionTitle = result.solution().map(Solution::getTitle).orElse("");
        String solutionHandling = result.solution().map(Solution::getHandling).orElse("");
        String solutionPrevention = result.solution().map(Solution::getPrevention).orElse("");
        data.getHistories().add(new DiagnosisHistory(
                IdGenerator.nextId("HIS"),
                LocalDateTime.now(),
                user == null ? "-" : user.getUsername(),
                diseaseId,
                result.confidence(),
                selectedSymptomIds,
                result.summary(),
                TextUtil.clean(note),
                solutionTitle,
                solutionHandling,
                solutionPrevention
        ));
        save();
        return result;
    }

    public synchronized Optional<Symptom> findSymptom(String id) {
        return data.getSymptoms().stream()
                .filter(symptom -> symptom.getId().equals(id))
                .findFirst();
    }

    public synchronized Optional<Disease> findDisease(String id) {
        return data.getDiseases().stream()
                .filter(disease -> disease.getId().equals(id))
                .findFirst();
    }

    public synchronized Optional<Solution> findSolutionByDiseaseId(String diseaseId) {
        return data.getSolutions().stream()
                .filter(solution -> solution.getDiseaseId().equals(diseaseId))
                .findFirst();
    }

    public synchronized Optional<Solution> findSolution(String id) {
        return data.getSolutions().stream()
                .filter(solution -> solution.getId().equals(id))
                .findFirst();
    }

    public DataStore getDataStore() {
        return dataStore;
    }

    private void save() {
        dataStore.save(data);
    }

    private Symptom findSymptomRequired(String id) {
        return findSymptom(id).orElseThrow(() -> new AppException("Data gejala tidak ditemukan."));
    }

    private Disease findDiseaseRequired(String id) {
        return findDisease(id).orElseThrow(() -> new AppException("Data penyakit tidak ditemukan."));
    }

    private Solution findSolutionRequired(String id) {
        return findSolution(id).orElseThrow(() -> new AppException("Data solusi tidak ditemukan."));
    }

    private String requireText(String value, String message) {
        String clean = TextUtil.clean(value);
        if (clean.isBlank()) {
            throw new AppException(message);
        }
        return clean;
    }

    private String nextSymptomCode() {
        return nextSequentialCode(
                data.getSymptoms().stream().map(Symptom::getCode).toList(),
                "G"
        );
    }

    private String nextDiseaseCode() {
        return nextSequentialCode(
                data.getDiseases().stream().map(Disease::getCode).toList(),
                "P"
        );
    }

    private String nextSequentialCode(List<String> codes, String prefix) {
        int max = codes.stream()
                .map(TextUtil::upperCode)
                .filter(code -> code.matches(prefix + "\\d+"))
                .mapToInt(code -> Integer.parseInt(code.substring(prefix.length())))
                .max()
                .orElse(0);
        return prefix + String.format("%03d", max + 1);
    }
}

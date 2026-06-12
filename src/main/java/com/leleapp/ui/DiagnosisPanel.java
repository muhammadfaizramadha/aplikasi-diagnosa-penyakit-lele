package com.leleapp.ui;

import com.leleapp.model.Disease;
import com.leleapp.model.Solution;
import com.leleapp.model.Symptom;
import com.leleapp.model.UserAccount;
import com.leleapp.repository.AppRepository;
import com.leleapp.service.DiagnosisResult;

import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextArea;
import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class DiagnosisPanel extends JPanel implements Refreshable {
    private final AppRepository repository;
    private final UserAccount currentUser;
    private final JPanel symptomGrid = new JPanel(new GridLayout(0, 2, 10, 10));
    private final Map<String, JCheckBox> symptomChecks = new LinkedHashMap<>();
    private final JTextArea noteArea = UiTheme.textArea(4);
    private final JTextArea resultArea = UiTheme.textArea(12);

    public DiagnosisPanel(AppRepository repository, UserAccount currentUser) {
        this.repository = repository;
        this.currentUser = currentUser;
        buildLayout();
        refreshData();
    }

    @Override
    public void refreshData() {
        List<String> selectedIds = selectedSymptomIds();
        symptomChecks.clear();
        symptomGrid.removeAll();

        for (Symptom symptom : repository.getSymptoms()) {
            JCheckBox checkBox = new JCheckBox(symptom.toString());
            checkBox.setFont(new Font("Segoe UI", Font.PLAIN, 13));
            checkBox.setOpaque(false);
            checkBox.setForeground(UiTheme.TEXT);
            checkBox.setSelected(selectedIds.contains(symptom.getId()));
            symptomChecks.put(symptom.getId(), checkBox);
            symptomGrid.add(checkBox);
        }

        symptomGrid.revalidate();
        symptomGrid.repaint();
    }

    private void buildLayout() {
        JPanel page = UiTheme.page(
                "Diagnosa Penyakit",
                "Pilih gejala yang terlihat pada lele untuk mendapatkan kemungkinan penyakit dan solusi."
        );
        setLayout(new BorderLayout());
        add(page, BorderLayout.CENTER);

        JPanel content = new JPanel(new GridLayout(1, 2, 16, 0));
        content.setOpaque(false);

        JPanel inputCard = UiTheme.card();
        inputCard.setLayout(new BorderLayout(0, 14));
        JLabel symptomTitle = UiTheme.label("Gejala yang Terlihat");
        symptomTitle.setFont(new Font("Segoe UI", Font.BOLD, 16));
        symptomGrid.setOpaque(false);

        JPanel notePanel = new JPanel(new BorderLayout(0, 8));
        notePanel.setOpaque(false);
        notePanel.add(UiTheme.label("Catatan Pemeriksaan"), BorderLayout.NORTH);
        notePanel.add(UiTheme.scroll(noteArea), BorderLayout.CENTER);

        JButton diagnoseButton = UiTheme.primaryButton("Proses Diagnosa");
        JButton clearButton = UiTheme.secondaryButton("Bersihkan Pilihan");
        diagnoseButton.addActionListener(event -> diagnose());
        clearButton.addActionListener(event -> clearSelection());

        JPanel actions = new JPanel(new GridLayout(1, 2, 8, 0));
        actions.setOpaque(false);
        actions.add(diagnoseButton);
        actions.add(clearButton);

        JPanel inputCenter = new JPanel(new BorderLayout(0, 14));
        inputCenter.setOpaque(false);
        inputCenter.add(UiTheme.scroll(symptomGrid), BorderLayout.CENTER);
        inputCenter.add(notePanel, BorderLayout.SOUTH);

        inputCard.add(symptomTitle, BorderLayout.NORTH);
        inputCard.add(inputCenter, BorderLayout.CENTER);
        inputCard.add(actions, BorderLayout.SOUTH);

        JPanel resultCard = UiTheme.card();
        resultCard.setLayout(new BorderLayout(0, 12));
        JLabel resultTitle = UiTheme.label("Hasil Diagnosa");
        resultTitle.setFont(new Font("Segoe UI", Font.BOLD, 16));
        resultArea.setEditable(false);
        resultArea.setText("Hasil diagnosa akan muncul di sini setelah gejala dipilih.");
        resultCard.add(resultTitle, BorderLayout.NORTH);
        resultCard.add(UiTheme.scroll(resultArea), BorderLayout.CENTER);

        content.add(inputCard);
        content.add(resultCard);
        page.add(content, BorderLayout.CENTER);
    }

    private void diagnose() {
        List<String> selectedIds = selectedSymptomIds();
        if (selectedIds.isEmpty()) {
            DialogUtil.info(this, "Pilih minimal satu gejala.");
            return;
        }

        try {
            DiagnosisResult result = repository.diagnose(selectedIds, currentUser, noteArea.getText());
            resultArea.setText(formatResult(result));
            DialogUtil.info(this, "Diagnosa selesai dan tersimpan di riwayat.");
        } catch (Exception ex) {
            DialogUtil.error(this, ex);
        }
    }

    private String formatResult(DiagnosisResult result) {
        StringBuilder builder = new StringBuilder();
        builder.append(result.summary()).append("\n\n");

        result.disease().ifPresentOrElse(
                disease -> appendDisease(builder, disease, result),
                () -> builder.append("Belum ada hasil penyakit yang cukup cocok.\n")
        );

        return builder.toString();
    }

    private void appendDisease(StringBuilder builder, Disease disease, DiagnosisResult result) {
        builder.append("Kode Penyakit: ").append(disease.getCode()).append("\n");
        builder.append("Nama Penyakit: ").append(disease.getName()).append("\n");
        builder.append("Tingkat Kecocokan: ").append(String.format("%.0f%%", result.confidence())).append("\n\n");
        builder.append("Deskripsi:\n").append(disease.getDescription()).append("\n\n");

        String matched = result.matchedSymptoms().stream()
                .map(Symptom::toString)
                .collect(Collectors.joining("\n- "));
        builder.append("Gejala yang Cocok:\n");
        builder.append(matched.isBlank() ? "-" : "- " + matched).append("\n\n");

        result.solution().ifPresentOrElse(
                solution -> appendSolution(builder, solution),
                () -> builder.append("Solusi belum tersedia untuk penyakit ini.\n")
        );
    }

    private void appendSolution(StringBuilder builder, Solution solution) {
        builder.append("Solusi: ").append(solution.getTitle()).append("\n\n");
        builder.append("Penanganan:\n").append(solution.getHandling()).append("\n\n");
        builder.append("Pencegahan:\n").append(solution.getPrevention()).append("\n");
    }

    private List<String> selectedSymptomIds() {
        List<String> selected = new ArrayList<>();
        symptomChecks.forEach((id, checkBox) -> {
            if (checkBox.isSelected()) {
                selected.add(id);
            }
        });
        return selected;
    }

    private void clearSelection() {
        symptomChecks.values().forEach(checkBox -> checkBox.setSelected(false));
        noteArea.setText("");
        resultArea.setText("Hasil diagnosa akan muncul di sini setelah gejala dipilih.");
    }
}

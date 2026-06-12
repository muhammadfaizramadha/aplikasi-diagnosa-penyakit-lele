package com.leleapp.ui;

import com.leleapp.model.DiagnosisHistory;
import com.leleapp.model.Disease;
import com.leleapp.model.Solution;
import com.leleapp.model.Symptom;
import com.leleapp.repository.AppRepository;

import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.time.format.DateTimeFormatter;
import java.util.Map;
import java.util.stream.Collectors;

public class HistoryPanel extends JPanel implements Refreshable {
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private final AppRepository repository;
    private final DefaultTableModel tableModel = new DefaultTableModel(
            new Object[]{"ID", "Tanggal", "Pengguna", "Hasil Penyakit", "Kecocokan", "Gejala"}, 0
    ) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable table = new JTable(tableModel);
    private final JTextArea detailArea = UiTheme.textArea(10);
    private String selectedId;

    public HistoryPanel(AppRepository repository) {
        this.repository = repository;
        buildLayout();
        refreshData();
    }

    @Override
    public void refreshData() {
        tableModel.setRowCount(0);
        Map<String, Symptom> symptoms = repository.getSymptoms().stream()
                .collect(Collectors.toMap(Symptom::getId, symptom -> symptom));

        for (DiagnosisHistory history : repository.getHistories()) {
            String diseaseName = repository.findDisease(history.getDiseaseId())
                    .map(Disease::getName)
                    .orElse("Tidak diketahui");
            String symptomCodes = history.getSymptomIds().stream()
                    .map(symptoms::get)
                    .filter(symptom -> symptom != null)
                    .map(Symptom::getCode)
                    .collect(Collectors.joining(", "));
            tableModel.addRow(new Object[]{
                    history.getId(),
                    history.getDiagnosedAt().format(FORMATTER),
                    history.getUsername(),
                    diseaseName,
                    String.format("%.0f%%", history.getConfidence()),
                    symptomCodes
            });
        }
        hideIdColumn();
    }

    private void buildLayout() {
        JPanel page = UiTheme.page(
                "Riwayat Penyakit",
                "Lihat dan kelola riwayat hasil diagnosa penyakit lele."
        );
        setLayout(new BorderLayout());
        add(page, BorderLayout.CENTER);

        JPanel content = new JPanel(new BorderLayout(16, 0));
        content.setOpaque(false);

        UiTheme.table(table);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getSelectionModel().addListSelectionListener(event -> {
            if (!event.getValueIsAdjusting()) {
                fillDetailFromSelection();
            }
        });

        JPanel detailCard = UiTheme.card();
        detailCard.setLayout(new BorderLayout(0, 12));
        UiTheme.setFixedWidth(detailCard, 360);
        javax.swing.JLabel title = UiTheme.label("Detail Riwayat");
        title.setFont(new Font("Segoe UI", Font.BOLD, 16));
        detailArea.setEditable(false);
        detailArea.setText("Pilih salah satu riwayat untuk melihat detail.");
        detailCard.add(title, BorderLayout.NORTH);
        detailCard.add(UiTheme.scroll(detailArea), BorderLayout.CENTER);
        detailCard.add(buildActions(), BorderLayout.SOUTH);

        content.add(UiTheme.scroll(table), BorderLayout.CENTER);
        content.add(detailCard, BorderLayout.EAST);
        page.add(content, BorderLayout.CENTER);
    }

    private JPanel buildActions() {
        JButton deleteButton = UiTheme.dangerButton("Hapus Terpilih");
        JButton clearButton = UiTheme.secondaryButton("Hapus Semua Riwayat");
        deleteButton.addActionListener(event -> deleteSelectedHistory());
        clearButton.addActionListener(event -> clearAllHistories());

        JPanel actions = new JPanel(new GridLayout(0, 1, 8, 8));
        actions.setOpaque(false);
        actions.add(deleteButton);
        actions.add(clearButton);
        return actions;
    }

    private void fillDetailFromSelection() {
        int row = table.getSelectedRow();
        if (row < 0) {
            return;
        }
        int modelRow = table.convertRowIndexToModel(row);
        selectedId = String.valueOf(tableModel.getValueAt(modelRow, 0));
        repository.getHistories().stream()
                .filter(history -> history.getId().equals(selectedId))
                .findFirst()
                .ifPresent(this::showDetail);
    }

    private void showDetail(DiagnosisHistory history) {
        String diseaseName = repository.findDisease(history.getDiseaseId())
                .map(disease -> disease.getCode() + " - " + disease.getName())
                .orElse("Tidak diketahui");
        String symptoms = history.getSymptomIds().stream()
                .map(repository::findSymptom)
                .flatMap(java.util.Optional::stream)
                .map(Symptom::toString)
                .collect(Collectors.joining("\n- "));

        StringBuilder builder = new StringBuilder();
        builder.append("Tanggal: ").append(history.getDiagnosedAt().format(FORMATTER)).append("\n");
        builder.append("Pengguna: ").append(history.getUsername()).append("\n");
        builder.append("Hasil: ").append(diseaseName).append("\n");
        builder.append("Kecocokan: ").append(String.format("%.0f%%", history.getConfidence())).append("\n\n");
        builder.append("Gejala Dipilih:\n").append(symptoms.isBlank() ? "-" : "- " + symptoms).append("\n\n");
        builder.append("Ringkasan:\n").append(history.getSummary()).append("\n\n");
        appendSolutionDetail(builder, history);
        builder.append("\n");
        builder.append("Catatan:\n").append(history.getNote().isBlank() ? "-" : history.getNote());
        detailArea.setText(builder.toString());
        detailArea.setCaretPosition(0);
    }

    private void appendSolutionDetail(StringBuilder builder, DiagnosisHistory history) {
        String title = history.getSolutionTitle();
        String handling = history.getSolutionHandling();
        String prevention = history.getSolutionPrevention();

        if (title.isBlank() && handling.isBlank() && prevention.isBlank()) {
            Solution currentSolution = repository.findSolutionByDiseaseId(history.getDiseaseId()).orElse(null);
            if (currentSolution != null) {
                title = currentSolution.getTitle();
                handling = currentSolution.getHandling();
                prevention = currentSolution.getPrevention();
            }
        }

        builder.append("Solusi Penyakit:\n");
        if (title.isBlank() && handling.isBlank() && prevention.isBlank()) {
            builder.append("Solusi belum tersedia untuk penyakit ini.\n\n");
            return;
        }
        builder.append(title.isBlank() ? "-" : title).append("\n\n");
        builder.append("Penanganan:\n").append(handling.isBlank() ? "-" : handling).append("\n\n");
        builder.append("Pencegahan:\n").append(prevention.isBlank() ? "-" : prevention).append("\n\n");
    }

    private void deleteSelectedHistory() {
        if (selectedId == null) {
            DialogUtil.info(this, "Pilih riwayat yang akan dihapus.");
            return;
        }
        if (!DialogUtil.confirm(this, "Hapus riwayat diagnosa ini?")) {
            return;
        }
        try {
            repository.deleteHistory(selectedId);
            refreshData();
            selectedId = null;
            detailArea.setText("Pilih salah satu riwayat untuk melihat detail.");
            DialogUtil.info(this, "Riwayat berhasil dihapus.");
        } catch (Exception ex) {
            DialogUtil.error(this, ex);
        }
    }

    private void clearAllHistories() {
        if (!DialogUtil.confirm(this, "Hapus semua riwayat diagnosa?")) {
            return;
        }
        try {
            repository.clearHistories();
            refreshData();
            selectedId = null;
            detailArea.setText("Belum ada riwayat diagnosa.");
            DialogUtil.info(this, "Semua riwayat berhasil dihapus.");
        } catch (Exception ex) {
            DialogUtil.error(this, ex);
        }
    }

    private void hideIdColumn() {
        table.getColumnModel().getColumn(0).setMinWidth(0);
        table.getColumnModel().getColumn(0).setMaxWidth(0);
        table.getColumnModel().getColumn(0).setPreferredWidth(0);
    }
}

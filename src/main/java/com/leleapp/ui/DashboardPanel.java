package com.leleapp.ui;

import com.leleapp.model.DiagnosisHistory;
import com.leleapp.model.Disease;
import com.leleapp.repository.AppRepository;

import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.time.format.DateTimeFormatter;

public class DashboardPanel extends JPanel implements Refreshable {
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private final AppRepository repository;
    private final JLabel gejalaValue = metricValue();
    private final JLabel penyakitValue = metricValue();
    private final JLabel solusiValue = metricValue();
    private final JLabel riwayatValue = metricValue();
    private final DefaultTableModel recentModel = new DefaultTableModel(
            new Object[]{"Tanggal", "Pengguna", "Hasil", "Kecocokan"}, 0
    ) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    public DashboardPanel(AppRepository repository) {
        this.repository = repository;
        buildLayout();
        refreshData();
    }

    @Override
    public void refreshData() {
        gejalaValue.setText(String.valueOf(repository.getSymptoms().size()));
        penyakitValue.setText(String.valueOf(repository.getDiseases().size()));
        solusiValue.setText(String.valueOf(repository.getSolutions().size()));
        riwayatValue.setText(String.valueOf(repository.getHistories().size()));

        recentModel.setRowCount(0);
        repository.getHistories().stream()
                .limit(8)
                .forEach(history -> recentModel.addRow(new Object[]{
                        history.getDiagnosedAt().format(FORMATTER),
                        history.getUsername(),
                        diseaseName(history),
                        String.format("%.0f%%", history.getConfidence())
                }));
    }

    private void buildLayout() {
        JPanel page = UiTheme.page(
                "Halaman Utama",
                "Ringkasan data aplikasi penyakit lele dan riwayat diagnosa terakhir."
        );
        setLayout(new BorderLayout());
        add(page, BorderLayout.CENTER);

        JPanel content = new JPanel(new BorderLayout(0, 16));
        content.setOpaque(false);

        JPanel metrics = new JPanel(new GridLayout(1, 4, 14, 14));
        metrics.setOpaque(false);
        metrics.add(metricCard("Data Gejala", gejalaValue));
        metrics.add(metricCard("Data Penyakit", penyakitValue));
        metrics.add(metricCard("Data Solusi", solusiValue));
        metrics.add(metricCard("Riwayat Diagnosa", riwayatValue));

        JTable table = new JTable(recentModel);
        UiTheme.table(table);
        JPanel recentCard = UiTheme.card();
        recentCard.setLayout(new BorderLayout(0, 12));
        JLabel title = UiTheme.label("Riwayat Diagnosa Terbaru");
        title.setFont(new Font("Segoe UI", Font.BOLD, 16));
        recentCard.add(title, BorderLayout.NORTH);
        recentCard.add(UiTheme.scroll(table), BorderLayout.CENTER);

        content.add(metrics, BorderLayout.NORTH);
        content.add(recentCard, BorderLayout.CENTER);
        page.add(content, BorderLayout.CENTER);
    }

    private JPanel metricCard(String label, JLabel value) {
        JPanel card = UiTheme.card();
        card.setLayout(new GridLayout(0, 1, 0, 8));
        JLabel labelView = new JLabel(label);
        labelView.setFont(new Font("Segoe UI", Font.BOLD, 13));
        labelView.setForeground(UiTheme.MUTED);
        card.add(labelView);
        card.add(value);
        return card;
    }

    private static JLabel metricValue() {
        JLabel label = new JLabel("0");
        label.setFont(new Font("Segoe UI", Font.BOLD, 32));
        label.setForeground(UiTheme.PRIMARY);
        return label;
    }

    private String diseaseName(DiagnosisHistory history) {
        return repository.findDisease(history.getDiseaseId())
                .map(Disease::getName)
                .orElse("Tidak diketahui");
    }
}

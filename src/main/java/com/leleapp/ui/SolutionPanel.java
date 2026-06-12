package com.leleapp.ui;

import com.leleapp.model.Disease;
import com.leleapp.model.Solution;
import com.leleapp.repository.AppRepository;

import javax.swing.DefaultComboBoxModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;

public class SolutionPanel extends JPanel implements Refreshable {
    private final AppRepository repository;
    private final DefaultTableModel tableModel = new DefaultTableModel(
            new Object[]{"ID", "Penyakit", "Judul Solusi", "Penanganan", "Pencegahan"}, 0
    ) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable table = new JTable(tableModel);
    private final DefaultComboBoxModel<Disease> diseaseModel = new DefaultComboBoxModel<>();
    private final JComboBox<Disease> diseaseCombo = new JComboBox<>(diseaseModel);
    private final JTextField titleField = UiTheme.textField();
    private final JTextArea handlingArea = UiTheme.textArea(5);
    private final JTextArea preventionArea = UiTheme.textArea(5);
    private String selectedId;

    public SolutionPanel(AppRepository repository) {
        this.repository = repository;
        buildLayout();
        refreshData();
    }

    @Override
    public void refreshData() {
        Disease selectedDisease = (Disease) diseaseCombo.getSelectedItem();
        diseaseModel.removeAllElements();
        for (Disease disease : repository.getDiseases()) {
            diseaseModel.addElement(disease);
        }
        if (selectedDisease != null) {
            selectDisease(selectedDisease.getId());
        }

        tableModel.setRowCount(0);
        for (Solution solution : repository.getSolutions()) {
            String diseaseName = repository.findDisease(solution.getDiseaseId())
                    .map(Disease::getName)
                    .orElse("Penyakit tidak ditemukan");
            tableModel.addRow(new Object[]{
                    solution.getId(),
                    diseaseName,
                    solution.getTitle(),
                    solution.getHandling(),
                    solution.getPrevention()
            });
        }
        hideIdColumn();
    }

    private void buildLayout() {
        JPanel page = UiTheme.page(
                "Data Solusi Penyakit",
                "Kelola rekomendasi penanganan dan pencegahan untuk setiap penyakit."
        );
        setLayout(new BorderLayout());
        add(page, BorderLayout.CENTER);

        JPanel content = new JPanel(new BorderLayout(16, 0));
        content.setOpaque(false);

        UiTheme.table(table);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getSelectionModel().addListSelectionListener(event -> {
            if (!event.getValueIsAdjusting()) {
                fillFormFromSelection();
            }
        });

        diseaseCombo.setFont(new java.awt.Font("Segoe UI", java.awt.Font.PLAIN, 13));

        JPanel formCard = UiTheme.card();
        formCard.setLayout(new BorderLayout(0, 14));
        UiTheme.setFixedWidth(formCard, 380);
        formCard.add(buildForm(), BorderLayout.CENTER);
        formCard.add(buildActions(), BorderLayout.SOUTH);

        content.add(UiTheme.scroll(table), BorderLayout.CENTER);
        content.add(formCard, BorderLayout.EAST);
        page.add(content, BorderLayout.CENTER);
    }

    private JPanel buildForm() {
        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);

        addField(form, "Penyakit", diseaseCombo, 0);
        addField(form, "Judul Solusi", titleField, 1);
        addField(form, "Penanganan", UiTheme.scroll(handlingArea), 2);
        addField(form, "Pencegahan", UiTheme.scroll(preventionArea), 3);
        return form;
    }

    private JPanel buildActions() {
        JButton addButton = UiTheme.primaryButton("Tambah");
        JButton updateButton = UiTheme.secondaryButton("Ubah");
        JButton deleteButton = UiTheme.dangerButton("Hapus");
        JButton clearButton = UiTheme.secondaryButton("Bersihkan");

        addButton.addActionListener(event -> saveNewSolution());
        updateButton.addActionListener(event -> updateSolution());
        deleteButton.addActionListener(event -> deleteSolution());
        clearButton.addActionListener(event -> clearForm());

        JPanel actions = new JPanel(new GridLayout(0, 2, 8, 8));
        actions.setOpaque(false);
        actions.add(addButton);
        actions.add(updateButton);
        actions.add(deleteButton);
        actions.add(clearButton);
        return actions;
    }

    private void addField(JPanel form, String label, java.awt.Component component, int row) {
        GridBagConstraints labelConstraints = UiTheme.constraints(0, row * 2);
        labelConstraints.insets = new java.awt.Insets(2, 0, 3, 0);
        form.add(UiTheme.label(label), labelConstraints);

        GridBagConstraints fieldConstraints = UiTheme.constraints(0, row * 2 + 1);
        fieldConstraints.insets = new java.awt.Insets(0, 0, 12, 0);
        if (row >= 2) {
            fieldConstraints.weighty = 1;
            fieldConstraints.fill = GridBagConstraints.BOTH;
        }
        form.add(component, fieldConstraints);
    }

    private void saveNewSolution() {
        saveSolution(null, "Data solusi berhasil ditambahkan.");
    }

    private void updateSolution() {
        if (selectedId == null) {
            DialogUtil.info(this, "Pilih data solusi yang akan diubah.");
            return;
        }
        saveSolution(selectedId, "Data solusi berhasil diperbarui.");
    }

    private void saveSolution(String existingId, String successMessage) {
        Disease disease = (Disease) diseaseCombo.getSelectedItem();
        if (disease == null) {
            DialogUtil.info(this, "Tambahkan data penyakit terlebih dahulu.");
            return;
        }
        try {
            repository.saveSolution(
                    existingId,
                    disease.getId(),
                    titleField.getText(),
                    handlingArea.getText(),
                    preventionArea.getText()
            );
            refreshData();
            clearForm();
            DialogUtil.info(this, successMessage);
        } catch (Exception ex) {
            DialogUtil.error(this, ex);
        }
    }

    private void deleteSolution() {
        if (selectedId == null) {
            DialogUtil.info(this, "Pilih data solusi yang akan dihapus.");
            return;
        }
        if (!DialogUtil.confirm(this, "Hapus data solusi ini?")) {
            return;
        }
        try {
            repository.deleteSolution(selectedId);
            refreshData();
            clearForm();
            DialogUtil.info(this, "Data solusi berhasil dihapus.");
        } catch (Exception ex) {
            DialogUtil.error(this, ex);
        }
    }

    private void fillFormFromSelection() {
        int row = table.getSelectedRow();
        if (row < 0) {
            return;
        }
        int modelRow = table.convertRowIndexToModel(row);
        selectedId = String.valueOf(tableModel.getValueAt(modelRow, 0));
        repository.findSolution(selectedId).ifPresent(solution -> {
            selectDisease(solution.getDiseaseId());
            titleField.setText(solution.getTitle());
            handlingArea.setText(solution.getHandling());
            preventionArea.setText(solution.getPrevention());
        });
    }

    private void selectDisease(String diseaseId) {
        for (int i = 0; i < diseaseModel.getSize(); i++) {
            if (diseaseModel.getElementAt(i).getId().equals(diseaseId)) {
                diseaseCombo.setSelectedIndex(i);
                return;
            }
        }
    }

    private void clearForm() {
        selectedId = null;
        table.clearSelection();
        if (diseaseModel.getSize() > 0) {
            diseaseCombo.setSelectedIndex(0);
        }
        titleField.setText("");
        handlingArea.setText("");
        preventionArea.setText("");
    }

    private void hideIdColumn() {
        table.getColumnModel().getColumn(0).setMinWidth(0);
        table.getColumnModel().getColumn(0).setMaxWidth(0);
        table.getColumnModel().getColumn(0).setPreferredWidth(0);
    }
}

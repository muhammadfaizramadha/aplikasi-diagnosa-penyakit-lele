package com.leleapp.ui;

import com.leleapp.model.Disease;
import com.leleapp.model.Symptom;
import com.leleapp.repository.AppRepository;

import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JList;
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
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class DiseasePanel extends JPanel implements Refreshable {
    private final AppRepository repository;
    private final DefaultTableModel tableModel = new DefaultTableModel(
            new Object[]{"ID", "Kode", "Nama Penyakit", "Gejala Terkait", "Deskripsi"}, 0
    ) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable table = new JTable(tableModel);
    private final JLabel codeValueLabel = new JLabel("Otomatis saat data ditambahkan");
    private final JTextField nameField = UiTheme.textField();
    private final JTextArea descriptionArea = UiTheme.textArea(4);
    private final DefaultListModel<Symptom> symptomListModel = new DefaultListModel<>();
    private final JList<Symptom> symptomList = new JList<>(symptomListModel);
    private String selectedId;

    public DiseasePanel(AppRepository repository) {
        this.repository = repository;
        buildLayout();
        refreshData();
    }

    @Override
    public void refreshData() {
        refreshSymptomList();
        Map<String, Symptom> symptoms = repository.getSymptoms().stream()
                .collect(Collectors.toMap(Symptom::getId, symptom -> symptom));

        tableModel.setRowCount(0);
        for (Disease disease : repository.getDiseases()) {
            String symptomCodes = disease.getSymptomIds().stream()
                    .map(symptoms::get)
                    .filter(symptom -> symptom != null)
                    .map(Symptom::getCode)
                    .collect(Collectors.joining(", "));
            tableModel.addRow(new Object[]{
                    disease.getId(),
                    disease.getCode(),
                    disease.getName(),
                    symptomCodes,
                    disease.getDescription()
            });
        }
        hideIdColumn();
    }

    private void buildLayout() {
        JPanel page = UiTheme.page(
                "Data Penyakit",
                "Kelola penyakit lele dan tentukan gejala yang menjadi dasar diagnosa."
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

        symptomList.setVisibleRowCount(6);
        symptomList.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
        symptomList.setFont(new java.awt.Font("Segoe UI", java.awt.Font.PLAIN, 13));

        JPanel formCard = UiTheme.card();
        formCard.setLayout(new BorderLayout(0, 14));
        UiTheme.setFixedWidth(formCard, 360);
        formCard.add(buildForm(), BorderLayout.CENTER);
        formCard.add(buildActions(), BorderLayout.SOUTH);

        content.add(UiTheme.scroll(table), BorderLayout.CENTER);
        content.add(formCard, BorderLayout.EAST);
        page.add(content, BorderLayout.CENTER);
    }

    private JPanel buildForm() {
        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);

        codeValueLabel.setFont(new java.awt.Font("Segoe UI", java.awt.Font.PLAIN, 13));
        codeValueLabel.setForeground(UiTheme.MUTED);
        addField(form, "Kode Penyakit", codeValueLabel, 0);
        addField(form, "Nama Penyakit", nameField, 1);
        addField(form, "Deskripsi", UiTheme.scroll(descriptionArea), 2);
        addField(form, "Gejala Terkait", UiTheme.scroll(symptomList), 3);
        return form;
    }

    private JPanel buildActions() {
        JButton addButton = UiTheme.primaryButton("Tambah");
        JButton updateButton = UiTheme.secondaryButton("Ubah");
        JButton deleteButton = UiTheme.dangerButton("Hapus");
        JButton clearButton = UiTheme.secondaryButton("Bersihkan");

        addButton.addActionListener(event -> addDisease());
        updateButton.addActionListener(event -> updateDisease());
        deleteButton.addActionListener(event -> deleteDisease());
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
        if (row == 3) {
            fieldConstraints.weighty = 1;
            fieldConstraints.fill = GridBagConstraints.BOTH;
        }
        form.add(component, fieldConstraints);
    }

    private void addDisease() {
        try {
            repository.addDisease(nameField.getText(), descriptionArea.getText(), selectedSymptomIds());
            refreshData();
            clearForm();
            DialogUtil.info(this, "Data penyakit berhasil ditambahkan.");
        } catch (Exception ex) {
            DialogUtil.error(this, ex);
        }
    }

    private void updateDisease() {
        if (selectedId == null) {
            DialogUtil.info(this, "Pilih data penyakit yang akan diubah.");
            return;
        }
        try {
            repository.updateDisease(selectedId, nameField.getText(), descriptionArea.getText(), selectedSymptomIds());
            refreshData();
            clearForm();
            DialogUtil.info(this, "Data penyakit berhasil diperbarui.");
        } catch (Exception ex) {
            DialogUtil.error(this, ex);
        }
    }

    private void deleteDisease() {
        if (selectedId == null) {
            DialogUtil.info(this, "Pilih data penyakit yang akan dihapus.");
            return;
        }
        if (!DialogUtil.confirm(this, "Hapus penyakit ini beserta solusi yang terkait?")) {
            return;
        }
        try {
            repository.deleteDisease(selectedId);
            refreshData();
            clearForm();
            DialogUtil.info(this, "Data penyakit berhasil dihapus.");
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
        repository.findDisease(selectedId).ifPresent(disease -> {
            codeValueLabel.setText(disease.getCode());
            nameField.setText(disease.getName());
            descriptionArea.setText(disease.getDescription());
            selectSymptoms(disease.getSymptomIds());
        });
    }

    private void refreshSymptomList() {
        List<String> selected = selectedSymptomIds();
        symptomListModel.clear();
        for (Symptom symptom : repository.getSymptoms()) {
            symptomListModel.addElement(symptom);
        }
        selectSymptoms(selected);
    }

    private void selectSymptoms(List<String> ids) {
        List<Integer> indices = new ArrayList<>();
        for (int i = 0; i < symptomListModel.size(); i++) {
            if (ids.contains(symptomListModel.get(i).getId())) {
                indices.add(i);
            }
        }
        int[] selectedIndices = indices.stream().mapToInt(Integer::intValue).toArray();
        symptomList.setSelectedIndices(selectedIndices);
    }

    private List<String> selectedSymptomIds() {
        return symptomList.getSelectedValuesList().stream()
                .map(Symptom::getId)
                .toList();
    }

    private void clearForm() {
        selectedId = null;
        table.clearSelection();
        codeValueLabel.setText("Otomatis saat data ditambahkan");
        nameField.setText("");
        descriptionArea.setText("");
        symptomList.clearSelection();
        nameField.requestFocusInWindow();
    }

    private void hideIdColumn() {
        table.getColumnModel().getColumn(0).setMinWidth(0);
        table.getColumnModel().getColumn(0).setMaxWidth(0);
        table.getColumnModel().getColumn(0).setPreferredWidth(0);
    }
}

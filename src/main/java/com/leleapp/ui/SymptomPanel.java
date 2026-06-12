package com.leleapp.ui;

import com.leleapp.model.Symptom;
import com.leleapp.repository.AppRepository;

import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Dialog;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;

public class SymptomPanel extends JPanel implements Refreshable {
    private final AppRepository repository;
    private final DefaultTableModel tableModel = new DefaultTableModel(
            new Object[]{"ID", "Kode", "Nama Gejala", "Deskripsi"}, 0
    ) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable table = new JTable(tableModel);
    private final JLabel codeValueLabel = new JLabel("Otomatis saat data ditambahkan");
    private final JTextField nameField = UiTheme.textField();
    private final JTextArea descriptionArea = UiTheme.textArea(5);
    private String selectedId;

    public SymptomPanel(AppRepository repository) {
        this.repository = repository;
        buildLayout();
        refreshData();
    }

    @Override
    public void refreshData() {
        tableModel.setRowCount(0);
        for (Symptom symptom : repository.getSymptoms()) {
            tableModel.addRow(new Object[]{
                    symptom.getId(),
                    symptom.getCode(),
                    symptom.getName(),
                    symptom.getDescription()
            });
        }
        hideIdColumn();
    }

    private void buildLayout() {
        JPanel page = UiTheme.page(
                "Data Gejala Lele",
                "Kelola kode, nama, dan deskripsi gejala yang dipakai pada proses diagnosa."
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

        JPanel formCard = UiTheme.card();
        formCard.setLayout(new BorderLayout(0, 14));
        UiTheme.setFixedWidth(formCard, 330);
        formCard.add(buildForm(), BorderLayout.CENTER);
        formCard.add(buildActions(), BorderLayout.SOUTH);

        content.add(UiTheme.scroll(table), BorderLayout.CENTER);
        content.add(formCard, BorderLayout.EAST);
        page.add(content, BorderLayout.CENTER);
    }

    private JPanel buildForm() {
        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);

        codeValueLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        codeValueLabel.setForeground(UiTheme.MUTED);
        addField(form, "Kode Gejala", codeValueLabel, 0);
        addField(form, "Nama Gejala", nameField, 1);
        addField(form, "Deskripsi", UiTheme.scroll(descriptionArea), 2);
        return form;
    }

    private JPanel buildActions() {
        JButton addButton = UiTheme.primaryButton("Tambah");
        JButton updateButton = UiTheme.secondaryButton("Ubah");
        JButton deleteButton = UiTheme.dangerButton("Hapus");
        JButton clearButton = UiTheme.secondaryButton("Bersihkan");

        addButton.addActionListener(event -> showAddSymptomDialog());
        updateButton.addActionListener(event -> updateSymptom());
        deleteButton.addActionListener(event -> deleteSymptom());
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
        form.add(component, fieldConstraints);
    }

    private void showAddSymptomDialog() {
        JDialog dialog = new JDialog(
                SwingUtilities.getWindowAncestor(this),
                "Tambah Data Gejala",
                Dialog.ModalityType.APPLICATION_MODAL
        );

        JTextField newNameField = UiTheme.textField();
        JTextArea newDescriptionArea = UiTheme.textArea(5);

        JPanel content = new JPanel(new BorderLayout(0, 14));
        content.setBackground(UiTheme.SURFACE);
        content.setBorder(new EmptyBorder(18, 18, 18, 18));

        JLabel title = UiTheme.label("Tambah Data Gejala");
        title.setFont(new Font("Segoe UI", Font.BOLD, 16));

        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        addField(form, "Nama Gejala", newNameField, 0);
        addField(form, "Deskripsi", UiTheme.scroll(newDescriptionArea), 1);

        JButton saveButton = UiTheme.primaryButton("Simpan");
        JButton cancelButton = UiTheme.secondaryButton("Batal");
        saveButton.addActionListener(event -> {
            try {
                repository.addSymptom(newNameField.getText(), newDescriptionArea.getText());
                refreshData();
                clearForm();
                dialog.dispose();
                DialogUtil.info(this, "Data gejala berhasil ditambahkan dengan kode otomatis.");
            } catch (Exception ex) {
                DialogUtil.error(dialog, ex);
            }
        });
        cancelButton.addActionListener(event -> dialog.dispose());

        JPanel actions = new JPanel(new GridLayout(1, 2, 8, 0));
        actions.setOpaque(false);
        actions.add(saveButton);
        actions.add(cancelButton);

        content.add(title, BorderLayout.NORTH);
        content.add(form, BorderLayout.CENTER);
        content.add(actions, BorderLayout.SOUTH);

        dialog.setContentPane(content);
        dialog.setMinimumSize(new Dimension(430, 330));
        dialog.pack();
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    private void updateSymptom() {
        if (selectedId == null) {
            DialogUtil.info(this, "Pilih data gejala yang akan diubah.");
            return;
        }
        try {
            repository.updateSymptom(selectedId, nameField.getText(), descriptionArea.getText());
            refreshData();
            clearForm();
            DialogUtil.info(this, "Data gejala berhasil diperbarui.");
        } catch (Exception ex) {
            DialogUtil.error(this, ex);
        }
    }

    private void deleteSymptom() {
        if (selectedId == null) {
            DialogUtil.info(this, "Pilih data gejala yang akan dihapus.");
            return;
        }
        if (!DialogUtil.confirm(this, "Hapus data gejala ini?")) {
            return;
        }
        try {
            repository.deleteSymptom(selectedId);
            refreshData();
            clearForm();
            DialogUtil.info(this, "Data gejala berhasil dihapus.");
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
        codeValueLabel.setText(String.valueOf(tableModel.getValueAt(modelRow, 1)));
        nameField.setText(String.valueOf(tableModel.getValueAt(modelRow, 2)));
        descriptionArea.setText(String.valueOf(tableModel.getValueAt(modelRow, 3)));
    }

    private void clearForm() {
        selectedId = null;
        table.clearSelection();
        codeValueLabel.setText("Otomatis saat data ditambahkan");
        nameField.setText("");
        descriptionArea.setText("");
        nameField.requestFocusInWindow();
    }

    private void hideIdColumn() {
        table.getColumnModel().getColumn(0).setMinWidth(0);
        table.getColumnModel().getColumn(0).setMaxWidth(0);
        table.getColumnModel().getColumn(0).setPreferredWidth(0);
    }
}

package com.leleapp.ui;

import com.leleapp.model.UserAccount;
import com.leleapp.repository.AppRepository;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.util.LinkedHashMap;
import java.util.Map;

public class MainShellPanel extends JPanel {
    private final CardLayout contentLayout = new CardLayout();
    private final JPanel contentPanel = new JPanel(contentLayout);
    private final Map<String, JButton> navigationButtons = new LinkedHashMap<>();
    private final Map<String, Refreshable> refreshablePages = new LinkedHashMap<>();

    public MainShellPanel(AppRepository repository, UserAccount currentUser, Runnable onLogout) {
        setLayout(new BorderLayout());
        setBackground(UiTheme.BACKGROUND);

        DashboardPanel dashboardPanel = new DashboardPanel(repository);
        SymptomPanel symptomPanel = new SymptomPanel(repository);
        DiseasePanel diseasePanel = new DiseasePanel(repository);
        SolutionPanel solutionPanel = new SolutionPanel(repository);
        DiagnosisPanel diagnosisPanel = new DiagnosisPanel(repository, currentUser);
        HistoryPanel historyPanel = new HistoryPanel(repository);

        registerPage("dashboard", "Halaman Utama", dashboardPanel);
        registerPage("gejala", "Data Gejala Lele", symptomPanel);
        registerPage("penyakit", "Data Penyakit", diseasePanel);
        registerPage("solusi", "Solusi Penyakit", solutionPanel);
        registerPage("diagnosa", "Diagnosa Penyakit", diagnosisPanel);
        registerPage("riwayat", "Riwayat Penyakit", historyPanel);

        add(buildSidebar(currentUser, onLogout), BorderLayout.WEST);
        add(contentPanel, BorderLayout.CENTER);
        showPage("dashboard");
    }

    private void registerPage(String key, String title, JPanel page) {
        contentPanel.add(page, key);
        if (page instanceof Refreshable refreshable) {
            refreshablePages.put(key, refreshable);
        }
        JButton navButton = createNavButton(title);
        navButton.addActionListener(event -> showPage(key));
        navigationButtons.put(key, navButton);
    }

    private JPanel buildSidebar(UserAccount currentUser, Runnable onLogout) {
        JPanel sidebar = new JPanel(new BorderLayout(0, 16));
        sidebar.setPreferredSize(new Dimension(250, 0));
        sidebar.setBackground(UiTheme.PRIMARY_DARK);
        sidebar.setBorder(new EmptyBorder(22, 18, 18, 18));

        JPanel top = new JPanel(new java.awt.GridLayout(0, 1, 0, 4));
        top.setOpaque(false);
        JLabel appName = new JLabel("Penyakit Lele");
        appName.setFont(new Font("Segoe UI", Font.BOLD, 22));
        appName.setForeground(Color.WHITE);
        JLabel userLabel = new JLabel("Masuk: " + currentUser.getFullName());
        userLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        userLabel.setForeground(new Color(210, 231, 233));
        top.add(appName);
        top.add(userLabel);

        JPanel navigation = new JPanel(new java.awt.GridLayout(0, 1, 0, 8));
        navigation.setOpaque(false);
        navigationButtons.values().forEach(navigation::add);

        JButton logoutButton = UiTheme.dangerButton("Keluar");
        logoutButton.addActionListener(event -> {
            if (DialogUtil.confirm(this, "Keluar dari aplikasi?")) {
                onLogout.run();
            }
        });

        sidebar.add(top, BorderLayout.NORTH);
        sidebar.add(navigation, BorderLayout.CENTER);
        sidebar.add(logoutButton, BorderLayout.SOUTH);
        return sidebar;
    }

    private JButton createNavButton(String title) {
        JButton button = UiTheme.secondaryButton(title);
        button.setHorizontalAlignment(JButton.LEFT);
        button.setBackground(new Color(232, 244, 245));
        return button;
    }

    private void showPage(String key) {
        refreshablePages.values().forEach(Refreshable::refreshData);
        contentLayout.show(contentPanel, key);
        navigationButtons.forEach((pageKey, button) -> {
            boolean active = pageKey.equals(key);
            button.setBackground(active ? UiTheme.ACCENT : new Color(232, 244, 245));
            button.setForeground(active ? Color.WHITE : UiTheme.TEXT);
        });
    }
}

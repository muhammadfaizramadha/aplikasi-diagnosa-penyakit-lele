package com.leleapp.ui;

import com.leleapp.model.UserAccount;
import com.leleapp.repository.AppRepository;

import javax.swing.JFrame;
import javax.swing.JPanel;
import java.awt.CardLayout;
import java.awt.Dimension;

public class AppFrame extends JFrame {
    private static final String LOGIN = "login";
    private static final String REGISTER = "register";
    private static final String MAIN = "main";

    private final AppRepository repository;
    private final CardLayout rootLayout = new CardLayout();
    private final JPanel rootPanel = new JPanel(rootLayout);
    private final LoginPanel loginPanel;
    private final RegisterPanel registerPanel;
    private MainShellPanel mainShellPanel;
    private UserAccount currentUser;

    public AppFrame(AppRepository repository) {
        super("Aplikasi Penyakit Lele");
        this.repository = repository;
        this.loginPanel = new LoginPanel(repository, this::handleLogin, this::showRegister);
        this.registerPanel = new RegisterPanel(repository, this::handleLogin, this::showLogin);

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1100, 720));
        setSize(new Dimension(1180, 760));
        setLocationRelativeTo(null);

        rootPanel.add(loginPanel, LOGIN);
        rootPanel.add(registerPanel, REGISTER);
        setContentPane(rootPanel);
        showLogin();
    }

    public void showLogin() {
        loginPanel.clearForm();
        rootLayout.show(rootPanel, LOGIN);
    }

    public void showRegister() {
        registerPanel.clearForm();
        rootLayout.show(rootPanel, REGISTER);
    }

    private void handleLogin(UserAccount user) {
        currentUser = user;
        if (mainShellPanel != null) {
            rootPanel.remove(mainShellPanel);
        }
        mainShellPanel = new MainShellPanel(repository, currentUser, this::logout);
        rootPanel.add(mainShellPanel, MAIN);
        rootLayout.show(rootPanel, MAIN);
    }

    private void logout() {
        currentUser = null;
        showLogin();
    }
}

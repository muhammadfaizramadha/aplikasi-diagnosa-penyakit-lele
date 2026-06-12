package com.leleapp.ui;

import com.leleapp.model.UserAccount;
import com.leleapp.repository.AppRepository;
import com.leleapp.util.AppException;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridBagLayout;
import java.util.Arrays;
import java.util.function.Consumer;

public class RegisterPanel extends JPanel {
    private final AppRepository repository;
    private final Consumer<UserAccount> onRegistered;
    private final Runnable onBackToLogin;
    private final JTextField fullNameField = UiTheme.textField();
    private final JTextField usernameField = UiTheme.textField();
    private final JPasswordField passwordField = UiTheme.passwordField();
    private final JPasswordField confirmPasswordField = UiTheme.passwordField();

    public RegisterPanel(AppRepository repository, Consumer<UserAccount> onRegistered, Runnable onBackToLogin) {
        this.repository = repository;
        this.onRegistered = onRegistered;
        this.onBackToLogin = onBackToLogin;
        buildLayout();
    }

    public void clearForm() {
        fullNameField.setText("");
        usernameField.setText("");
        passwordField.setText("");
        confirmPasswordField.setText("");
    }

    private void buildLayout() {
        setLayout(new BorderLayout());
        setBackground(UiTheme.PRIMARY_DARK);

        JPanel container = new JPanel(new GridBagLayout());
        container.setOpaque(false);
        add(container, BorderLayout.CENTER);

        JPanel card = UiTheme.card();
        card.setLayout(new BorderLayout(0, 18));
        card.setBorder(new EmptyBorder(30, 34, 30, 34));

        JPanel header = new JPanel(new java.awt.GridLayout(0, 1, 0, 6));
        header.setOpaque(false);
        JLabel title = new JLabel("Registrasi Pengguna");
        title.setFont(new Font("Segoe UI", Font.BOLD, 26));
        title.setForeground(UiTheme.PRIMARY);
        JLabel subtitle = new JLabel("Buat akun untuk masuk ke aplikasi.");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        subtitle.setForeground(UiTheme.MUTED);
        header.add(title);
        header.add(subtitle);

        JPanel form = new JPanel(new java.awt.GridBagLayout());
        form.setOpaque(false);
        addField(form, "Nama Lengkap", fullNameField, 0);
        addField(form, "Username", usernameField, 1);
        addField(form, "Password", UiTheme.passwordFieldWithToggle(passwordField), 2);
        addField(form, "Konfirmasi Password", UiTheme.passwordFieldWithToggle(confirmPasswordField), 3);

        JButton registerButton = UiTheme.primaryButton("Daftar dan Masuk");
        JButton backButton = UiTheme.secondaryButton("Kembali ke Login");
        registerButton.addActionListener(event -> register());
        backButton.addActionListener(event -> onBackToLogin.run());

        JPanel actions = new JPanel(new java.awt.GridLayout(0, 1, 0, 10));
        actions.setOpaque(false);
        actions.add(registerButton);
        actions.add(backButton);

        card.add(header, BorderLayout.NORTH);
        card.add(form, BorderLayout.CENTER);
        card.add(actions, BorderLayout.SOUTH);
        UiTheme.setFixedWidth(card, 460);
        container.add(card);
    }

    private void addField(JPanel form, String label, java.awt.Component field, int row) {
        java.awt.GridBagConstraints labelConstraints = UiTheme.constraints(0, row * 2);
        labelConstraints.insets = new java.awt.Insets(4, 0, 3, 0);
        form.add(UiTheme.label(label), labelConstraints);

        java.awt.GridBagConstraints fieldConstraints = UiTheme.constraints(0, row * 2 + 1);
        fieldConstraints.insets = new java.awt.Insets(0, 0, 10, 0);
        form.add(field, fieldConstraints);
    }

    private void register() {
        char[] password = passwordField.getPassword();
        char[] confirmation = confirmPasswordField.getPassword();
        try {
            if (!Arrays.equals(password, confirmation)) {
                throw new AppException("Konfirmasi password tidak sama.");
            }
            UserAccount user = repository.register(fullNameField.getText(), usernameField.getText(), password);
            DialogUtil.info(this, "Registrasi berhasil. Anda masuk sebagai " + user.getFullName() + ".");
            onRegistered.accept(user);
        } catch (Exception ex) {
            DialogUtil.error(this, ex);
        } finally {
            Arrays.fill(password, '\0');
            Arrays.fill(confirmation, '\0');
        }
    }
}

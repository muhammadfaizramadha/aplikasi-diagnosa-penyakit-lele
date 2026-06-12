package com.leleapp.ui;

import com.leleapp.model.UserAccount;
import com.leleapp.repository.AppRepository;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagLayout;
import java.awt.RenderingHints;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
import java.util.Arrays;
import java.util.function.Consumer;

public class LoginPanel extends JPanel {
    private final AppRepository repository;
    private final Consumer<UserAccount> onLogin;
    private final Runnable onRegister;
    private final JTextField usernameField = UiTheme.textField();
    private final JPasswordField passwordField = UiTheme.passwordField();

    public LoginPanel(AppRepository repository, Consumer<UserAccount> onLogin, Runnable onRegister) {
        this.repository = repository;
        this.onLogin = onLogin;
        this.onRegister = onRegister;
        buildLayout();
    }

    public void clearForm() {
        usernameField.setText("");
        passwordField.setText("");
        usernameField.requestFocusInWindow();
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        Graphics2D g2 = (Graphics2D) graphics.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int width = getWidth();
        int height = getHeight();
        g2.setPaint(new GradientPaint(0, 0, new Color(4, 43, 47), width, height, new Color(13, 104, 107)));
        g2.fillRect(0, 0, width, height);

        paintPondBands(g2, width, height);
        paintWaterLines(g2, width, height);
        paintSoftHighlights(g2, width, height);

        g2.dispose();
    }

    private void paintPondBands(Graphics2D g2, int width, int height) {
        Path2D upperBand = new Path2D.Double();
        upperBand.moveTo(0, height * 0.18);
        upperBand.curveTo(width * 0.22, height * 0.08, width * 0.38, height * 0.26, width * 0.62, height * 0.14);
        upperBand.curveTo(width * 0.82, height * 0.04, width * 0.94, height * 0.10, width, height * 0.05);
        upperBand.lineTo(width, 0);
        upperBand.lineTo(0, 0);
        upperBand.closePath();
        g2.setColor(new Color(255, 255, 255, 22));
        g2.fill(upperBand);

        Path2D lowerBand = new Path2D.Double();
        lowerBand.moveTo(0, height * 0.78);
        lowerBand.curveTo(width * 0.22, height * 0.66, width * 0.46, height * 0.86, width * 0.72, height * 0.74);
        lowerBand.curveTo(width * 0.86, height * 0.68, width * 0.94, height * 0.74, width, height * 0.70);
        lowerBand.lineTo(width, height);
        lowerBand.lineTo(0, height);
        lowerBand.closePath();
        g2.setColor(new Color(0, 0, 0, 28));
        g2.fill(lowerBand);
    }

    private void paintWaterLines(Graphics2D g2, int width, int height) {
        g2.setStroke(new BasicStroke(1.3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        for (int i = 0; i < 12; i++) {
            int y = 76 + i * 54;
            Path2D line = new Path2D.Double();
            line.moveTo(-80, y);
            line.curveTo(width * 0.22, y - 36, width * 0.42, y + 34, width * 0.68, y - 10);
            line.curveTo(width * 0.82, y - 34, width * 0.94, y + 12, width + 80, y - 18);
            g2.setColor(new Color(255, 255, 255, i % 3 == 0 ? 30 : 18));
            g2.draw(line);
        }

        g2.setStroke(new BasicStroke(1f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.setColor(new Color(242, 147, 57, 42));
        for (int i = 0; i < 5; i++) {
            int x = width - 360 + i * 86;
            g2.drawRoundRect(x, 42 + i * 18, 148, 42, 24, 24);
        }
    }

    private void paintSoftHighlights(Graphics2D g2, int width, int height) {
        g2.setColor(new Color(255, 255, 255, 24));
        g2.fill(new Ellipse2D.Double(-90, 62, 260, 260));
        g2.setColor(new Color(242, 147, 57, 34));
        g2.fill(new Ellipse2D.Double(width - 190, height - 220, 180, 180));
        g2.setColor(new Color(255, 255, 255, 18));
        for (int i = 0; i < 30; i++) {
            int x = 36 + (i * 97) % Math.max(width - 72, 1);
            int y = 36 + (i * 53) % Math.max(height - 72, 1);
            int size = 2 + (i % 3);
            g2.fillOval(x, y, size, size);
        }
    }

    private void buildLayout() {
        setLayout(new BorderLayout());
        setBackground(UiTheme.PRIMARY_DARK);

        JPanel container = new JPanel(new GridBagLayout());
        container.setOpaque(false);
        container.setBorder(new EmptyBorder(34, 42, 34, 42));
        add(container, BorderLayout.CENTER);

        JPanel shell = new JPanel(new BorderLayout());
        shell.setOpaque(false);
        shell.setPreferredSize(new Dimension(930, 500));
        shell.add(new LoginVisualPanel(), BorderLayout.WEST);

        JPanel card = UiTheme.card();
        card.setLayout(new BorderLayout(0, 18));
        card.setBorder(new EmptyBorder(32, 34, 32, 34));
        card.setPreferredSize(new Dimension(430, 500));

        JPanel header = new JPanel(new java.awt.GridLayout(0, 1, 0, 6));
        header.setOpaque(false);
        JLabel title = new JLabel("Aplikasi Penyakit Lele");
        title.setFont(new Font("Segoe UI", Font.BOLD, 28));
        title.setForeground(UiTheme.PRIMARY);
        JLabel subtitle = new JLabel("Masuk untuk mengelola data dan diagnosa penyakit lele.");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        subtitle.setForeground(UiTheme.MUTED);
        header.add(title);
        header.add(subtitle);

        JPanel form = new JPanel(new java.awt.GridBagLayout());
        form.setOpaque(false);
        addField(form, "Username", usernameField, 0);
        addField(form, "Password", UiTheme.passwordFieldWithToggle(passwordField), 1);

        JButton loginButton = UiTheme.primaryButton("Masuk");
        JButton registerButton = UiTheme.secondaryButton("Buat Akun Baru");
        loginButton.addActionListener(event -> login());
        registerButton.addActionListener(event -> onRegister.run());
        passwordField.addActionListener(event -> login());

        JPanel actions = new JPanel(new java.awt.GridLayout(0, 1, 0, 10));
        actions.setOpaque(false);
        actions.add(loginButton);
        actions.add(registerButton);

        JLabel hint = new JLabel("Akun awal: admin / admin123");
        hint.setForeground(new Color(82, 96, 108));
        hint.setFont(new Font("Segoe UI", Font.PLAIN, 12));

        JPanel bottom = new JPanel(new BorderLayout(0, 10));
        bottom.setOpaque(false);
        bottom.add(actions, BorderLayout.CENTER);
        bottom.add(hint, BorderLayout.SOUTH);

        card.add(header, BorderLayout.NORTH);
        card.add(form, BorderLayout.CENTER);
        card.add(bottom, BorderLayout.SOUTH);
        shell.add(card, BorderLayout.CENTER);
        container.add(shell);
    }

    private void addField(JPanel form, String label, java.awt.Component field, int row) {
        java.awt.GridBagConstraints labelConstraints = UiTheme.constraints(0, row * 2);
        labelConstraints.insets = new java.awt.Insets(4, 0, 3, 0);
        form.add(UiTheme.label(label), labelConstraints);

        java.awt.GridBagConstraints fieldConstraints = UiTheme.constraints(0, row * 2 + 1);
        fieldConstraints.insets = new java.awt.Insets(0, 0, 14, 0);
        form.add(field, fieldConstraints);
    }

    private void login() {
        char[] password = passwordField.getPassword();
        try {
            repository.authenticate(usernameField.getText(), password)
                    .ifPresentOrElse(onLogin, () -> DialogUtil.error(this, new IllegalArgumentException("Username atau password salah.")));
        } finally {
            Arrays.fill(password, '\0');
        }
    }

    private static final class LoginVisualPanel extends JPanel {
        private LoginVisualPanel() {
            setPreferredSize(new Dimension(540, 560));
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);
            Graphics2D g2 = (Graphics2D) graphics.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int width = getWidth();
            int height = getHeight();
            g2.setClip(new RoundRectangle2D.Double(0, 0, width + 28, height - 10, 26, 26));
            g2.setPaint(new GradientPaint(0, 0, new Color(5, 56, 59), width, height, UiTheme.PRIMARY));
            g2.fillRect(0, 0, width, height);

            paintWaterField(g2, width, height);
            paintDiagnosisCard(g2);
            paintHeroCopy(g2);
            paintFishGroup(g2);
            paintAccentOrbs(g2, width);

            g2.dispose();
        }

        private void paintHeroCopy(Graphics2D g2) {
            g2.setColor(Color.WHITE);
            g2.setFont(new Font("Segoe UI", Font.BOLD, 31));
            g2.drawString("Diagnosa penyakit", 46, 78);
            g2.drawString("lele lebih terarah", 46, 116);
            g2.setFont(new Font("Segoe UI", Font.PLAIN, 14));
            g2.setColor(new Color(226, 244, 246));
            g2.drawString("Pantau gejala, cocokkan penyakit, dan simpan riwayat", 48, 156);
            g2.drawString("pemeriksaan untuk kebutuhan penelitian.", 48, 178);
        }

        private void paintWaterField(Graphics2D g2, int width, int height) {
            g2.setStroke(new BasicStroke(1.4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            for (int i = 0; i < 8; i++) {
                int y = 230 + i * 34;
                g2.setColor(new Color(255, 255, 255, 24));
                g2.drawArc(34 - i * 10, y, width - 40 + i * 28, 60, 0, 180);
            }

            g2.setColor(new Color(255, 255, 255, 26));
            for (int i = 0; i < 4; i++) {
                int x = 42 + i * 105;
                g2.fillRoundRect(x, height - 144 + (i % 2) * 18, 72, 18, 18, 18);
            }
        }

        private void paintDiagnosisCard(Graphics2D g2) {
            g2.setColor(new Color(255, 255, 255, 32));
            g2.fillRoundRect(52, 226, 250, 142, 24, 24);
            g2.setColor(new Color(255, 255, 255, 66));
            g2.setStroke(new BasicStroke(1.2f));
            g2.drawRoundRect(52, 226, 250, 142, 24, 24);

            g2.setColor(new Color(234, 248, 249));
            g2.setFont(new Font("Segoe UI", Font.BOLD, 13));
            g2.drawString("Ringkasan pemeriksaan", 76, 260);
            drawStatusRow(g2, 78, 292, "Gejala cocok", "4");
            drawStatusRow(g2, 78, 324, "Kecocokan", "75%");
            drawStatusRow(g2, 78, 356, "Solusi tersedia", "Ya");
        }

        private void drawStatusRow(Graphics2D g2, int x, int y, String label, String value) {
            g2.setColor(new Color(255, 255, 255, 42));
            g2.fillRoundRect(x - 2, y - 19, 194, 24, 12, 12);
            g2.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            g2.setColor(new Color(226, 244, 246));
            g2.drawString(label, x + 8, y - 3);
            g2.setFont(new Font("Segoe UI", Font.BOLD, 12));
            FontMetrics metrics = g2.getFontMetrics();
            g2.setColor(Color.WHITE);
            g2.drawString(value, x + 178 - metrics.stringWidth(value), y - 3);
        }

        private void paintFishGroup(Graphics2D g2) {
            drawFish(g2, 300, 282, 1.2, new Color(229, 246, 247));
            drawFish(g2, 382, 362, 0.84, new Color(188, 227, 231));
            drawFish(g2, 240, 415, 0.72, new Color(216, 239, 241));
        }

        private void paintAccentOrbs(Graphics2D g2, int width) {
            g2.setColor(new Color(UiTheme.ACCENT.getRed(), UiTheme.ACCENT.getGreen(), UiTheme.ACCENT.getBlue(), 232));
            g2.fill(new Ellipse2D.Double(width - 92, 58, 46, 46));
            g2.setColor(new Color(255, 255, 255, 178));
            g2.fill(new Ellipse2D.Double(width - 75, 74, 12, 12));
            g2.setColor(new Color(255, 255, 255, 96));
            g2.fill(new Ellipse2D.Double(width - 132, 170, 9, 9));
            g2.fill(new Ellipse2D.Double(width - 166, 204, 7, 7));
        }

        private void drawFish(Graphics2D g2, int x, int y, double scale, Color color) {
            int bodyWidth = (int) (132 * scale);
            int bodyHeight = (int) (42 * scale);
            int tail = (int) (30 * scale);
            int whisker = (int) (28 * scale);

            g2.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), 230));
            g2.fill(new Ellipse2D.Double(x, y, bodyWidth, bodyHeight));

            Path2D tailShape = new Path2D.Double();
            tailShape.moveTo(x + bodyWidth - 4, y + bodyHeight / 2.0);
            tailShape.lineTo(x + bodyWidth + tail, y - 2);
            tailShape.lineTo(x + bodyWidth + tail, y + bodyHeight + 2);
            tailShape.closePath();
            g2.fill(tailShape);

            g2.setColor(UiTheme.PRIMARY_DARK);
            g2.fillOval(x + 24, y + 13, 6, 6);
            g2.setStroke(new BasicStroke((float) (1.3 * scale), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.drawLine(x + 18, y + 24, x - whisker, y + 10);
            g2.drawLine(x + 18, y + 27, x - whisker, y + 34);
            g2.drawLine(x + 30, y + 32, x - whisker + 6, y + 52);
        }
    }
}

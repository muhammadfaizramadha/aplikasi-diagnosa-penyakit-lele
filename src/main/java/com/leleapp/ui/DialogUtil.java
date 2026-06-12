package com.leleapp.ui;

import com.leleapp.util.AppException;

import javax.swing.JOptionPane;
import java.awt.Component;

public final class DialogUtil {
    private DialogUtil() {
    }

    public static void info(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Informasi", JOptionPane.INFORMATION_MESSAGE);
    }

    public static void error(Component parent, Exception ex) {
        String message = ex instanceof AppException || ex.getMessage() != null
                ? ex.getMessage()
                : "Terjadi kesalahan yang tidak diketahui.";
        JOptionPane.showMessageDialog(parent, message, "Kesalahan", JOptionPane.ERROR_MESSAGE);
    }

    public static boolean confirm(Component parent, String message) {
        return JOptionPane.showConfirmDialog(parent, message, "Konfirmasi", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION;
    }
}

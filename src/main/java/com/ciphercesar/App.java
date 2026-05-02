package com.ciphercesar;

import com.ciphercesar.ui.CipherGUI;
import com.formdev.flatlaf.FlatDarkLaf;

import javax.swing.*;

public class App {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                FlatDarkLaf.setup();
            } catch (Exception e) {
                System.err.println("FlatLaf no disponible, usando look and feel por defecto");
            }
            new CipherGUI().setVisible(true);
        });
    }
}

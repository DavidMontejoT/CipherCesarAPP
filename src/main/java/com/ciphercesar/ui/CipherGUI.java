package com.ciphercesar.ui;

import com.ciphercesar.cipher.CaesarCipher;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.awt.datatransfer.Clipboard;
import java.awt.datatransfer.StringSelection;
import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public class CipherGUI extends JFrame {

    private static final String APP_TITLE = "Cipher César";
    private static final int DEFAULT_SHIFT = 3;
    private static final int WINDOW_WIDTH = 780;
    private static final int WINDOW_HEIGHT = 620;
    private static final Font MONO_FONT = new Font("JetBrains Mono", Font.PLAIN, 14);
    private static final Font UI_FONT = new Font("Segoe UI", Font.PLAIN, 13);

    private JTextArea inputArea;
    private JTextArea outputArea;
    private JSlider shiftSlider;
    private JLabel shiftValueLabel;
    private JLabel inputCountLabel;
    private JLabel outputCountLabel;
    private JLabel statusLabel;
    private JButton encryptButton;
    private JButton decryptButton;
    private JButton copyButton;
    private JButton clearButton;
    private Timer statusTimer;

    public CipherGUI() {
        configureWindow();
        configureLookAndFeel();
        initComponents();
        layoutComponents();
        bindActions();
        pack();
        setLocationRelativeTo(null);
    }

    private void configureWindow() {
        setTitle(APP_TITLE);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setPreferredSize(new Dimension(WINDOW_WIDTH, WINDOW_HEIGHT));
        setMinimumSize(new Dimension(520, 400));
    }

    private void configureLookAndFeel() {
        UIManager.put("Button.arc", 8);
        UIManager.put("Component.arc", 8);
        UIManager.put("TextComponent.arc", 8);
        UIManager.put("ScrollBar.width", 10);
    }

    private void initComponents() {
        inputArea = createTextArea();
        outputArea = createTextArea();
        outputArea.setEditable(false);
        outputArea.setBackground(UIManager.getColor("TextField.inactiveBackground"));

        shiftSlider = new JSlider(1, 25, DEFAULT_SHIFT);
        shiftSlider.setMajorTickSpacing(6);
        shiftSlider.setMinorTickSpacing(1);
        shiftSlider.setPaintTicks(true);
        shiftSlider.setPaintLabels(true);
        shiftSlider.setSnapToTicks(true);
        shiftSlider.setFont(UI_FONT);

        shiftValueLabel = new JLabel(String.valueOf(DEFAULT_SHIFT), SwingConstants.CENTER);
        shiftValueLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        shiftValueLabel.setPreferredSize(new Dimension(40, 30));
        shiftValueLabel.setHorizontalAlignment(SwingConstants.CENTER);

        inputCountLabel = new JLabel("0 caracteres");
        inputCountLabel.setFont(UI_FONT);
        inputCountLabel.setForeground(UIManager.getColor("Label.disabledForeground"));

        outputCountLabel = new JLabel("0 caracteres");
        outputCountLabel.setFont(UI_FONT);
        outputCountLabel.setForeground(UIManager.getColor("Label.disabledForeground"));

        encryptButton = createButton("Encriptar", true);
        decryptButton = createButton("Desencriptar", false);
        copyButton = createButton("Copiar", false);
        clearButton = createButton("Limpiar", false);

        statusLabel = new JLabel("Listo");
        statusLabel.setFont(UI_FONT);
        statusLabel.setBorder(new EmptyBorder(4, 12, 4, 12));

        encryptButton.addActionListener(e -> encrypt());
        decryptButton.addActionListener(e -> decrypt());
        copyButton.addActionListener(e -> copyToClipboard());
        clearButton.addActionListener(e -> clearAll());
        shiftSlider.addChangeListener(e -> {
            shiftValueLabel.setText(String.valueOf(shiftSlider.getValue()));
            autoProcess();
        });

        inputArea.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { onInputChanged(); }
            @Override public void removeUpdate(DocumentEvent e) { onInputChanged(); }
            @Override public void changedUpdate(DocumentEvent e) { onInputChanged(); }
        });
    }

    private JTextArea createTextArea() {
        JTextArea area = new JTextArea(6, 40);
        area.setFont(MONO_FONT);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setBorder(new EmptyBorder(10, 12, 10, 12));
        area.setTabSize(2);
        return area;
    }

    private JButton createButton(String text, boolean primary) {
        JButton button = new JButton(text);
        button.setFont(UI_FONT.deriveFont(Font.BOLD));
        button.setFocusPainted(false);
        if (primary) {
            button.setBackground(new Color(0x4A90D9));
            button.setForeground(Color.WHITE);
        }
        return button;
    }

    private void layoutComponents() {
        JPanel root = new JPanel(new BorderLayout(0, 0));
        root.add(buildHeader(), BorderLayout.NORTH);
        root.add(buildMainPanel(), BorderLayout.CENTER);
        root.add(buildStatusBar(), BorderLayout.SOUTH);
        setContentPane(root);

        JMenuBar menuBar = buildMenuBar();
        setJMenuBar(menuBar);
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBorder(new EmptyBorder(20, 24, 16, 24));
        header.setBackground(new Color(0x2B2D30));

        JLabel title = new JLabel(APP_TITLE);
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setForeground(new Color(0x6CB6FF));

        JLabel subtitle = new JLabel("Cifrado por desplazamiento — encriptá y desencriptá mensajes al instante");
        subtitle.setFont(UI_FONT);
        subtitle.setForeground(UIManager.getColor("Label.disabledForeground"));

        JPanel textPanel = new JPanel();
        textPanel.setLayout(new BoxLayout(textPanel, BoxLayout.Y_AXIS));
        textPanel.setOpaque(false);
        textPanel.add(title);
        textPanel.add(Box.createVerticalStrut(2));
        textPanel.add(subtitle);

        header.add(textPanel, BorderLayout.WEST);
        return header;
    }

    private JPanel buildMainPanel() {
        JPanel main = new JPanel(new GridBagLayout());
        main.setBorder(new EmptyBorder(0, 24, 12, 24));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.BOTH;
        gbc.insets = new Insets(4, 0, 4, 0);

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 1.0;
        gbc.weighty = 0;
        main.add(buildSectionHeader("Entrada", inputCountLabel), gbc);

        JScrollPane inputScroll = new JScrollPane(inputArea);
        inputScroll.setBorder(BorderFactory.createLineBorder(
                UIManager.getColor("Component.borderColor"), 1, true));
        gbc.gridy = 1;
        gbc.weighty = 0.55;
        main.add(inputScroll, gbc);

        gbc.gridy = 2;
        gbc.weighty = 0;
        main.add(buildControlPanel(), gbc);

        gbc.gridy = 3;
        gbc.weighty = 0;
        main.add(buildSectionHeader("Resultado", outputCountLabel), gbc);

        JScrollPane outputScroll = new JScrollPane(outputArea);
        outputScroll.setBorder(BorderFactory.createLineBorder(
                UIManager.getColor("Component.borderColor"), 1, true));
        gbc.gridy = 4;
        gbc.weighty = 0.45;
        main.add(outputScroll, gbc);

        return main;
    }

    private JPanel buildSectionHeader(String label, JLabel countLabel) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);

        JLabel title = new JLabel(label);
        title.setFont(UI_FONT.deriveFont(Font.BOLD, 13));
        panel.add(title, BorderLayout.WEST);
        panel.add(countLabel, BorderLayout.EAST);

        return panel;
    }

    private JPanel buildControlPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 6));
        panel.setBorder(new EmptyBorder(6, 0, 6, 0));

        JLabel shiftLabel = new JLabel("Desplazamiento:");
        shiftLabel.setFont(UI_FONT);
        panel.add(shiftLabel);

        shiftSlider.setPreferredSize(new Dimension(140, 45));
        panel.add(shiftSlider);

        panel.add(shiftValueLabel);

        panel.add(Box.createHorizontalStrut(8));

        panel.add(encryptButton);
        panel.add(decryptButton);
        panel.add(copyButton);
        panel.add(clearButton);

        return panel;
    }

    private JPanel buildStatusBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0,
                UIManager.getColor("Separator.foreground")));
        bar.add(statusLabel, BorderLayout.WEST);

        JLabel version = new JLabel("v1.0.0  ");
        version.setFont(UI_FONT.deriveFont(11f));
        version.setForeground(UIManager.getColor("Label.disabledForeground"));
        bar.add(version, BorderLayout.EAST);

        return bar;
    }

    private JMenuBar buildMenuBar() {
        JMenuBar menuBar = new JMenuBar();

        JMenu fileMenu = new JMenu("Archivo");
        fileMenu.setMnemonic(KeyEvent.VK_A);

        JMenuItem openItem = new JMenuItem("Abrir archivo…");
        openItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_O, InputEvent.CTRL_DOWN_MASK));
        openItem.addActionListener(e -> openFile());

        JMenuItem saveItem = new JMenuItem("Guardar resultado…");
        saveItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_S, InputEvent.CTRL_DOWN_MASK));
        saveItem.addActionListener(e -> saveResult());

        JMenuItem exitItem = new JMenuItem("Salir");
        exitItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_Q, InputEvent.CTRL_DOWN_MASK));
        exitItem.addActionListener(e -> System.exit(0));

        fileMenu.add(openItem);
        fileMenu.add(saveItem);
        fileMenu.addSeparator();
        fileMenu.add(exitItem);

        JMenu editMenu = new JMenu("Editar");
        editMenu.setMnemonic(KeyEvent.VK_E);

        JMenuItem clearItem = new JMenuItem("Limpiar todo");
        clearItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_L, InputEvent.CTRL_DOWN_MASK));
        clearItem.addActionListener(e -> clearAll());

        JMenuItem swapItem = new JMenuItem("Intercambiar entrada ↔ resultado");
        swapItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_T, InputEvent.CTRL_DOWN_MASK));
        swapItem.addActionListener(e -> swapInputOutput());

        editMenu.add(clearItem);
        editMenu.add(swapItem);

        JMenu presetsMenu = new JMenu("Presets");
        JMenuItem rot13 = new JMenuItem("ROT13");
        rot13.addActionListener(e -> shiftSlider.setValue(13));
        JMenuItem caesar3 = new JMenuItem("César (3)");
        caesar3.addActionListener(e -> shiftSlider.setValue(3));
        JMenuItem rot5 = new JMenuItem("ROT5");
        rot5.addActionListener(e -> shiftSlider.setValue(5));

        presetsMenu.add(rot13);
        presetsMenu.add(caesar3);
        presetsMenu.add(rot5);

        menuBar.add(fileMenu);
        menuBar.add(editMenu);
        menuBar.add(presetsMenu);

        return menuBar;
    }

    private void bindActions() {
        JRootPane rootPane = getRootPane();
        InputMap im = rootPane.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW);
        ActionMap am = rootPane.getActionMap();

        im.put(KeyStroke.getKeyStroke(KeyEvent.VK_ENTER, InputEvent.CTRL_DOWN_MASK), "encrypt");
        am.put("encrypt", new AbstractAction() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {
                encrypt();
            }
        });

        im.put(KeyStroke.getKeyStroke(KeyEvent.VK_D, InputEvent.CTRL_DOWN_MASK), "decrypt");
        am.put("decrypt", new AbstractAction() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {
                decrypt();
            }
        });

        im.put(KeyStroke.getKeyStroke(KeyEvent.VK_C, InputEvent.CTRL_DOWN_MASK), "copy");
        am.put("copy", new AbstractAction() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {
                copyToClipboard();
            }
        });
    }

    private void encrypt() {
        String input = inputArea.getText().trim();
        if (input.isEmpty()) {
            showStatus("Nada para encriptar — escribí un mensaje primero", false);
            return;
        }
        int shift = shiftSlider.getValue();
        String result = CaesarCipher.encrypt(input, shift);
        outputArea.setText(result);
        updateCounts();
        showStatus("Mensaje encriptado con desplazamiento +" + shift, true);
    }

    private void decrypt() {
        String input = inputArea.getText().trim();
        if (input.isEmpty()) {
            showStatus("Nada para desencriptar — escribí un mensaje primero", false);
            return;
        }
        int shift = shiftSlider.getValue();
        String result = CaesarCipher.decrypt(input, shift);
        outputArea.setText(result);
        updateCounts();
        showStatus("Mensaje desencriptado con desplazamiento +" + shift, true);
    }

    private void autoProcess() {
        String input = inputArea.getText();
        if (input.isEmpty()) {
            outputArea.setText("");
            updateCounts();
            return;
        }
        int shift = shiftSlider.getValue();
        String result = CaesarCipher.encrypt(input, shift);
        outputArea.setText(result);
        updateCounts();
    }

    private void onInputChanged() {
        updateCounts();
        autoProcess();
    }

    private void copyToClipboard() {
        String output = outputArea.getText();
        if (output.isEmpty()) {
            showStatus("No hay resultado para copiar", false);
            return;
        }
        StringSelection selection = new StringSelection(output);
        Clipboard clipboard = Toolkit.getDefaultToolkit().getSystemClipboard();
        clipboard.setContents(selection, null);
        showStatus("Resultado copiado al portapapeles", true);
    }

    private void clearAll() {
        inputArea.setText("");
        outputArea.setText("");
        shiftSlider.setValue(DEFAULT_SHIFT);
        updateCounts();
        inputArea.requestFocus();
        showStatus("Listo", true);
    }

    private void swapInputOutput() {
        String output = outputArea.getText();
        if (output.isEmpty()) {
            showStatus("No hay resultado para intercambiar", false);
            return;
        }
        inputArea.setText(output);
        outputArea.setText("");
        updateCounts();
        showStatus("Entrada y resultado intercambiados", true);
    }

    private void openFile() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Abrir archivo de texto");
        chooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter(
                "Archivos de texto (*.txt, *.md)", "txt", "md", "csv", "log"));
        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            try {
                String content = Files.readString(chooser.getSelectedFile().toPath());
                inputArea.setText(content);
                inputArea.setCaretPosition(0);
                updateCounts();
                showStatus("Archivo cargado: " + chooser.getSelectedFile().getName(), true);
            } catch (IOException ex) {
                showStatus("Error al leer el archivo: " + ex.getMessage(), false);
            }
        }
    }

    private void saveResult() {
        String output = outputArea.getText();
        if (output.isEmpty()) {
            showStatus("No hay resultado para guardar", false);
            return;
        }
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Guardar resultado");
        chooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter(
                "Archivos de texto (*.txt)", "txt"));
        if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            try {
                Path path = chooser.getSelectedFile().toPath();
                if (!path.toString().endsWith(".txt")) {
                    path = path.resolveSibling(path.getFileName() + ".txt");
                }
                Files.writeString(path, output);
                showStatus("Resultado guardado en: " + path.getFileName(), true);
            } catch (IOException ex) {
                showStatus("Error al guardar: " + ex.getMessage(), false);
            }
        }
    }

    private void updateCounts() {
        int inLen = inputArea.getText().length();
        int outLen = outputArea.getText().length();
        inputCountLabel.setText(inLen + " caracter" + (inLen != 1 ? "es" : ""));
        outputCountLabel.setText(outLen + " caracter" + (outLen != 1 ? "es" : ""));
    }

    private void showStatus(String message, boolean success) {
        if (statusTimer != null && statusTimer.isRunning()) {
            statusTimer.stop();
        }
        statusLabel.setText(message);
        statusLabel.setForeground(success
                ? UIManager.getColor("Label.foreground")
                : new Color(0xF44747));

        statusTimer = new Timer(4000, e -> {
            statusLabel.setText("Listo");
            statusLabel.setForeground(UIManager.getColor("Label.foreground"));
        });
        statusTimer.setRepeats(false);
        statusTimer.start();
    }
}

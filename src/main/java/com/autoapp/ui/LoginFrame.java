package com.autoapp.ui;

import com.autoapp.client.CarClientJSON;
import javax.swing.*;
import java.awt.*;

public class LoginFrame extends JFrame {
    private final CarClientJSON client;
    private JTextField usernameField;
    private JPasswordField passwordField;

    public LoginFrame() {
        this.client = new CarClientJSON();
        initializeUI();
    }

    private void initializeUI() {
        setTitle("Sistema de Automóviles - Login");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(350, 250);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Usuario
        gbc.gridx = 0; gbc.gridy = 0;
        panel.add(new JLabel("Usuario:"), gbc);

        gbc.gridx = 1; gbc.gridy = 0;
        usernameField = new JTextField(15);
        panel.add(usernameField, gbc);

        // Contraseña
        gbc.gridx = 0; gbc.gridy = 1;
        panel.add(new JLabel("Contraseña:"), gbc);

        gbc.gridx = 1; gbc.gridy = 1;
        passwordField = new JPasswordField(15);
        panel.add(passwordField, gbc);

        // Botones
        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 2;
        JPanel buttonPanel = new JPanel(new FlowLayout());

        JButton loginButton = new JButton("Login");
        loginButton.addActionListener(e -> handleLogin());

        JButton registerButton = new JButton("Registrar");
        registerButton.addActionListener(e -> handleRegister());

        JButton exitButton = new JButton("Salir");
        exitButton.addActionListener(e -> System.exit(0));

        buttonPanel.add(loginButton);
        buttonPanel.add(registerButton);
        buttonPanel.add(exitButton);
        panel.add(buttonPanel, gbc);

        add(panel);
    }

    private void handleLogin() {
        String username = usernameField.getText();
        String password = new String(passwordField.getPassword());

        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Por favor complete todos los campos", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Conectar al servidor
        if (!client.connect("localhost", 12345)) {
            JOptionPane.showMessageDialog(this,
                    "Error conectando al servidor", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Intentar login
        if (client.login(username, password)) {
            JOptionPane.showMessageDialog(this, "Login exitoso");
            dispose();
            new MainFrame(client).setVisible(true);
        } else {
            JOptionPane.showMessageDialog(this,
                    "Credenciales inválidas", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleRegister() {
        String username = usernameField.getText();
        String password = new String(passwordField.getPassword());

        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Por favor complete todos los campos", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Conectar al servidor si no está conectado
        if (!client.connect("localhost", 12345)) {
            JOptionPane.showMessageDialog(this,
                    "Error conectando al servidor", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Intentar registro
        if (client.register(username, password)) {
            JOptionPane.showMessageDialog(this,
                    "Usuario registrado exitosamente. Ahora puede iniciar sesión.");
            usernameField.setText("");
            passwordField.setText("");
        } else {
            JOptionPane.showMessageDialog(this,
                    "Error en el registro. El usuario podría ya existir.",
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }
}
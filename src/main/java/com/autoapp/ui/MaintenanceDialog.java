package com.autoapp.ui;

import com.autoapp.client.CarClientJSON;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.Date;

public class MaintenanceDialog extends JDialog {
    private CarClientJSON client;
    private int carId;

    private JTextArea descriptionArea;
    private JSpinner dateSpinner;
    private JComboBox<String> typeComboBox;

    public MaintenanceDialog(JFrame parent, CarClientJSON client, int carId) {
        super(parent, "Agregar Mantenimiento", true);
        this.client = client;
        this.carId = carId;
        initializeUI();
    }

    private void initializeUI() {
        setSize(400, 300);
        setLocationRelativeTo(getParent());

        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Descripción
        panel.add(new JLabel("Descripción:"), BorderLayout.NORTH);
        descriptionArea = new JTextArea(5, 20);
        panel.add(new JScrollPane(descriptionArea), BorderLayout.CENTER);

        // Panel inferior para fecha y tipo
        JPanel bottomPanel = new JPanel(new GridLayout(2, 2, 5, 5));

        // Fecha
        bottomPanel.add(new JLabel("Fecha:"));
        dateSpinner = new JSpinner(new SpinnerDateModel());
        JSpinner.DateEditor dateEditor = new JSpinner.DateEditor(dateSpinner, "dd/MM/yyyy");
        dateSpinner.setEditor(dateEditor);
        bottomPanel.add(dateSpinner);

        // Tipo
        bottomPanel.add(new JLabel("Tipo:"));
        String[] types = {"RUTINA", "MODIFICACION", "REPARACION"};
        typeComboBox = new JComboBox<>(types);
        bottomPanel.add(typeComboBox);

        panel.add(bottomPanel, BorderLayout.SOUTH);

        // Botones
        JButton saveButton = new JButton("Guardar");
        saveButton.addActionListener(new SaveButtonListener());

        JButton cancelButton = new JButton("Cancelar");
        cancelButton.addActionListener(e -> dispose());

        JPanel buttonPanel = new JPanel(new FlowLayout());
        buttonPanel.add(saveButton);
        buttonPanel.add(cancelButton);

        add(panel, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);
    }

    private class SaveButtonListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            String description = descriptionArea.getText().trim();
            Date date = (Date) dateSpinner.getValue();
            String type = (String) typeComboBox.getSelectedItem(); // Esto ya es String

            if (description.isEmpty()) {
                JOptionPane.showMessageDialog(MaintenanceDialog.this,
                        "Por favor ingrese una descripción", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            String result = String.valueOf(client.addMaintenance(carId, description, date, type));
            if (result.equals("SUCCESS")) {
                JOptionPane.showMessageDialog(MaintenanceDialog.this, "Mantenimiento agregado exitosamente");
                dispose();
            } else {
                JOptionPane.showMessageDialog(MaintenanceDialog.this, result, "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}
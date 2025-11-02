package com.autoapp.ui;

import com.autoapp.client.CarClientJSON;
import com.autoapp.model.Car;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class CarDialog extends JDialog {
    private CarClientJSON client;
    private Car car;
    private boolean success = false;

    private JTextField brandField;
    private JTextField modelField;
    private JSpinner yearSpinner;

    public CarDialog(JFrame parent, CarClientJSON client, Car car) {
        super(parent, car == null ? "Agregar Auto" : "Editar Auto", true);
        this.client = client;
        this.car = car;
        initializeUI();
    }

    private void initializeUI() {
        setSize(300, 200);
        setLocationRelativeTo(getParent());
        setResizable(false);

        JPanel panel = new JPanel(new GridLayout(4, 2, 5, 5));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Marca
        panel.add(new JLabel("Marca:"));
        brandField = new JTextField();
        if (car != null) brandField.setText(car.getBrand());
        panel.add(brandField);

        // Modelo
        panel.add(new JLabel("Modelo:"));
        modelField = new JTextField();
        if (car != null) modelField.setText(car.getModel());
        panel.add(modelField);

        // Año
        panel.add(new JLabel("Año:"));
        SpinnerNumberModel yearModel = new SpinnerNumberModel(2023, 1900, 2030, 1);
        yearSpinner = new JSpinner(yearModel);
        if (car != null) yearSpinner.setValue(car.getYear());
        panel.add(yearSpinner);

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
            String brand = brandField.getText().trim();
            String model = modelField.getText().trim();
            int year = (Integer) yearSpinner.getValue();

            if (brand.isEmpty() || model.isEmpty()) {
                JOptionPane.showMessageDialog(CarDialog.this,
                        "Por favor complete todos los campos", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            String result;
            if (car == null) {
                // Agregar nuevo auto
                result = String.valueOf(client.addCar(brand, model, year));
            } else {
                // Editar auto existente
                result = String.valueOf(client.updateCar(car.getId(), brand, model, year));
            }

            if (result.startsWith("SUCCESS")) {
                success = true;
                JOptionPane.showMessageDialog(CarDialog.this, "Operación exitosa");
                dispose();
            } else {
                JOptionPane.showMessageDialog(CarDialog.this, result, "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    public boolean isSuccess() {
        return success;
    }
}
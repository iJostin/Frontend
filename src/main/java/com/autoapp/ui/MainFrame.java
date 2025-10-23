package com.autoapp.ui;

import com.autoapp.client.CarClient;
import com.autoapp.model.Car;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;

public class MainFrame extends JFrame {
    private CarClient client;
    private String currentUser;
    private JTable carsTable;
    private DefaultTableModel tableModel;

    public MainFrame(CarClient client, String username) {
        this.client = client;
        this.currentUser = username;
        initializeUI();
        loadCars();
    }

    private void initializeUI() {
        setTitle("Sistema de Automóviles - Usuario: " + currentUser);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(800, 600);
        setLocationRelativeTo(null);

        // Panel principal
        JPanel mainPanel = new JPanel(new BorderLayout());

        // Tabla de autos
        String[] columnNames = {"ID", "Marca", "Modelo", "Año", "Dueño"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        carsTable = new JTable(tableModel);
        JScrollPane scrollPane = new JScrollPane(carsTable);
        mainPanel.add(scrollPane, BorderLayout.CENTER);

        // Panel de botones
        JPanel buttonPanel = new JPanel(new FlowLayout());

        JButton refreshButton = new JButton("Actualizar");
        refreshButton.addActionListener(e -> loadCars());

        JButton addButton = new JButton("Agregar Auto");
        addButton.addActionListener(new AddCarListener());

        JButton editButton = new JButton("Editar Auto");
        editButton.addActionListener(new EditCarListener());

        JButton deleteButton = new JButton("Eliminar Auto");
        deleteButton.addActionListener(new DeleteCarListener());

        JButton maintenanceButton = new JButton("Agregar Mantenimiento");
        maintenanceButton.addActionListener(new AddMaintenanceListener());

        JButton logoutButton = new JButton("Cerrar Sesión");
        logoutButton.addActionListener(e -> {
            client.disconnect();
            dispose();
            new LoginFrame().setVisible(true);
        });

        buttonPanel.add(refreshButton);
        buttonPanel.add(addButton);
        buttonPanel.add(editButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(maintenanceButton);
        buttonPanel.add(logoutButton);

        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(mainPanel);
    }

    private void loadCars() {
        Object result = client.getCars();
        if (result instanceof String && ((String) result).startsWith("ERROR")) {
            JOptionPane.showMessageDialog(this, result, "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        tableModel.setRowCount(0);
        List<Car> cars = (List<Car>) result;
        for (Car car : cars) {
            tableModel.addRow(new Object[]{
                    car.getId(),
                    car.getBrand(),
                    car.getModel(),
                    car.getYear(),
                    car.getOwner()
            });
        }
    }

    private class AddCarListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            CarDialog dialog = new CarDialog(MainFrame.this, client, null);
            dialog.setVisible(true);
            if (dialog.isSuccess()) {
                loadCars();
            }
        }
    }

    private class EditCarListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            int selectedRow = carsTable.getSelectedRow();
            if (selectedRow == -1) {
                JOptionPane.showMessageDialog(MainFrame.this,
                        "Seleccione un auto para editar", "Error", JOptionPane.WARNING_MESSAGE);
                return;
            }

            int carId = (Integer) tableModel.getValueAt(selectedRow, 0);
            String brand = (String) tableModel.getValueAt(selectedRow, 1);
            String model = (String) tableModel.getValueAt(selectedRow, 2);
            int year = (Integer) tableModel.getValueAt(selectedRow, 3);

            Car car = new Car(carId, brand, model, year, currentUser);
            CarDialog dialog = new CarDialog(MainFrame.this, client, car);
            dialog.setVisible(true);
            if (dialog.isSuccess()) {
                loadCars();
            }
        }
    }

    private class DeleteCarListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            int selectedRow = carsTable.getSelectedRow();
            if (selectedRow == -1) {
                JOptionPane.showMessageDialog(MainFrame.this,
                        "Seleccione un auto para eliminar", "Error", JOptionPane.WARNING_MESSAGE);
                return;
            }

            int carId = (Integer) tableModel.getValueAt(selectedRow, 0);
            int confirm = JOptionPane.showConfirmDialog(MainFrame.this,
                    "¿Está seguro de eliminar este auto?", "Confirmar", JOptionPane.YES_NO_OPTION);

            if (confirm == JOptionPane.YES_OPTION) {
                String result = client.deleteCar(carId);
                if (result.equals("SUCCESS")) {
                    JOptionPane.showMessageDialog(MainFrame.this, "Auto eliminado exitosamente");
                    loadCars();
                } else {
                    JOptionPane.showMessageDialog(MainFrame.this, result, "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        }
    }

    private class AddMaintenanceListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            int selectedRow = carsTable.getSelectedRow();
            if (selectedRow == -1) {
                JOptionPane.showMessageDialog(MainFrame.this,
                        "Seleccione un auto para agregar mantenimiento", "Error", JOptionPane.WARNING_MESSAGE);
                return;
            }

            int carId = (Integer) tableModel.getValueAt(selectedRow, 0);
            MaintenanceDialog dialog = new MaintenanceDialog(MainFrame.this, client, carId);
            dialog.setVisible(true);
        }
    }
}
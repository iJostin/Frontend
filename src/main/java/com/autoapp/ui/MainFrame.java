package com.autoapp.ui;

import com.autoapp.client.CarClientJSON;
import com.autoapp.model.Car;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/**
 * Ventana principal de la aplicación que muestra la lista de automóviles
 * y proporciona opciones para gestionar autos y mantenimientos
 */
public class MainFrame extends JFrame {
    private CarClientJSON client;
    private JTable carsTable;
    private DefaultTableModel tableModel;

    public MainFrame(CarClientJSON client) {
        this.client = client;
        initializeUI();
        loadCars();
    }

    private void initializeUI() {
        setTitle("Sistema de Automóviles - Usuario: " + client.getCurrentUser());
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(800, 600);
        setLocationRelativeTo(null);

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
        carsTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JScrollPane scrollPane = new JScrollPane(carsTable);
        mainPanel.add(scrollPane, BorderLayout.CENTER);

        // Panel de botones
        JPanel buttonPanel = new JPanel(new FlowLayout());

        JButton refreshButton = new JButton("Actualizar");
        refreshButton.addActionListener(e -> loadCars());

        JButton addButton = new JButton("Agregar Auto");
        addButton.addActionListener(e -> handleAddCar());

        JButton editButton = new JButton("Editar Auto");
        editButton.addActionListener(e -> handleEditCar());

        JButton deleteButton = new JButton("Eliminar Auto");
        deleteButton.addActionListener(e -> handleDeleteCar());

        JButton maintenanceButton = new JButton("Agregar Mantenimiento");
        maintenanceButton.addActionListener(e -> handleAddMaintenance());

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

    /**
     * Carga la lista de autos desde el servidor
     */
    private void loadCars() {
        try {
            List<Car> cars = client.getCars();
            tableModel.setRowCount(0);

            for (Car car : cars) {
                tableModel.addRow(new Object[]{
                        car.getId(),
                        car.getBrand(),
                        car.getModel(),
                        car.getYear(),
                        car.getOwner()
                });
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                    "Error cargando los autos: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Maneja el evento de agregar un nuevo auto
     */
    private void handleAddCar() {
        CarDialog dialog = new CarDialog(this, client, null);
        dialog.setVisible(true);
        if (dialog.isSuccess()) {
            loadCars();
        }
    }

    /**
     * Maneja el evento de editar un auto existente
     */
    private void handleEditCar() {
        int selectedRow = carsTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this,
                    "Seleccione un auto para editar",
                    "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int carId = (Integer) tableModel.getValueAt(selectedRow, 0);
        String brand = (String) tableModel.getValueAt(selectedRow, 1);
        String model = (String) tableModel.getValueAt(selectedRow, 2);
        int year = (Integer) tableModel.getValueAt(selectedRow, 3);

        Car car = new Car(carId, brand, model, year, client.getCurrentUser());
        CarDialog dialog = new CarDialog(this, client, car);
        dialog.setVisible(true);
        if (dialog.isSuccess()) {
            loadCars();
        }
    }

    /**
     * Maneja el evento de eliminar un auto
     */
    private void handleDeleteCar() {
        int selectedRow = carsTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this,
                    "Seleccione un auto para eliminar",
                    "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int carId = (Integer) tableModel.getValueAt(selectedRow, 0);
        String brand = (String) tableModel.getValueAt(selectedRow, 1);
        String model = (String) tableModel.getValueAt(selectedRow, 2);

        int confirm = JOptionPane.showConfirmDialog(this,
                "¿Está seguro de eliminar el auto " + brand + " " + model + "?",
                "Confirmar Eliminación",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            if (client.deleteCar(carId)) {
                JOptionPane.showMessageDialog(this,
                        "Auto eliminado exitosamente",
                        "Éxito", JOptionPane.INFORMATION_MESSAGE);
                loadCars();
            } else {
                JOptionPane.showMessageDialog(this,
                        "Error eliminando el auto. Intente nuevamente.",
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    /**
     * Maneja el evento de agregar un mantenimiento a un auto
     */
    private void handleAddMaintenance() {
        int selectedRow = carsTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this,
                    "Seleccione un auto para agregar mantenimiento",
                    "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int carId = (Integer) tableModel.getValueAt(selectedRow, 0);
        String brand = (String) tableModel.getValueAt(selectedRow, 1);
        String model = (String) tableModel.getValueAt(selectedRow, 2);

        MaintenanceDialog dialog = new MaintenanceDialog(this, client, carId);
        dialog.setTitle("Mantenimiento para " + brand + " " + model);
        dialog.setVisible(true);

    }
}
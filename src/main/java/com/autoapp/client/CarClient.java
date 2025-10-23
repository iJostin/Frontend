package com.autoapp.client;

import java.io.*;
import java.net.Socket;

public class CarClient {
    private Socket socket;
    private ObjectOutputStream output;
    private ObjectInputStream input;

    public boolean connect(String serverAddress, int port) {
        try {
            socket = new Socket(serverAddress, port);
            output = new ObjectOutputStream(socket.getOutputStream());
            input = new ObjectInputStream(socket.getInputStream());
            return true;
        } catch (IOException e) {
            System.err.println("Error conectando al servidor: " + e.getMessage());
            return false;
        }
    }

    public String login(String username, String password) {
        try {
            output.writeObject("LOGIN");
            output.writeObject(username);
            output.writeObject(password);
            return (String) input.readObject();
        } catch (IOException | ClassNotFoundException e) {
            return "ERROR: " + e.getMessage();
        }
    }

    public Object getCars() {
        try {
            output.writeObject("GET_CARS");
            return input.readObject();
        } catch (IOException | ClassNotFoundException e) {
            return "ERROR: " + e.getMessage();
        }
    }

    public String addCar(String brand, String model, int year) {
        try {
            output.writeObject("ADD_CAR");
            output.writeObject(brand);
            output.writeObject(model);
            output.writeObject(year);
            return (String) input.readObject();
        } catch (IOException | ClassNotFoundException e) {
            return "ERROR: " + e.getMessage();
        }
    }

    public String updateCar(int id, String brand, String model, int year) {
        try {
            output.writeObject("UPDATE_CAR");
            output.writeObject(id);
            output.writeObject(brand);
            output.writeObject(model);
            output.writeObject(year);
            return (String) input.readObject();
        } catch (IOException | ClassNotFoundException e) {
            return "ERROR: " + e.getMessage();
        }
    }

    public String deleteCar(int id) {
        try {
            output.writeObject("DELETE_CAR");
            output.writeObject(id);
            return (String) input.readObject();
        } catch (IOException | ClassNotFoundException e) {
            return "ERROR: " + e.getMessage();
        }
    }

    public String addMaintenance(int carId, String description, java.util.Date date,
                                 String maintenanceType) {
        try {
            output.writeObject("ADD_MAINTENANCE");
            output.writeObject(carId);
            output.writeObject(description);
            output.writeObject(date);
            output.writeObject(maintenanceType); // Ya es String, no necesita conversión
            return (String) input.readObject();
        } catch (IOException | ClassNotFoundException e) {
            return "ERROR: " + e.getMessage();
        }
    }

    public void disconnect() {
        try {
            if (output != null) {
                output.writeObject("LOGOUT");
            }
            if (socket != null) {
                socket.close();
            }
        } catch (IOException e) {
            System.err.println("Error desconectando: " + e.getMessage());
        }
    }
}
package com.autoapp.client;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.autoapp.model.Car;
import com.autoapp.model.Maintenance;

import java.io.*;
import java.net.Socket;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * Cliente que se comunica con el SocketServer usando JSON
 */
public class CarClientJSON {
    private Socket socket;
    private PrintWriter out;
    private BufferedReader in;
    private String currentUser;
    private Gson gson;
    private SimpleDateFormat dateFormat;

    public CarClientJSON() {
        this.gson = new Gson();
        this.dateFormat = new SimpleDateFormat("yyyy-MM-dd");
    }

    public boolean connect(String serverAddress, int port) {
        try {
            socket = new Socket(serverAddress, port);
            out = new PrintWriter(socket.getOutputStream(), true);
            in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            System.out.println("[Cliente] Conectado a " + serverAddress + ":" + port);
            return true;
        } catch (IOException e) {
            System.err.println("[Cliente] Error conectando: " + e.getMessage());
            return false;
        }
    }

    public boolean login(String username, String password) {
        JsonObject request = new JsonObject();
        request.addProperty("controller", "Auth");
        request.addProperty("action", "login");
        request.addProperty("username", username);
        request.addProperty("password", password);

        JsonObject response = sendRequest(request);

        if (response != null && response.get("success").getAsBoolean()) {
            this.currentUser = username;
            return true;
        }
        return false;
    }

    public boolean register(String username, String password) {
        JsonObject request = new JsonObject();
        request.addProperty("controller", "Auth");
        request.addProperty("action", "register");
        request.addProperty("username", username);
        request.addProperty("password", password);

        JsonObject response = sendRequest(request);
        return response != null && response.get("success").getAsBoolean();
    }

    public List<Car> getCars() {
        if (currentUser == null) {
            System.err.println("[Cliente] No autenticado");
            return new ArrayList<>();
        }

        JsonObject request = new JsonObject();
        request.addProperty("controller", "Car");
        request.addProperty("action", "getAll");
        request.addProperty("owner", currentUser);

        JsonObject response = sendRequest(request);

        if (response != null && response.get("success").getAsBoolean()) {
            JsonArray carsArray = response.getAsJsonArray("data");
            List<Car> cars = new ArrayList<>();

            for (int i = 0; i < carsArray.size(); i++) {
                JsonObject carJson = carsArray.get(i).getAsJsonObject();
                Car car = new Car(
                        carJson.get("id").getAsInt(),
                        carJson.get("brand").getAsString(),
                        carJson.get("model").getAsString(),
                        carJson.get("year").getAsInt(),
                        carJson.get("owner").getAsString()
                );

                // Cargar mantenimientos si existen
                if (carJson.has("maintenances")) {
                    JsonArray maintenancesArray = carJson.getAsJsonArray("maintenances");
                    List<Maintenance> maintenances = new ArrayList<>();

                    for (int j = 0; j < maintenancesArray.size(); j++) {
                        JsonObject mJson = maintenancesArray.get(j).getAsJsonObject();
                        try {
                            Maintenance m = new Maintenance(
                                    mJson.get("id").getAsInt(),
                                    mJson.get("description").getAsString(),
                                    dateFormat.parse(mJson.get("date").getAsString()),
                                    mJson.get("type").getAsString()
                            );
                            maintenances.add(m);
                        } catch (Exception e) {
                            System.err.println("[Cliente] Error parseando mantenimiento: " + e.getMessage());
                        }
                    }
                    car.setMaintenances(maintenances);
                }

                cars.add(car);
            }
            return cars;
        }

        return new ArrayList<>();
    }

    public Car addCar(String brand, String model, int year) {
        if (currentUser == null) {
            System.err.println("[Cliente] No autenticado");
            return null;
        }

        JsonObject request = new JsonObject();
        request.addProperty("controller", "Car");
        request.addProperty("action", "add");
        request.addProperty("brand", brand);
        request.addProperty("model", model);
        request.addProperty("year", year);
        request.addProperty("owner", currentUser);

        JsonObject response = sendRequest(request);

        if (response != null && response.get("success").getAsBoolean()) {
            JsonObject carData = response.getAsJsonObject("data");
            return new Car(
                    carData.get("id").getAsInt(),
                    carData.get("brand").getAsString(),
                    carData.get("model").getAsString(),
                    carData.get("year").getAsInt(),
                    carData.get("owner").getAsString()
            );
        }
        return null;
    }

    public boolean updateCar(int id, String brand, String model, int year) {
        if (currentUser == null) {
            System.err.println("[Cliente] No autenticado");
            return false;
        }

        JsonObject request = new JsonObject();
        request.addProperty("controller", "Car");
        request.addProperty("action", "update");
        request.addProperty("id", id);
        request.addProperty("brand", brand);
        request.addProperty("model", model);
        request.addProperty("year", year);
        request.addProperty("owner", currentUser);

        JsonObject response = sendRequest(request);
        return response != null && response.get("success").getAsBoolean();
    }

    public boolean deleteCar(int id) {
        if (currentUser == null) {
            System.err.println("[Cliente] No autenticado");
            return false;
        }

        JsonObject request = new JsonObject();
        request.addProperty("controller", "Car");
        request.addProperty("action", "delete");
        request.addProperty("id", id);
        request.addProperty("owner", currentUser);

        JsonObject response = sendRequest(request);
        return response != null && response.get("success").getAsBoolean();
    }

    public boolean addMaintenance(int carId, String description, Date date, String type) {
        if (currentUser == null) {
            System.err.println("[Cliente] No autenticado");
            return false;
        }

        JsonObject request = new JsonObject();
        request.addProperty("controller", "Maintenance");
        request.addProperty("action", "add");
        request.addProperty("carId", carId);
        request.addProperty("owner", currentUser);
        request.addProperty("description", description);
        request.addProperty("date", dateFormat.format(date));
        request.addProperty("type", type);

        JsonObject response = sendRequest(request);
        return response != null && response.get("success").getAsBoolean();
    }

    public boolean removeMaintenance(int carId, int maintenanceId) {
        if (currentUser == null) {
            System.err.println("[Cliente] No autenticado");
            return false;
        }

        JsonObject request = new JsonObject();
        request.addProperty("controller", "Maintenance");
        request.addProperty("action", "remove");
        request.addProperty("carId", carId);
        request.addProperty("maintenanceId", maintenanceId);
        request.addProperty("owner", currentUser);

        JsonObject response = sendRequest(request);
        return response != null && response.get("success").getAsBoolean();
    }

    private JsonObject sendRequest(JsonObject request) {
        try {
            String jsonRequest = request.toString();
            out.println(jsonRequest);

            String jsonResponse = in.readLine();
            if (jsonResponse != null) {
                return JsonParser.parseString(jsonResponse).getAsJsonObject();
            }
        } catch (IOException e) {
            System.err.println("[Cliente] Error en la comunicación: " + e.getMessage());
        }
        return null;
    }

    public void disconnect() {
        try {
            if (socket != null && !socket.isClosed()) {
                socket.close();
                System.out.println("[Cliente] Desconectado");
            }
        } catch (IOException e) {
            System.err.println("[Cliente] Error desconectando: " + e.getMessage());
        }
    }

    public String getCurrentUser() {
        return currentUser;
    }
}
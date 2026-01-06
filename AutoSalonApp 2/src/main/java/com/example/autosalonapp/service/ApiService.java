package com.example.autosalonapp.service;

import com.example.autosalonapp.model.*;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import java.io.IOException;
import java.math.BigDecimal;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

public class ApiService {

    private final HttpClient client;
    private final String baseUrl = "http://localhost:8080/api"; // адрес сервера

    private final ObjectMapper mapper = new ObjectMapper().registerModule(new JavaTimeModule());
    public ApiService() {
        client = HttpClient.newHttpClient();
    }

    public List<Car> getAvailableCars() throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + "/cars/available"))
                .GET()
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        return mapper.readValue(response.body(), new TypeReference<List<Car>>() {});
    }

    public List<Car> getSoldCars() throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + "/cars/sold"))
                .GET()
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        return mapper.readValue(response.body(), new TypeReference<List<Car>>() {});
    }

    public boolean sellCar(Long carId) throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + "/cars/sell/" + carId))
                .POST(HttpRequest.BodyPublishers.noBody())
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        return response.statusCode() == 200;
    }

    public boolean sellCarWithDetails(Long carId, Long clientId, LocalDate saleDate, double salePrice) throws IOException, InterruptedException {
        // Формируем JSON
        String json = String.format(
                Locale.US,
                "{\"carId\":%d,\"userId\":%d,\"saleDate\":\"%s\",\"salePrice\":%.2f}",
                carId, clientId, saleDate, salePrice
        );

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + "/sales"))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(json))
                .build();

        System.out.println("sell request; " + json);

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

        System.out.println("sell response; " + response.body());

        return response.statusCode() == 200;
    }

    public boolean updateSale(Long saleId,
                              Long carId,
                              Long userId,
                              LocalDate saleDate,
                              double salePrice)
            throws IOException, InterruptedException {

        String json = String.format(
                Locale.US,
                "{\"carId\":%d,\"userId\":%d,\"saleDate\":\"%s\",\"salePrice\":%.2f}",
                carId, userId, saleDate, salePrice
        );

        System.out.println("update sale: " + json);
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + "/sales/" + saleId))
                .header("Content-Type", "application/json")
                .PUT(HttpRequest.BodyPublishers.ofString(json))
                .build();

        HttpResponse<String> response =
                client.send(request, HttpResponse.BodyHandlers.ofString());

        return response.statusCode() == 200;
    }

    public List<User> getClients() throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + "/users/clients")) // серверный эндпоинт
                .GET()
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() == 200) {
            return mapper.readValue(response.body(), new TypeReference<List<User>>() {});
        } else {
            throw new RuntimeException("Ошибка получения списка клиентов: " + response.statusCode());
        }
    }

    public List<Sale> getSales() throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + "/sales"))
                .GET()
                .build();

        HttpResponse<String> response =
                client.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() == 200) {
            return mapper.readValue(response.body(), new TypeReference<>() {});
        }
        throw new RuntimeException("Ошибка загрузки продаж");
    }

    public void addCar(String model, String vin, int year, double price, Long brandId)
            throws IOException, InterruptedException {

        String json = String.format(
                Locale.US,
                "{\"model\":\"%s\",\"vin\":\"%s\",\"productionYear\":%d,\"price\":%.2f,\"brandId\":%d}",
                model, vin, year, price, brandId
        );

        System.out.println("add car: " + json);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + "/cars"))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(json))
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        System.out.println("response: " + response.body());
    }

    public List<CarBrand> getBrands() throws IOException, InterruptedException {

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + "/brands"))
                .GET()
                .build();

        HttpResponse<String> response =
                client.send(request, HttpResponse.BodyHandlers.ofString());

        ObjectMapper mapper = new ObjectMapper();

        return mapper.readValue(
                response.body(),
                new TypeReference<List<CarBrand>>() {}
        );
    }

    public List<Maintenance> getMaintenanceHistory(Long carId) throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + "/maintenance/car/" + carId))
                .GET()
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        System.out.println(response.body());

        List<Maintenance> list = Arrays.asList(mapper.readValue(response.body(), Maintenance[].class));
        System.out.println((list.size()));
        return list;
    }

    public boolean addMaintenance(Long carId, LocalDate date, String description, int mileage, BigDecimal cost) throws IOException, InterruptedException {
        String json = String.format(
                Locale.US,
                "{\"carId\":%d,\"date\":\"%s\",\"description\":\"%s\",\"mileage\":%d,\"cost\":%s}",
                carId, date, description, mileage, cost
        );

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + "/maintenance"))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(json))
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        return response.statusCode() == 200 || response.statusCode() == 201;
    }

    public List<User> getUsers() throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + "/users"))
                .GET()
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

        ObjectMapper mapper = new ObjectMapper();
        mapper.registerModule(new JavaTimeModule());

        return mapper.readValue(
                response.body(),
                new TypeReference<List<User>>() {}
        );
    }

    public void setUserActive(Long userId, boolean active)
            throws IOException, InterruptedException {

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + "/users/" + userId + "/active?value=" + active))
                .PUT(HttpRequest.BodyPublishers.noBody())
                .build();

        client.send(request, HttpResponse.BodyHandlers.ofString());
    }

//    public boolean login(String login, String password) throws IOException, InterruptedException {
//        String json = String.format("{\"login\":\"%s\",\"password\":\"%s\"}", login, password);
//
//        HttpRequest request = HttpRequest.newBuilder()
//                .uri(URI.create(baseUrl + "/login"))
//                .header("Content-Type", "application/json")
//                .POST(HttpRequest.BodyPublishers.ofString(json))
//                .build();
//
//        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
//
//        return response.statusCode() == 200;
//    }

    public User login(String login, String password) throws IOException, InterruptedException {
        String json = String.format("{\"login\":\"%s\",\"password\":\"%s\"}", login, password);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + "/login"))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(json))
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() == 200) {
            // Десериализуем JSON в объект User
            ObjectMapper mapper = new ObjectMapper();
            return mapper.readValue(response.body(), User.class);
        } else {
            return null;
        }
    }

    public boolean register(String login, String fullName, String email, String password) throws IOException, InterruptedException {
        String json = String.format("{\"login\":\"%s\",\"fullName\":\"%s\",\"email\":\"%s\",\"passwordHash\":\"%s\", \"roleId\":\"%s\"}", login, fullName, email, password, 3 );

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + "/register"))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(json))
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

        return response.statusCode() == 200;
    }
}

package com.example.autosalonapp;

import com.example.autosalonapp.model.Car;
import com.example.autosalonapp.model.Sale;
import com.example.autosalonapp.model.User;
import com.example.autosalonapp.service.ApiService;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.io.BufferedReader;
import java.time.LocalDate;
import java.util.List;

public class SaleDialogController {
    @FXML
    private Label carLabel;
    @FXML
    private ComboBox<User> clientComboBox;
    @FXML
    private DatePicker saleDatePicker;
    @FXML
    private TextField salePriceField;
    @FXML
    private Button btnHandleSell;
    private Car car;
    private final ApiService apiService = new ApiService();
    private boolean editMode = false;
    private Sale sale;

    public void setCar(Car car) {
        this.car = car;
        this.editMode = false;
        carLabel.setText(car.getBrand().getName() + " " + car.getModel() + " (" + car.getVin() + ")");

        // Автоматическая дата — сегодня
        saleDatePicker.setValue(LocalDate.now());

        // Автоматическая цена — цена автомобиля
        salePriceField.setText(String.valueOf(car.getPrice()));
        loadClients();
    }

    public void setSale(Sale sale) {
        this.sale = sale;
        this.car = sale.getCar();
        this.editMode = true;

        carLabel.setText(
                car.getBrand().getName() + " " + car.getModel()
        );

        saleDatePicker.setValue(sale.getSaleDate());
        salePriceField.setText(String.valueOf(sale.getSalePrice()));

        loadClients(()->clientComboBox.getSelectionModel().select(sale.getUser()));
        clientComboBox.setDisable(true);
        btnHandleSell.setText("Сохранить");
    }

    private void loadClients() {
        loadClients(null);
    }
    private void loadClients(Runnable afterLoad) {
        new Thread(() -> {
            try {
                List<User> clients = apiService.getClients();

                Platform.runLater(() -> {
                    clientComboBox.setItems(
                            FXCollections.observableArrayList(clients)
                    );

                    if (afterLoad != null) {
                        afterLoad.run();
                    }
                });

            } catch (Exception e) {
                e.printStackTrace();
            }
        }).start();
    }


    @FXML
    private void handleCancel() {
        Stage stage = (Stage) carLabel.getScene().getWindow();
        stage.close();
    }

    @FXML
    private void handleSell() {
        try {
            User client = clientComboBox.getValue();
            LocalDate date = saleDatePicker.getValue();
            double price = Double.parseDouble(
                    salePriceField.getText().replace(",", ".")
            );

            boolean success;

            if (editMode) {
                success = apiService.updateSale(
                        sale.getId(),
                        car.getId(),
                        client.getId(),
                        date,
                        price
                );
            } else {
                success = apiService.sellCarWithDetails(
                        car.getId(),
                        client.getId(),
                        date,
                        price
                );
            }

            if (success) {
                ((Stage) salePriceField.getScene().getWindow()).close();
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

}

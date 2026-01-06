package com.example.autosalonapp;

import com.example.autosalonapp.model.Car;
import com.example.autosalonapp.model.Maintenance;
import com.example.autosalonapp.service.ApiService;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.math.BigDecimal;
import java.time.LocalDate;

public class MaintenanceDialogController {

    @FXML
    private DatePicker datePicker;
    @FXML
    private TextField descriptionField;
    @FXML
    private TextField mileageField;
    @FXML
    private TextField costField;

    private Car car;
    private final ApiService apiService = new ApiService();

    public void setCar(Car car) {
        this.car = car;
        datePicker.setValue(LocalDate.now());
    }

    @FXML
    private void onSave() {
        try {
            String description = descriptionField.getText();
            int mileage = Integer.parseInt(mileageField.getText());
            BigDecimal cost = new BigDecimal(costField.getText());
            LocalDate date = datePicker.getValue();

            apiService.addMaintenance(car.getId(), date, description, mileage, cost);

            // Закрыть окно после сохранения
            ((Stage) datePicker.getScene().getWindow()).close();

        } catch (Exception e) {
            e.printStackTrace();
            Alert alert = new Alert(Alert.AlertType.ERROR, "Ошибка при сохранении ТО: " + e.getMessage(), ButtonType.OK);
            alert.showAndWait();
        }
    }

    @FXML
    private void onCancel() {
        ((Stage) datePicker.getScene().getWindow()).close();
    }
}

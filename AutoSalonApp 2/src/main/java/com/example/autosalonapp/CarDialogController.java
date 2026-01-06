package com.example.autosalonapp;
import com.example.autosalonapp.model.Car;
import com.example.autosalonapp.model.CarBrand;
import com.example.autosalonapp.model.Sale;
import com.example.autosalonapp.service.ApiService;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import javafx.stage.Stage;

public class CarDialogController {
    @FXML private TextField modelField;
    @FXML private TextField vinField;
    @FXML private TextField priceField;
    @FXML private TextField yearField;
    @FXML private ComboBox<CarBrand> brandComboBox;

    private final ApiService apiService = new ApiService();
    private Runnable onCarAdded;

    @FXML
    public void initialize() {
        new Thread(() -> {
            try {
                var brands = apiService.getBrands();
                Platform.runLater(() ->
                        brandComboBox.setItems(
                                FXCollections.observableArrayList(brands)
                        )
                );
            } catch (Exception e) {
                e.printStackTrace();
            }
        }).start();
    }

    public void setOnCarAdded(Runnable onCarAdded) {
        this.onCarAdded = onCarAdded;
    }

    @FXML
    private void onSave() {
        try {
            apiService.addCar(
                    modelField.getText(),
                    vinField.getText(),
                    Integer.parseInt(yearField.getText()),
                    Double.parseDouble(priceField.getText()),
                    brandComboBox.getValue().getId()
            );

            if (onCarAdded != null) {
                onCarAdded.run();
            }

            close();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void onCancel() {
        close();
    }

    private void close() {
        ((Stage) modelField.getScene().getWindow()).close();
    }
}

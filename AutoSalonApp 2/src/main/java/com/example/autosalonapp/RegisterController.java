package com.example.autosalonapp;

import com.example.autosalonapp.service.ApiService;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.TextField;
import javafx.scene.control.PasswordField;
import javafx.stage.Stage;

public class RegisterController {

    @FXML private TextField fullNameField;
    @FXML private TextField loginField;
    @FXML private TextField emailField;
    @FXML private PasswordField passwordField;


    private final ApiService apiService = new ApiService();

    @FXML
    private void onRegister() {
        String login = loginField.getText();
        String fullName = fullNameField.getText();
        String email = emailField.getText();
        String password = passwordField.getText();

        try {
            boolean success = apiService.register(login, fullName, email, password);

            if (success) {
                Alert alert = new Alert(Alert.AlertType.INFORMATION);
                alert.setTitle("Регистрация");
                alert.setHeaderText("Регистрация прошла успешно");
                alert.setContentText("Пользователь зарегистрирован.\nАдминистратор должен активировать запись.");
                alert.showAndWait();

                Stage stage = (Stage) fullNameField.getScene().getWindow();
                stage.close();

            } else {
                Alert alert = new Alert(Alert.AlertType.ERROR);
                alert.setTitle("Ошибка регистрации");
                alert.setHeaderText("Не удалось зарегистрироваться");
                alert.setContentText("Пользователь с таким логином уже существует или данные некорректны.");
                alert.showAndWait();
            }

        } catch (Exception e) {
            e.printStackTrace();

            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Ошибка");
            alert.setHeaderText("Ошибка при регистрации");
            alert.setContentText("Произошла непредвиденная ошибка при регистрации.");
            alert.showAndWait();
        }

    }

    @FXML
    private void onCancel() {
        Stage stage = (Stage) fullNameField.getScene().getWindow();
        stage.close();
    }
}

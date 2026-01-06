package com.example.autosalonapp;

import com.example.autosalonapp.model.User;
import com.example.autosalonapp.service.ApiService;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;

public class LoginController {

    @FXML
    private TextField loginField;
    @FXML
    private PasswordField passwordField;
    @FXML
    private Button loginButton;
    private final ApiService apiService = new ApiService();

    @FXML
    private Button registerButton;

    @FXML
    public void initialize() {
        loginButton.setOnAction(e -> handleLogin());

        registerButton.setOnAction(e -> openRegisterDialog());
    }

    private void handleLogin() {
        String login = loginField.getText();
        String password = passwordField.getText();

        try {
            User user = apiService.login(login, password);
            if (user!=null) {
                // Закрываем окно логина
                Stage stage = (Stage) loginButton.getScene().getWindow();
                stage.close();

                // Открываем главное окно
                AutosalonApplication.openMainWindow(user);
            } else {
                Alert alert = new Alert(Alert.AlertType.ERROR);
                alert.setTitle("Авторизация");
                alert.setHeaderText("Возникли ошибки при авторизации");
                alert.setContentText("Имя пользователя или пароль некорректны");
                alert.showAndWait();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    private void openRegisterDialog() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("register.fxml"));
            Stage stage = new Stage();
            stage.setScene(new Scene(loader.load()));
            stage.setTitle("Регистрация пользователя");
            stage.initModality(Modality.APPLICATION_MODAL); // блокирует главное окно пока открыто
            stage.showAndWait();
        } catch (IOException e) {
            e.printStackTrace();
            //showAlert("Ошибка", "Не удалось открыть окно регистрации");
        }
    }

}

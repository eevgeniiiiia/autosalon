package com.example.autosalonapp;

import com.example.autosalonapp.model.User;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class AutosalonApplication extends Application {

    @Override
    public void start(Stage stage) throws IOException {
        // Загружаем окно авторизации
        FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("login.fxml"));
        Scene scene = new Scene(fxmlLoader.load(), 400, 250);
        stage.setTitle("Авторизация");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch();
    }

    // Метод для открытия главного окна после успешного логина
    public static void openMainWindow(User user) {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(AutosalonApplication.class.getResource("main-view.fxml"));
            Scene scene = new Scene(fxmlLoader.load(), 1024, 600);
            Stage stage = new Stage();
            stage.setTitle("Программное средство мониторинга продаж автомобилей в автосалоне");
            stage.setScene(scene);

            // Получаем контроллер и передаем пользователя
            MainWindowController controller = fxmlLoader.getController();
            controller.setUser(user);

            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}

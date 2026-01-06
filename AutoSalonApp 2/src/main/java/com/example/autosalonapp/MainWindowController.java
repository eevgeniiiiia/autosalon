package com.example.autosalonapp;

import com.example.autosalonapp.model.Car;
import com.example.autosalonapp.model.Maintenance;
import com.example.autosalonapp.model.Sale;
import com.example.autosalonapp.model.User;
import com.example.autosalonapp.service.ApiService;
import javafx.application.Platform;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public class MainWindowController {

    private final ApiService apiService = new ApiService();
    private User user;

    @FXML
    private Button addCarButton;
    @FXML private TableView<Car> availableCarsTable;
    @FXML private TableColumn<Car, Long> idColumn;
    @FXML private TableColumn<Car, String> brandColumn;
    @FXML private TableColumn<Car, String> modelColumn;
    @FXML private TableColumn<Car, Integer> yearColumn;
    @FXML private TableColumn<Car, Number> priceColumn;
    @FXML private TableColumn<Car, String> vinColumn;
    @FXML private TableColumn<Car, Void> actionColumn;

    @FXML private TableView<Sale> salesTable;
    @FXML private TableColumn<Sale, Long> saleIdColumn;
    @FXML private TableColumn<Sale, LocalDate> saleDateColumn;
    @FXML private TableColumn<Sale, String> saleCarColumn;
    @FXML private TableColumn<Sale, Double> salePriceColumn;
    @FXML private TableColumn<Sale, String> saleClientColumn;
    @FXML private TableColumn<Sale, Void> saleActionColumn;

    @FXML
    private TableView<Maintenance> serviceTable;

    @FXML
    private TableColumn<Maintenance, Long> serviceIdColumn;
    @FXML
    private TableColumn<Maintenance, LocalDate> serviceDateColumn;
    @FXML
    private TableColumn<Maintenance, String> serviceCarColumn;
    @FXML
    private TableColumn<Maintenance, String> serviceDescriptionColumn;
    @FXML
    private TableColumn<Maintenance, Integer> serviceMileageColumn;
    @FXML
    private TableColumn<Maintenance, BigDecimal> serviceCostColumn;

    @FXML private TableView<User> usersTable;

    @FXML private TableColumn<User, Long> userIdColumn;
    @FXML private TableColumn<User, String> userLoginColumn;
    @FXML private TableColumn<User, String> userFullNameColumn;
    @FXML private TableColumn<User, String> userEmailColumn;
    @FXML private TableColumn<User, String> userRoleColumn;
    @FXML private TableColumn<User, String> userActiveColumn;
    @FXML private TableColumn<User, Void> userActionColumn;

    @FXML
    private Tab usersTab;

    @FXML
    public void initialize() {
        initAvailableCarsTable();
        initSalesTable();
        initServiceTable();
        loadAvailableCars();
        loadSales();
        loadUsers();
        initUsersTable();
        addUserActionButtons();
        addCarButton.setOnAction(e -> onAddCar());

    }
    public void setUser(User user) {
        this.user = user;

        if (usersTab != null) {
            usersTab.setDisable(user.getRole().getId() != 1L);
            addCarButton.setDisable(user.getRole().getId() == 3L);
        }
    }

    private void addUserActionButtons() {

        userActionColumn.setCellFactory(col -> new TableCell<>() {
            private final Button btn = new Button();

            {
                btn.setOnAction(e -> {
                    User user = getTableView().getItems().get(getIndex());
                    toggleUserActive(user);
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);

                if (empty) {
                    setGraphic(null);
                    return;
                }

                User user = getTableView().getItems().get(getIndex());

                if (Boolean.TRUE.equals(user.isActive())) {
                    btn.setText("Заблокировать");
                    btn.setStyle("-fx-background-color: #f44336; -fx-text-fill: white;");
                } else {
                    btn.setText("Активировать");
                    btn.setStyle("-fx-background-color: #4CAF50; -fx-text-fill: white;");
                }

                setGraphic(btn);
            }
        });
    }

    private void toggleUserActive(User user) {
        new Thread(() -> {
            try {
                apiService.setUserActive(user.getId(), !user.isActive());
                loadUsers(); // обновляем таблицу
            } catch (Exception e) {
                e.printStackTrace();
            }
        }).start();
    }


    private void loadServiceData(Long carId) {
        new Thread(() -> {
            try {
                List<Maintenance> maintenances = apiService.getMaintenanceHistory(carId);
                javafx.application.Platform.runLater(() -> {
                    serviceTable.setItems(FXCollections.observableArrayList(maintenances));
                });
            } catch (Exception e) {
                e.printStackTrace();
            }
        }).start();
    }

    private void initUsersTable() {
        userIdColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        userLoginColumn.setCellValueFactory(new PropertyValueFactory<>("login"));
        userFullNameColumn.setCellValueFactory(new PropertyValueFactory<>("fullName"));
        userEmailColumn.setCellValueFactory(new PropertyValueFactory<>("email"));

        userRoleColumn.setCellValueFactory(cell ->
                new SimpleStringProperty(
                        cell.getValue().getRole() != null
                                ? cell.getValue().getRole().getName()
                                : ""
                )
        );

        userActiveColumn.setCellValueFactory(cell ->
                new SimpleStringProperty(
                        Boolean.TRUE.equals(cell.getValue().isActive()) ? "да" : "нет"
                )
        );


    }

    private void initServiceTable() {
        serviceIdColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        serviceDateColumn.setCellValueFactory(new PropertyValueFactory<>("serviceDate"));

        // Отображаем автомобиль как "Марка Модель"
        serviceCarColumn.setCellValueFactory(cell ->
                new SimpleStringProperty(
                        cell.getValue().getCar() != null && cell.getValue().getCar().getBrand() != null
                                ? cell.getValue().getCar().getBrand().getName() + " " + cell.getValue().getCar().getModel()
                                : "Unknown"
                )
        );

        serviceDescriptionColumn.setCellValueFactory(new PropertyValueFactory<>("description"));
        serviceMileageColumn.setCellValueFactory(new PropertyValueFactory<>("mileage"));
        serviceCostColumn.setCellValueFactory(new PropertyValueFactory<>("cost"));
    }

    /* ---------- Автомобили в продаже ---------- */

    private void initAvailableCarsTable() {
        idColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        modelColumn.setCellValueFactory(new PropertyValueFactory<>("model"));
        yearColumn.setCellValueFactory(new PropertyValueFactory<>("productionYear"));
        priceColumn.setCellValueFactory(new PropertyValueFactory<>("price"));
        vinColumn.setCellValueFactory(new PropertyValueFactory<>("vin"));

        brandColumn.setCellValueFactory(cell ->
                new SimpleStringProperty(
                        cell.getValue().getBrand() != null
                                ? cell.getValue().getBrand().getName()
                                : ""
                )
        );

        addSellButtonToCarsTable();
    }


    private void loadUsers() {
        new Thread(() -> {
            try {
                List<User> users = apiService.getUsers();
                javafx.application.Platform.runLater(() ->
                        usersTable.setItems(FXCollections.observableArrayList(users))
                );
            } catch (Exception e) {
                e.printStackTrace();
            }
        }).start();
    }

    private void loadAvailableCars() {
        new Thread(() -> {
            try {
                List<Car> cars = apiService.getAvailableCars();
                javafx.application.Platform.runLater(() ->
                        availableCarsTable.setItems(FXCollections.observableArrayList(cars))
                );
            } catch (Exception e) {
                e.printStackTrace();
            }
        }).start();
    }

    private void addSellButtonToCarsTable() {
        actionColumn.setCellFactory(col -> new TableCell<>() {

            private final Button btn = new Button("Продать");

            {
                btn.setOnAction(e -> {
                    Car car = getTableView().getItems().get(getIndex());
                    openSaleDialog(car);
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : btn);
            }
        });
    }

    private void openSaleDialog(Car car) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("sale-dialog.fxml"));
            Stage stage = new Stage();
            stage.setScene(new Scene(loader.load()));
            stage.setTitle("Продажа автомобиля");
            stage.setWidth(350);
            stage.setHeight(250);

            SaleDialogController controller = loader.getController();
            controller.setCar(car);

            stage.showAndWait();

            loadAvailableCars();
            loadSales();

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /* ---------- Продажи автомобилей ---------- */

    private void initSalesTable() {
        saleIdColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        saleDateColumn.setCellValueFactory(new PropertyValueFactory<>("saleDate"));
        salePriceColumn.setCellValueFactory(new PropertyValueFactory<>("salePrice"));

        saleCarColumn.setCellValueFactory(cell ->
                new SimpleStringProperty(
                        cell.getValue().getCar().getBrand().getName() + " " +
                                cell.getValue().getCar().getModel()
                )
        );

        saleClientColumn.setCellValueFactory(cell ->
                new SimpleStringProperty(
                        cell.getValue().getUser().getFullName()
                )
        );

        salesTable.getSelectionModel().selectedItemProperty().addListener((obs, oldSelection, newSelection) -> {
            if (newSelection != null) {
                Car car = newSelection.getCar();
                loadServiceData(car.getId());
            } else {
                serviceTable.getItems().clear();
            }
        });

        addEditButtonToSalesTable();
    }

    private void loadSales() {
        new Thread(() -> {
            try {
                List<Sale> sales = apiService.getSales();
                javafx.application.Platform.runLater(() ->
                        salesTable.setItems(FXCollections.observableArrayList(sales))
                );
            } catch (Exception e) {
                e.printStackTrace();
            }
        }).start();
    }

    private void addEditButtonToSalesTable() {
        saleActionColumn.setCellFactory(col -> new TableCell<>() {
            private final Button editBtn = new Button("Изменить");
            private final Button addMaintenanceBtn = new Button("Добавить ТО");
            private final HBox hbox = new HBox(5); // 5px spacing между кнопками
            {
                // Действие для кнопки Изменить
                editBtn.setOnAction(e -> {
                    Sale sale = getTableView().getItems().get(getIndex());
                    openEditSaleDialog(sale);
                });
                editBtn.setDisable(user.getRole().getId() == 3L);

                // Действие для кнопки Добавить ТО
                addMaintenanceBtn.setOnAction(e -> {
                    Sale sale = getTableView().getItems().get(getIndex());
                    openAddMaintenanceDialog(sale.getCar());
                });
                addMaintenanceBtn.setDisable(user.getRole().getId() == 3L);

                hbox.getChildren().addAll(editBtn, addMaintenanceBtn);
            }
            private void openAddMaintenanceDialog(Car car) {
                try {
                    FXMLLoader loader = new FXMLLoader(getClass().getResource("maintenance-dialog.fxml"));
                    Stage stage = new Stage();
                    stage.setScene(new Scene(loader.load()));
                    stage.setTitle("Добавление техобслуживания");

                    // Получаем контроллер диалога
                    MaintenanceDialogController controller = loader.getController();
                    controller.setCar(car);

                    // Показываем диалог модально
                    stage.showAndWait();

                    // После закрытия диалога обновляем таблицу ТО для выбранного автомобиля
                    loadServiceData(car.getId());

                } catch (IOException e) {
                    e.printStackTrace();
                    Alert alert = new Alert(Alert.AlertType.ERROR, "Не удалось открыть диалог добавления ТО: " + e.getMessage(), ButtonType.OK);
                    alert.showAndWait();
                }
            }


            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : hbox);
            }
        });
    }
    private void openEditSaleDialog(Sale sale) {
        try {
            FXMLLoader loader =
                    new FXMLLoader(getClass().getResource("sale-dialog.fxml"));
            Stage stage = new Stage();
            stage.setScene(new Scene(loader.load()));
            stage.setTitle("Редактирование продажи");
            stage.setWidth(350);
            stage.setHeight(250);

            SaleDialogController controller = loader.getController();
            controller.setSale(sale);

            stage.showAndWait();

            loadSales();

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void onAddCar() {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("car-dialog.fxml")
            );
            Stage stage = new Stage();
            stage.setScene(new Scene(loader.load()));
            stage.setTitle("Добавление автомобиля");
            stage.setResizable(false);

            CarDialogController controller = loader.getController();
            controller.setOnCarAdded(() -> refreshAvailableCars());

            stage.showAndWait();

        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    private void refreshAvailableCars() {
        new Thread(() -> {
            try {
                List<Car> availableCars = apiService.getAvailableCars();

                Platform.runLater(() -> {
                    ObservableList<Car> availableList = FXCollections.observableArrayList(availableCars);
                    availableCarsTable.setItems(availableList);
                });

            } catch (Exception e) {
                e.printStackTrace();
            }
        }).start();
    }

    @FXML
    private void onChart() {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("sales-chart.fxml")
            );

            Stage stage = new Stage();
            stage.setTitle("График продаж автомобилей");
            stage.setScene(new Scene(loader.load(), 800, 600));

            SalesChartController controller = loader.getController();
            controller.setSales(salesTable.getItems());

            stage.show();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void onBrandSalesChart() {
        List<Sale> sales = salesTable.getItems();
        openBrandSalesChart(sales);
    }

    private void openBrandSalesChart(List<Sale> sales) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("brand-sales-chart.fxml"));
            Stage stage = new Stage();
            stage.setScene(new Scene(loader.load()));
            stage.setTitle("Диаграмма продаж по маркам");

            BrandSalesChartController controller = loader.getController();
            controller.setSales(sales);

            stage.show();

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

}

package com.example.autosalonapp;

import com.example.autosalonapp.model.Sale;
import com.example.autosalonapp.model.Car;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.chart.PieChart;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class BrandSalesChartController {

    @FXML
    private PieChart pieChart;

    public void setSales(List<Sale> sales) {

        // Сумма продаж по брендам
        Map<String, Double> brandSums = new HashMap<>();

        for (Sale sale : sales) {
            Car car = sale.getCar();
            if (car == null || car.getBrand() == null) {
                continue;
            }

            String brandName = car.getBrand().getName();
            brandSums.merge(brandName, sale.getSalePrice(), Double::sum);
        }

        ObservableList<PieChart.Data> data = FXCollections.observableArrayList();

        brandSums.forEach((brand, sum) -> {
            data.add(new PieChart.Data(brand, sum));
        });

        pieChart.setData(data);
        pieChart.setTitle("Продажи по маркам");
    }
}

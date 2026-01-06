package com.example.autosalonapp;

import com.example.autosalonapp.model.Sale;
import javafx.scene.chart.LineChart;
import javafx.scene.chart.XYChart;
import javafx.fxml.FXML;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

public class SalesChartController {

    @FXML
    private LineChart<String, Number> chart;

    public void setSales(List<Sale> sales) {

        // Группировка по месяцам
        Map<YearMonth, Double> sumByMonth = new TreeMap<>();

        for (Sale sale : sales) {
            YearMonth ym = YearMonth.from(sale.getSaleDate());

            sumByMonth.merge(
                    ym,
                    sale.getSalePrice(),
                    Double::sum
            );
        }

        XYChart.Series<String, Number> series = new XYChart.Series<>();
        series.setName("Продажи");

        sumByMonth.forEach((month, sum) ->
                series.getData().add(
                        new XYChart.Data<>(month.toString(), sum)
                )
        );

        chart.getData().clear();
        chart.getData().add(series);
    }

}

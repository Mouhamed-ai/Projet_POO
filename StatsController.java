package controllers;

import dao.LivreDAO;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.chart.*;
import javafx.stage.Stage;
import javafx.scene.Node;
import java.util.Map;

public class StatsController {

    @FXML private PieChart pieChartStock;
    @FXML private BarChart<String, Number> barChartTop;

    private LivreDAO livreDAO = new LivreDAO();

    @FXML
    public void initialize() {
        // 1. Remplir le PieChart (Disponible vs Emprunté)
        int[] stats = livreDAO.getStatsStock();
        ObservableList<PieChart.Data> pieData = FXCollections.observableArrayList(
            new PieChart.Data("En Rayon (" + stats[0] + ")", stats[0]),
            new PieChart.Data("Sortis (" + stats[1] + ")", stats[1])
        );
        pieChartStock.setData(pieData);

        // 2. Remplir le BarChart (Top 5 des livres)
        XYChart.Series<String, Number> series = new XYChart.Series<>();
        series.setName("Nombre d'emprunts");

        Map<String, Integer> top5 = livreDAO.getTop5LivresData();
        for (Map.Entry<String, Integer> entry : top5.entrySet()) {
            series.getData().add(new XYChart.Data<>(entry.getKey(), entry.getValue()));
        }
        barChartTop.getData().add(series);
    }

    @FXML
    private void handleRetour(ActionEvent event) {
        try {
            Parent root = FXMLLoader.load(getClass().getResource("/Views/main_menu.fxml"));
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.setScene(new Scene(root, 1000, 650));
            stage.show();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
package controllers;

import dao.ReservationDAO;
import model.Reservation;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

public class ReservationController {
    @FXML private TableView<Reservation> tableReservations;
    @FXML private TableColumn<Reservation, Integer> colId;
    @FXML private TableColumn<Reservation, String> colUser, colLivre, colStatut;
    @FXML private TableColumn<Reservation, java.time.LocalDate> colDate;

    private ReservationDAO resDAO = new ReservationDAO();

    @FXML
    public void initialize() {
        colId.setCellValueFactory(new PropertyValueFactory<>("idReservation"));
        colUser.setCellValueFactory(new PropertyValueFactory<>("nomUtilisateur"));
        colLivre.setCellValueFactory(new PropertyValueFactory<>("titreLivre"));
        colDate.setCellValueFactory(new PropertyValueFactory<>("dateReservation"));
        colStatut.setCellValueFactory(new PropertyValueFactory<>("statut"));

        tableReservations.setItems(FXCollections.observableArrayList(resDAO.getAllReservations()));
    }

    @FXML
    private void handleRetour(javafx.event.ActionEvent event) throws Exception {
        javafx.scene.Parent root = javafx.fxml.FXMLLoader.load(getClass().getResource("/Views/main_menu.fxml"));
        javafx.stage.Stage stage = (javafx.stage.Stage) ((javafx.scene.Node) event.getSource()).getScene().getWindow();
        stage.setScene(new javafx.scene.Scene(root));
        stage.show();
    }
}
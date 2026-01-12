package controllers;

import dao.EmpruntDAO;
import model.Emprunt;

// IMPORTS JAVAFX OBLIGATOIRES POUR REGLER TON ERREUR
import javafx.scene.control.TableView;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TextField;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.cell.PropertyValueFactory;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.Node;
import javafx.stage.Stage;

import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public class EmpruntController {

    @FXML private TextField txtIdUtilisateur;
    @FXML private TextField txtIdLivre;
    
    // Ton erreur s'arrête ici grâce aux imports explicites en haut
    @FXML private TableView<Emprunt> tableEmprunts;
    @FXML private TableColumn<Emprunt, Integer> colId;
    @FXML private TableColumn<Emprunt, Integer> colUser;
    @FXML private TableColumn<Emprunt, Integer> colLivre;
    @FXML private TableColumn<Emprunt, LocalDate> colDateE;
    @FXML private TableColumn<Emprunt, LocalDate> colDateP;
    @FXML private TableColumn<Emprunt, LocalDate> colDateR;
    @FXML private TableColumn<Emprunt, Double> colPenalite;

    private EmpruntDAO empruntDAO = new EmpruntDAO();

    @FXML
    public void initialize() {
        // Liaison avec les getters de Emprunt.java
        colId.setCellValueFactory(new PropertyValueFactory<>("id_emprunt"));
        colUser.setCellValueFactory(new PropertyValueFactory<>("id_utilisateur"));
        colLivre.setCellValueFactory(new PropertyValueFactory<>("id_livre"));
        colDateE.setCellValueFactory(new PropertyValueFactory<>("date_emprunt"));
        colDateP.setCellValueFactory(new PropertyValueFactory<>("date_retour_prevue"));
        colDateR.setCellValueFactory(new PropertyValueFactory<>("date_retour_effective"));
        colPenalite.setCellValueFactory(new PropertyValueFactory<>("penalite"));

        handleActualiser();
    }

    @FXML
    private void handleEmprunter() {
        String idUserStr = txtIdUtilisateur.getText();
        String idLivreStr = txtIdLivre.getText();

        if (idUserStr.isEmpty() || idLivreStr.isEmpty()) {
            afficherAlerte("Champs vides", "Veuillez saisir les identifiants.", AlertType.WARNING);
            return;
        }

        try {
            Emprunt e = new Emprunt();
            e.setId_utilisateur(Integer.parseInt(idUserStr));
            e.setId_livre(Integer.parseInt(idLivreStr));
            // La date d'emprunt est gérée par le DAO/Trigger SQL

            empruntDAO.enregistrerEmprunt(e);

            handleActualiser(); 
            txtIdUtilisateur.clear();
            txtIdLivre.clear();
            afficherAlerte("Succès", "L'emprunt a été enregistré.", AlertType.INFORMATION);

        } catch (NumberFormatException ex) {
            afficherAlerte("Erreur", "Les IDs doivent être des nombres.", AlertType.ERROR);
        } catch (SQLException ex) {
            // Affiche le message du Trigger SQL (ex: "Un étudiant ne peut pas avoir plus de 3 emprunts")
            afficherAlerte("Système UGB", ex.getMessage(), AlertType.ERROR);
        } catch (Exception ex) {
            afficherAlerte("Erreur", "Une erreur est survenue.", AlertType.ERROR);
        }
    }

    @FXML
    private void handleRetourner() {
        Emprunt sel = tableEmprunts.getSelectionModel().getSelectedItem();
        if (sel != null) {
            if (sel.getDate_retour_effective() != null) {
                afficherAlerte("Info", "Ce livre a déjà été rendu.", AlertType.INFORMATION);
                return;
            }
            empruntDAO.enregistrerRetour(sel.getId_emprunt(), LocalDate.now());
            handleActualiser();
            afficherAlerte("Retour", "Livre rendu. Le stock a été mis à jour.", AlertType.INFORMATION);
        } else {
            afficherAlerte("Sélection", "Choisissez un emprunt dans le tableau.", AlertType.WARNING);
        }
    }

    @FXML
    private void handleActualiser() {
        List<Emprunt> liste = empruntDAO.getHistoriqueEmprunts();
        tableEmprunts.setItems(FXCollections.observableArrayList(liste));
    }

    @FXML
    private void handleRetour(ActionEvent event) {
        try {
            Parent root = FXMLLoader.load(getClass().getResource("/Views/main_menu.fxml"));
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.setScene(new Scene(root, 1050, 680));
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void afficherAlerte(String titre, String msg, AlertType type) {
        Alert a = new Alert(type);
        a.setTitle(titre);
        a.setHeaderText(null);
        a.setContentText(msg);
        a.showAndWait();
    }
}
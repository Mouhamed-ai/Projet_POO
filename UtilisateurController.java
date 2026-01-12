package controllers;

import dao.UtilisateurDAO;
import model.*;

// IMPORTS EXPLICITES POUR RÉGLER L'ERREUR "DOES NOT TAKE PARAMETERS"
import javafx.scene.control.TableView;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TextField;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Alert;
import javafx.scene.control.cell.PropertyValueFactory;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.scene.Node;
import java.util.List;

public class UtilisateurController {

    @FXML private TextField txtNom, txtPrenom, txtMatricule;
    @FXML private ComboBox<String> comboType;
    
    // Ces lignes ne seront plus en erreur grâce aux imports ci-dessus
    @FXML private TableView<Utilisateur> tableUsers;
    @FXML private TableColumn<Utilisateur, Integer> colId;
    @FXML private TableColumn<Utilisateur, String> colNom, colPrenom, colMatricule, colType;

    private UtilisateurDAO userDAO = new UtilisateurDAO();

    @FXML
    public void initialize() {
        comboType.setItems(FXCollections.observableArrayList("ETUDIANT", "ENSEIGNANT"));

        colId.setCellValueFactory(new PropertyValueFactory<>("idUtilisateur"));
        colNom.setCellValueFactory(new PropertyValueFactory<>("nom"));
        colPrenom.setCellValueFactory(new PropertyValueFactory<>("prenom"));
        colMatricule.setCellValueFactory(new PropertyValueFactory<>("matricule"));
        colType.setCellValueFactory(new PropertyValueFactory<>("typeUtilisateur"));

        // Remplissage auto au clic
        tableUsers.getSelectionModel().selectedItemProperty().addListener((obs, oldSel, newSel) -> {
            if (newSel != null) {
                txtNom.setText(newSel.getNom());
                txtPrenom.setText(newSel.getPrenom());
                txtMatricule.setText(newSel.getMatricule());
                comboType.setValue(newSel.getTypeUtilisateur().toString());
            }
        });

        actualiser();
    }

    @FXML
    private void handleModifier() {
        Utilisateur selection = tableUsers.getSelectionModel().getSelectedItem();
        if (selection == null) {
            new Alert(Alert.AlertType.WARNING, "Sélectionnez un membre !").show();
            return;
        }

        try {
            // Ces lignes fonctionneront maintenant que les setters sont dans model/Utilisateur
            selection.setNomUtilisateur(txtNom.getText());
            selection.setPrenom(txtPrenom.getText());
            selection.setMatricule(txtMatricule.getText());
            
            userDAO.modifierUtilisateur(selection);
            actualiser();
            new Alert(Alert.AlertType.INFORMATION, "Membre mis à jour !").show();
        } catch (Exception e) {
            new Alert(Alert.AlertType.ERROR, "Erreur : " + e.getMessage()).show();
        }
    }

    @FXML
    private void handleAjouter() {
        try {
            String type = comboType.getValue();
            if (type == null) return;
            
            Utilisateur nouveau;
            if (type.equals("ETUDIANT")) nouveau = new Etudiant(txtNom.getText(), txtPrenom.getText(), txtMatricule.getText());
            else nouveau = new Enseignant(txtNom.getText(), txtPrenom.getText(), txtMatricule.getText());

            userDAO.ajouterUtilisateur(nouveau);
            actualiser();
        } catch (Exception e) { e.printStackTrace(); }
    }

    @FXML
    private void handleActualiser() {
        try {
            List<Utilisateur> liste = userDAO.getAllUtilisateurs();
            tableUsers.setItems(FXCollections.observableArrayList(liste));
        } catch (Exception e) { e.printStackTrace(); }
    }

    private void actualiser() { handleActualiser(); }

    @FXML
    private void handleRetour(ActionEvent event) throws Exception {
        Parent root = FXMLLoader.load(getClass().getResource("/Views/main_menu.fxml"));
        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        stage.setScene(new Scene(root, 1000, 650));
        stage.show();
    }

    @FXML
    private void handleSupprimer() {
        Utilisateur sel = tableUsers.getSelectionModel().getSelectedItem();
        if (sel != null) {
            try {
                userDAO.supprimerUtilisateur(sel.getIdUtilisateur());
                actualiser();
            } catch (Exception e) { e.printStackTrace(); }
        }
    }
}
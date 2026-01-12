package controllers;

import dao.LivreDAO;
import dao.ReservationDAO;
import model.Livre;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;
import javafx.scene.Node;

// IMPORTS POUR LE PDF (CORRIGE LES ERREURS 6, 7 et 8)
import javafx.print.PrinterJob;
import javafx.scene.transform.Scale;

import java.io.File;
import java.io.PrintWriter;
import java.util.List;
import java.util.Optional;

public class LivreController {

    @FXML private TextField txtTitre, txtAuteur, txtIsbn, txtQte, txtRecherche;
    @FXML private TableView<Livre> tableLivres;
    @FXML private TableColumn<Livre, Integer> colId, colQte;
    @FXML private TableColumn<Livre, String> colTitre, colAuteur, colIsbn;

    private LivreDAO livreDAO = new LivreDAO();
    private ReservationDAO reservationDAO = new ReservationDAO();

    @FXML
    public void initialize() {
        colId.setCellValueFactory(new PropertyValueFactory<>("idLivre"));
        colTitre.setCellValueFactory(new PropertyValueFactory<>("titre"));
        colAuteur.setCellValueFactory(new PropertyValueFactory<>("auteur"));
        colIsbn.setCellValueFactory(new PropertyValueFactory<>("isbn"));
        colQte.setCellValueFactory(new PropertyValueFactory<>("quantiteDisponible"));

        // Remplissage auto des champs au clic sur le tableau
        tableLivres.getSelectionModel().selectedItemProperty().addListener((obs, oldSelection, newSelection) -> {
            if (newSelection != null) {
                txtTitre.setText(newSelection.getTitre());
                txtAuteur.setText(newSelection.getAuteur());
                txtIsbn.setText(newSelection.getIsbn());
                txtQte.setText(String.valueOf(newSelection.getQuantiteTotale()));
            }
        });

        handleActualiser();
    }

    @FXML
    private void handleAjouter() {
        try {
            int qte = Integer.parseInt(txtQte.getText());
            Livre n = new Livre(0, txtTitre.getText(), txtAuteur.getText(), txtIsbn.getText(), qte, qte);
            livreDAO.ajouterLivre(n);
            handleActualiser();
            viderChamps();
            afficherAlerte("Succès", "Livre ajouté !", Alert.AlertType.INFORMATION);
        } catch (Exception e) {
            afficherAlerte("Erreur", e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    @FXML
    private void handleModifier() {
        Livre selectionne = tableLivres.getSelectionModel().getSelectedItem();
        if (selectionne == null) {
            afficherAlerte("Sélection", "Choisissez un livre.", Alert.AlertType.WARNING);
            return;
        }
        try {
            selectionne.setTitre(txtTitre.getText());
            selectionne.setAuteur(txtAuteur.getText());
            selectionne.setIsbn(txtIsbn.getText());
            int nQte = Integer.parseInt(txtQte.getText());
            selectionne.setQuantiteTotale(nQte);
            selectionne.setQuantiteDisponible(nQte);

            livreDAO.modifierLivre(selectionne);
            handleActualiser();
            viderChamps();
            afficherAlerte("Succès", "Livre modifié !", Alert.AlertType.INFORMATION);
        } catch (Exception e) {
            afficherAlerte("Erreur", e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    @FXML
    private void handleSupprimer() {
        Livre selection = tableLivres.getSelectionModel().getSelectedItem();
        if (selection != null) {
            livreDAO.supprimerLivre(selection.getIdLivre());
            handleActualiser();
        }
    }

    @FXML
    private void handleRechercher() {
        tableLivres.setItems(FXCollections.observableArrayList(livreDAO.rechercherLivres(txtRecherche.getText())));
    }

    @FXML
    private void handleActualiser() {
        tableLivres.setItems(FXCollections.observableArrayList(livreDAO.getAllLivres()));
    }

    @FXML
    private void handleReserver() {
        Livre sel = tableLivres.getSelectionModel().getSelectedItem();
        if (sel == null) return;
        TextInputDialog d = new TextInputDialog();
        d.setHeaderText("Réservation : " + sel.getTitre());
        d.setContentText("ID Utilisateur :");
        Optional<String> res = d.showAndWait();
        res.ifPresent(id -> {
            try {
                reservationDAO.reserver(Integer.parseInt(id), sel.getIdLivre());
                afficherAlerte("Succès", "Réservation enregistrée", Alert.AlertType.INFORMATION);
            } catch (Exception e) { 
                // CORRECTION ERREUR 5 : Ajout du 3eme argument AlertType
                afficherAlerte("Erreur", "Données invalides", Alert.AlertType.ERROR); 
            }
        });
    }

    @FXML
    private void handleExportPDF() {
        PrinterJob job = PrinterJob.createPrinterJob();
        if (job != null && job.showPrintDialog(tableLivres.getScene().getWindow())) {
            tableLivres.getTransforms().add(new Scale(0.8, 0.8));
            if (job.printPage(tableLivres)) {
                job.endJob();
                afficherAlerte("PDF", "Export réussi !", Alert.AlertType.INFORMATION);
            }
            tableLivres.getTransforms().clear();
        }
    }

    @FXML
    private void handleExportCSV() {
        try (PrintWriter writer = new PrintWriter(new File("Rapport_UGB.csv"))) {
            writer.println("ID;Titre;Auteur;ISBN;Dispo");
            for (Livre l : tableLivres.getItems()) {
                writer.println(l.getIdLivre()+";"+l.getTitre()+";"+l.getAuteur()+";"+l.getIsbn()+";"+l.getQuantiteDisponible());
            }
            afficherAlerte("Export", "CSV généré !", Alert.AlertType.INFORMATION);
        } catch (Exception e) { e.printStackTrace(); }
    }

    @FXML
    private void handleRetour(ActionEvent event) {
        try {
            Parent root = FXMLLoader.load(getClass().getResource("/Views/main_menu.fxml"));
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.setScene(new Scene(root, 1000, 650));
            stage.show();
        } catch (Exception e) { e.printStackTrace(); }
    }

    private void viderChamps() {
        txtTitre.clear(); txtAuteur.clear(); txtIsbn.clear(); txtQte.clear();
    }

    private void afficherAlerte(String t, String m, Alert.AlertType type) {
        Alert a = new Alert(type); a.setTitle(t); a.setHeaderText(null); a.setContentText(m); a.showAndWait();
    }
}
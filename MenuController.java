package controllers;

import dao.LivreDAO;
import dao.EmpruntDAO;
import dao.UtilisateurDAO;
import dao.ReservationDAO;
import model.Emprunt;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.chart.PieChart;
import javafx.scene.control.*;
import javafx.scene.Node;
import javafx.scene.input.MouseEvent;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.List;

public class MenuController {

    // --- ÉLÉMENTS DU DASHBOARD (FX:ID) ---
    @FXML private Label lblTotalLivres;
    @FXML private Label lblTotalMembres;
    @FXML private Label lblTotalRetards;
    @FXML private Label lblTotalReservations;
    @FXML private PieChart pieChartStock;
    @FXML private ListView<String> listAlertes;

    // --- DAOs ---
    private LivreDAO livreDAO = new LivreDAO();
    private EmpruntDAO empruntDAO = new EmpruntDAO();
    private UtilisateurDAO userDAO = new UtilisateurDAO();
    private ReservationDAO resDAO = new ReservationDAO();

    /**
     * S'exécute automatiquement au chargement du Menu.
     * Remplit les statistiques concrètes de la bibliothèque.
     */
    @FXML
    public void initialize() {
        System.out.println("[DASHBOARD] Chargement des statistiques institutionnelles...");

        try {
            // 1. MISE À JOUR DES COMPTEURS (Données réelles SQL)
            int nbLivres = livreDAO.getTotalLivres();
            int nbUsers = userDAO.getAllUtilisateurs().size();
            int nbRetards = empruntDAO.getTotalRetardsCount();
            int nbRes = resDAO.getAllReservations().size();

            if (lblTotalLivres != null) lblTotalLivres.setText(String.valueOf(nbLivres));
            if (lblTotalMembres != null) lblTotalMembres.setText(String.valueOf(nbUsers));
            if (lblTotalRetards != null) lblTotalRetards.setText(String.valueOf(nbRetards));
            if (lblTotalReservations != null) lblTotalReservations.setText(String.valueOf(nbRes));

            // 2. CONFIGURATION DU PIECHART (Répartition du stock)
            if (pieChartStock != null) {
                int[] stats = livreDAO.getStatsStock(); // [Disponible, Empruntés]
                ObservableList<PieChart.Data> pieData = FXCollections.observableArrayList(
                    new PieChart.Data("En Rayon (" + stats[0] + ")", stats[0]),
                    new PieChart.Data("Sortis (" + stats[1] + ")", stats[1])
                );
                pieChartStock.setData(pieData);
            }

            // 3. GESTION DES ALERTES DE RETARD (Notifications)
            if (listAlertes != null) {
                List<Emprunt> retards = empruntDAO.getNotificationsRetard();
                ObservableList<String> itemsAlertes = FXCollections.observableArrayList();

                if (retards.isEmpty()) {
                    itemsAlertes.add("✅ Aucun retard à signaler.");
                } else {
                    for (Emprunt e : retards) {
                        itemsAlertes.add("⛔ " + e.getNomUtilisateur() + " (+" + e.getPenalite() + " XX)");
                    }
                }
                listAlertes.setItems(itemsAlertes);
            }

        } catch (Exception e) {
            System.err.println("Erreur lors de l'initialisation du Dashboard : " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Méthode générique pour changer de page.
     * Définit une taille harmonisée de 1000x650.
     */
    private void changerScene(Node source, String fxmlFile, String titre) {
        try {
            Parent root = FXMLLoader.load(getClass().getResource("/Views/" + fxmlFile));
            Stage stage = (Stage) source.getScene().getWindow();
            
            // Taille compacte et adaptable
            Scene scene = new Scene(root, 1000, 650);
            
            stage.setScene(scene);
            stage.setTitle("UGB-LIB | " + titre);
            stage.centerOnScreen();
            stage.show();
        } catch (IOException e) {
            System.err.println("Erreur de navigation vers " + fxmlFile);
            e.printStackTrace();
        }
    }

    // --- GESTION DES CLICS (Boutons Sidebar) ---

    @FXML void ouvrirLivres(ActionEvent event) { 
        changerScene((Node) event.getSource(), "gestion_livres.fxml", "Gestion des Livres"); 
    }

    @FXML void ouvrirUsers(ActionEvent event) { 
        changerScene((Node) event.getSource(), "gestion_users.fxml", "Gestion des Utilisateurs"); 
    }

    @FXML void ouvrirEmprunts(ActionEvent event) { 
        changerScene((Node) event.getSource(), "gestion_emprunts.fxml", "Gestion des Emprunts"); 
    }

    @FXML void ouvrirReservations(ActionEvent event) { 
        changerScene((Node) event.getSource(), "gestion_reservations.fxml", "Gestion des Réservations"); 
    }

    // --- GESTION DES CLICS (Cartes du Dashboard) ---

    @FXML void ouvrirLivresCard(MouseEvent event) { 
        changerScene((Node) event.getSource(), "gestion_livres.fxml", "Gestion des Livres"); 
    }

    @FXML void ouvrirUsersCard(MouseEvent event) { 
        changerScene((Node) event.getSource(), "gestion_users.fxml", "Gestion des Utilisateurs"); 
    }

    @FXML void ouvrirEmpruntsCard(MouseEvent event) { 
        changerScene((Node) event.getSource(), "gestion_emprunts.fxml", "Gestion des Emprunts"); 
    }

    @FXML void ouvrirReservationsCard(MouseEvent event) { 
        changerScene((Node) event.getSource(), "gestion_reservations.fxml", "Gestion des Réservations"); 
    }

    @FXML
    void quitter(ActionEvent event) {
        System.exit(0);
    }
}
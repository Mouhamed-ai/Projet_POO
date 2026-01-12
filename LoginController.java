package controllers;

import dao.AdminDAO;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;
import javafx.scene.Node;

public class LoginController {
    @FXML private TextField txtUser;
    @FXML private PasswordField txtPass;
    @FXML private Label lblMessage;

    private AdminDAO adminDAO = new AdminDAO();

    @FXML
    private void handleLogin(ActionEvent event) {
        // 1. Trace terminal pour voir si le bouton répond
        System.out.println(">>> Tentative de connexion cliquée...");

        String user = txtUser.getText();
        String pass = txtPass.getText();

        if (user.isEmpty() || pass.isEmpty()) {
            lblMessage.setText("Veuillez remplir les champs.");
            return;
        }

        try {
            // 2. Vérification base de données
           // Dans LoginController.java -> handleLogin
if (adminDAO.checkLogin(user, pass)) {
    Parent root = FXMLLoader.load(getClass().getResource("/Views/main_menu.fxml"));
    Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
    
    // On passe de la petite fenêtre de login au grand Dashboard de 1050x680
   Scene scene = new Scene(root, 950, 600); 

    stage.setScene(scene);
    stage.setResizable(true); // TRÈS IMPORTANT : permet d'agrandir la fenêtre après le login
    stage.centerOnScreen();
    stage.show();

    System.out.println(">>> Connexion réussie !");
} else {
                System.out.println(">>> Identifiants incorrects.");
                lblMessage.setText("Identifiants incorrects !");
                
                // Alerte visuelle pour être sûr que le clic est pris en compte
                Alert alert = new Alert(Alert.AlertType.ERROR);
                alert.setTitle("Erreur de connexion");
                alert.setContentText("Utilisateur ou mot de passe invalide.");
                alert.showAndWait();
            }
        } catch (Exception e) {
            // 3. Affichage de l'erreur réelle si ça plante
            System.err.println(">>> ERREUR : " + e.getMessage());
            e.printStackTrace();
            
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Erreur Critique");
            alert.setContentText("Impossible de charger le menu : " + e.getMessage());
            alert.showAndWait();
        }
    }
}
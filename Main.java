import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class Main extends Application {

    @Override
    public void start(Stage primaryStage) {
        try {
            Parent root = FXMLLoader.load(getClass().getResource("/Views/login.fxml"));
            
            // On définit une taille raisonnable pour le login
            Scene scene = new Scene(root, 400, 550); 

            primaryStage.setTitle("UGB-LIB | Connexion");
            primaryStage.setScene(scene);
            primaryStage.setResizable(false); // On bloque le redimensionnement du login
            primaryStage.centerOnScreen();
            primaryStage.show();

        } catch (Exception e) {
            e.printStackTrace();
        }
        primaryStage.setResizable(true); // Autorise à agrandir/réduire après le login
    }

    public static void main(String[] args) {
        launch(args);
    }
}
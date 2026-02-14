package com.tracker;

import com.tracker.service.ApiClient;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.stage.Stage;

/**
 * Classe principale de l'application Tracker de Films et Séries
 * Point d'entrée JavaFX
 */
public class MainApp extends Application {

    private static final String APP_TITLE = "🎬 Tracker de Films et Séries";
    private static final int WINDOW_WIDTH = 1200;
    private static final int WINDOW_HEIGHT = 800;

    @Override
    public void start(Stage primaryStage) {
        try {
            // Vérifier la connexion à la base de données
            System.out.println("===========================================");
            System.out.println("  Demarrage de l'application");
            System.out.println("===========================================");
            
            ApiClient apiClient = ApiClient.getInstance();
            if (!apiClient.testerConnexion()) {
                System.err.println("    ATTENTION: Impossible de se connecter à la base de donnees");
                System.err.println("    Veuillez verifier votre connexion reseau et les identifiants Neon.");
            } else {
                System.out.println("Connexion à la base de donnees reussie");
                System.out.println(apiClient.getPoolStats());
            }
            
            // Charger la vue principale
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/tracker/view/Main.fxml"));
            Parent root = loader.load();
            
            // Configurer la scène
            Scene scene = new Scene(root, WINDOW_WIDTH, WINDOW_HEIGHT);
            
            // Configurer la fenêtre
            primaryStage.setTitle(APP_TITLE);
            primaryStage.setScene(scene);
            primaryStage.setMinWidth(1000);
            primaryStage.setMinHeight(600);
            
            // Ajouter une icône si disponible
            try {
                Image icon = new Image(getClass().getResourceAsStream("/com/tracker/images/icon.png"));
                primaryStage.getIcons().add(icon);
            } catch (Exception e) {
                // Icône optionnelle - ignorer si non disponible
                System.out.println("  Icône de l'application non trouvée (optionnel)");
            }
            
            // Gérer la fermeture de l'application
            primaryStage.setOnCloseRequest(event -> {
                System.out.println("\n===========================================");
                System.out.println("  Fermeture de l'application");
                System.out.println("===========================================");
                apiClient.fermerConnexion();
                System.out.println("Application fermee correctement");
            });
            
            // Afficher la fenêtre
            primaryStage.show();
            
            System.out.println("Interface graphique chargee avec succes");
            System.out.println("===========================================\n");
            
        } catch (Exception e) {
            System.err.println("Erreur critique lors du démarrage:");
            e.printStackTrace();
            
            // Afficher une alerte à l'utilisateur
            javafx.scene.control.Alert alert = new javafx.scene.control.Alert(
                javafx.scene.control.Alert.AlertType.ERROR
            );
            alert.setTitle("Erreur de demarrage");
            alert.setHeaderText("Impossible de demarrer l'application");
            alert.setContentText("Erreur: " + e.getMessage() + "\n\nVeuillez consulter la console pour plus de détails.");
            alert.showAndWait();
            
            System.exit(1);
        }
    }

    @Override
    public void stop() {
        // Nettoyage lors de la fermeture
        ApiClient.getInstance().fermerConnexion();
    }

    /**
     * Point d'entrée de l'application
     */
    public static void main(String[] args) {
        System.out.println("\n  TRACKER DE FILMS ET SERIES - v1.0    ");
        System.out.println("  Application JavaFX + PostgreSQL      \n");
        
        launch(args);
    }
}

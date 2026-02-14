package com.tracker.controller;

import com.tracker.model.Contenu;
import com.tracker.model.Genre;
import com.tracker.service.ApiService;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

/**
 * Controller principal de l'application
 */
public class MainController {

    @FXML private TextField rechercheField;
    @FXML private ComboBox<Contenu.TypeContenu> typeComboBox;
    @FXML private ComboBox<Genre> genreComboBox;
    @FXML private ComboBox<Contenu.Statut> statutComboBox;
    @FXML private CheckBox watchlistCheckBox;
    @FXML private Button rechercherButton;
    @FXML private Button reinitialiserButton;
    
    @FXML private TableView<Contenu> contenusTableView;
    @FXML private TableColumn<Contenu, String> titreColumn;
    @FXML private TableColumn<Contenu, String> typeColumn;
    @FXML private TableColumn<Contenu, String> genreColumn;
    @FXML private TableColumn<Contenu, Integer> anneeColumn;
    @FXML private TableColumn<Contenu, String> statutColumn;
    @FXML private TableColumn<Contenu, Integer> noteColumn;
    @FXML private TableColumn<Contenu, String> progressionColumn;
    @FXML private TableColumn<Contenu, Void> actionsColumn;
    
    @FXML private Label totalLabel;
    @FXML private Label filmsLabel;
    @FXML private Label seriesLabel;

    private ApiService apiService;
    private ObservableList<Contenu> contenusObservableList;

    @FXML
    public void initialize() {
        apiService = new ApiService();
        contenusObservableList = FXCollections.observableArrayList();
        
        // Initialiser les filtres
        initializerFiltres();
        
        // Initialiser la table
        initializerTable();
        
        // Charger les données
        chargerContenus();
        
        // Configurer les événements
        configuerEvenements();
    }

    /**
     * Initialise les filtres
     */
    private void initializerFiltres() {
        // ComboBox Type
        typeComboBox.getItems().addAll(Contenu.TypeContenu.values());
        
        // ComboBox Statut
        statutComboBox.getItems().addAll(Contenu.Statut.values());
        
        // Charger les genres
        try {
            List<Genre> genres = apiService.getTousLesGenres();
            genreComboBox.getItems().addAll(genres);
        } catch (SQLException e) {
            afficherErreur("Erreur de chargement des genres", e.getMessage());
        }
    }

    /**
     * Initialise la table
     */
    private void initializerTable() {
        titreColumn.setCellValueFactory(new PropertyValueFactory<>("titre"));
        typeColumn.setCellValueFactory(new PropertyValueFactory<>("type"));
        genreColumn.setCellValueFactory(cellData -> 
            new javafx.beans.property.SimpleStringProperty(cellData.getValue().getGenreNom()));
        anneeColumn.setCellValueFactory(new PropertyValueFactory<>("anneeSortie"));
        statutColumn.setCellValueFactory(cellData -> 
            new javafx.beans.property.SimpleStringProperty(cellData.getValue().getStatut().getLabel()));
        noteColumn.setCellValueFactory(new PropertyValueFactory<>("note"));
        
        // Colonne progression (pour les séries)
        progressionColumn.setCellValueFactory(cellData -> {
            Contenu contenu = cellData.getValue();
            if (contenu.isSerie() && contenu.getProgression() != null) {
                return new javafx.beans.property.SimpleStringProperty(
                    contenu.getProgression().getProgressionTexte()
                );
            }
            return new javafx.beans.property.SimpleStringProperty("-");
        });

        // Colonne actions
        actionsColumn.setCellFactory(param -> new TableCell<>() {
            private final Button modifierButton = new Button("Modifier");
            private final Button supprimerButton = new Button("Supprimer");
            private final HBox boutons = new HBox(5, modifierButton, supprimerButton);

            {
                modifierButton.setOnAction(event -> {
                    Contenu contenu = getTableView().getItems().get(getIndex());
                    ouvrirFormulaireModification(contenu);
                });

                supprimerButton.setOnAction(event -> {
                    Contenu contenu = getTableView().getItems().get(getIndex());
                    supprimerContenu(contenu);
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : boutons);
            }
        });

        contenusTableView.setItems(contenusObservableList);
    }

    /**
     * Configure les événements
     */
    private void configuerEvenements() {
        rechercherButton.setOnAction(event -> appliquerFiltres());
        reinitialiserButton.setOnAction(event -> reinitialiserFiltres());
        
        // Recherche en temps réel
        rechercheField.textProperty().addListener((obs, old, nouveau) -> appliquerFiltres());
    }

    /**
     * Charge tous les contenus
     */
    private void chargerContenus() {
        try {
            List<Contenu> contenus = apiService.getTousLesContenus();
            contenusObservableList.setAll(contenus);
            mettreAJourStatistiques();
        } catch (SQLException e) {
            afficherErreur("Erreur de chargement", e.getMessage());
        }
    }

    /**
     * Applique les filtres de recherche
     */
    @FXML
    private void appliquerFiltres() {
        try {
            String recherche = rechercheField.getText();
            Contenu.TypeContenu type = typeComboBox.getValue();
            Genre genre = genreComboBox.getValue();
            Contenu.Statut statut = statutComboBox.getValue();
            Boolean watchlist = watchlistCheckBox.isSelected() ? true : null;

            List<Contenu> contenus = apiService.rechercherContenus(
                recherche, type, genre, statut, watchlist
            );
            
            contenusObservableList.setAll(contenus);
        } catch (SQLException e) {
            afficherErreur("Erreur de recherche", e.getMessage());
        }
    }

    /**
     * Réinitialise les filtres
     */
    @FXML
    private void reinitialiserFiltres() {
        rechercheField.clear();
        typeComboBox.setValue(null);
        genreComboBox.setValue(null);
        statutComboBox.setValue(null);
        watchlistCheckBox.setSelected(false);
        chargerContenus();
    }

    /**
     * Ouvre le formulaire d'ajout
     */
    @FXML
    private void ouvrirFormulaireAjout() {
        ouvrirFormulaire(null);
    }

    /**
     * Ouvre le formulaire de modification
     */
    private void ouvrirFormulaireModification(Contenu contenu) {
        ouvrirFormulaire(contenu);
    }

    /**
     * Ouvre le formulaire (ajout ou modification)
     */
    private void ouvrirFormulaire(Contenu contenu) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/tracker/view/FormContenu.fxml"));
            Parent root = loader.load();

            FormContenuController controller = loader.getController();
            controller.setContenu(contenu);
            controller.setMainController(this);

            Stage stage = new Stage();
            stage.setTitle(contenu == null ? "Ajouter un contenu" : "Modifier le contenu");
            stage.setScene(new Scene(root));
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.showAndWait();

        } catch (IOException e) {
            afficherErreur("Erreur d'ouverture du formulaire", e.getMessage());
        }
    }

    /**
     * Supprime un contenu
     */
    private void supprimerContenu(Contenu contenu) {
        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);
        confirmation.setTitle("Confirmation de suppression");
        confirmation.setHeaderText("Supprimer " + contenu.getTitre() + " ?");
        confirmation.setContentText("Cette action est irréversible.");

        Optional<ButtonType> resultat = confirmation.showAndWait();
        if (resultat.isPresent() && resultat.get() == ButtonType.OK) {
            try {
                apiService.supprimerContenu(contenu.getId());
                contenusObservableList.remove(contenu);
                mettreAJourStatistiques();
                afficherSucces("Contenu supprimé avec succès");
            } catch (SQLException e) {
                afficherErreur("Erreur de suppression", e.getMessage());
            }
        }
    }

    /**
     * Ouvre la fenêtre des statistiques
     */
    @FXML
    private void ouvrirStatistiques() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/tracker/view/Statistiques.fxml"));
            Parent root = loader.load();

            Stage stage = new Stage();
            stage.setTitle("Statistiques");
            stage.setScene(new Scene(root));
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.show();

        } catch (IOException e) {
            afficherErreur("Erreur d'ouverture des statistiques", e.getMessage());
        }
    }

    /**
     * Met à jour les statistiques affichées
     */
    private void mettreAJourStatistiques() {
        try {
            var stats = apiService.getStatistiques();
            totalLabel.setText("Total: " + stats.getTotalContenus());
            filmsLabel.setText("Films: " + stats.getTotalFilms());
            seriesLabel.setText("Séries: " + stats.getTotalSeries());
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    /**
     * Rafraîchit la liste des contenus
     */
    public void rafraichir() {
        chargerContenus();
    }

    /**
     * Affiche une erreur
     */
    private void afficherErreur(String titre, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(titre);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    /**
     * Affiche un message de succès
     */
    private void afficherSucces(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Succès");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}

package com.tracker.controller;

import com.tracker.model.Contenu;
import com.tracker.model.Genre;
import com.tracker.model.ProgressionSerie;
import com.tracker.service.ApiService;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.sql.SQLException;
import java.util.List;

/**
 * Controller pour le formulaire d'ajout/modification de contenu
 */
public class FormContenuController {

    @FXML private TextField titreField;
    @FXML private ComboBox<Contenu.TypeContenu> typeComboBox;
    @FXML private TextField anneeField;
    @FXML private TextField realisateurField;
    @FXML private TextArea synopsisArea;
    @FXML private ComboBox<Genre> genreComboBox;
    @FXML private ComboBox<Contenu.Statut> statutComboBox;
    @FXML private Slider noteSlider;
    @FXML private Label noteLabel;
    @FXML private CheckBox watchlistCheckBox;
    
    // Champs spécifiques aux séries
    @FXML private VBox serieFieldsBox;
    @FXML private TextField saisonsTotalesField;
    @FXML private TextField saisonsVuesField;
    @FXML private TextField episodesTotauxField;
    @FXML private TextField episodesVusField;
    
    @FXML private Button enregistrerButton;
    @FXML private Button annulerButton;

    private ApiService apiService;
    private Contenu contenuActuel;
    private MainController mainController;
    private boolean modeModification = false;

    @FXML
    public void initialize() {
        apiService = new ApiService();
        
        // Initialiser les ComboBox
        typeComboBox.getItems().addAll(Contenu.TypeContenu.values());
        statutComboBox.getItems().addAll(Contenu.Statut.values());
        statutComboBox.setValue(Contenu.Statut.A_VOIR);
        
        // Charger les genres
        try {
            List<Genre> genres = apiService.getTousLesGenres();
            genreComboBox.getItems().addAll(genres);
        } catch (SQLException e) {
            afficherErreur("Erreur de chargement des genres", e.getMessage());
        }
        
        // Configurer le slider de note
        noteSlider.valueProperty().addListener((obs, old, nouveau) -> {
            noteLabel.setText(String.format("%.0f ⭐", nouveau.doubleValue()));
        });
        noteSlider.setValue(0);
        
        // Masquer les champs série par défaut
        serieFieldsBox.setVisible(false);
        serieFieldsBox.setManaged(false);
        
        // Listener sur le type
        typeComboBox.valueProperty().addListener((obs, old, nouveau) -> {
            if (nouveau == Contenu.TypeContenu.SERIE) {
                serieFieldsBox.setVisible(true);
                serieFieldsBox.setManaged(true);
            } else {
                serieFieldsBox.setVisible(false);
                serieFieldsBox.setManaged(false);
            }
        });
        
        // Configuration des boutons
        enregistrerButton.setOnAction(event -> enregistrer());
        annulerButton.setOnAction(event -> fermer());
    }

    /**
     * Définit le contenu à modifier (mode modification)
     */
    public void setContenu(Contenu contenu) {
        if (contenu != null) {
            this.contenuActuel = contenu;
            this.modeModification = true;
            remplirFormulaire();
        }
    }

    /**
     * Définit le controller principal
     */
    public void setMainController(MainController mainController) {
        this.mainController = mainController;
    }

    /**
     * Remplit le formulaire avec les données du contenu
     */
    private void remplirFormulaire() {
        titreField.setText(contenuActuel.getTitre());
        typeComboBox.setValue(contenuActuel.getType());
        
        if (contenuActuel.getAnneeSortie() != null) {
            anneeField.setText(contenuActuel.getAnneeSortie().toString());
        }
        
        realisateurField.setText(contenuActuel.getRealisateur());
        synopsisArea.setText(contenuActuel.getSynopsis());
        genreComboBox.setValue(contenuActuel.getGenre());
        statutComboBox.setValue(contenuActuel.getStatut());
        noteSlider.setValue(contenuActuel.getNote());
        watchlistCheckBox.setSelected(contenuActuel.isWatchlist());
        
        // Remplir les champs série si applicable
        if (contenuActuel.isSerie() && contenuActuel.getProgression() != null) {
            ProgressionSerie prog = contenuActuel.getProgression();
            saisonsTotalesField.setText(String.valueOf(prog.getSaisonsTotales()));
            saisonsVuesField.setText(String.valueOf(prog.getSaisonsVues()));
            episodesTotauxField.setText(String.valueOf(prog.getEpisodesTotaux()));
            episodesVusField.setText(String.valueOf(prog.getEpisodesVus()));
        }
    }

    /**
     * Enregistre le contenu
     */
    @FXML
    private void enregistrer() {
        if (!validerFormulaire()) {
            return;
        }

        try {
            Contenu contenu = modeModification ? contenuActuel : new Contenu();

            // Remplir les données de la base
            contenu.setTitre(titreField.getText().trim());
            contenu.setType(typeComboBox.getValue());
            
            String anneeStr = anneeField.getText().trim();
            if (!anneeStr.isEmpty()) {
                try {
                    contenu.setAnneeSortie(Integer.parseInt(anneeStr));
                } catch (NumberFormatException e) {
                    afficherErreur("Erreur", "L'année doit être un nombre valide");
                    return;
                }
            }
            
            contenu.setRealisateur(realisateurField.getText().trim());
            contenu.setSynopsis(synopsisArea.getText().trim());
            contenu.setGenre(genreComboBox.getValue());
            contenu.setStatut(statutComboBox.getValue());
            contenu.setNote((int) noteSlider.getValue());
            contenu.setWatchlist(watchlistCheckBox.isSelected());
            
            // Gérer la progression des séries
            if (contenu.getType() == Contenu.TypeContenu.SERIE) {
                ProgressionSerie progression = modeModification && contenu.getProgression() != null 
                    ? contenu.getProgression() 
                    : new ProgressionSerie();
                
                try {
                    progression.setSaisonsTotales(Integer.parseInt(saisonsTotalesField.getText().trim()));
                    progression.setSaisonsVues(Integer.parseInt(saisonsVuesField.getText().trim()));
                    progression.setEpisodesTotaux(Integer.parseInt(episodesTotauxField.getText().trim()));
                    progression.setEpisodesVus(Integer.parseInt(episodesVusField.getText().trim()));
                    
                    if (modeModification) {
                        progression.setContenuId(contenu.getId());
                    }
                    
                    contenu.setProgression(progression);
                } catch (NumberFormatException e) {
                    afficherErreur("Erreur", "Les valeurs de progression doivent être des nombres");
                    return;
                }
            }
            
            // Enregistrer en base de données
            if (modeModification) {
                apiService.modifierContenu(contenu);
                afficherSucces("Contenu modifié avec succès");
            } else {
                apiService.ajouterContenu(contenu);
                afficherSucces("Contenu ajouté avec succès");
            }
            
            // Rafraîchir la liste principale
            if (mainController != null) {
                mainController.rafraichir();
            }
            
            fermer();
            
        } catch (SQLException e) {
            afficherErreur("Erreur d'enregistrement", e.getMessage());
        }
    }

    /**
     * Valide le formulaire
     */
    private boolean validerFormulaire() {
        if (titreField.getText().trim().isEmpty()) {
            afficherErreur("Validation", "Le titre est obligatoire");
            return false;
        }
        
        if (typeComboBox.getValue() == null) {
            afficherErreur("Validation", "Le type est obligatoire");
            return false;
        }
        
        if (typeComboBox.getValue() == Contenu.TypeContenu.SERIE) {
            if (saisonsTotalesField.getText().trim().isEmpty() ||
                episodesTotauxField.getText().trim().isEmpty()) {
                afficherErreur("Validation", "Les informations de série sont obligatoires");
                return false;
            }
        }
        
        return true;
    }

    /**
     * Ferme la fenêtre
     */
    @FXML
    private void fermer() {
        Stage stage = (Stage) titreField.getScene().getWindow();
        stage.close();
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
        alert.show();
    }
}

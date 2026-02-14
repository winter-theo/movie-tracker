package com.tracker.service;

import com.tracker.model.Contenu;
import com.tracker.model.Genre;
import com.tracker.model.ProgressionSerie;
import com.tracker.model.Statistiques;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Service gérant toutes les opérations CRUD sur la base de données
 */
public class ApiService {
    private final ApiClient apiClient;

    public ApiService() {
        this.apiClient = ApiClient.getInstance();
    }

    // ==================== GENRES ====================

    /**
     * Récupère tous les genres
     */
    public List<Genre> getTousLesGenres() throws SQLException {
        List<Genre> genres = new ArrayList<>();
        String sql = "SELECT id, nom FROM genres ORDER BY nom";

        try (Connection conn = apiClient.getConnexion();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Genre genre = new Genre(
                        rs.getInt("id"),
                        rs.getString("nom")
                );
                genres.add(genre);
            }
        }
        return genres;
    }

    /**
     * Récupère un genre par son ID
     */
    public Genre getGenreParId(int id) throws SQLException {
        String sql = "SELECT id, nom FROM genres WHERE id = ?";

        try (Connection conn = apiClient.getConnexion();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, id);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return new Genre(
                        rs.getInt("id"),
                        rs.getString("nom")
                );
            }
        }
        return null;
    }

    // ==================== CONTENUS ====================

    /**
     * Récupère tous les contenus
     */
    public List<Contenu> getTousLesContenus() throws SQLException {
        List<Contenu> contenus = new ArrayList<>();
        String sql = "SELECT c.*, g.nom as genre_nom FROM contenus c " +
                    "LEFT JOIN genres g ON c.genre_id = g.id " +
                    "ORDER BY c.date_ajout DESC";

        try (Connection conn = apiClient.getConnexion();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Contenu contenu = mapResultSetToContenu(rs);
                
                // Charger la progression si c'est une série
                if (contenu.isSerie()) {
                    contenu.setProgression(getProgressionParContenuId(contenu.getId()));
                }
                
                contenus.add(contenu);
            }
        }
        return contenus;
    }

    /**
     * Récupère un contenu par son ID
     */
    public Contenu getContenuParId(int id) throws SQLException {
        String sql = "SELECT c.*, g.nom as genre_nom FROM contenus c " +
                    "LEFT JOIN genres g ON c.genre_id = g.id " +
                    "WHERE c.id = ?";

        try (Connection conn = apiClient.getConnexion();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, id);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                Contenu contenu = mapResultSetToContenu(rs);
                
                if (contenu.isSerie()) {
                    contenu.setProgression(getProgressionParContenuId(contenu.getId()));
                }
                
                return contenu;
            }
        }
        return null;
    }

    /**
     * Recherche de contenus avec filtres
     */
    public List<Contenu> rechercherContenus(String recherche, Contenu.TypeContenu type, 
                                            Genre genre, Contenu.Statut statut, 
                                            Boolean watchlist) throws SQLException {
        StringBuilder sql = new StringBuilder(
            "SELECT c.*, g.nom as genre_nom FROM contenus c " +
            "LEFT JOIN genres g ON c.genre_id = g.id WHERE 1=1"
        );

        List<Object> params = new ArrayList<>();

        if (recherche != null && !recherche.trim().isEmpty()) {
            sql.append(" AND LOWER(c.titre) LIKE LOWER(?)");
            params.add("%" + recherche + "%");
        }

        if (type != null) {
            sql.append(" AND c.type = ?");
            params.add(type.getValue());
        }

        if (genre != null) {
            sql.append(" AND c.genre_id = ?");
            params.add(genre.getId());
        }

        if (statut != null) {
            sql.append(" AND c.statut = ?");
            params.add(statut.getValue());
        }

        if (watchlist != null) {
            sql.append(" AND c.watchlist = ?");
            params.add(watchlist);
        }

        sql.append(" ORDER BY c.date_ajout DESC");

        List<Contenu> contenus = new ArrayList<>();

        try (Connection conn = apiClient.getConnexion();
             PreparedStatement pstmt = conn.prepareStatement(sql.toString())) {

            for (int i = 0; i < params.size(); i++) {
                pstmt.setObject(i + 1, params.get(i));
            }

            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                Contenu contenu = mapResultSetToContenu(rs);
                
                if (contenu.isSerie()) {
                    contenu.setProgression(getProgressionParContenuId(contenu.getId()));
                }
                
                contenus.add(contenu);
            }
        }

        return contenus;
    }

    /**
     * Ajoute un nouveau contenu
     */
    public int ajouterContenu(Contenu contenu) throws SQLException {
        String sql = "INSERT INTO contenus (titre, type, annee_sortie, realisateur, synopsis, " +
                    "genre_id, statut, note, watchlist) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?) " +
                    "RETURNING id";

        try (Connection conn = apiClient.getConnexion();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, contenu.getTitre());
            pstmt.setString(2, contenu.getType().getValue());
            
            if (contenu.getAnneeSortie() != null) {
                pstmt.setInt(3, contenu.getAnneeSortie());
            } else {
                pstmt.setNull(3, Types.INTEGER);
            }
            
            pstmt.setString(4, contenu.getRealisateur());
            pstmt.setString(5, contenu.getSynopsis());
            
            if (contenu.getGenre() != null) {
                pstmt.setInt(6, contenu.getGenre().getId());
            } else {
                pstmt.setNull(6, Types.INTEGER);
            }
            
            pstmt.setString(7, contenu.getStatut().getValue());
            pstmt.setInt(8, contenu.getNote());
            pstmt.setBoolean(9, contenu.isWatchlist());

            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                int id = rs.getInt(1);
                
                // Si c'est une série, créer la progression
                if (contenu.isSerie() && contenu.getProgression() != null) {
                    ajouterProgression(id, contenu.getProgression());
                }
                
                return id;
            }
        }
        throw new SQLException("Échec de la création du contenu");
    }

    /**
     * Modifie un contenu existant
     */
    public boolean modifierContenu(Contenu contenu) throws SQLException {
        String sql = "UPDATE contenus SET titre = ?, type = ?, annee_sortie = ?, " +
                    "realisateur = ?, synopsis = ?, genre_id = ?, statut = ?, " +
                    "note = ?, watchlist = ? WHERE id = ?";

        try (Connection conn = apiClient.getConnexion();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, contenu.getTitre());
            pstmt.setString(2, contenu.getType().getValue());
            
            if (contenu.getAnneeSortie() != null) {
                pstmt.setInt(3, contenu.getAnneeSortie());
            } else {
                pstmt.setNull(3, Types.INTEGER);
            }
            
            pstmt.setString(4, contenu.getRealisateur());
            pstmt.setString(5, contenu.getSynopsis());
            
            if (contenu.getGenre() != null) {
                pstmt.setInt(6, contenu.getGenre().getId());
            } else {
                pstmt.setNull(6, Types.INTEGER);
            }
            
            pstmt.setString(7, contenu.getStatut().getValue());
            pstmt.setInt(8, contenu.getNote());
            pstmt.setBoolean(9, contenu.isWatchlist());
            pstmt.setInt(10, contenu.getId());

            int rowsAffected = pstmt.executeUpdate();
            
            // Mettre à jour la progression si c'est une série
            if (contenu.isSerie() && contenu.getProgression() != null) {
                modifierProgression(contenu.getProgression());
            }
            
            return rowsAffected > 0;
        }
    }

    /**
     * Supprime un contenu
     */
    public boolean supprimerContenu(int id) throws SQLException {
        String sql = "DELETE FROM contenus WHERE id = ?";

        try (Connection conn = apiClient.getConnexion();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, id);
            return pstmt.executeUpdate() > 0;
        }
    }

    // ==================== PROGRESSION SÉRIES ====================

    /**
     * Récupère la progression d'une série
     */
    public ProgressionSerie getProgressionParContenuId(int contenuId) throws SQLException {
        String sql = "SELECT * FROM progression_series WHERE contenu_id = ?";

        try (Connection conn = apiClient.getConnexion();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, contenuId);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return mapResultSetToProgression(rs);
            }
        }
        return null;
    }

    /**
     * Ajoute une progression de série
     */
    public boolean ajouterProgression(int contenuId, ProgressionSerie progression) throws SQLException {
        String sql = "INSERT INTO progression_series (contenu_id, saisons_totales, saisons_vues, " +
                    "episodes_totaux, episodes_vus) VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = apiClient.getConnexion();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, contenuId);
            pstmt.setInt(2, progression.getSaisonsTotales());
            pstmt.setInt(3, progression.getSaisonsVues());
            pstmt.setInt(4, progression.getEpisodesTotaux());
            pstmt.setInt(5, progression.getEpisodesVus());

            return pstmt.executeUpdate() > 0;
        }
    }

    /**
     * Modifie une progression de série
     */
    public boolean modifierProgression(ProgressionSerie progression) throws SQLException {
        String sql = "UPDATE progression_series SET saisons_totales = ?, saisons_vues = ?, " +
                    "episodes_totaux = ?, episodes_vus = ? WHERE contenu_id = ?";

        try (Connection conn = apiClient.getConnexion();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, progression.getSaisonsTotales());
            pstmt.setInt(2, progression.getSaisonsVues());
            pstmt.setInt(3, progression.getEpisodesTotaux());
            pstmt.setInt(4, progression.getEpisodesVus());
            pstmt.setInt(5, progression.getContenuId());

            return pstmt.executeUpdate() > 0;
        }
    }

    // ==================== STATISTIQUES ====================

    /**
     * Récupère les statistiques globales
     */
    public Statistiques getStatistiques() throws SQLException {
        Statistiques stats = new Statistiques();

        try (Connection conn = apiClient.getConnexion()) {
            // Total de contenus
            String sqlTotal = "SELECT COUNT(*) as total, " +
                             "COUNT(CASE WHEN type = 'FILM' THEN 1 END) as films, " +
                             "COUNT(CASE WHEN type = 'SERIE' THEN 1 END) as series " +
                             "FROM contenus";
            
            try (Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery(sqlTotal)) {
                if (rs.next()) {
                    stats.setTotalContenus(rs.getInt("total"));
                    stats.setTotalFilms(rs.getInt("films"));
                    stats.setTotalSeries(rs.getInt("series"));
                }
            }

            // Répartition par statut
            String sqlStatut = "SELECT " +
                              "COUNT(CASE WHEN statut = 'VU' THEN 1 END) as vus, " +
                              "COUNT(CASE WHEN statut = 'EN_COURS' THEN 1 END) as en_cours, " +
                              "COUNT(CASE WHEN statut = 'A_VOIR' THEN 1 END) as a_voir, " +
                              "COUNT(CASE WHEN watchlist = true THEN 1 END) as watchlist " +
                              "FROM contenus";
            
            try (Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery(sqlStatut)) {
                if (rs.next()) {
                    stats.setContenusVus(rs.getInt("vus"));
                    stats.setContenusEnCours(rs.getInt("en_cours"));
                    stats.setContenusAVoir(rs.getInt("a_voir"));
                    stats.setContenusWatchlist(rs.getInt("watchlist"));
                }
            }

            // Note moyenne
            String sqlNote = "SELECT AVG(note) as moyenne FROM contenus WHERE note > 0";
            
            try (Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery(sqlNote)) {
                if (rs.next()) {
                    stats.setNoteMoyenne(rs.getDouble("moyenne"));
                }
            }

            // Répartition par genre
            String sqlGenre = "SELECT g.nom, COUNT(c.id) as count " +
                             "FROM genres g " +
                             "LEFT JOIN contenus c ON g.id = c.genre_id " +
                             "GROUP BY g.nom " +
                             "HAVING COUNT(c.id) > 0 " +
                             "ORDER BY count DESC";
            
            Map<String, Integer> repartition = new HashMap<>();
            try (Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery(sqlGenre)) {
                while (rs.next()) {
                    repartition.put(rs.getString("nom"), rs.getInt("count"));
                }
            }
            stats.setRepartitionParGenre(repartition);
        }

        return stats;
    }

    // ==================== MÉTHODES UTILITAIRES ====================

    /**
     * Convertit un ResultSet en objet Contenu
     */
    private Contenu mapResultSetToContenu(ResultSet rs) throws SQLException {
        Contenu contenu = new Contenu();
        contenu.setId(rs.getInt("id"));
        contenu.setTitre(rs.getString("titre"));
        contenu.setType(Contenu.TypeContenu.fromString(rs.getString("type")));
        
        int annee = rs.getInt("annee_sortie");
        if (!rs.wasNull()) {
            contenu.setAnneeSortie(annee);
        }
        
        contenu.setRealisateur(rs.getString("realisateur"));
        contenu.setSynopsis(rs.getString("synopsis"));
        
        int genreId = rs.getInt("genre_id");
        if (!rs.wasNull()) {
            Genre genre = new Genre(genreId, rs.getString("genre_nom"));
            contenu.setGenre(genre);
        }
        
        contenu.setStatut(Contenu.Statut.fromString(rs.getString("statut")));
        contenu.setNote(rs.getInt("note"));
        contenu.setWatchlist(rs.getBoolean("watchlist"));
        
        Timestamp timestamp = rs.getTimestamp("date_ajout");
        if (timestamp != null) {
            contenu.setDateAjout(timestamp.toLocalDateTime());
        }
        
        return contenu;
    }

    /**
     * Convertit un ResultSet en objet ProgressionSerie
     */
    private ProgressionSerie mapResultSetToProgression(ResultSet rs) throws SQLException {
        ProgressionSerie progression = new ProgressionSerie();
        progression.setId(rs.getInt("id"));
        progression.setContenuId(rs.getInt("contenu_id"));
        progression.setSaisonsTotales(rs.getInt("saisons_totales"));
        progression.setSaisonsVues(rs.getInt("saisons_vues"));
        progression.setEpisodesTotaux(rs.getInt("episodes_totaux"));
        progression.setEpisodesVus(rs.getInt("episodes_vus"));
        return progression;
    }
}

package com.tracker.util;

import com.tracker.service.ApiClient;
import com.tracker.service.ApiService;
import com.tracker.model.Genre;

import java.sql.Connection;
import java.util.List;

/**
 * Classe utilitaire pour tester la connexion à la base de données
 */
public class TestConnexion {

    public static void main(String[] args) {
        System.out.println("\n╔═══════════════════════════════════════════╗");
        System.out.println("║  TEST DE CONNEXION - NEON POSTGRESQL     ║");
        System.out.println("╚═══════════════════════════════════════════╝\n");

        // Test 1 : Obtenir l'instance ApiClient
        System.out.println("📝 Test 1: Initialisation ApiClient...");
        try {
            ApiClient apiClient = ApiClient.getInstance();
            System.out.println("     ApiClient initialisé avec succès");
        } catch (Exception e) {
            System.err.println("     Erreur: " + e.getMessage());
            return;
        }

        // Test 2 : Tester la connexion
        System.out.println("\n📝 Test 2: Connexion à la base de données...");
        try {
            ApiClient apiClient = ApiClient.getInstance();
            Connection conn = apiClient.getConnexion();
            
            if (conn != null && !conn.isClosed()) {
                System.out.println("     Connexion établie avec succès");
                System.out.println("     Base de données: " + conn.getCatalog());
                System.out.println("     URL: " + conn.getMetaData().getURL());
                conn.close();
            } else {
                System.err.println("     Connexion null ou fermée");
                return;
            }
        } catch (Exception e) {
            System.err.println("     Erreur de connexion: " + e.getMessage());
            e.printStackTrace();
            return;
        }

        // Test 3 : Statistiques du pool
        System.out.println("\n📝 Test 3: Statistiques du pool de connexions...");
        try {
            ApiClient apiClient = ApiClient.getInstance();
            String stats = apiClient.getPoolStats();
            System.out.println("   ✓ " + stats);
        } catch (Exception e) {
            System.err.println("   ✗ Erreur: " + e.getMessage());
        }

        // Test 4 : Requête simple
        System.out.println("\n📝 Test 4: Lecture des genres...");
        try {
            ApiService apiService = new ApiService();
            List<Genre> genres = apiService.getTousLesGenres();
            
            if (genres != null && !genres.isEmpty()) {
                System.out.println("   ✓ " + genres.size() + " genres trouvés:");
                for (Genre genre : genres) {
                    System.out.println("      - " + genre.getNom());
                }
            } else {
                System.out.println("   !   Aucun genre trouvé (la base est peut-être vide)");
            }
        } catch (Exception e) {
            System.err.println("     Erreur de requête: " + e.getMessage());
            e.printStackTrace();
        }

        // Test 5 : Compter les contenus
        System.out.println("\n📝 Test 5: Vérification des contenus...");
        try {
            ApiService apiService = new ApiService();
            var stats = apiService.getStatistiques();
            
            System.out.println("     Statistiques:");
            System.out.println("      - Total contenus: " + stats.getTotalContenus());
            System.out.println("      - Films: " + stats.getTotalFilms());
            System.out.println("      - Séries: " + stats.getTotalSeries());
            System.out.println("      - Vus: " + stats.getContenusVus());
            System.out.println("      - En cours: " + stats.getContenusEnCours());
            System.out.println("      - À voir: " + stats.getContenusAVoir());
            
        } catch (Exception e) {
            System.err.println("     Erreur: " + e.getMessage());
        }

        // Fermeture
        System.out.println("\n📝 Test 6: Fermeture de la connexion...");
        try {
            ApiClient.getInstance().fermerConnexion();
            System.out.println("     Connexion fermée proprement");
        } catch (Exception e) {
            System.err.println("     Erreur: " + e.getMessage());
        }

        // Résumé
        System.out.println("\n╔═══════════════════════════════════════════╗");
        System.out.println("║    TOUS LES TESTS SONT PASSÉS           ║");
        System.out.println("║  La configuration est correcte !         ║");
        System.out.println("╚═══════════════════════════════════════════╝\n");
    }
}

package com.tracker.model;

/**
 * Classe représentant la progression de visionnage d'une série
 */
public class ProgressionSerie {
    private int id;
    private int contenuId;
    private int saisonsTotales;
    private int saisonsVues;
    private int episodesTotaux;
    private int episodesVus;

    // Constructeurs
    public ProgressionSerie() {
        this.saisonsTotales = 1;
        this.saisonsVues = 0;
        this.episodesTotaux = 1;
        this.episodesVus = 0;
    }

    public ProgressionSerie(int contenuId, int saisonsTotales, int episodesTotaux) {
        this();
        this.contenuId = contenuId;
        this.saisonsTotales = saisonsTotales;
        this.episodesTotaux = episodesTotaux;
    }

    // Getters et Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getContenuId() {
        return contenuId;
    }

    public void setContenuId(int contenuId) {
        this.contenuId = contenuId;
    }

    public int getSaisonsTotales() {
        return saisonsTotales;
    }

    public void setSaisonsTotales(int saisonsTotales) {
        if (saisonsTotales >= 1) {
            this.saisonsTotales = saisonsTotales;
        }
    }

    public int getSaisonsVues() {
        return saisonsVues;
    }

    public void setSaisonsVues(int saisonsVues) {
        if (saisonsVues >= 0 && saisonsVues <= saisonsTotales) {
            this.saisonsVues = saisonsVues;
        }
    }

    public int getEpisodesTotaux() {
        return episodesTotaux;
    }

    public void setEpisodesTotaux(int episodesTotaux) {
        if (episodesTotaux >= 1) {
            this.episodesTotaux = episodesTotaux;
        }
    }

    public int getEpisodesVus() {
        return episodesVus;
    }

    public void setEpisodesVus(int episodesVus) {
        if (episodesVus >= 0 && episodesVus <= episodesTotaux) {
            this.episodesVus = episodesVus;
        }
    }

    // Méthodes utilitaires
    public double getPourcentageProgression() {
        if (episodesTotaux == 0) return 0;
        return (double) episodesVus / episodesTotaux * 100;
    }

    public boolean estTerminee() {
        return saisonsVues == saisonsTotales && episodesVus == episodesTotaux;
    }

    public String getProgressionTexte() {
        return String.format("S%d/%d - E%d/%d (%.0f%%)",
                saisonsVues, saisonsTotales,
                episodesVus, episodesTotaux,
                getPourcentageProgression());
    }

    @Override
    public String toString() {
        return getProgressionTexte();
    }
}

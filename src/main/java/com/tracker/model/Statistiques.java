package com.tracker.model;

import java.util.HashMap;
import java.util.Map;

/**
 * Classe représentant les statistiques du tracker
 */
public class Statistiques {
    private int totalContenus;
    private int totalFilms;
    private int totalSeries;
    private int contenusVus;
    private int contenusEnCours;
    private int contenusAVoir;
    private int contenusWatchlist;
    private double noteMoyenne;
    private Map<String, Integer> repartitionParGenre;

    public Statistiques() {
        this.repartitionParGenre = new HashMap<>();
    }

    // Getters et Setters
    public int getTotalContenus() {
        return totalContenus;
    }

    public void setTotalContenus(int totalContenus) {
        this.totalContenus = totalContenus;
    }

    public int getTotalFilms() {
        return totalFilms;
    }

    public void setTotalFilms(int totalFilms) {
        this.totalFilms = totalFilms;
    }

    public int getTotalSeries() {
        return totalSeries;
    }

    public void setTotalSeries(int totalSeries) {
        this.totalSeries = totalSeries;
    }

    public int getContenusVus() {
        return contenusVus;
    }

    public void setContenusVus(int contenusVus) {
        this.contenusVus = contenusVus;
    }

    public int getContenusEnCours() {
        return contenusEnCours;
    }

    public void setContenusEnCours(int contenusEnCours) {
        this.contenusEnCours = contenusEnCours;
    }

    public int getContenusAVoir() {
        return contenusAVoir;
    }

    public void setContenusAVoir(int contenusAVoir) {
        this.contenusAVoir = contenusAVoir;
    }

    public int getContenusWatchlist() {
        return contenusWatchlist;
    }

    public void setContenusWatchlist(int contenusWatchlist) {
        this.contenusWatchlist = contenusWatchlist;
    }

    public double getNoteMoyenne() {
        return noteMoyenne;
    }

    public void setNoteMoyenne(double noteMoyenne) {
        this.noteMoyenne = noteMoyenne;
    }

    public Map<String, Integer> getRepartitionParGenre() {
        return repartitionParGenre;
    }

    public void setRepartitionParGenre(Map<String, Integer> repartitionParGenre) {
        this.repartitionParGenre = repartitionParGenre;
    }

    public void ajouterGenre(String genre, int count) {
        repartitionParGenre.put(genre, count);
    }

    // Méthodes utilitaires
    public double getPourcentageVus() {
        if (totalContenus == 0) return 0;
        return (double) contenusVus / totalContenus * 100;
    }

    public double getPourcentageEnCours() {
        if (totalContenus == 0) return 0;
        return (double) contenusEnCours / totalContenus * 100;
    }

    public double getPourcentageAVoir() {
        if (totalContenus == 0) return 0;
        return (double) contenusAVoir / totalContenus * 100;
    }
}
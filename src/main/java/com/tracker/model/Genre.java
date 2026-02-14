package com.tracker.model;

/**
 * Classe représentant un genre de film ou série
 */
public class Genre {
    private int id;
    private String nom;

    // Constructeurs
    public Genre() {
    }

    public Genre(int id, String nom) {
        this.id = id;
        this.nom = nom;
    }

    public Genre(String nom) {
        this.nom = nom;
    }

    // Getters et Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    @Override
    public String toString() {
        return nom;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Genre genre = (Genre) obj;
        return id == genre.id;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(id);
    }
}

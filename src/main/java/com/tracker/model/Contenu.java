package com.tracker.model;

import java.time.LocalDateTime;

/**
 * Classe représentant un contenu film et série
 */
public class Contenu {
    private int id;
    private String titre;
    private TypeContenu type;
    private Integer anneeSortie;
    private String realisateur;
    private String synopsis;
    private Genre genre;
    private Statut statut;
    private int note;
    private boolean watchlist;
    private LocalDateTime dateAjout;
    private ProgressionSerie progression; // Uniquement pour les séries

    // Énumérations
    public enum TypeContenu {
        FILM("FILM"),
        SERIE("SERIE");

        private final String value;

        TypeContenu(String value) {
            this.value = value;
        }

        public String getValue() {
            return value;
        }

        public static TypeContenu fromString(String value) {
            for (TypeContenu type : TypeContenu.values()) {
                if (type.value.equalsIgnoreCase(value)) {
                    return type;
                }
            }
            return null;
        }

        @Override
        public String toString() {
            return value;
        }
    }

    public enum Statut {
        A_VOIR("À voir"),
        EN_COURS("En cours"),
        VU("Vu");

        private final String label;

        Statut(String label) {
            this.label = label;
        }

        public String getLabel() {
            return label;
        }

        public String getValue() {
            return this.name();
        }

        public static Statut fromString(String value) {
            for (Statut statut : Statut.values()) {
                if (statut.name().equalsIgnoreCase(value)) {
                    return statut;
                }
            }
            return A_VOIR;
        }

        @Override
        public String toString() {
            return label;
        }
    }

    // Constructeurs
    public Contenu() {
        this.statut = Statut.A_VOIR;
        this.note = 0;
        this.watchlist = false;
        this.dateAjout = LocalDateTime.now();
    }

    public Contenu(String titre, TypeContenu type) {
        this();
        this.titre = titre;
        this.type = type;
    }

    // Getters et Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getTitre() {
        return titre;
    }

    public void setTitre(String titre) {
        this.titre = titre;
    }

    public TypeContenu getType() {
        return type;
    }

    public void setType(TypeContenu type) {
        this.type = type;
    }

    public Integer getAnneeSortie() {
        return anneeSortie;
    }

    public void setAnneeSortie(Integer anneeSortie) {
        this.anneeSortie = anneeSortie;
    }

    public String getRealisateur() {
        return realisateur;
    }

    public void setRealisateur(String realisateur) {
        this.realisateur = realisateur;
    }

    public String getSynopsis() {
        return synopsis;
    }

    public void setSynopsis(String synopsis) {
        this.synopsis = synopsis;
    }

    public Genre getGenre() {
        return genre;
    }

    public void setGenre(Genre genre) {
        this.genre = genre;
    }

    public Statut getStatut() {
        return statut;
    }

    public void setStatut(Statut statut) {
        this.statut = statut;
    }

    public int getNote() {
        return note;
    }

    public void setNote(int note) {
        if (note >= 0 && note <= 5) {
            this.note = note;
        }
    }

    public boolean isWatchlist() {
        return watchlist;
    }

    public void setWatchlist(boolean watchlist) {
        this.watchlist = watchlist;
    }

    public LocalDateTime getDateAjout() {
        return dateAjout;
    }

    public void setDateAjout(LocalDateTime dateAjout) {
        this.dateAjout = dateAjout;
    }

    public ProgressionSerie getProgression() {
        return progression;
    }

    public void setProgression(ProgressionSerie progression) {
        this.progression = progression;
    }

    // Méthodes utilitaires
    public boolean isSerie() {
        return type == TypeContenu.SERIE;
    }

    public boolean isFilm() {
        return type == TypeContenu.FILM;
    }

    public String getGenreNom() {
        return genre != null ? genre.getNom() : "Non défini";
    }

    public String getAnneeSortieStr() {
        return anneeSortie != null ? anneeSortie.toString() : "N/A";
    }

    @Override
    public String toString() {
        return titre + " (" + type + ", " + getAnneeSortieStr() + ")";
    }
}

-- Script d'initialisation de la base de données Neon PostgreSQL
-- Tracker de Films et Séries TV

-- Supprimer les tables existantes si elles existent
DROP TABLE IF EXISTS progression_series CASCADE;
DROP TABLE IF EXISTS contenus CASCADE;
DROP TABLE IF EXISTS genres CASCADE;

-- Table genres
CREATE TABLE genres (
    id SERIAL PRIMARY KEY,
    nom VARCHAR(50) NOT NULL UNIQUE
);

-- Table contenus
CREATE TABLE contenus (
    id SERIAL PRIMARY KEY,
    titre VARCHAR(150) NOT NULL,
    type VARCHAR(10) NOT NULL CHECK (type IN ('FILM', 'SERIE')),
    annee_sortie INTEGER,
    realisateur VARCHAR(100),
    synopsis TEXT,
    genre_id INTEGER REFERENCES genres(id),
    statut VARCHAR(20) DEFAULT 'A_VOIR' CHECK (statut IN ('A_VOIR', 'EN_COURS', 'VU')),
    note INTEGER DEFAULT 0 CHECK (note >= 0 AND note <= 5),
    watchlist BOOLEAN DEFAULT FALSE,
    date_ajout TIMESTAMP DEFAULT NOW()
);

-- Table progression_series
CREATE TABLE progression_series (
    id SERIAL PRIMARY KEY,
    contenu_id INTEGER REFERENCES contenus(id) ON DELETE CASCADE,
    saisons_totales INTEGER DEFAULT 1 CHECK (saisons_totales >= 1),
    saisons_vues INTEGER DEFAULT 0 CHECK (saisons_vues >= 0),
    episodes_totaux INTEGER DEFAULT 1 CHECK (episodes_totaux >= 1),
    episodes_vus INTEGER DEFAULT 0 CHECK (episodes_vus >= 0),
    UNIQUE(contenu_id)
);

-- Insertion des genres par défaut
INSERT INTO genres (nom) VALUES 
    ('Action'),
    ('Comédie'),
    ('Drame'),
    ('Science-Fiction'),
    ('Horreur'),
    ('Thriller'),
    ('Romance'),
    ('Documentaire'),
    ('Animation'),
    ('Fantastique'),
    ('Aventure'),
    ('Crime');

-- Données de test
INSERT INTO contenus (titre, type, annee_sortie, realisateur, synopsis, genre_id, statut, note, watchlist) VALUES
    ('Inception', 'FILM', 2010, 'Christopher Nolan', 'Un voleur qui s''infiltre dans les rêves des gens pour voler leurs secrets.', 4, 'VU', 5, false),
    ('Breaking Bad', 'SERIE', 2008, 'Vince Gilligan', 'Un professeur de chimie devient fabricant de méthamphétamine.', 3, 'VU', 5, false),
    ('The Dark Knight', 'FILM', 2008, 'Christopher Nolan', 'Batman affronte le Joker à Gotham City.', 1, 'VU', 5, false),
    ('Stranger Things', 'SERIE', 2016, 'Les frères Duffer', 'Des événements surnaturels dans une petite ville.', 4, 'EN_COURS', 4, true);

-- Progression pour les séries
INSERT INTO progression_series (contenu_id, saisons_totales, saisons_vues, episodes_totaux, episodes_vus) VALUES
    ((SELECT id FROM contenus WHERE titre = 'Breaking Bad'), 5, 5, 62, 62),
    ((SELECT id FROM contenus WHERE titre = 'Stranger Things'), 4, 3, 42, 30);

-- Index pour améliorer les performances
CREATE INDEX idx_contenus_type ON contenus(type);
CREATE INDEX idx_contenus_statut ON contenus(statut);
CREATE INDEX idx_contenus_genre ON contenus(genre_id);
CREATE INDEX idx_contenus_watchlist ON contenus(watchlist);
CREATE INDEX idx_contenus_titre ON contenus(titre);

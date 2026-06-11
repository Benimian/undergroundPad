-- =============================================
-- undergroundPad — Script SQL complet
-- Importer via phpMyAdmin
-- =============================================

-- Supprimer et recréer la base
DROP DATABASE IF EXISTS undergroundpad;
CREATE DATABASE undergroundpad CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE undergroundpad;

-- =============================================
-- TABLES
-- =============================================

CREATE TABLE utilisateurs (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nom VARCHAR(100) NOT NULL,
    prenom VARCHAR(100) NOT NULL,
    email VARCHAR(150) UNIQUE NOT NULL,
    mot_de_passe VARCHAR(255),
    google_id VARCHAR(255),
    photo_url VARCHAR(500),
    role ENUM('CHEF','ENSEIGNANT','RESPONSABLE') NOT NULL,
    valide TINYINT(1) DEFAULT 0,
    date_creation TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE filieres (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nom VARCHAR(100) NOT NULL,
    chef_id INT,
    FOREIGN KEY (chef_id) REFERENCES utilisateurs(id)
);

CREATE TABLE classes (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nom VARCHAR(100) NOT NULL,
    filiere_id INT,
    responsable_id INT,
    FOREIGN KEY (filiere_id) REFERENCES filieres(id),
    FOREIGN KEY (responsable_id) REFERENCES utilisateurs(id)
);

CREATE TABLE cours (
    id INT AUTO_INCREMENT PRIMARY KEY,
    matiere VARCHAR(150) NOT NULL,
    enseignant_id INT,
    classe_id INT,
    volume_horaire_total INT DEFAULT 0,
    FOREIGN KEY (enseignant_id) REFERENCES utilisateurs(id),
    FOREIGN KEY (classe_id) REFERENCES classes(id)
);

CREATE TABLE seances (
    id INT AUTO_INCREMENT PRIMARY KEY,
    cours_id INT,
    date_seance DATE NOT NULL,
    heure_debut TIME NOT NULL,
    duree INT NOT NULL,
    contenu TEXT,
    observations TEXT,
    statut ENUM('EN_ATTENTE','VALIDEE','REJETEE') DEFAULT 'EN_ATTENTE',
    commentaire_rejet TEXT,
    date_creation TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (cours_id) REFERENCES cours(id)
);

-- =============================================
-- UTILISATEURS (mots de passe en clair)
-- =============================================

INSERT INTO utilisateurs (id, nom, prenom, email, mot_de_passe, role, valide) VALUES
(1, 'Admin',    'System',   'admin@undergroundpad.com', 'admin123', 'CHEF',        1),
(2, 'Diallo',   'Mamadou',  'mamadou@ugpad.com',        'prof123',  'ENSEIGNANT',  1),
(3, 'Ndiaye',   'Fatou',    'fatou@ugpad.com',          'prof123',  'ENSEIGNANT',  1),
(4, 'Sow',      'Ibrahima', 'ibrahima@ugpad.com',       'prof123',  'ENSEIGNANT',  1),
(5, 'Mbaye',    'Aminata',  'aminata@ugpad.com',        'resp123',  'RESPONSABLE', 1),
(6, 'Fall',     'Ousmane',  'ousmane@ugpad.com',        'resp123',  'RESPONSABLE', 1);

-- =============================================
-- FILIERES
-- =============================================

INSERT INTO filieres (id, nom, chef_id) VALUES
(1, 'Informatique', 1);

-- =============================================
-- CLASSES
-- =============================================

INSERT INTO classes (id, nom, filiere_id, responsable_id) VALUES
(1, 'L1 Informatique', 1, 5),
(2, 'L2 Informatique', 1, 6);

-- =============================================
-- COURS
-- =============================================

INSERT INTO cours (id, matiere, enseignant_id, classe_id, volume_horaire_total) VALUES
(1, 'Algorithmique',      2, 1, 60),
(2, 'Programmation Java', 3, 1, 45),
(3, 'Base de Donnees',    4, 2, 40),
(4, 'Reseaux',            2, 2, 30);

-- =============================================
-- SEANCES
-- =============================================

INSERT INTO seances (cours_id, date_seance, heure_debut, duree, contenu, observations, statut) VALUES
-- Algorithmique (cours 1)
(1, '2026-05-10', '08:00:00', 90, 'Introduction aux algorithmes de tri — tri a bulles, tri par insertion', 'Bonne participation', 'VALIDEE'),
(1, '2026-05-17', '08:00:00', 90, 'Algorithmes de tri rapide — QuickSort et MergeSort', 'Quelques absents', 'VALIDEE'),
(1, '2026-05-24', '08:00:00', 90, 'Complexite algorithmique — O(n), O(n log n), O(n2)', 'RAS', 'VALIDEE'),
(1, '2026-05-31', '08:00:00', 90, 'Structures de donnees — Listes chainees et arbres binaires', 'Exercices supplementaires demandes', 'EN_ATTENTE'),
(1, '2026-06-07', '08:00:00', 90, 'Graphes — BFS et DFS', 'Cours interactif', 'EN_ATTENTE'),

-- Programmation Java (cours 2)
(2, '2026-05-12', '10:00:00', 90, 'Introduction a Java — JVM, JDK, Hello World', 'RAS', 'VALIDEE'),
(2, '2026-05-19', '10:00:00', 90, 'POO en Java — Classes, objets, heritage', 'Tres bonne seance', 'VALIDEE'),
(2, '2026-05-26', '10:00:00', 90, 'Collections Java — ArrayList, HashMap, LinkedList', 'TP note prevu', 'REJETEE'),
(2, '2026-06-02', '10:00:00', 90, 'JavaFX — Interfaces graphiques et evenements', 'Projet en cours', 'EN_ATTENTE'),

-- Base de Donnees (cours 3)
(3, '2026-05-14', '14:00:00', 90, 'Introduction aux SGBD — MySQL, PostgreSQL', 'Cours theorique', 'VALIDEE'),
(3, '2026-05-21', '14:00:00', 90, 'SQL — SELECT, INSERT, UPDATE, DELETE', 'TP en salle machine', 'VALIDEE'),
(3, '2026-05-28', '14:00:00', 90, 'Jointures SQL — INNER JOIN, LEFT JOIN, RIGHT JOIN', 'Bons resultats', 'EN_ATTENTE'),

-- Reseaux (cours 4)
(4, '2026-05-15', '08:00:00', 60, 'Modele OSI — Les 7 couches du reseau', 'RAS', 'VALIDEE'),
(4, '2026-05-22', '08:00:00', 60, 'Protocoles TCP/IP — Adressage IPv4', 'Questions pertinentes', 'VALIDEE'),
(4, '2026-05-29', '08:00:00', 60, 'Securite reseau — Firewalls et VPN', 'Cours dense', 'EN_ATTENTE');

-- =============================================
-- VERIFICATION
-- =============================================

SELECT '======= UTILISATEURS =======' as info;
SELECT id, email, mot_de_passe, role, valide FROM utilisateurs;

SELECT '======= CLASSES =======' as info;
SELECT * FROM classes;

SELECT '======= COURS =======' as info;
SELECT c.id, c.matiere, u.email as enseignant, cl.nom as classe
FROM cours c
JOIN utilisateurs u ON c.enseignant_id = u.id
JOIN classes cl ON c.classe_id = cl.id;

SELECT '======= SEANCES =======' as info;
SELECT id, cours_id, date_seance, statut FROM seances;

SELECT '✅ Import termine avec succes !' as message;
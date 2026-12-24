-- EduStream — QUATRE bases MySQL, une par service (vue logique du dossier, section 4.2)
-- Exécuté automatiquement par le conteneur MySQL au premier démarrage (docker-compose.yml).
-- Après une modification : docker compose down -v, puis docker compose up -d.
-- Les dates écrites ici sont en UTC (les services se connectent avec serverTimezone=UTC
-- et affichent l'heure locale : 08:00 UTC = 09:00 à Tunis).

-- Le fichier est en UTF-8 : sans cette ligne, le client MySQL du conteneur le lit en latin1
-- et les accents sont mal enregistrés ("é" devient "Ã©").
SET NAMES utf8mb4;

CREATE DATABASE IF NOT EXISTS edustream_cours         CHARACTER SET utf8mb4;
CREATE DATABASE IF NOT EXISTS edustream_examens       CHARACTER SET utf8mb4;
CREATE DATABASE IF NOT EXISTS edustream_notes         CHARACTER SET utf8mb4;
CREATE DATABASE IF NOT EXISTS edustream_notifications CHARACTER SET utf8mb4;

-- Un compte par service : chacun n'a le droit d'accéder qu'à SA base.
-- '%' car les services se connectent depuis l'extérieur du conteneur.
CREATE USER IF NOT EXISTS 'cours_user'@'%'         IDENTIFIED BY 'cours_pwd';
CREATE USER IF NOT EXISTS 'examens_user'@'%'       IDENTIFIED BY 'examens_pwd';
CREATE USER IF NOT EXISTS 'notes_user'@'%'         IDENTIFIED BY 'notes_pwd';
CREATE USER IF NOT EXISTS 'notifications_user'@'%' IDENTIFIED BY 'notifications_pwd';
GRANT ALL PRIVILEGES ON edustream_cours.*         TO 'cours_user'@'%';
GRANT ALL PRIVILEGES ON edustream_examens.*       TO 'examens_user'@'%';
-- notes_user : droits table par table, donnés après la création des tables (historique en insertion seule)
GRANT ALL PRIVILEGES ON edustream_notifications.* TO 'notifications_user'@'%';
FLUSH PRIVILEGES;

-- =====================================================================
-- Base du service Cours (course-service)
-- =====================================================================
USE edustream_cours;

CREATE TABLE cours (
    id             BIGINT AUTO_INCREMENT PRIMARY KEY,
    code           VARCHAR(20)   NOT NULL UNIQUE,
    titre          VARCHAR(150)  NOT NULL,
    description    VARCHAR(1000),
    enseignant_id  BIGINT        NOT NULL,      -- identifiant de l'annuaire : pas de clé étrangère
    video_url      VARCHAR(255),                -- la vidéo est servie par Nginx : on ne garde que l'URL
    date_creation  DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE inscription (
    id                BIGINT AUTO_INCREMENT PRIMARY KEY,
    cours_id          BIGINT   NOT NULL,
    etudiant_id       BIGINT   NOT NULL,        -- identifiant de l'annuaire : pas de clé étrangère
    date_inscription  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_inscription_cours FOREIGN KEY (cours_id) REFERENCES cours (id),   -- même base : clé étrangère autorisée
    CONSTRAINT uk_inscription UNIQUE (cours_id, etudiant_id)                        -- un étudiant s'inscrit une seule fois
);

INSERT INTO cours (code, titre, description, enseignant_id, video_url) VALUES
    ('ARCH-201', 'Architecture logicielle',   'Styles architecturaux, SOA et microservices', 1, '/videos/arch-201/master.m3u8'),
    ('BDD-202',  'Bases de données avancées', 'Transactions, réplication, NoSQL',           2, '/videos/bdd-202/master.m3u8'),
    ('IA-203',   'Introduction à l''IA',     'Apprentissage supervisé et évaluation',       3, '/videos/ia-203/master.m3u8');

INSERT INTO inscription (cours_id, etudiant_id) VALUES
    (1, 1001),
    (2, 1001);

-- =====================================================================
-- Base du service Examens (exam-service)
-- Elle ne contient AUCUNE bonne réponse : le corrigé est dans edustream_notes.
-- =====================================================================
USE edustream_examens;

CREATE TABLE examen (
    id             BIGINT AUTO_INCREMENT PRIMARY KEY,
    cours_id       BIGINT       NOT NULL,       -- cours de course-service : pas de clé étrangère
    titre          VARCHAR(150) NOT NULL,
    date_debut     DATETIME     NOT NULL,       -- fenêtre de l'examen (EF2)
    date_fin       DATETIME     NOT NULL,
    date_creation  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE question (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    examen_id   BIGINT       NOT NULL,
    numero      INT          NOT NULL,
    enonce      VARCHAR(500) NOT NULL,
    choix       VARCHAR(50)  NOT NULL,          -- choix proposés, ex. "A,B,C,D"
    CONSTRAINT fk_question_examen FOREIGN KEY (examen_id) REFERENCES examen (id),
    CONSTRAINT uk_question_numero UNIQUE (examen_id, numero)
);

CREATE TABLE copie (
    id                BIGINT AUTO_INCREMENT PRIMARY KEY,
    examen_id         BIGINT      NOT NULL,
    etudiant_id       BIGINT      NOT NULL,     -- identifiant de l'annuaire : pas de clé étrangère
    statut            VARCHAR(20) NOT NULL,     -- EN_COURS, SOUMISE, CORRIGEE
    date_debut        DATETIME    NOT NULL,
    date_remise       DATETIME,
    evenement_publie  BOOLEAN     NOT NULL DEFAULT FALSE,   -- ExamSubmitted confirmé par RabbitMQ (outbox simplifié)
    note_id           BIGINT,                   -- note de grading-service, reçue par ExamGraded : pas de clé étrangère
    CONSTRAINT fk_copie_examen FOREIGN KEY (examen_id) REFERENCES examen (id),
    CONSTRAINT uk_copie UNIQUE (examen_id, etudiant_id),       -- EF3 : une seule copie par étudiant et par examen
    INDEX idx_copie_a_publier (statut, evenement_publie)       -- tâche de republication
);

CREATE TABLE reponse (
    id           BIGINT AUTO_INCREMENT PRIMARY KEY,
    copie_id     BIGINT      NOT NULL,
    question_id  BIGINT      NOT NULL,
    valeur       VARCHAR(50) NOT NULL,          -- ex. "B" ou "A,C"
    date_maj     DATETIME    NOT NULL,
    CONSTRAINT fk_reponse_copie    FOREIGN KEY (copie_id)    REFERENCES copie (id),
    CONSTRAINT fk_reponse_question FOREIGN KEY (question_id) REFERENCES question (id),
    CONSTRAINT uk_reponse UNIQUE (copie_id, question_id)       -- une réponse par question : le PUT la remplace
);

-- Réplique locale des inscriptions, alimentée par l'événement CourseEnrolled.
-- exam-service vérifie EF2 sans appeler course-service pendant l'examen.
CREATE TABLE inscription_locale (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    inscription_id  BIGINT   NOT NULL UNIQUE,   -- identifiant dans course-service
    cours_id        BIGINT   NOT NULL,
    etudiant_id     BIGINT   NOT NULL,
    date_reception  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_inscription_locale UNIQUE (cours_id, etudiant_id)
);

-- Idempotence des consommateurs : un eventId déjà présent est ignoré.
CREATE TABLE evenement_traite (
    event_id         VARCHAR(36) PRIMARY KEY,
    type             VARCHAR(30) NOT NULL,
    date_traitement  DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Données de démonstration (heures UTC). Les examens 1 et 2 restent ouverts jusqu'au 31/12/2030 ;
-- l'examen 3 est clos (10 juin 2025, 08:00-10:00 heure de Tunis).
INSERT INTO examen (cours_id, titre, date_debut, date_fin) VALUES
    (1, 'Partiel — Architecture logicielle',   '2026-01-01 07:00:00', '2030-12-31 22:00:00'),
    (2, 'Partiel — Bases de données avancées', '2026-01-01 07:00:00', '2030-12-31 22:00:00'),  -- sans corrigé : scénario 3 (DLQ)
    (1, 'Session 2025 — Architecture (close)', '2025-06-10 07:00:00', '2025-06-10 09:00:00');

INSERT INTO question (examen_id, numero, enonce, choix) VALUES
    (1, 1, 'Quel style isole la charge d''examen du reste du système ?',  'A,B,C,D'),
    (1, 2, 'Quels éléments rendent une queue RabbitMQ fiable ? (plusieurs réponses)', 'A,B,C,D'),
    (1, 3, 'Que contient la base d''un microservice ?',                   'A,B,C'),
    (2, 1, 'Quel niveau d''isolation évite les lectures fantômes ?',     'A,B,C,D'),
    (2, 2, 'Quels mécanismes assurent la durabilité ? (plusieurs réponses)', 'A,B,C,D'),
    (3, 1, 'Question de la session close',                               'A,B');

-- Même données que les inscriptions de démonstration de edustream_cours (ids 1 et 2).
INSERT INTO inscription_locale (inscription_id, cours_id, etudiant_id) VALUES
    (1, 1, 1001),
    (2, 2, 1001);

-- =====================================================================
-- Base du service Correction (grading-service)
-- Le corrigé n'existe QUE ici : exam-service, exposé aux étudiants, ne le voit jamais.
-- =====================================================================
USE edustream_notes;

-- Le corrigé d'un examen : une ligne par question.
CREATE TABLE corrige (
    id             BIGINT AUTO_INCREMENT PRIMARY KEY,
    examen_id      BIGINT       NOT NULL,       -- examen d'exam-service : pas de clé étrangère
    question_id    BIGINT       NOT NULL,       -- question d'exam-service : pas de clé étrangère
    bonne_reponse  VARCHAR(50)  NOT NULL,       -- ex. "B" ou "A,C"
    points         DECIMAL(5,2) NOT NULL,
    enseignant_id  BIGINT       NOT NULL,
    date_depot     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_corrige UNIQUE (examen_id, question_id)
);

CREATE TABLE note (
    id                BIGINT AUTO_INCREMENT PRIMARY KEY,
    copie_id          BIGINT       NOT NULL,    -- copie d'exam-service : pas de clé étrangère
    examen_id         BIGINT       NOT NULL,
    etudiant_id       BIGINT       NOT NULL,
    valeur            DECIMAL(5,2) NOT NULL,    -- sur 20 ; valeur courante, chaque version est dans historique_note
    statut            VARCHAR(20)  NOT NULL,    -- CORRIGEE, PUBLIEE
    revision          INT          NOT NULL,    -- 1 à la correction, +1 à chaque ajustement
    date_correction   DATETIME     NOT NULL,
    date_publication  DATETIME,
    CONSTRAINT uk_note_copie UNIQUE (copie_id),               -- jamais deux notes pour une même copie
    INDEX idx_note_examen (examen_id, statut),
    INDEX idx_note_etudiant (etudiant_id, statut)
);

-- EF5 : toute modification de note est gardée (qui, quand, ancienne et nouvelle valeur, motif).
-- Insertion seule : le compte notes_user n'a que SELECT et INSERT sur cette table (voir plus bas).
CREATE TABLE historique_note (
    id                 BIGINT AUTO_INCREMENT PRIMARY KEY,
    note_id            BIGINT       NOT NULL,
    revision           INT          NOT NULL,
    ancienne_valeur    DECIMAL(5,2),            -- NULL pour la correction automatique
    nouvelle_valeur    DECIMAL(5,2) NOT NULL,
    motif              VARCHAR(255) NOT NULL,
    auteur             VARCHAR(50)  NOT NULL,   -- "correction automatique" ou "enseignant 12"
    date_modification  DATETIME     NOT NULL,
    CONSTRAINT fk_historique_note FOREIGN KEY (note_id) REFERENCES note (id),
    CONSTRAINT uk_historique UNIQUE (note_id, revision)
);

CREATE TABLE evenement_traite (
    event_id         VARCHAR(36) PRIMARY KEY,
    type             VARCHAR(30) NOT NULL,
    date_traitement  DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP
);

GRANT SELECT, INSERT, UPDATE, DELETE ON edustream_notes.corrige          TO 'notes_user'@'%';
GRANT SELECT, INSERT, UPDATE, DELETE ON edustream_notes.note             TO 'notes_user'@'%';
GRANT SELECT, INSERT, UPDATE, DELETE ON edustream_notes.evenement_traite TO 'notes_user'@'%';
GRANT SELECT, INSERT                 ON edustream_notes.historique_note  TO 'notes_user'@'%';
FLUSH PRIVILEGES;

-- Corrigés de démonstration (20 points par examen). L'examen 2 n'a PAS de corrigé : scénario 3 (DLQ).
INSERT INTO corrige (examen_id, question_id, bonne_reponse, points, enseignant_id) VALUES
    (1, 1, 'B',   6, 1),
    (1, 2, 'A,C', 8, 1),
    (1, 3, 'A',   6, 1),
    (3, 6, 'A',  20, 1);

-- =====================================================================
-- Base du service Notifications (notification-service)
-- =====================================================================
USE edustream_notifications;

-- Un message par note publiée, puis un par ajustement d'une note déjà publiée.
CREATE TABLE notification (
    id             BIGINT AUTO_INCREMENT PRIMARY KEY,
    etudiant_id    BIGINT       NOT NULL,       -- identifiant de l'annuaire : pas de clé étrangère
    note_id        BIGINT       NOT NULL,       -- note de grading-service : pas de clé étrangère
    examen_id      BIGINT       NOT NULL,
    revision       INT          NOT NULL,       -- révision de la note annoncée par GradePublished
    valeur         DECIMAL(5,2) NOT NULL,
    message        VARCHAR(255) NOT NULL,
    date_creation  DATETIME     NOT NULL,
    CONSTRAINT uk_notification UNIQUE (note_id, revision),   -- une seule notification par version de note
    INDEX idx_notification_etudiant (etudiant_id)
);

CREATE TABLE evenement_traite (
    event_id         VARCHAR(36) PRIMARY KEY,
    type             VARCHAR(30) NOT NULL,
    date_traitement  DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP
);

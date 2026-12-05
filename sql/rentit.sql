-- ============================================================================
-- RentIt - Script SQL MySQL (Schéma + Données de démonstration)
-- ============================================================================

CREATE DATABASE IF NOT EXISTS rentit
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE rentit;

SET FOREIGN_KEY_CHECKS = 0;
DROP TABLE IF EXISTS reviews;
DROP TABLE IF EXISTS rentals;
DROP TABLE IF EXISTS items;
DROP TABLE IF EXISTS categories;
DROP TABLE IF EXISTS users;
SET FOREIGN_KEY_CHECKS = 1;

-- 1. Table users
CREATE TABLE users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    full_name VARCHAR(120) NOT NULL,
    email VARCHAR(150) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    phone VARCHAR(30),
    address VARCHAR(255),
    role ENUM('USER', 'ADMIN') NOT NULL DEFAULT 'USER',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

-- 2. Table categories
CREATE TABLE categories (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(80) NOT NULL UNIQUE,
    description VARCHAR(255),
    icon VARCHAR(50) DEFAULT 'package'
) ENGINE=InnoDB;

-- 3. Table items
CREATE TABLE items (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(150) NOT NULL,
    description TEXT NOT NULL,
    daily_price DOUBLE NOT NULL,
    deposit_amount DOUBLE NOT NULL,
    location VARCHAR(120) NOT NULL,
    image_url VARCHAR(500) NOT NULL,
    status ENUM('AVAILABLE', 'UNAVAILABLE', 'MAINTENANCE') NOT NULL DEFAULT 'AVAILABLE',
    owner_id BIGINT NOT NULL,
    category_id BIGINT NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_item_owner FOREIGN KEY (owner_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT fk_item_category FOREIGN KEY (category_id) REFERENCES categories(id) ON DELETE RESTRICT,
    CONSTRAINT chk_item_price CHECK (daily_price > 0),
    CONSTRAINT chk_item_deposit CHECK (deposit_amount > 0)
) ENGINE=InnoDB;

-- 4. Table rentals
CREATE TABLE rentals (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    item_id BIGINT NOT NULL,
    renter_id BIGINT NOT NULL,
    start_date DATE NOT NULL,
    end_date DATE NOT NULL,
    actual_return_date DATE NULL,
    total_price DOUBLE NOT NULL,
    deposit_amount DOUBLE NOT NULL,
    deposit_status ENUM('PENDING', 'HELD', 'RELEASED', 'RETAINED') NOT NULL DEFAULT 'PENDING',
    late_penalty DOUBLE NOT NULL DEFAULT 0.0,
    status ENUM('PENDING', 'ACCEPTED', 'REJECTED', 'ACTIVE', 'COMPLETED', 'CANCELLED') NOT NULL DEFAULT 'PENDING',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    -- RESTRICT : on ne perd jamais l'historique des locations en supprimant un objet ou un compte
    CONSTRAINT fk_rental_item FOREIGN KEY (item_id) REFERENCES items(id) ON DELETE RESTRICT,
    CONSTRAINT fk_rental_renter FOREIGN KEY (renter_id) REFERENCES users(id) ON DELETE RESTRICT,
    CONSTRAINT chk_rental_dates CHECK (end_date >= start_date),
    CONSTRAINT chk_rental_amounts CHECK (total_price >= 0 AND deposit_amount >= 0 AND late_penalty >= 0)
) ENGINE=InnoDB;

-- 5. Table reviews
CREATE TABLE reviews (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    rental_id BIGINT NOT NULL UNIQUE,
    reviewer_id BIGINT NOT NULL,
    reviewed_user_id BIGINT NOT NULL,
    item_id BIGINT NOT NULL,
    rating INT NOT NULL,
    comment VARCHAR(1000),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_review_rental FOREIGN KEY (rental_id) REFERENCES rentals(id) ON DELETE CASCADE,
    CONSTRAINT fk_review_reviewer FOREIGN KEY (reviewer_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT fk_review_reviewed_user FOREIGN KEY (reviewed_user_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT fk_review_item FOREIGN KEY (item_id) REFERENCES items(id) ON DELETE CASCADE,
    CONSTRAINT chk_review_rating CHECK (rating BETWEEN 1 AND 5)
) ENGINE=InnoDB;

-- ============================================================================
-- Données de démonstration (mot de passe commun pour les comptes démo: "RentIt2026!")
-- Hash BCrypt (coût 12) réel de "RentIt2026!" : aucun traitement au démarrage n'est nécessaire.
-- ============================================================================

INSERT INTO users (full_name, email, password, phone, address, role) VALUES
('Admin RentIt', 'admin@rentit.fr', '$2b$12$Yfg9IJKx2asXCG9L7dBfQ.DKmJ8GQdTLZw8K5apnrlyl9ETlH3kW2', '+33 6 00 00 00 01', '10 Rue de Rivoli, Paris', 'ADMIN'),
('Sophie Martin', 'sophie@rentit.fr', '$2b$12$Yfg9IJKx2asXCG9L7dBfQ.DKmJ8GQdTLZw8K5apnrlyl9ETlH3kW2', '+33 6 12 34 56 78', '24 Avenue Jean Jaurès, Lyon', 'USER'),
('Karim Benali', 'karim@rentit.fr', '$2b$12$Yfg9IJKx2asXCG9L7dBfQ.DKmJ8GQdTLZw8K5apnrlyl9ETlH3kW2', '+33 6 98 76 54 32', '5 Place du Capitole, Toulouse', 'USER'),
('Claire Dubois', 'claire@rentit.fr', '$2b$12$Yfg9IJKx2asXCG9L7dBfQ.DKmJ8GQdTLZw8K5apnrlyl9ETlH3kW2', '+33 6 45 67 89 10', '18 Cours Mirabeau, Aix-en-Provence', 'USER');

INSERT INTO categories (name, description, icon) VALUES
('Électronique', 'Appareils photo, drones, consoles, projecteurs et audio', 'camera'),
('Sport', 'Vélos électriques, skis, kayaks, raquettes et fitness', 'bike'),
('Bricolage', 'Perceuses, ponceuses, échelles et outillage professionnel', 'wrench'),
('Maison', 'Nettoyeurs vapeur, robots de cuisine et mobilier événementiel', 'home'),
('Camping', 'Tentes familiales, sacs de couchage et réchauds', 'tent'),
('Loisirs', 'Jeux de société, guitares, télescopes et platines DJ', 'gamepad-2');

INSERT INTO items (title, description, daily_price, deposit_amount, location, image_url, status, owner_id, category_id) VALUES
('Sony Alpha 7 IV + Objectif 24-70mm', 'Appareil photo hybride plein format idéal pour mariages, voyages et tournages 4K. Livré avec 2 batteries et carte SD 128 Go.', 38.0, 450.0, 'Paris', 'https://images.unsplash.com/photo-1516035069371-29a1b244cc32?auto=format&fit=crop&w=800&q=80', 'AVAILABLE', 2, 1),
('Vélo Électrique Urbain VanMoof', 'Autonomie 80 km, antivol intégré, idéal pour explorer la ville sans effort. Casque et chargeur inclus.', 24.0, 250.0, 'Lyon', 'https://images.unsplash.com/photo-1571068316344-75bc76f77890?auto=format&fit=crop&w=800&q=80', 'AVAILABLE', 2, 2),
('Perceuse-Visseuse Sans Fil Bosch Pro', 'Coffret complet 18V avec 2 batteries, chargeur rapide et jeu de 40 forets bois/béton/métal.', 14.0, 80.0, 'Toulouse', 'https://images.unsplash.com/photo-1504148455328-c376907d081c?auto=format&fit=crop&w=800&q=80', 'AVAILABLE', 3, 3),
('Tente Familiale 4 Places Quechua Air', 'Tente gonflable ultra-rapide à monter en 5 minutes, imperméable et spacieuse pour vos week-ends nature.', 22.0, 150.0, 'Aix-en-Provence', 'https://images.unsplash.com/photo-1504280390367-361c6d9f38f4?auto=format&fit=crop&w=800&q=80', 'AVAILABLE', 4, 5),
('PlayStation 5 + 2 Manettes DualSense', 'Console PS5 édition standard avec 2 manettes sans fil et FIFA / Spider-Man pour vos soirées entre amis.', 19.0, 220.0, 'Paris', 'https://images.unsplash.com/photo-1606813907291-d86efa9b94db?auto=format&fit=crop&w=800&q=80', 'AVAILABLE', 3, 6),
('Shampouineuse Kärcher Puzzi 8/1', 'Nettoyeur injecteur-extracteur professionnel pour canapés, tapis et sièges de voiture. Produit fourni.', 25.0, 140.0, 'Lyon', 'https://images.unsplash.com/photo-1558317374-067fb5f30001?auto=format&fit=crop&w=800&q=80', 'AVAILABLE', 4, 4),
('Drone DJI Mini 4 Pro Fly More', 'Drone compact <250g avec caméra 4K HDR, 3 batteries, radiocommande avec écran et sac de transport.', 32.0, 350.0, 'Paris', 'https://images.unsplash.com/photo-1473968512647-3e447244af8f?auto=format&fit=crop&w=800&q=80', 'AVAILABLE', 2, 1),
('Paddle Gonflable Stand-Up 10\'6', 'Planche stable avec pagaie aluminium réglable, pompe double action et sac à dos étanche.', 20.0, 120.0, 'Aix-en-Provence', 'https://images.unsplash.com/photo-1526188717906-ab4a2f949f48?auto=format&fit=crop&w=800&q=80', 'AVAILABLE', 4, 2);

-- Locations de démonstration
INSERT INTO rentals (item_id, renter_id, start_date, end_date, actual_return_date, total_price, deposit_amount, deposit_status, late_penalty, status) VALUES
-- Montants cohérents avec les règles métier : jours facturés = fin - début + 1 ; frais de service 10 % ;
-- pénalité de retard = 150 % du tarif journalier par jour ; caution retenue en cas de retard.
(1, 3, '2026-10-10', '2026-10-13', '2026-10-13', 167.2, 450.0, 'RELEASED', 0.0, 'COMPLETED'),
(2, 4, '2026-11-01', '2026-11-04', '2026-11-05', 105.6, 250.0, 'RETAINED', 36.0, 'COMPLETED'),
(3, 2, '2026-12-05', '2026-12-07', NULL, 46.2, 80.0, 'HELD', 0.0, 'ACCEPTED');

-- Avis de démonstration
INSERT INTO reviews (rental_id, reviewer_id, reviewed_user_id, item_id, rating, comment) VALUES
(1, 3, 2, 1, 5, 'Matériel impeccable, batteries chargées et Sophie est très ponctuelle !'),
(2, 4, 2, 2, 5, 'Vélo très agréable pour visiter Lyon, autonomie parfaite.');

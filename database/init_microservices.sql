-- Initialisation des bases de données des microservices UniShop
-- Exécuter ce script avec un compte MySQL administrateur (ex. root).

-- ============================================================
-- 1. product-service : base unishop_products
-- ============================================================
CREATE DATABASE IF NOT EXISTS unishop_products
  CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE unishop_products;

CREATE TABLE IF NOT EXISTS produits (
  id INT PRIMARY KEY AUTO_INCREMENT,
  nom VARCHAR(120) NOT NULL,
  description TEXT,
  prix DECIMAL(10,2) NOT NULL,
  categorie VARCHAR(80) NOT NULL,
  stock INT NOT NULL DEFAULT 0,
  CONSTRAINT chk_produits_prix CHECK (prix >= 0),
  CONSTRAINT chk_produits_stock CHECK (stock >= 0)
) ENGINE=InnoDB;

INSERT INTO produits (nom, description, prix, categorie, stock)
SELECT 'Ordinateur portable', 'Ordinateur portable pour les études et le développement.', 1899.00, 'Informatique', 12
WHERE NOT EXISTS (SELECT 1 FROM produits WHERE nom = 'Ordinateur portable');

INSERT INTO produits (nom, description, prix, categorie, stock)
SELECT 'Souris sans fil', 'Souris sans fil avec récepteur USB.', 49.90, 'Accessoires', 40
WHERE NOT EXISTS (SELECT 1 FROM produits WHERE nom = 'Souris sans fil');

INSERT INTO produits (nom, description, prix, categorie, stock)
SELECT 'Clavier USB', 'Clavier USB AZERTY.', 69.00, 'Accessoires', 25
WHERE NOT EXISTS (SELECT 1 FROM produits WHERE nom = 'Clavier USB');

INSERT INTO produits (nom, description, prix, categorie, stock)
SELECT 'Casque audio', 'Casque audio filaire avec microphone.', 119.50, 'Audio', 18
WHERE NOT EXISTS (SELECT 1 FROM produits WHERE nom = 'Casque audio');

-- ============================================================
-- 2. order-service : base unishop_orders
-- ============================================================
CREATE DATABASE IF NOT EXISTS unishop_orders
  CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE unishop_orders;

CREATE TABLE IF NOT EXISTS commandes (
  id INT PRIMARY KEY AUTO_INCREMENT,
  nom_client VARCHAR(120) NOT NULL,
  email_client VARCHAR(180) NOT NULL,
  produit_id INT NOT NULL,
  quantite INT NOT NULL,
  prix_unitaire DECIMAL(10,2) NOT NULL,
  montant_total DECIMAL(10,2) NOT NULL,
  statut VARCHAR(30) NOT NULL DEFAULT 'EN_ATTENTE',
  date_commande TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT chk_commandes_quantite CHECK (quantite > 0),
  CONSTRAINT chk_commandes_montant CHECK (montant_total >= 0)
) ENGINE=InnoDB;

-- ============================================================
-- 3. customer-service : base unishop_customers
-- ============================================================
CREATE DATABASE IF NOT EXISTS unishop_customers
  CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE unishop_customers;

CREATE TABLE IF NOT EXISTS clients (
  id INT PRIMARY KEY AUTO_INCREMENT,
  nom VARCHAR(120) NOT NULL,
  prenom VARCHAR(120) NOT NULL,
  email VARCHAR(180) NOT NULL,
  telephone VARCHAR(30),
  adresse VARCHAR(255),
  date_creation TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT uq_clients_email UNIQUE (email)
) ENGINE=InnoDB;

-- ============================================================
-- 4. Utilisateur MySQL utilisé par les microservices
-- ============================================================
CREATE USER IF NOT EXISTS 'unishop_user'@'localhost'
  IDENTIFIED BY 'khadija123';

GRANT ALL PRIVILEGES ON unishop_products.* TO 'unishop_user'@'localhost';
GRANT ALL PRIVILEGES ON unishop_orders.* TO 'unishop_user'@'localhost';
GRANT ALL PRIVILEGES ON unishop_customers.* TO 'unishop_user'@'localhost';

-- Base de l'ancienne application Servlets/JSP (script database/unishop_db.sql)
GRANT ALL PRIVILEGES ON unishop_db.* TO 'unishop_user'@'localhost';

FLUSH PRIVILEGES;

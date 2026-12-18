-- =====================================================================================
-- migrer_donnees.sql  :  Reprise des données de l'ancienne base vers le nouveau modèle
--
-- Pré-requis : 1) base restaurée (schémas client, boutique, stock) ;
--              2) application Spring Boot démarrée une fois (tables geo/catalog/crm/retail
--                 générées par Hibernate).
-- Usage      : mysql -u root -p < migrer_donnees.sql
--
-- Choix : les identifiants historiques sont CONSERVÉS (customer 42 reste customer 42),
-- ce qui garde la traçabilité avec les anciens documents. L'AUTO_INCREMENT de MySQL
-- repart automatiquement après le plus grand identifiant importé.
-- Le script est rejouable : il vide d'abord les tables cibles. Tout se fait dans
-- une transaction unique.
-- =====================================================================================

SET NAMES utf8mb4;
SET @now = UTC_TIMESTAMP(6);
-- Hypothèses métier (ancien modèle sans ces notions)
SET @devise_historique = 'USD';   -- montants Sakila exprimés en dollars
SET @penalite_jour     = 1.00;    -- pénalité de retard par jour (règle historique : 1 $ / jour)

SET FOREIGN_KEY_CHECKS = 0;
DELETE FROM retail.payment;       DELETE FROM retail.rental;      DELETE FROM retail.copy_transfer;
DELETE FROM retail.copy;          DELETE FROM retail.rental_rate; DELETE FROM crm.customer;
DELETE FROM retail.employee;      DELETE FROM retail.store;       DELETE FROM catalog.film_feature;
DELETE FROM catalog.film_actor;   DELETE FROM catalog.film_category; DELETE FROM catalog.film;
DELETE FROM catalog.actor;        DELETE FROM catalog.category;   DELETE FROM catalog.language;
DELETE FROM geo.address;          DELETE FROM geo.city;           DELETE FROM geo.country;
SET FOREIGN_KEY_CHECKS = 1;

START TRANSACTION;

-- ------------------------------------------------------------------- geo
-- Codes ISO 3166-1 alpha-2 (absents de l'ancien modèle)
DROP TEMPORARY TABLE IF EXISTS geo.tmp_iso_pays;
CREATE TEMPORARY TABLE geo.tmp_iso_pays (country_id SMALLINT UNSIGNED PRIMARY KEY, iso_code CHAR(2) NOT NULL);
INSERT INTO geo.tmp_iso_pays VALUES
    (1, 'AF'),
    (2, 'DZ'),
    (3, 'AS'),
    (4, 'AO'),
    (5, 'AI'),
    (6, 'AR'),
    (7, 'AM'),
    (8, 'AU'),
    (9, 'AT'),
    (10, 'AZ'),
    (11, 'BH'),
    (12, 'BD'),
    (13, 'BY'),
    (14, 'BO'),
    (15, 'BR'),
    (16, 'BN'),
    (17, 'BG'),
    (18, 'KH'),
    (19, 'CM'),
    (20, 'CA'),
    (21, 'TD'),
    (22, 'CL'),
    (23, 'CN'),
    (24, 'CO'),
    (25, 'CD'),
    (26, 'CZ'),
    (27, 'DO'),
    (28, 'EC'),
    (29, 'EG'),
    (30, 'EE'),
    (31, 'ET'),
    (32, 'FO'),
    (33, 'FI'),
    (34, 'FR'),
    (35, 'GF'),
    (36, 'PF'),
    (37, 'GM'),
    (38, 'DE'),
    (39, 'GR'),
    (40, 'GL'),
    (41, 'VA'),
    (42, 'HK'),
    (43, 'HU'),
    (44, 'IN'),
    (45, 'ID'),
    (46, 'IR'),
    (47, 'IQ'),
    (48, 'IL'),
    (49, 'IT'),
    (50, 'JP'),
    (52, 'KE'),
    (53, 'KW'),
    (54, 'LV'),
    (55, 'LI'),
    (56, 'LT'),
    (57, 'MG'),
    (58, 'MW'),
    (59, 'MY'),
    (60, 'MX'),
    (61, 'MD'),
    (62, 'MA'),
    (63, 'MZ'),
    (64, 'MM'),
    (65, 'NR'),
    (66, 'NP'),
    (67, 'NL'),
    (68, 'NZ'),
    (69, 'NG'),
    (70, 'KP'),
    (71, 'OM'),
    (72, 'PK'),
    (73, 'PY'),
    (74, 'PE'),
    (75, 'PH'),
    (76, 'PL'),
    (77, 'PR'),
    (78, 'RO'),
    (79, 'RE'),
    (80, 'RU'),
    (81, 'VC'),
    (82, 'SA'),
    (83, 'SN'),
    (84, 'SK'),
    (85, 'ZA'),
    (86, 'KR'),
    (87, 'ES'),
    (88, 'LK'),
    (89, 'SD'),
    (90, 'SE'),
    (91, 'CH'),
    (92, 'TW'),
    (93, 'TZ'),
    (94, 'TH'),
    (95, 'TO'),
    (96, 'TN'),
    (97, 'TR'),
    (98, 'TM'),
    (99, 'TV'),
    (100, 'UA'),
    (101, 'AE'),
    (102, 'GB'),
    (103, 'US'),
    (104, 'VE'),
    (105, 'VN'),
    (106, 'VI'),
    (107, 'YE'),
    (108, 'RS'),
    (109, 'ZM'),
    (51, 'KZ');

INSERT INTO geo.country (id, version, created_at, updated_at, iso_code, name)
SELECT c.country_id, 0, c.last_update, c.last_update, i.iso_code, c.country
FROM client.country c JOIN geo.tmp_iso_pays i ON i.country_id = c.country_id;

INSERT INTO geo.city (id, version, created_at, updated_at, name, country_id)
SELECT city_id, 0, last_update, last_update, city, country_id
FROM client.city;

-- GEOMETRY (POINT, SRID 0 : X = longitude, Y = latitude) -> latitude / longitude décimales.
-- Contrôle qualité : certains points du dump sont corrompus (ex. X = 766456911) ou à (0,0) :
-- ils sont rejetés (NULL) au lieu d'être importés. '' -> NULL pour les champs texte.
INSERT INTO geo.address (id, version, created_at, updated_at, line1, line2, district, postal_code, city_id, latitude, longitude)
SELECT address_id, 0, last_update, last_update, address,
       NULLIF(TRIM(address2), ''), NULLIF(TRIM(district), ''), NULLIF(TRIM(postal_code), ''), city_id,
       IF(coord_valide, ROUND(ST_Y(location), 6), NULL),
       IF(coord_valide, ROUND(ST_X(location), 6), NULL)
FROM (SELECT a.*,
             ABS(ST_X(a.location)) <= 180 AND ABS(ST_Y(a.location)) <= 90
             AND NOT (ST_X(a.location) = 0 AND ST_Y(a.location) = 0) AS coord_valide
      FROM client.address a) AS src;

-- ------------------------------------------------------------------- catalog
INSERT INTO catalog.language (id, version, created_at, updated_at, code, name)
SELECT language_id, 0, last_update, last_update,
       CASE TRIM(name) WHEN 'English' THEN 'en' WHEN 'Italian' THEN 'it' WHEN 'Japanese' THEN 'ja'
                       WHEN 'Mandarin' THEN 'zh' WHEN 'French' THEN 'fr' WHEN 'German' THEN 'de' END,
       TRIM(name)
FROM stock.language;

INSERT INTO catalog.category (id, version, created_at, updated_at, name)
SELECT category_id, 0, last_update, last_update, name FROM stock.category;

INSERT INTO catalog.actor (id, version, created_at, updated_at, first_name, last_name)
SELECT actor_id, 0, last_update, last_update, first_name, last_name FROM stock.actor;

INSERT INTO catalog.film (id, version, created_at, updated_at, title, description, release_year, language_id,
                          original_language_id, length_minutes, replacement_cost, rating)
SELECT film_id, 0, last_update, last_update, title, description, release_year, language_id,
       original_language_id, length, replacement_cost, REPLACE(rating, '-', '_')   -- 'PG-13' -> 'PG_13'
FROM stock.film;

-- Colonne SET 'Trailers,Deleted Scenes' -> une ligne par bonus (1FN)
INSERT INTO catalog.film_feature (film_id, feature)
SELECT f.film_id, m.feature
FROM stock.film f
JOIN (SELECT 'Trailers' AS label, 'TRAILERS' AS feature
      UNION ALL SELECT 'Commentaries', 'COMMENTARIES'
      UNION ALL SELECT 'Deleted Scenes', 'DELETED_SCENES'
      UNION ALL SELECT 'Behind the Scenes', 'BEHIND_THE_SCENES') m
  ON FIND_IN_SET(m.label, f.special_features) > 0;

INSERT INTO catalog.film_actor (film_id, actor_id)       SELECT film_id, actor_id    FROM stock.film_actor;
INSERT INTO catalog.film_category (film_id, category_id) SELECT film_id, category_id FROM stock.film_category;

-- ------------------------------------------------------------------- retail : boutiques et personnel
-- manager_id renseigné APRÈS l'import du personnel (dépendance circulaire store <-> staff)
INSERT INTO retail.store (id, version, created_at, updated_at, code, name, address_id, phone, email,
                          currency, status, opened_on, manager_id)
SELECT s.store_id, 0, s.last_update, s.last_update,
       CONCAT('STORE-', LPAD(s.store_id, 2, '0')),
       CONCAT('Boutique ', ci.city),
       s.address_id, NULLIF(TRIM(a.phone), ''), NULL,
       @devise_historique, 'OPEN', NULL, NULL
FROM boutique.store s
JOIN client.address a ON a.address_id = s.address_id
JOIN client.city ci   ON ci.city_id = a.city_id;

-- Mots de passe : SHA-1 non salé impossible à convertir en BCrypt. On conserve l'empreinte
-- préfixée {legacy-sha1} (ou {reset-required} si absente) : l'application forcera sa
-- réinitialisation à la 1re connexion.
-- Photos (BLOB) : à exporter vers un stockage de fichiers, photo_url reste NULL ici.
INSERT INTO retail.employee (id, version, created_at, updated_at, first_name, last_name, email, phone, address_id,
                             username, password_hash, role, store_id, photo_url, active)
SELECT st.staff_id, 0, st.last_update, st.last_update, st.first_name, st.last_name,
       COALESCE(st.email, CONCAT(LOWER(st.username), '@boutique.local')),
       NULLIF(TRIM(a.phone), ''), st.address_id, st.username,
       IF(st.password IS NULL, '{reset-required}', CONCAT('{legacy-sha1}', st.password)),
       CASE WHEN EXISTS (SELECT 1 FROM boutique.store m WHERE m.manager_staff_id = st.staff_id)
            THEN 'MANAGER' ELSE 'CLERK' END,
       st.store_id, NULL, st.active
FROM boutique.staff st
JOIN client.address a ON a.address_id = st.address_id;

UPDATE retail.store ns
JOIN boutique.store s ON s.store_id = ns.id
SET ns.manager_id = s.manager_staff_id;

-- ------------------------------------------------------------------- crm
INSERT INTO crm.customer (id, version, created_at, updated_at, first_name, last_name, email, phone, address_id,
                          preferred_store_id, active, registered_on)
SELECT c.customer_id, 0, c.create_date, COALESCE(c.last_update, c.create_date), c.first_name, c.last_name,
       c.email, NULLIF(TRIM(a.phone), ''), c.address_id, c.store_id, c.active, DATE(c.create_date)
FROM client.customer c
JOIN client.address a ON a.address_id = c.address_id;

-- ------------------------------------------------------------------- retail : tarifs, exemplaires, locations
-- L'ancien prix unique devient le tarif de CHAQUE boutique ; ensuite chacune pourra le modifier.
INSERT INTO retail.rental_rate (version, created_at, updated_at, store_id, film_id, price, duration_days,
                                late_fee_per_day, valid_from, valid_to)
SELECT 0, @now, @now, s.store_id, f.film_id, f.rental_rate, f.rental_duration, @penalite_jour, '2005-01-01', NULL
FROM stock.film f CROSS JOIN boutique.store s;

-- Un exemplaire est RENTED s'il a une location sans date de retour
INSERT INTO retail.copy (id, version, created_at, updated_at, barcode, film_id, store_id, status, acquired_on)
SELECT i.inventory_id, 0, i.last_update, i.last_update,
       CONCAT('INV-', LPAD(i.inventory_id, 7, '0')), i.film_id, i.store_id,
       IF(EXISTS (SELECT 1 FROM boutique.rental r WHERE r.inventory_id = i.inventory_id AND r.return_date IS NULL),
          'RENTED', 'AVAILABLE'),
       DATE(i.last_update)
FROM stock.inventory i;

-- Échéance = date de location + durée du film ; pénalité = jours entamés de retard x tarif jour
INSERT INTO retail.rental (id, version, created_at, updated_at, copy_id, customer_id, store_id, employee_id,
                           rented_at, due_at, returned_at, return_store_id, return_employee_id,
                           price, late_fee_per_day, late_fee)
SELECT r.rental_id, 0, r.last_update, r.last_update, r.inventory_id, r.customer_id, i.store_id, r.staff_id,
       r.rental_date,
       r.rental_date + INTERVAL f.rental_duration DAY,
       r.return_date,
       IF(r.return_date IS NULL, NULL, i.store_id),
       NULL,
       f.rental_rate, @penalite_jour,
       CASE WHEN r.return_date IS NULL THEN NULL
            ELSE @penalite_jour * GREATEST(0, CEIL(TIMESTAMPDIFF(SECOND,
                     r.rental_date + INTERVAL f.rental_duration DAY, r.return_date) / 86400))
       END
FROM boutique.rental r
JOIN stock.inventory i ON i.inventory_id = r.inventory_id
JOIN stock.film f      ON f.film_id = i.film_id;

INSERT INTO retail.payment (id, version, created_at, updated_at, customer_id, rental_id, store_id, employee_id,
                            amount, currency, method, reference, paid_at)
SELECT p.payment_id, 0, COALESCE(p.last_update, p.payment_date), COALESCE(p.last_update, p.payment_date),
       p.customer_id, p.rental_id, st.store_id, p.staff_id,
       p.amount, @devise_historique, 'CASH', NULL, p.payment_date
FROM boutique.payment p
JOIN boutique.staff st ON st.staff_id = p.staff_id;

COMMIT;

-- ------------------------------------------------------------------- recherche plein texte
-- Remplace stock.film_text + ses 3 triggers : InnoDB indexe directement la table film.
SET @ft_existe = (SELECT COUNT(*) FROM information_schema.statistics
                  WHERE table_schema = 'catalog' AND table_name = 'film' AND index_name = 'ft_film_title_description');
SET @ddl = IF(@ft_existe = 0,
              'CREATE FULLTEXT INDEX ft_film_title_description ON catalog.film (title, description)',
              'DO 0');
PREPARE stmt FROM @ddl; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- ------------------------------------------------------------------- contrôles
SELECT 'pays'        AS donnee, (SELECT COUNT(*) FROM client.country)     AS ancien, (SELECT COUNT(*) FROM geo.country)     AS nouveau
UNION ALL SELECT 'villes',      (SELECT COUNT(*) FROM client.city),          (SELECT COUNT(*) FROM geo.city)
UNION ALL SELECT 'adresses',    (SELECT COUNT(*) FROM client.address),       (SELECT COUNT(*) FROM geo.address)
UNION ALL SELECT 'films',       (SELECT COUNT(*) FROM stock.film),           (SELECT COUNT(*) FROM catalog.film)
UNION ALL SELECT 'acteurs',     (SELECT COUNT(*) FROM stock.actor),          (SELECT COUNT(*) FROM catalog.actor)
UNION ALL SELECT 'film_actor',  (SELECT COUNT(*) FROM stock.film_actor),     (SELECT COUNT(*) FROM catalog.film_actor)
UNION ALL SELECT 'clients',     (SELECT COUNT(*) FROM client.customer),      (SELECT COUNT(*) FROM crm.customer)
UNION ALL SELECT 'boutiques',   (SELECT COUNT(*) FROM boutique.store),       (SELECT COUNT(*) FROM retail.store)
UNION ALL SELECT 'employes',    (SELECT COUNT(*) FROM boutique.staff),       (SELECT COUNT(*) FROM retail.employee)
UNION ALL SELECT 'exemplaires', (SELECT COUNT(*) FROM stock.inventory),      (SELECT COUNT(*) FROM retail.copy)
UNION ALL SELECT 'locations',   (SELECT COUNT(*) FROM boutique.rental),      (SELECT COUNT(*) FROM retail.rental)
UNION ALL SELECT 'paiements',   (SELECT COUNT(*) FROM boutique.payment),     (SELECT COUNT(*) FROM retail.payment)
UNION ALL SELECT 'CA total',    (SELECT SUM(amount) FROM boutique.payment),  (SELECT SUM(amount) FROM retail.payment);

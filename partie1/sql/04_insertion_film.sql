-- =====================================================================
-- 04_insertion_film.sql  —  Question I-2
-- Insertion d'un nouveau film dans stock.film, avec ses relations
-- (catégorie, acteurs, exemplaires) pour qu'il soit exploitable
-- par la boutique. Le tout dans UNE transaction : tout ou rien.
-- =====================================================================

START TRANSACTION;

INSERT INTO stock.film
    (title, description, release_year, language_id, original_language_id,
     rental_duration, rental_rate, length, replacement_cost, rating,
     special_features)
VALUES
    ('LA PIROGUE',
     'A Gripping Drama of a Fisherman who must Lead Thirty Migrants across the Atlantic Ocean',
     2012,
     (SELECT language_id FROM stock.language WHERE name = 'French'),
     NULL,
     5, 3.99, 87, 21.99, 'PG-13',
     'Trailers,Behind the Scenes');

-- Identifiant généré par AUTO_INCREMENT (1001 sur une base fraîchement restaurée)
SET @film_id = LAST_INSERT_ID();

-- Catégorie
INSERT INTO stock.film_category (film_id, category_id)
SELECT @film_id, category_id FROM stock.category WHERE name = 'Drama';

-- Distribution (acteurs existants de la base)
INSERT INTO stock.film_actor (actor_id, film_id)
SELECT actor_id, @film_id
FROM stock.actor
WHERE (first_name, last_name) IN (('PENELOPE','GUINESS'), ('NICK','WAHLBERG'), ('ED','CHASE'));

-- Deux exemplaires DVD dans chaque boutique
INSERT INTO stock.inventory (film_id, store_id)
SELECT @film_id, s.store_id
FROM boutique.store s
CROSS JOIN (SELECT 1 AS n UNION ALL SELECT 2) copies;

COMMIT;

-- ---------------------------------------------------------------------
-- Vérifications
-- ---------------------------------------------------------------------
SELECT film_id, title, release_year, rating FROM stock.film      WHERE film_id = @film_id;
SELECT *                                     FROM stock.film_text WHERE film_id = @film_id;
SELECT FID, title, category, price, actors   FROM stock.film_list WHERE FID = @film_id;
CALL stock.film_in_stock(@film_id, 1, @nb);
SELECT @nb AS exemplaires_disponibles_boutique_1;

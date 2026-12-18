-- =====================================================================
-- 05_demonstration_I3.sql  —  Question I-3 : preuves de l'explication
-- =====================================================================

-- 1) film_list n'est PAS une table : c'est une VUE (requête stockée, aucune donnée propre)
SELECT table_name, table_type
FROM information_schema.tables
WHERE table_schema = 'stock' AND table_name IN ('film', 'film_text', 'film_list');

-- 2) film_text est une vraie table, alimentée par des TRIGGERS posés sur stock.film
SELECT trigger_name, action_timing, event_manipulation, event_object_table
FROM information_schema.triggers
WHERE trigger_schema = 'stock';

-- 3) Le fichier de données ne contient AUCUN INSERT dans film_text, pourtant la table
--    contient une ligne par film : ce sont les triggers qui l'ont remplie à la restauration.
SELECT (SELECT COUNT(*) FROM stock.film) AS nb_film, (SELECT COUNT(*) FROM stock.film_text) AS nb_film_text;

-- 4) Les triggers suivent aussi les mises à jour et suppressions (test dans une transaction annulée)
START TRANSACTION;
UPDATE stock.film SET title = 'LA PIROGUE (VERSION RESTAUREE)' WHERE title = 'LA PIROGUE';
SELECT film_id, title FROM stock.film_text WHERE title LIKE 'LA PIROGUE%';
ROLLBACK;

-- 5) Intérêt de film_text : l'index FULLTEXT permet une recherche par pertinence
SELECT film_id, title,
       MATCH(title, description) AGAINST ('fisherman migrants') AS pertinence
FROM stock.film_text
WHERE MATCH(title, description) AGAINST ('fisherman migrants')
ORDER BY pertinence DESC
LIMIT 3;

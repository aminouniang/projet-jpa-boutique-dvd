-- =====================================================================
-- 03_correctif_fonctions.sql
-- Correctif post-restauration : la fonction stock.inventory_in_stock
-- référence les tables `rental` et `inventory` sans les qualifier.
-- Comme la fonction est créée dans le schéma `stock`, MySQL résout
-- `rental` en `stock.rental`, qui n'existe pas (la table est dans
-- `boutique`). Conséquence : CALL stock.film_in_stock(...) échoue avec
--   ERROR 1146 (42S02): Table 'stock.rental' doesn't exist
-- =====================================================================

DROP FUNCTION IF EXISTS stock.inventory_in_stock;

DELIMITER $$
CREATE FUNCTION stock.inventory_in_stock(p_inventory_id INT) RETURNS BOOLEAN
READS SQL DATA
BEGIN
    -- Un exemplaire est en stock s'il n'a aucune location en cours
    -- (aucune ligne de boutique.rental sans date de retour).
    RETURN NOT EXISTS (
        SELECT 1
        FROM boutique.rental r
        WHERE r.inventory_id = p_inventory_id
          AND r.return_date IS NULL
    );
END $$
DELIMITER ;

-- Le déclencheur upd_film compare avec != : si description passe de NULL
-- à une valeur (ou l'inverse), NULL != 'x' vaut NULL => film_text n'est
-- PAS mis à jour. On utilise l'opérateur NULL-safe <=>.
DROP TRIGGER IF EXISTS stock.upd_film;

DELIMITER ;;
CREATE TRIGGER stock.upd_film AFTER UPDATE ON stock.film FOR EACH ROW
BEGIN
    IF NOT (old.title <=> new.title)
       OR NOT (old.description <=> new.description)
       OR NOT (old.film_id <=> new.film_id)
    THEN
        UPDATE stock.film_text
           SET title = new.title,
               description = new.description,
               film_id = new.film_id
         WHERE film_id = old.film_id;
    END IF;
END;;
DELIMITER ;

-- =====================================================================
-- Procédures de stock : appel de fonction qualifié (stock.inventory_in_stock).
-- MySQL résout déjà un nom non qualifié dans le schéma de la routine, mais le
-- préfixe rend le code explicite et indépendant de tout USE.
-- =====================================================================
DROP PROCEDURE IF EXISTS stock.film_in_stock;
DROP PROCEDURE IF EXISTS stock.film_not_in_stock;

DELIMITER $$
CREATE PROCEDURE stock.film_in_stock(IN p_film_id INT, IN p_store_id INT, OUT p_film_count INT)
READS SQL DATA
BEGIN
    SELECT inventory_id
    FROM stock.inventory
    WHERE film_id = p_film_id
      AND store_id = p_store_id
      AND stock.inventory_in_stock(inventory_id);

    SELECT COUNT(*) INTO p_film_count
    FROM stock.inventory
    WHERE film_id = p_film_id
      AND store_id = p_store_id
      AND stock.inventory_in_stock(inventory_id);
END $$

CREATE PROCEDURE stock.film_not_in_stock(IN p_film_id INT, IN p_store_id INT, OUT p_film_count INT)
READS SQL DATA
BEGIN
    SELECT inventory_id
    FROM stock.inventory
    WHERE film_id = p_film_id
      AND store_id = p_store_id
      AND NOT stock.inventory_in_stock(inventory_id);

    SELECT COUNT(*) INTO p_film_count
    FROM stock.inventory
    WHERE film_id = p_film_id
      AND store_id = p_store_id
      AND NOT stock.inventory_in_stock(inventory_id);
END $$
DELIMITER ;

-- =====================================================================
-- Routines « client » de la base d'origine (Sakila), absentes de la sauvegarde,
-- réécrites pour le découpage en 3 schémas : toutes les tables sont qualifiées.
-- =====================================================================

-- Solde d'un client à une date : locations dues + pénalités de retard (1 / jour) - paiements.
DROP FUNCTION IF EXISTS client.get_customer_balance;
DELIMITER $$
CREATE FUNCTION client.get_customer_balance(p_customer_id INT, p_effective_date DATETIME)
RETURNS DECIMAL(10,2)
READS SQL DATA
BEGIN
    DECLARE v_rentfees DECIMAL(10,2);   -- DECIMAL(5,2) dans l'original : trop étroit
    DECLARE v_overfees INT;
    DECLARE v_payments DECIMAL(10,2);

    SELECT IFNULL(SUM(f.rental_rate), 0) INTO v_rentfees
    FROM boutique.rental r
    JOIN stock.inventory i ON i.inventory_id = r.inventory_id
    JOIN stock.film f      ON f.film_id = i.film_id
    WHERE r.rental_date <= p_effective_date
      AND r.customer_id = p_customer_id;

    -- CAST : rental_duration est UNSIGNED, la soustraction déborderait pour un retour en avance
    SELECT IFNULL(SUM(GREATEST(DATEDIFF(r.return_date, r.rental_date) - CAST(f.rental_duration AS SIGNED), 0)), 0)
      INTO v_overfees
    FROM boutique.rental r
    JOIN stock.inventory i ON i.inventory_id = r.inventory_id
    JOIN stock.film f      ON f.film_id = i.film_id
    WHERE r.rental_date <= p_effective_date
      AND r.customer_id = p_customer_id;

    SELECT IFNULL(SUM(p.amount), 0) INTO v_payments
    FROM boutique.payment p
    WHERE p.payment_date <= p_effective_date
      AND p.customer_id = p_customer_id;

    RETURN v_rentfees + v_overfees - v_payments;
END $$
DELIMITER ;

-- Meilleurs clients d'un mois : nombre d'achats ET montant supérieurs aux seuils.
-- Ajout d'un paramètre p_reference_date (NULL = aujourd'hui) : l'original prenait toujours
-- le mois précédent la date système, donc ne renvoyait jamais rien sur un historique de 2005.
DROP PROCEDURE IF EXISTS client.rewards_report;
DELIMITER $$
CREATE PROCEDURE client.rewards_report(IN  min_monthly_purchases       TINYINT UNSIGNED,
                                       IN  min_dollar_amount_purchased DECIMAL(10,2),
                                       IN  p_reference_date            DATE,
                                       OUT count_rewardees             INT)
READS SQL DATA
COMMENT 'Rapport des meilleurs clients du mois précédant la date de référence'
proc: BEGIN
    DECLARE last_month_start DATE;
    DECLARE last_month_end   DATE;

    IF min_monthly_purchases = 0 THEN
        SELECT 'Le nombre minimal d''achats mensuels doit être > 0' AS erreur;
        LEAVE proc;
    END IF;
    IF min_dollar_amount_purchased = 0.00 THEN
        SELECT 'Le montant minimal d''achats doit être > 0' AS erreur;
        LEAVE proc;
    END IF;

    SET last_month_start = DATE_FORMAT(DATE_SUB(IFNULL(p_reference_date, CURRENT_DATE()), INTERVAL 1 MONTH), '%Y-%m-01');
    SET last_month_end   = LAST_DAY(last_month_start);

    DROP TEMPORARY TABLE IF EXISTS client.tmp_rewardees;
    CREATE TEMPORARY TABLE client.tmp_rewardees (customer_id SMALLINT UNSIGNED NOT NULL PRIMARY KEY);

    INSERT INTO client.tmp_rewardees (customer_id)
    SELECT p.customer_id
    FROM boutique.payment p
    WHERE DATE(p.payment_date) BETWEEN last_month_start AND last_month_end
    GROUP BY p.customer_id
    HAVING SUM(p.amount) > min_dollar_amount_purchased
       AND COUNT(*) > min_monthly_purchases;

    SELECT COUNT(*) INTO count_rewardees FROM client.tmp_rewardees;

    SELECT c.*
    FROM client.tmp_rewardees t
    JOIN client.customer c ON c.customer_id = t.customer_id;

    DROP TEMPORARY TABLE client.tmp_rewardees;
END $$
DELIMITER ;

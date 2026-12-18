# Projet JEE / JPA — Boutique de DVD

**DIC2 GIT — École Polytechnique de Thiès — 2026/2027**
Mohamed Aminou Niang

Après un crash, une boutique de location de DVD doit restaurer sa base MySQL (schémas `client`, `boutique`, `stock`),
l'exploiter en JPA, puis évoluer vers un modèle **multi-boutiques** (Spring Boot + Angular).

## Organisation du dépôt

```
partie1/
├── sql/
│   ├── 01_schema.sql                 # structure fournie
│   ├── 02_data.sql                   # sauvegarde fournie
│   ├── 03_correctif_fonctions.sql    # corrige inventory_in_stock et upd_film, recrée get_customer_balance / rewards_report
│   ├── 04_insertion_film.sql         # I-2 : insertion d'un film (transaction)
│   └── 05_demonstration_I3.sql       # I-3 : preuves (vue, triggers, FULLTEXT)
└── TestJpa/                          # I-4 / I-5 : entités JPA + ListActeur
partie2/
├── gestion-boutiques/                # II-2 / II-3 : Spring Boot, nouveau modèle, API REST
├── migration/migrer_donnees.sql      # reprise des données de l'ancienne base
├── outils/schema_vers_graphviz.py    # II-4 : rétro-ingénierie du schéma -> PNG / PDF
└── diagramme/                        # schéma exporté (PNG + PDF) + DDL réellement généré par Hibernate
```

## Partie I — Restauration et JPA

```bash
mysql -u root -p < partie1/sql/01_schema.sql
mysql -u root -p < partie1/sql/02_data.sql
mysql -u root -p < partie1/sql/03_correctif_fonctions.sql
mysql -u root -p < partie1/sql/04_insertion_film.sql
mysql -u root -p < partie1/sql/05_demonstration_I3.sql
```

| Données restaurées | Lignes |
|---|---|
| films / acteurs / exemplaires | 1 000 / 200 / 4 581 |
| clients / locations / paiements | 599 / 16 044 / 16 044 |
| chiffre d'affaires (vue `sales_by_store`) | 67 406,56 |

Les fichiers fournis `01_schema.sql` et `02_data.sql` sont restaurés **tels quels** : testés sur une instance MySQL 8 neuve,
sans base par défaut, ils passent sans erreur (une clé étrangère non préfixée vise le schéma de sa table).
Toutes les corrections sont dans `03_correctif_fonctions.sql`.

**Anomalie détectée à la restauration** : `CALL stock.film_in_stock(1,1,@n)` échoue
(`Table 'stock.rental' doesn't exist`), car la fonction `inventory_in_stock`, créée dans `stock`,
désigne `rental` sans préciser son schéma (`boutique`). Corrigé dans `03_correctif_fonctions.sql`.

Lancer `ListActeur` (Java 17+, Maven) :

```bash
cd partie1/TestJpa
DB_USER=root DB_PASSWORD=motdepasse mvn -q compile exec:java
```

## Partie II — Modèle multi-boutiques

```bash
cd partie2/gestion-boutiques
DB_USER=root DB_PASSWORD=motdepasse mvn spring-boot:run   # crée geo, catalog, crm, retail + 18 tables
mysql -u root -p < ../migration/migrer_donnees.sql          # reprend les 16 044 locations, contrôle les totaux
mvn test                                                    # règles métier (location, retour, pénalités)
```

API REST (consommée par le front Angular sur `http://localhost:4200`) :

| Méthode | URL | Rôle |
|---|---|---|
| GET  | `/api/films?title=pirogue` | recherche paginée du catalogue |
| GET  | `/api/films/{id}/availability` | disponibilité d'un film dans **toutes** les boutiques |
| GET  | `/api/stores` | liste des boutiques |
| GET  | `/api/stores/{s}/films/{f}/availability` | disponibilité dans une boutique |
| POST | `/api/rentals` | location (tarif de la boutique, paiement mobile money possible) |
| POST | `/api/rentals/{id}/return` | retour, éventuellement dans une **autre** boutique, calcul des pénalités |
| GET  | `/api/customers/{id}/rentals/open` | locations en cours d'un client |

Variables d'environnement : `DB_URL`, `DB_USER`, `DB_PASSWORD`, `DDL_AUTO` (défaut `update`), `CORS_ORIGINS`.

Schéma rétro-ingénié avec MySQL Workbench (Database → Reverse Engineer) :

![Schéma Workbench](partie2/diagramme/workbench_multi_boutiques.png)

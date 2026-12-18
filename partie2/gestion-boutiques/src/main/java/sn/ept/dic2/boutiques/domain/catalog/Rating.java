package sn.ept.dic2.boutiques.domain.catalog;

/**
 * Classification MPAA. Stockée en VARCHAR et non en ENUM MySQL : ajouter une valeur
 * ne demande qu'une ligne de code, pas un ALTER TABLE qui reconstruit la table.
 */
public enum Rating {
    G, PG, PG_13, R, NC_17
}

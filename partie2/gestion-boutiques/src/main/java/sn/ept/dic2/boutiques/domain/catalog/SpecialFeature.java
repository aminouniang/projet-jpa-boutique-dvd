package sn.ept.dic2.boutiques.domain.catalog;

/**
 * Bonus d'un DVD. Remplace la colonne SET de MySQL (non atomique, donc hors 1FN)
 * par une table d'association catalog.film_feature.
 */
public enum SpecialFeature {
    TRAILERS, COMMENTARIES, DELETED_SCENES, BEHIND_THE_SCENES
}

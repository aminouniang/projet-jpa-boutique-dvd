package sn.ept.dic2.testjpa.entity;

import java.util.Arrays;

/** Bonus d'un DVD (valeurs de la colonne SET stock.film.special_features). */
public enum SpecialFeature {
    TRAILERS("Trailers"),
    COMMENTARIES("Commentaries"),
    DELETED_SCENES("Deleted Scenes"),
    BEHIND_THE_SCENES("Behind the Scenes");

    private final String label;

    SpecialFeature(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    public static SpecialFeature fromLabel(String label) {
        return Arrays.stream(values())
                .filter(f -> f.label.equals(label.trim()))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Bonus inconnu : " + label));
    }
}

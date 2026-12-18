package sn.ept.dic2.testjpa;

/**
 * Projection en lecture seule utilisée par {@link ListActeur} :
 * pas d'entité gérée par le contexte de persistance, donc pas de dirty checking.
 */
public record ActeurResume(Integer id, String prenom, String nom, Long nombreFilms) {
}

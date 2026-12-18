package sn.ept.dic2.testjpa;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;

import java.util.List;

/**
 * Question I-5 : affiche la liste des acteurs de la boutique.
 * <p>
 * Une seule requête JPQL (projection vers un record) : on récupère pour chaque acteur
 * son nombre de films, sans déclencher de chargement paresseux ni de problème N+1.
 */
public class ListActeur {

    private static final String JPQL = """
            SELECT new sn.ept.dic2.testjpa.ActeurResume(
                       a.id, a.firstName, a.lastName, COUNT(f))
            FROM Actor a
            LEFT JOIN a.films f
            GROUP BY a.id, a.firstName, a.lastName
            ORDER BY a.lastName, a.firstName
            """;

    public static void main(String[] args) {
        try (EntityManagerFactory emf = JpaUtil.createEntityManagerFactory();
             EntityManager em = emf.createEntityManager()) {

            List<ActeurResume> acteurs = em.createQuery(JPQL, ActeurResume.class).getResultList();
            afficher(acteurs);

            // Contrôle de cohérence avec une requête sur l'entité elle-même
            Long total = em.createQuery("SELECT COUNT(a) FROM Actor a", Long.class).getSingleResult();
            if (total != acteurs.size()) {
                throw new IllegalStateException("Incohérence : " + total + " acteurs en base, " + acteurs.size() + " affichés");
            }
        }
    }

    private static void afficher(List<ActeurResume> acteurs) {
        String ligne = "+------+----------------------+----------------------+--------+";
        System.out.println(ligne);
        System.out.printf("| %-4s | %-20s | %-20s | %6s |%n", "ID", "PRENOM", "NOM", "FILMS");
        System.out.println(ligne);
        for (ActeurResume a : acteurs) {
            System.out.printf("| %4d | %-20s | %-20s | %6d |%n", a.id(), a.prenom(), a.nom(), a.nombreFilms());
        }
        System.out.println(ligne);
        System.out.printf("%d acteurs%n", acteurs.size());
    }
}

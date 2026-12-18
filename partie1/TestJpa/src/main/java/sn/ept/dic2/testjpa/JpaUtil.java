package sn.ept.dic2.testjpa;

import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;

import java.util.HashMap;
import java.util.Map;

/**
 * Fabrique unique d'EntityManagerFactory (objet coûteux : un seul par application).
 * <p>
 * Les paramètres de connexion de persistence.xml peuvent être surchargés par les
 * variables d'environnement {@code DB_URL}, {@code DB_USER} et {@code DB_PASSWORD},
 * ce qui évite de committer un mot de passe dans le dépôt Git.
 */
public final class JpaUtil {

    public static final String PERSISTENCE_UNIT = "dvdPU";

    private JpaUtil() {
    }

    public static EntityManagerFactory createEntityManagerFactory() {
        Map<String, String> overrides = new HashMap<>();
        putIfPresent(overrides, "jakarta.persistence.jdbc.url", "DB_URL");
        putIfPresent(overrides, "jakarta.persistence.jdbc.user", "DB_USER");
        putIfPresent(overrides, "jakarta.persistence.jdbc.password", "DB_PASSWORD");
        return Persistence.createEntityManagerFactory(PERSISTENCE_UNIT, overrides);
    }

    private static void putIfPresent(Map<String, String> target, String property, String envVariable) {
        String value = System.getenv(envVariable);
        if (value != null && !value.isBlank()) {
            target.put(property, value);
        }
    }
}

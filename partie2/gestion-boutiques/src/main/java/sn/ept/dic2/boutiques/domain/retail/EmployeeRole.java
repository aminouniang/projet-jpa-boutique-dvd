package sn.ept.dic2.boutiques.domain.retail;

/** Rôle applicatif (sera exploité par Spring Security côté API / Angular). */
public enum EmployeeRole {
    /** Propriétaire : vision sur toutes les boutiques. */
    OWNER,
    /** Gérant d'une boutique. */
    MANAGER,
    /** Caissier / vendeur. */
    CLERK
}

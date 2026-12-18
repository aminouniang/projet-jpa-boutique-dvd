package sn.ept.dic2.boutiques.exception;

/** Violation d'une règle métier (exemplaire déjà loué, client inactif...) : HTTP 409. */
public class BusinessRuleException extends RuntimeException {

    public BusinessRuleException(String message) {
        super(message);
    }
}

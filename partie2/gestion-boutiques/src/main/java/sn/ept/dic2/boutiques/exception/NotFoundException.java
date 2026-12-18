package sn.ept.dic2.boutiques.exception;

/** Ressource introuvable : traduite en HTTP 404. */
public class NotFoundException extends RuntimeException {

    public NotFoundException(String message) {
        super(message);
    }

    public static NotFoundException of(String resource, Object id) {
        return new NotFoundException(resource + " introuvable : " + id);
    }
}

package sn.ept.dic2.testjpa.entity;

import java.util.Arrays;

/** Classification MPAA d'un film (colonne stock.film.rating). */
public enum Rating {
    G("G"), PG("PG"), PG_13("PG-13"), R("R"), NC_17("NC-17");

    private final String code;

    Rating(String code) {
        this.code = code;
    }

    public String getCode() {
        return code;
    }

    public static Rating fromCode(String code) {
        return Arrays.stream(values())
                .filter(r -> r.code.equals(code))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Classification inconnue : " + code));
    }
}

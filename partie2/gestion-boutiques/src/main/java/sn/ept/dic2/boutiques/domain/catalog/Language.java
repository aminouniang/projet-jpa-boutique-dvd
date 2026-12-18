package sn.ept.dic2.boutiques.domain.catalog;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.NotBlank;
import sn.ept.dic2.boutiques.domain.common.BaseEntity;

/**
 * Langue d'un film.
 */
@Entity
@Table(name = "language",
        catalog = "catalog",
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_language_code", columnNames = {"code"})
        })
public class Language extends BaseEntity {

    /** Code ISO 639 (fr, en, wo...). */
    @NotBlank
    @Column(name = "code", nullable = false, length = 3)
    private String code;

    @NotBlank
    @Column(name = "name", nullable = false, length = 40)
    private String name;

    public Language() {
        // constructeur sans argument requis par JPA
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    @Override
    public String toString() {
        return "Language{" +
                "id=" + getId() + ", " +
                "code=" + code + ", " +
                "name=" + name +
                '}';
    }
}

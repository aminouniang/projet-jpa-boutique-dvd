package sn.ept.dic2.boutiques.domain.geo;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import sn.ept.dic2.boutiques.domain.common.BaseEntity;

/**
 * Pays (schéma geo).
 */
@Entity
@Table(name = "country",
        catalog = "geo",
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_country_iso_code", columnNames = {"iso_code"}),
                @UniqueConstraint(name = "uk_country_name", columnNames = {"name"})
        })
public class Country extends BaseEntity {

    /** Code ISO 3166-1 alpha-2 (SN, FR, US...). */
    @NotBlank
    @Size(min = 2, max = 2)
    @Column(name = "iso_code", nullable = false, length = 2)
    private String isoCode;

    @NotBlank
    @Column(name = "name", nullable = false, length = 80)
    private String name;

    public Country() {
        // constructeur sans argument requis par JPA
    }

    public String getIsoCode() {
        return isoCode;
    }

    public void setIsoCode(String isoCode) {
        this.isoCode = isoCode;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    @Override
    public String toString() {
        return "Country{" +
                "id=" + getId() + ", " +
                "isoCode=" + isoCode + ", " +
                "name=" + name +
                '}';
    }
}

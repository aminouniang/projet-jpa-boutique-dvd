package sn.ept.dic2.boutiques.domain.geo;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.NotBlank;
import sn.ept.dic2.boutiques.domain.common.BaseEntity;

/**
 * Ville. Le couple (nom, pays) est unique : plus de doublons possibles.
 */
@Entity
@Table(name = "city",
        catalog = "geo",
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_city_name_country", columnNames = {"name", "country_id"})
        })
public class City extends BaseEntity {

    @NotBlank
    @Column(name = "name", nullable = false, length = 80)
    private String name;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "country_id", nullable = false, foreignKey = @ForeignKey(name = "fk_city_country"))
    private Country country;

    public City() {
        // constructeur sans argument requis par JPA
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Country getCountry() {
        return country;
    }

    public void setCountry(Country country) {
        this.country = country;
    }

    @Override
    public String toString() {
        return "City{" +
                "id=" + getId() + ", " +
                "name=" + name +
                '}';
    }
}

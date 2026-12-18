package sn.ept.dic2.testjpa.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDateTime;

/**
 * Pays (client.country).
 * Le schéma MySQL est déclaré via l'attribut {@code catalog} : pour MySQL, une base
 * (= schéma) correspond à un catalogue JDBC.
 */
@Entity
@Table(name = "country", catalog = "client")
public class Country {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "country_id", nullable = false, updatable = false)
    private Integer id;

    @Column(name = "country", nullable = false, length = 50)
    private String country;

    /** Géré par MySQL (DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP). */
    @Column(name = "last_update", insertable = false, updatable = false)
    private LocalDateTime lastUpdate;

    public Country() {
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getCountry() {
        return country;
    }

    public void setCountry(String country) {
        this.country = country;
    }

    public LocalDateTime getLastUpdate() {
        return lastUpdate;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        // instanceof (et non getClass()) + getter : compatible avec les proxys Hibernate
        if (!(o instanceof Country other)) {
            return false;
        }
        return id != null && id.equals(other.getId());
    }

    @Override
    public int hashCode() {
        // constante : reste stable avant/après la génération de l'identifiant
        return Country.class.hashCode();
    }

    @Override
    public String toString() {
        return "Country{" +
                "id=" + id + ", " +
                "country=" + country +
                '}';
    }
}

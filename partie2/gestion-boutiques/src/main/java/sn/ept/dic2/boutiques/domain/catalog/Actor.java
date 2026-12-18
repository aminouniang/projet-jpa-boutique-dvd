package sn.ept.dic2.boutiques.domain.catalog;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Index;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import java.util.HashSet;
import java.util.Set;
import sn.ept.dic2.boutiques.domain.common.BaseEntity;

/**
 * Acteur.
 */
@Entity
@Table(name = "actor",
        catalog = "catalog",
        indexes = {
                @Index(name = "idx_actor_last_name", columnList = "last_name")
        })
public class Actor extends BaseEntity {

    @NotBlank
    @Column(name = "first_name", nullable = false, length = 60)
    private String firstName;

    @NotBlank
    @Column(name = "last_name", nullable = false, length = 60)
    private String lastName;

    @ManyToMany(mappedBy = "actors")
    private Set<Film> films = new HashSet<>();

    public Actor() {
        // constructeur sans argument requis par JPA
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public Set<Film> getFilms() {
        return films;
    }

    @Override
    public String toString() {
        return "Actor{" +
                "id=" + getId() + ", " +
                "firstName=" + firstName + ", " +
                "lastName=" + lastName +
                '}';
    }
}

package sn.ept.dic2.testjpa.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import org.hibernate.annotations.Immutable;

/**
 * Copie de recherche plein texte de stock.film (stock.film_text), maintenue par les triggers
 * ins_film / upd_film / del_film : à considérer en LECTURE SEULE côté application.
 */
@Entity
@Table(name = "film_text", catalog = "stock")
@Immutable
public class FilmText {

    /** Pas d'AUTO_INCREMENT : la valeur est recopiée de film.film_id par les triggers. */
    @Id
    @Column(name = "film_id", nullable = false)
    private Integer id;

    @Column(name = "title", nullable = false, length = 255)
    private String title;

    @Column(name = "description", columnDefinition = "text")
    private String description;

    public FilmText() {
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        // instanceof (et non getClass()) + getter : compatible avec les proxys Hibernate
        if (!(o instanceof FilmText other)) {
            return false;
        }
        return id != null && id.equals(other.getId());
    }

    @Override
    public int hashCode() {
        // constante : reste stable avant/après la génération de l'identifiant
        return FilmText.class.hashCode();
    }

    @Override
    public String toString() {
        return "FilmText{" +
                "id=" + id + ", " +
                "title=" + title +
                '}';
    }
}

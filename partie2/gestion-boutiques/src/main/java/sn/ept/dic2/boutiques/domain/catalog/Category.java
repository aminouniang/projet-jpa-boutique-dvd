package sn.ept.dic2.boutiques.domain.catalog;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.NotBlank;
import sn.ept.dic2.boutiques.domain.common.BaseEntity;

/**
 * Catégorie (genre) de film.
 */
@Entity
@Table(name = "category",
        catalog = "catalog",
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_category_name", columnNames = {"name"})
        })
public class Category extends BaseEntity {

    @NotBlank
    @Column(name = "name", nullable = false, length = 40)
    private String name;

    public Category() {
        // constructeur sans argument requis par JPA
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    @Override
    public String toString() {
        return "Category{" +
                "id=" + getId() + ", " +
                "name=" + name +
                '}';
    }
}

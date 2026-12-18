package sn.ept.dic2.boutiques.domain.catalog;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import java.math.BigDecimal;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.Set;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import sn.ept.dic2.boutiques.domain.common.BaseEntity;

/**
 * Film du catalogue, COMMUN à toutes les boutiques.
 * <p>
 * Le prix et la durée de location ne sont plus ici : chaque boutique fixe ses propres
 * tarifs (voir {@link sn.ept.dic2.boutiques.domain.retail.RentalRate}).
 * La table film_text et ses triggers disparaissent : un index FULLTEXT InnoDB sur (title, description),
 * posé par le script de migration, les remplace.
 */
@Entity
@Table(name = "film",
        catalog = "catalog",
        indexes = {
                @Index(name = "idx_film_title", columnList = "title")
        })
public class Film extends BaseEntity {

    @NotBlank
    @Column(name = "title", nullable = false, length = 255)
    private String title;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Min(1888)
    @Column(name = "release_year")
    private Short releaseYear;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "language_id", nullable = false, foreignKey = @ForeignKey(name = "fk_film_language"))
    private Language language;

    @ManyToOne(fetch = FetchType.LAZY, optional = true)
    @JoinColumn(name = "original_language_id", foreignKey = @ForeignKey(name = "fk_film_original_language"))
    private Language originalLanguage;

    @Positive
    @Column(name = "length_minutes")
    private Integer lengthMinutes;

    /** Prix de remplacement d'un DVD perdu / abîmé. */
    @PositiveOrZero
    @Column(name = "replacement_cost", nullable = false, precision = 10, scale = 2)
    private BigDecimal replacementCost;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(name = "rating", length = 10)
    private Rating rating;

    /** Ancienne colonne SET : désormais une vraie table catalog.film_feature (1FN). */
    @ElementCollection(fetch = FetchType.LAZY)
    @CollectionTable(name = "film_feature", catalog = "catalog",
            joinColumns = @JoinColumn(name = "film_id", foreignKey = @ForeignKey(name = "fk_film_feature_film")))
    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(name = "feature", nullable = false, length = 30)
    private Set<SpecialFeature> specialFeatures = EnumSet.noneOf(SpecialFeature.class);

    @ManyToMany
    @JoinTable(name = "film_actor", catalog = "catalog",
            joinColumns = @JoinColumn(name = "film_id", foreignKey = @ForeignKey(name = "fk_film_actor_film")),
            inverseJoinColumns = @JoinColumn(name = "actor_id", foreignKey = @ForeignKey(name = "fk_film_actor_actor")))
    private Set<Actor> actors = new HashSet<>();

    @ManyToMany
    @JoinTable(name = "film_category", catalog = "catalog",
            joinColumns = @JoinColumn(name = "film_id", foreignKey = @ForeignKey(name = "fk_film_category_film")),
            inverseJoinColumns = @JoinColumn(name = "category_id", foreignKey = @ForeignKey(name = "fk_film_category_category")))
    private Set<Category> categories = new HashSet<>();

    public Film() {
        // constructeur sans argument requis par JPA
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

    public Short getReleaseYear() {
        return releaseYear;
    }

    public void setReleaseYear(Short releaseYear) {
        this.releaseYear = releaseYear;
    }

    public Language getLanguage() {
        return language;
    }

    public void setLanguage(Language language) {
        this.language = language;
    }

    public Language getOriginalLanguage() {
        return originalLanguage;
    }

    public void setOriginalLanguage(Language originalLanguage) {
        this.originalLanguage = originalLanguage;
    }

    public Integer getLengthMinutes() {
        return lengthMinutes;
    }

    public void setLengthMinutes(Integer lengthMinutes) {
        this.lengthMinutes = lengthMinutes;
    }

    public BigDecimal getReplacementCost() {
        return replacementCost;
    }

    public void setReplacementCost(BigDecimal replacementCost) {
        this.replacementCost = replacementCost;
    }

    public Rating getRating() {
        return rating;
    }

    public void setRating(Rating rating) {
        this.rating = rating;
    }

    public Set<SpecialFeature> getSpecialFeatures() {
        return specialFeatures;
    }

    public void setSpecialFeatures(Set<SpecialFeature> specialFeatures) {
        this.specialFeatures = specialFeatures;
    }

    public Set<Actor> getActors() {
        return actors;
    }

    public void setActors(Set<Actor> actors) {
        this.actors = actors;
    }

    public Set<Category> getCategories() {
        return categories;
    }

    public void setCategories(Set<Category> categories) {
        this.categories = categories;
    }

    public void addActor(Actor actor) {
        actors.add(actor);
        actor.getFilms().add(this);
    }

    public void addCategory(Category category) {
        categories.add(category);
    }

    @Override
    public String toString() {
        return "Film{" +
                "id=" + getId() + ", " +
                "title=" + title + ", " +
                "releaseYear=" + releaseYear + ", " +
                "lengthMinutes=" + lengthMinutes + ", " +
                "replacementCost=" + replacementCost + ", " +
                "rating=" + rating +
                '}';
    }
}

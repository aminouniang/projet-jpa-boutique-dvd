package sn.ept.dic2.boutiques.domain.retail;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import java.math.BigDecimal;
import java.time.LocalDate;
import sn.ept.dic2.boutiques.domain.catalog.Film;
import sn.ept.dic2.boutiques.domain.common.BaseEntity;

/**
 * Tarif de location d'un film DANS une boutique, avec période de validité.
 * <p>
 * Réponse à deux limites de l'ancien modèle : prix unique pour toutes les boutiques
 * (film.rental_rate) et absence d'historique des prix.
 */
@Entity
@Table(name = "rental_rate",
        catalog = "retail",
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_rental_rate_store_film_from", columnNames = {"store_id", "film_id", "valid_from"})
        })
public class RentalRate extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "store_id", nullable = false, foreignKey = @ForeignKey(name = "fk_rental_rate_store"))
    private Store store;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "film_id", nullable = false, foreignKey = @ForeignKey(name = "fk_rental_rate_film"))
    private Film film;

    /** Prix de la location pour toute la durée {@link #durationDays}. */
    @PositiveOrZero
    @Column(name = "price", nullable = false, precision = 10, scale = 2)
    private BigDecimal price;

    @Positive
    @Column(name = "duration_days", nullable = false)
    private short durationDays;

    /** Pénalité par jour de retard. */
    @PositiveOrZero
    @Column(name = "late_fee_per_day", nullable = false, precision = 10, scale = 2)
    private BigDecimal lateFeePerDay;

    @Column(name = "valid_from", nullable = false)
    private LocalDate validFrom;

    /** null = tarif en vigueur sans date de fin. */
    @Column(name = "valid_to")
    private LocalDate validTo;

    public RentalRate() {
        // constructeur sans argument requis par JPA
    }

    public Store getStore() {
        return store;
    }

    public void setStore(Store store) {
        this.store = store;
    }

    public Film getFilm() {
        return film;
    }

    public void setFilm(Film film) {
        this.film = film;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public short getDurationDays() {
        return durationDays;
    }

    public void setDurationDays(short durationDays) {
        this.durationDays = durationDays;
    }

    public BigDecimal getLateFeePerDay() {
        return lateFeePerDay;
    }

    public void setLateFeePerDay(BigDecimal lateFeePerDay) {
        this.lateFeePerDay = lateFeePerDay;
    }

    public LocalDate getValidFrom() {
        return validFrom;
    }

    public void setValidFrom(LocalDate validFrom) {
        this.validFrom = validFrom;
    }

    public LocalDate getValidTo() {
        return validTo;
    }

    public void setValidTo(LocalDate validTo) {
        this.validTo = validTo;
    }

    public boolean isValidOn(LocalDate date) {
        return !date.isBefore(validFrom) && (validTo == null || !date.isAfter(validTo));
    }

    @Override
    public String toString() {
        return "RentalRate{" +
                "id=" + getId() + ", " +
                "price=" + price + ", " +
                "durationDays=" + durationDays + ", " +
                "lateFeePerDay=" + lateFeePerDay + ", " +
                "validFrom=" + validFrom + ", " +
                "validTo=" + validTo +
                '}';
    }
}

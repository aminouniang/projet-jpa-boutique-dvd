package sn.ept.dic2.boutiques.domain.retail;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.NotBlank;
import java.time.LocalDate;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import sn.ept.dic2.boutiques.domain.catalog.Film;
import sn.ept.dic2.boutiques.domain.common.BaseEntity;

/**
 * Exemplaire physique d'un film (ancien stock.inventory).
 * <p>
 * Le statut rend la disponibilité lisible en une requête indexée ; le champ {@code @Version}
 * hérité garantit qu'un même exemplaire ne peut pas être loué deux fois simultanément.
 */
@Entity
@Table(name = "copy",
        catalog = "retail",
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_copy_barcode", columnNames = {"barcode"})
        },
        indexes = {
                @Index(name = "idx_copy_film_store_status", columnList = "film_id, store_id, status")
        })
public class Copy extends BaseEntity {

    /** Code-barres collé sur le boîtier : identifie l'exemplaire dans toute l'enseigne. */
    @NotBlank
    @Column(name = "barcode", nullable = false, length = 40)
    private String barcode;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "film_id", nullable = false, foreignKey = @ForeignKey(name = "fk_copy_film"))
    private Film film;

    /** Boutique où se trouve physiquement l'exemplaire (change lors d'un transfert ou d'un retour ailleurs). */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "store_id", nullable = false, foreignKey = @ForeignKey(name = "fk_copy_store"))
    private Store store;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(name = "status", nullable = false, length = 20)
    private CopyStatus status = CopyStatus.AVAILABLE;

    @Column(name = "acquired_on")
    private LocalDate acquiredOn;

    public Copy() {
        // constructeur sans argument requis par JPA
    }

    public String getBarcode() {
        return barcode;
    }

    public void setBarcode(String barcode) {
        this.barcode = barcode;
    }

    public Film getFilm() {
        return film;
    }

    public void setFilm(Film film) {
        this.film = film;
    }

    public Store getStore() {
        return store;
    }

    public void setStore(Store store) {
        this.store = store;
    }

    public CopyStatus getStatus() {
        return status;
    }

    public void setStatus(CopyStatus status) {
        this.status = status;
    }

    public LocalDate getAcquiredOn() {
        return acquiredOn;
    }

    public void setAcquiredOn(LocalDate acquiredOn) {
        this.acquiredOn = acquiredOn;
    }

    @Override
    public String toString() {
        return "Copy{" +
                "id=" + getId() + ", " +
                "barcode=" + barcode + ", " +
                "status=" + status + ", " +
                "acquiredOn=" + acquiredOn +
                '}';
    }
}

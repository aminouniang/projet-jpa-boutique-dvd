package sn.ept.dic2.boutiques.domain.geo;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import java.math.BigDecimal;
import sn.ept.dic2.boutiques.domain.common.BaseEntity;

/**
 * Adresse postale. Le téléphone n'est plus porté par l'adresse mais par la personne / la boutique.
 */
@Entity
@Table(name = "address",
        catalog = "geo")
public class Address extends BaseEntity {

    @NotBlank
    @Column(name = "line1", nullable = false, length = 120)
    private String line1;

    @Column(name = "line2", length = 120)
    private String line2;

    @Column(name = "district", length = 60)
    private String district;

    @Column(name = "postal_code", length = 12)
    private String postalCode;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "city_id", nullable = false, foreignKey = @ForeignKey(name = "fk_address_city"))
    private City city;

    /** Remplace la colonne GEOMETRY : portable (MySQL, PostgreSQL, H2) et directement exploitable par Angular/Leaflet. */
    @Column(name = "latitude", precision = 9, scale = 6)
    private BigDecimal latitude;

    @Column(name = "longitude", precision = 9, scale = 6)
    private BigDecimal longitude;

    public Address() {
        // constructeur sans argument requis par JPA
    }

    public String getLine1() {
        return line1;
    }

    public void setLine1(String line1) {
        this.line1 = line1;
    }

    public String getLine2() {
        return line2;
    }

    public void setLine2(String line2) {
        this.line2 = line2;
    }

    public String getDistrict() {
        return district;
    }

    public void setDistrict(String district) {
        this.district = district;
    }

    public String getPostalCode() {
        return postalCode;
    }

    public void setPostalCode(String postalCode) {
        this.postalCode = postalCode;
    }

    public City getCity() {
        return city;
    }

    public void setCity(City city) {
        this.city = city;
    }

    public BigDecimal getLatitude() {
        return latitude;
    }

    public void setLatitude(BigDecimal latitude) {
        this.latitude = latitude;
    }

    public BigDecimal getLongitude() {
        return longitude;
    }

    public void setLongitude(BigDecimal longitude) {
        this.longitude = longitude;
    }

    @Override
    public String toString() {
        return "Address{" +
                "id=" + getId() + ", " +
                "line1=" + line1 + ", " +
                "line2=" + line2 + ", " +
                "district=" + district + ", " +
                "postalCode=" + postalCode + ", " +
                "latitude=" + latitude + ", " +
                "longitude=" + longitude +
                '}';
    }
}

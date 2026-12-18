package sn.ept.dic2.boutiques.domain.retail;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import java.time.LocalDate;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import sn.ept.dic2.boutiques.domain.common.BaseEntity;
import sn.ept.dic2.boutiques.domain.geo.Address;

/**
 * Boutique de l'enseigne. Ajouter une boutique = insérer une ligne, sans toucher au schéma.
 */
@Entity
@Table(name = "store",
        catalog = "retail",
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_store_code", columnNames = {"code"}),
                @UniqueConstraint(name = "uk_store_manager", columnNames = {"manager_id"})
        })
public class Store extends BaseEntity {

    /** Code métier lisible, ex. "DKR-PLATEAU". */
    @NotBlank
    @Column(name = "code", nullable = false, length = 20)
    private String code;

    @NotBlank
    @Column(name = "name", nullable = false, length = 100)
    private String name;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "address_id", nullable = false, foreignKey = @ForeignKey(name = "fk_store_address"))
    private Address address;

    @Column(name = "phone", length = 30)
    private String phone;

    @Email
    @Column(name = "email", length = 120)
    private String email;

    /** Devise ISO 4217 : les boutiques peuvent être dans des pays différents. */
    @Column(name = "currency", nullable = false, length = 3, columnDefinition = "CHAR(3)")
    private String currency = "XOF";

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(name = "status", nullable = false, length = 20)
    private StoreStatus status = StoreStatus.OPEN;

    @Column(name = "opened_on")
    private LocalDate openedOn;

    /** Gérant ; nullable pour casser la dépendance circulaire Store <-> Employee à la création. */
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "manager_id", foreignKey = @ForeignKey(name = "fk_store_manager"))
    private Employee manager;

    public Store() {
        // constructeur sans argument requis par JPA
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Address getAddress() {
        return address;
    }

    public void setAddress(Address address) {
        this.address = address;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }

    public StoreStatus getStatus() {
        return status;
    }

    public void setStatus(StoreStatus status) {
        this.status = status;
    }

    public LocalDate getOpenedOn() {
        return openedOn;
    }

    public void setOpenedOn(LocalDate openedOn) {
        this.openedOn = openedOn;
    }

    public Employee getManager() {
        return manager;
    }

    public void setManager(Employee manager) {
        this.manager = manager;
    }

    @Override
    public String toString() {
        return "Store{" +
                "id=" + getId() + ", " +
                "code=" + code + ", " +
                "name=" + name + ", " +
                "phone=" + phone + ", " +
                "email=" + email + ", " +
                "currency=" + currency + ", " +
                "status=" + status + ", " +
                "openedOn=" + openedOn +
                '}';
    }
}

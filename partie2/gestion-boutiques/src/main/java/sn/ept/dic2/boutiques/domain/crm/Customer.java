package sn.ept.dic2.boutiques.domain.crm;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import java.time.LocalDate;
import sn.ept.dic2.boutiques.domain.common.BaseEntity;
import sn.ept.dic2.boutiques.domain.geo.Address;
import sn.ept.dic2.boutiques.domain.retail.Store;

/**
 * Client de l'enseigne (schéma crm). Un seul compte client pour l'ensemble des boutiques.
 */
@Entity
@Table(name = "customer",
        catalog = "crm",
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_customer_email", columnNames = {"email"})
        },
        indexes = {
                @Index(name = "idx_customer_last_name", columnList = "last_name")
        })
public class Customer extends BaseEntity {

    @NotBlank
    @Column(name = "first_name", nullable = false, length = 60)
    private String firstName;

    @NotBlank
    @Column(name = "last_name", nullable = false, length = 60)
    private String lastName;

    @Email
    @Column(name = "email", length = 120)
    private String email;

    @Column(name = "phone", length = 30)
    private String phone;

    @ManyToOne(fetch = FetchType.LAZY, optional = true)
    @JoinColumn(name = "address_id", foreignKey = @ForeignKey(name = "fk_customer_address"))
    private Address address;

    /** Boutique habituelle, à titre indicatif : un client peut louer dans TOUTES les boutiques. */
    @ManyToOne(fetch = FetchType.LAZY, optional = true)
    @JoinColumn(name = "preferred_store_id", foreignKey = @ForeignKey(name = "fk_customer_preferred_store"))
    private Store preferredStore;

    @Column(name = "active", nullable = false)
    private boolean active = true;

    @Column(name = "registered_on", nullable = false)
    private LocalDate registeredOn;

    public Customer() {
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

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public Address getAddress() {
        return address;
    }

    public void setAddress(Address address) {
        this.address = address;
    }

    public Store getPreferredStore() {
        return preferredStore;
    }

    public void setPreferredStore(Store preferredStore) {
        this.preferredStore = preferredStore;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public LocalDate getRegisteredOn() {
        return registeredOn;
    }

    public void setRegisteredOn(LocalDate registeredOn) {
        this.registeredOn = registeredOn;
    }

    @Override
    public String toString() {
        return "Customer{" +
                "id=" + getId() + ", " +
                "firstName=" + firstName + ", " +
                "lastName=" + lastName + ", " +
                "email=" + email + ", " +
                "phone=" + phone + ", " +
                "active=" + active + ", " +
                "registeredOn=" + registeredOn +
                '}';
    }
}

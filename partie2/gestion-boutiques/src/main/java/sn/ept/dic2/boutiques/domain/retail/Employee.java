package sn.ept.dic2.boutiques.domain.retail;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import sn.ept.dic2.boutiques.domain.common.BaseEntity;
import sn.ept.dic2.boutiques.domain.geo.Address;

/**
 * Employé (ancien boutique.staff).
 */
@Entity
@Table(name = "employee",
        catalog = "retail",
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_employee_username", columnNames = {"username"}),
                @UniqueConstraint(name = "uk_employee_email", columnNames = {"email"})
        })
public class Employee extends BaseEntity {

    @NotBlank
    @Column(name = "first_name", nullable = false, length = 60)
    private String firstName;

    @NotBlank
    @Column(name = "last_name", nullable = false, length = 60)
    private String lastName;

    @NotBlank
    @Email
    @Column(name = "email", nullable = false, length = 120)
    private String email;

    @Column(name = "phone", length = 30)
    private String phone;

    @ManyToOne(fetch = FetchType.LAZY, optional = true)
    @JoinColumn(name = "address_id", foreignKey = @ForeignKey(name = "fk_employee_address"))
    private Address address;

    @NotBlank
    @Column(name = "username", nullable = false, length = 50)
    private String username;

    /** Empreinte BCrypt (60 car.) : remplace le SHA-1 non salé de l'ancien modèle. Jamais exposée. */
    @Column(name = "password_hash", nullable = false, length = 100)
    private String passwordHash;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(name = "role", nullable = false, length = 20)
    private EmployeeRole role;

    /** Boutique d'affectation (null pour le propriétaire, qui supervise toutes les boutiques). */
    @ManyToOne(fetch = FetchType.LAZY, optional = true)
    @JoinColumn(name = "store_id", foreignKey = @ForeignKey(name = "fk_employee_store"))
    private Store store;

    /** URL de la photo (stockage objet) au lieu d'un BLOB dans la table. */
    @Column(name = "photo_url", length = 255)
    private String photoUrl;

    @Column(name = "active", nullable = false)
    private boolean active = true;

    public Employee() {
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

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public EmployeeRole getRole() {
        return role;
    }

    public void setRole(EmployeeRole role) {
        this.role = role;
    }

    public Store getStore() {
        return store;
    }

    public void setStore(Store store) {
        this.store = store;
    }

    public String getPhotoUrl() {
        return photoUrl;
    }

    public void setPhotoUrl(String photoUrl) {
        this.photoUrl = photoUrl;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    @Override
    public String toString() {
        return "Employee{" +
                "id=" + getId() + ", " +
                "firstName=" + firstName + ", " +
                "lastName=" + lastName + ", " +
                "email=" + email + ", " +
                "phone=" + phone + ", " +
                "username=" + username + ", " +
                "role=" + role + ", " +
                "active=" + active +
                '}';
    }
}

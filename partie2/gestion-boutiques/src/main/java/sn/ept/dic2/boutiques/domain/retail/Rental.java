package sn.ept.dic2.boutiques.domain.retail;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.PositiveOrZero;
import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import sn.ept.dic2.boutiques.domain.common.BaseEntity;
import sn.ept.dic2.boutiques.domain.crm.Customer;

/**
 * Location d'un exemplaire.
 */
@Entity
@Table(name = "rental",
        catalog = "retail",
        indexes = {
                @Index(name = "idx_rental_customer", columnList = "customer_id"),
                @Index(name = "idx_rental_open", columnList = "copy_id, returned_at")
        })
public class Rental extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "copy_id", nullable = false, foreignKey = @ForeignKey(name = "fk_rental_copy"))
    private Copy copy;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "customer_id", nullable = false, foreignKey = @ForeignKey(name = "fk_rental_customer"))
    private Customer customer;

    /** Boutique où la location a été faite. */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "store_id", nullable = false, foreignKey = @ForeignKey(name = "fk_rental_store"))
    private Store store;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "employee_id", nullable = false, foreignKey = @ForeignKey(name = "fk_rental_employee"))
    private Employee employee;

    @Column(name = "rented_at", nullable = false)
    private Instant rentedAt;

    /** Date de retour prévue : figée à la location, le tarif pouvant changer ensuite. */
    @Column(name = "due_at", nullable = false)
    private Instant dueAt;

    @Column(name = "returned_at")
    private Instant returnedAt;

    /** Boutique de retour : un DVD loué à Thiès peut être rendu à Dakar. */
    @ManyToOne(fetch = FetchType.LAZY, optional = true)
    @JoinColumn(name = "return_store_id", foreignKey = @ForeignKey(name = "fk_rental_return_store"))
    private Store returnStore;

    @ManyToOne(fetch = FetchType.LAZY, optional = true)
    @JoinColumn(name = "return_employee_id", foreignKey = @ForeignKey(name = "fk_rental_return_employee"))
    private Employee returnEmployee;

    /** Prix appliqué au moment de la location (copie du tarif : historique fiable). */
    @PositiveOrZero
    @Column(name = "price", nullable = false, precision = 10, scale = 2)
    private BigDecimal price;

    @PositiveOrZero
    @Column(name = "late_fee_per_day", nullable = false, precision = 10, scale = 2)
    private BigDecimal lateFeePerDay;

    @PositiveOrZero
    @Column(name = "late_fee", precision = 10, scale = 2)
    private BigDecimal lateFee;

    public Rental() {
        // constructeur sans argument requis par JPA
    }

    public Copy getCopy() {
        return copy;
    }

    public void setCopy(Copy copy) {
        this.copy = copy;
    }

    public Customer getCustomer() {
        return customer;
    }

    public void setCustomer(Customer customer) {
        this.customer = customer;
    }

    public Store getStore() {
        return store;
    }

    public void setStore(Store store) {
        this.store = store;
    }

    public Employee getEmployee() {
        return employee;
    }

    public void setEmployee(Employee employee) {
        this.employee = employee;
    }

    public Instant getRentedAt() {
        return rentedAt;
    }

    public void setRentedAt(Instant rentedAt) {
        this.rentedAt = rentedAt;
    }

    public Instant getDueAt() {
        return dueAt;
    }

    public void setDueAt(Instant dueAt) {
        this.dueAt = dueAt;
    }

    public Instant getReturnedAt() {
        return returnedAt;
    }

    public void setReturnedAt(Instant returnedAt) {
        this.returnedAt = returnedAt;
    }

    public Store getReturnStore() {
        return returnStore;
    }

    public void setReturnStore(Store returnStore) {
        this.returnStore = returnStore;
    }

    public Employee getReturnEmployee() {
        return returnEmployee;
    }

    public void setReturnEmployee(Employee returnEmployee) {
        this.returnEmployee = returnEmployee;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public BigDecimal getLateFeePerDay() {
        return lateFeePerDay;
    }

    public void setLateFeePerDay(BigDecimal lateFeePerDay) {
        this.lateFeePerDay = lateFeePerDay;
    }

    public BigDecimal getLateFee() {
        return lateFee;
    }

    public void setLateFee(BigDecimal lateFee) {
        this.lateFee = lateFee;
    }

    private static final long SECONDS_PER_DAY = 86_400L;

    public boolean isReturned() {
        return returnedAt != null;
    }

    /**
     * Nombre de jours de retard à l'instant donné, tout jour entamé étant dû
     * (1 seconde de retard = 1 jour de pénalité).
     */
    public long lateDaysAt(Instant instant) {
        long secondsLate = Duration.between(dueAt, instant).getSeconds();
        return secondsLate <= 0 ? 0 : (secondsLate + SECONDS_PER_DAY - 1) / SECONDS_PER_DAY;
    }

    /**
     * Clôture la location : calcule la pénalité de retard et remet l'exemplaire en rayon
     * dans la boutique de retour.
     */
    public void close(Instant instant, Store store, Employee employee) {
        if (isReturned()) {
            throw new IllegalStateException("Location " + getId() + " déjà clôturée");
        }
        this.returnedAt = instant;
        this.returnStore = store;
        this.returnEmployee = employee;
        this.lateFee = lateFeePerDay.multiply(BigDecimal.valueOf(lateDaysAt(instant)));
        copy.setStore(store);
        copy.setStatus(CopyStatus.AVAILABLE);
    }

    @Override
    public String toString() {
        return "Rental{" +
                "id=" + getId() + ", " +
                "rentedAt=" + rentedAt + ", " +
                "dueAt=" + dueAt + ", " +
                "returnedAt=" + returnedAt + ", " +
                "price=" + price + ", " +
                "lateFeePerDay=" + lateFeePerDay + ", " +
                "lateFee=" + lateFee +
                '}';
    }
}

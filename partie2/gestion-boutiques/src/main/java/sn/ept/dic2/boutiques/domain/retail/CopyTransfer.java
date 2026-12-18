package sn.ept.dic2.boutiques.domain.retail;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.Instant;
import sn.ept.dic2.boutiques.domain.common.BaseEntity;

/**
 * Transfert d'un exemplaire entre deux boutiques : traçabilité du stock inter-boutiques.
 */
@Entity
@Table(name = "copy_transfer",
        catalog = "retail")
public class CopyTransfer extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "copy_id", nullable = false, foreignKey = @ForeignKey(name = "fk_copy_transfer_copy"))
    private Copy copy;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "from_store_id", nullable = false, foreignKey = @ForeignKey(name = "fk_copy_transfer_from_store"))
    private Store fromStore;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "to_store_id", nullable = false, foreignKey = @ForeignKey(name = "fk_copy_transfer_to_store"))
    private Store toStore;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "requested_by_id", nullable = false, foreignKey = @ForeignKey(name = "fk_copy_transfer_requested_by"))
    private Employee requestedBy;

    @Column(name = "shipped_at", nullable = false)
    private Instant shippedAt;

    @Column(name = "received_at")
    private Instant receivedAt;

    public CopyTransfer() {
        // constructeur sans argument requis par JPA
    }

    public Copy getCopy() {
        return copy;
    }

    public void setCopy(Copy copy) {
        this.copy = copy;
    }

    public Store getFromStore() {
        return fromStore;
    }

    public void setFromStore(Store fromStore) {
        this.fromStore = fromStore;
    }

    public Store getToStore() {
        return toStore;
    }

    public void setToStore(Store toStore) {
        this.toStore = toStore;
    }

    public Employee getRequestedBy() {
        return requestedBy;
    }

    public void setRequestedBy(Employee requestedBy) {
        this.requestedBy = requestedBy;
    }

    public Instant getShippedAt() {
        return shippedAt;
    }

    public void setShippedAt(Instant shippedAt) {
        this.shippedAt = shippedAt;
    }

    public Instant getReceivedAt() {
        return receivedAt;
    }

    public void setReceivedAt(Instant receivedAt) {
        this.receivedAt = receivedAt;
    }

    @Override
    public String toString() {
        return "CopyTransfer{" +
                "id=" + getId() + ", " +
                "shippedAt=" + shippedAt + ", " +
                "receivedAt=" + receivedAt +
                '}';
    }
}

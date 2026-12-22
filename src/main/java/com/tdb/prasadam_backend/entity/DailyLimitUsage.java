package com.tdb.prasadam_backend.entity;



import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(
        name = "daily_limit_usage",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_daily_limit_item_date",
                        columnNames = {"item_id", "collection_date"}
                )
        }
)
public class DailyLimitUsage {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "item_id", nullable = false)
    private PrasadamItem item;

    @Column(name = "collection_date", nullable = false)
    private LocalDate collectionDate;

    @Column(name = "reserved_quantity", nullable = false)
    private int reservedQuantity;

    public Long getId() {
        return id;
    }

    public PrasadamItem getItem() {
        return item;
    }

    public void setItem(PrasadamItem item) {
        this.item = item;
    }

    public LocalDate getCollectionDate() {
        return collectionDate;
    }

    public void setCollectionDate(LocalDate collectionDate) {
        this.collectionDate = collectionDate;
    }

    public int getReservedQuantity() {
        return reservedQuantity;
    }

    public void setReservedQuantity(int reservedQuantity) {
        this.reservedQuantity = reservedQuantity;
    }
}

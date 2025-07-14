package hac.project.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.*;
import jakarta.persistence.*;

/**
 * Represents a specific book that was purchased as part of a Purchase.
 * Includes a snapshot of the book's name and price at the time of purchase.
 */
@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class PurchasedBook {

    /**
     * Unique database identifier for the purchased book entry.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * The book that was purchased.
     * Fetched eagerly to allow direct access to book details.
     */
    @ManyToOne(fetch = FetchType.EAGER)
    private Book book;

    /**
     * Quantity of the book that was purchased.
     */
    private int quantity;

    /**
     * The purchase transaction this item belongs to.
     * Ignored in JSON serialization to avoid infinite recursion.
     */
    @ManyToOne
    @JsonIgnore
    private Purchase purchase;

    /**
     * Snapshot of the book's name at the time of purchase.
     * Used to preserve history even if the book name changes later.
     */
    private String bookNameSnapshot;

    /**
     * Snapshot of the book's price at the time of purchase.
     * Used for accurate billing and historical tracking.
     */
    private double priceSnapshot;

}

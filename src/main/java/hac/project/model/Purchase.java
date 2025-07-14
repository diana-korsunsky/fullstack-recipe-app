package hac.project.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import hac.project.enums.OrderStatus;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.*;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Represents a book purchase made by a user.
 * Includes metadata such as the buyer's name, time, items, status, and masked card digits.
 */
@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class Purchase {

    /**
     * Unique database identifier for the purchase.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Unique order number for display and tracking purposes.
     * Not updateable once set.
     */
    @Column(unique = true, updatable = false)
    private Long orderNumber;

    /**
     * The date and time when the purchase was made.
     */
    private LocalDateTime purchaseTime = LocalDateTime.now();

    /**
     * The user who made the purchase.
     * Fetch type is EAGER to avoid null values in views.
     * Sensitive fields are ignored in JSON serialization.
     */
    @ManyToOne(fetch = FetchType.EAGER)
    @JsonIgnoreProperties({
            "purchases", "email", "password", "role",
            "createdAt", "enabled", "ratings", "favoriteRecipes"
    })
    private UserInfo userInfo;

    /**
     * List of books included in the purchase.
     * Cascade type is ALL to persist purchased books with the purchase.
     */
    @OneToMany(mappedBy = "purchase", cascade = CascadeType.ALL)
    private List<PurchasedBook> items = new ArrayList<>();

    /**
     * Full name of the card owner, used for billing.
     */
    @NotBlank(message = "יש להזין שם של בעל הכרטיס")
    private String cardName;

    /**
     * Status of the order (e.g., pending, shipped, delivered).
     */
    @Enumerated(EnumType.STRING)
    private OrderStatus status = OrderStatus.PENDING;

    /**
     * Last 4 digits of the card used for the purchase.
     * Must be exactly 4 digits.
     */
    @Pattern(regexp = "\\d{4}", message = "יש להזין בדיוק 4 ספרות")
    @Column(length = 4, nullable = false)
    private String last4Digits;

    /**
     * Adds a purchased book to the list of items in the purchase.
     * @param item the book item to add
     */
    public void addItem(PurchasedBook item) {
        items.add(item);
    }

    /**
     * Calculates the total price of all items in the purchase.
     * Uses the snapshot price and quantity of each item.
     * @return total price rounded to 2 decimal places
     */
    public double getTotalPrice() {
        BigDecimal total = items.stream()
                .map(i -> BigDecimal.valueOf(i.getPriceSnapshot())
                        .multiply(BigDecimal.valueOf(i.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);

        return total.doubleValue(); // returns a clean double like 379.70
    }

}

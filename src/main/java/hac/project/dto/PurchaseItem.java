package hac.project.dto;

import hac.project.model.Book;
import lombok.*;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Data Transfer Object representing a single item in a purchase.
 * Each item contains a reference to a book and its purchased quantity.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class PurchaseItem {

    /**
     * The book associated with this purchase item.
     */
    private Book book;

    /**
     * The quantity of the book purchased.
     */
    private int quantity;

    /**
     * Calculates the total price for this item by multiplying
     * the book's price by the quantity purchased.
     * The result is rounded to 2 decimal places using HALF_UP mode.
     *
     * @return the total price as a double
     */
    public double getTotalPrice() {
        return BigDecimal.valueOf(book.getPrice())
                .multiply(BigDecimal.valueOf(quantity))
                .setScale(2, RoundingMode.HALF_UP)
                .doubleValue();
    }
}

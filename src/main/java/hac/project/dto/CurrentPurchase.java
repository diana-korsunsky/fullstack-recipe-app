package hac.project.dto;

import hac.project.model.Book;
import hac.project.model.Purchase;
import hac.project.model.PurchasedBook;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

/**
 * Represents the current purchase session for a user.
 * Used to manage a temporary list of selected books before completing checkout.
 * This object is typically stored in the user's session (e.g., via @SessionScope).
 */
public class CurrentPurchase {

    /**
     * List of items (books + quantity) in the current purchase.
     */
    private List<PurchaseItem> items = new ArrayList<>();

    /**
     * Adds a book to the current purchase.
     * If the book is already present, increases its quantity.
     *
     * @param book     the book to add
     * @param quantity the quantity to add
     */
    public void addBook(Book book, int quantity) {
        for (PurchaseItem item : items) {
            if (item.getBook().getId() == book.getId()) {
                item.setQuantity(item.getQuantity() + quantity);
                return;
            }
        }
        items.add(new PurchaseItem(book, quantity));
    }

    /**
     * Returns the list of all purchase items (book + quantity).
     *
     * @return list of PurchaseItem
     */
    public List<PurchaseItem> getItems() {
        return items;
    }

    /**
     * Returns the list of Book objects in the current purchase.
     * Quantity information is not included.
     *
     * @return list of Book
     */
    public List<Book> getBooks() {
        List<Book> books = new ArrayList<>();
        for (PurchaseItem item : items) {
            books.add(item.getBook());
        }
        return books;
    }

    /**
     * Updates the quantity of a book in the purchase.
     *
     * @param bookId   the ID of the book
     * @param quantity the new quantity
     */
    public void updateQuantity(Long bookId, int quantity) {
        for (PurchaseItem item : items) {
            if (item.getBook().getId() == bookId) {
                item.setQuantity(quantity);
                return;
            }
        }
    }

    /**
     * Removes a book from the purchase by its ID.
     *
     * @param bookId the ID of the book to remove
     */
    public void removeBook(Long bookId) {
        if (bookId == null) return;
        items.removeIf(item -> item.getBook().getId() == bookId);
    }

    /**
     * Calculates the total price of the current purchase.
     * Uses BigDecimal for accurate rounding to 2 decimal places.
     *
     * @return total price
     */
    public double getTotalPrice() {
        return items.stream()
                .map(i -> BigDecimal.valueOf(i.getTotalPrice()))
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP)
                .doubleValue();
    }

    /**
     * Clears all items from the purchase.
     */
    public void clear() {
        items.clear();
    }

    /**
     * Calculates the total quantity of books in the purchase.
     *
     * @return total number of books
     */
    public int getTotalQuantity() {
        return items.stream().mapToInt(PurchaseItem::getQuantity).sum();
    }

    /**
     * Removes a book from the purchase by its ID and returns true if it was removed.
     *
     * @param bookId the ID of the book
     * @return true if removed, false otherwise
     */
    public boolean deleteBookById(long bookId) {
        return items.removeIf(item -> item.getBook().getId() == bookId);
    }

    /**
     * Converts this CurrentPurchase object to a persistent Purchase entity.
     * Used before saving the purchase to the database.
     *
     * @return a fully populated Purchase entity
     */
    public Purchase toEntity() {
        Purchase purchase = new Purchase();
        for (PurchaseItem item : items) {
            PurchasedBook purchasedBook = new PurchasedBook();
            purchasedBook.setBook(item.getBook());
            purchasedBook.setQuantity(item.getQuantity());
            purchasedBook.setPurchase(purchase);
            purchasedBook.setBookNameSnapshot(item.getBook().getName());
            purchasedBook.setPriceSnapshot(item.getBook().getPrice());
            purchase.addItem(purchasedBook);
        }
        return purchase;
    }
}

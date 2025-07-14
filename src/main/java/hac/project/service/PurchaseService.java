package hac.project.service;

import hac.project.dto.CreditCardForm;
import hac.project.dto.CurrentPurchase;
import hac.project.dto.PurchaseItem;
import hac.project.enums.OrderStatus;
import hac.project.model.Book;
import hac.project.model.Purchase;
import hac.project.model.PurchasedBook;
import hac.project.model.UserInfo;
import hac.project.repo.PurchaseRepository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Service class that handles business logic related to purchases.
 */
@Service
public class PurchaseService {

    @Autowired
    private PurchaseRepository purchaseRepository;

    @Autowired
    private BookService bookService;

    /**
     * Saves a new purchase after validating stock and preparing the purchase details.
     *
     * @param currentPurchase the purchase details from the cart
     * @param user the user performing the purchase
     * @param cardForm credit card form with payment details
     * @return the saved Purchase entity
     * @throws IllegalStateException if stock is insufficient for any book
     */
    @Transactional
    public Purchase savePurchase(CurrentPurchase currentPurchase, UserInfo user, CreditCardForm cardForm) {
        // Check if all requested books are in stock
        for (PurchaseItem item : currentPurchase.getItems()) {
            Book book = bookService.getBookById(item.getBook().getId());
            int stockLeft = book.getStock() - item.getQuantity();

            if (stockLeft < 0) {
                throw new IllegalStateException("לא נשאר מספיק מלאי עבור הספר: " + book.getName());
            }
        }

        // Convert purchase data to entity and populate user and card data
        Purchase purchase = currentPurchase.toEntity();
        purchase.setUserInfo(user);
        purchase.setCardName(cardForm.getCardName());
        purchase.setLast4Digits(cardForm.getCardNumber().substring(cardForm.getCardNumber().length() - 4));
        purchase.setOrderNumber(purchaseRepository.findMaxOrderNumber() + 1);

        // Reduce stock for each purchased book
        for (PurchasedBook item : purchase.getItems()) {
            Book book = bookService.getBookById(item.getBook().getId());
            int stockLeft = book.getStock() - item.getQuantity();
            book.setStock(stockLeft);
            bookService.saveBook(book);
        }

        return purchaseRepository.save(purchase);
    }

    /**
     * Retrieves all purchases made by a specific user, ordered by time descending.
     *
     * @param userInfo the user whose purchases should be fetched
     * @return list of purchases by that user
     */
    public List<Purchase> findAllByUser(UserInfo userInfo) {
        return purchaseRepository.findAllByUserInfoOrderByPurchaseTimeDesc(userInfo);
    }

    /**
     * Retrieves all purchases in the system (admin access).
     *
     * @return list of all purchases
     */
    public List<Purchase> getAllPurchases() {
        return purchaseRepository.findAll();
    }

    /**
     * Retrieves all purchases made by a user with the given username.
     *
     * @param userName the username to search by
     * @return list of purchases for that user
     */
    public List<Purchase> getPurchasesByUserName(String userName) {
        return purchaseRepository.findAllByUserInfo_UserName(userName);
    }

    /**
     * Updates the order status (e.g., from PENDING to SHIPPED).
     *
     * @param id the ID of the purchase to update
     * @param newStatus the new status to set
     * @return ResponseEntity indicating success or failure with appropriate message and status
     */
    public ResponseEntity<String> updatePurchaseStatus(Long id, OrderStatus newStatus) {
        try {
            Purchase purchase = purchaseRepository.findById(id).orElse(null);
            if (purchase == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("ההזמנה לא נמצאה");
            }

            purchase.setStatus(newStatus);
            purchaseRepository.save(purchase);

            return ResponseEntity.ok("הסטטוס עודכן בהצלחה");

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("אירעה שגיאה בעת עדכון הסטטוס");
        }
    }

    /**
     * Counts how many orders are still in the PENDING status.
     *
     * @return number of pending orders
     */
    public long countPendingOrders() {
        return purchaseRepository.countByStatus(OrderStatus.PENDING);
    }
}

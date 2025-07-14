package hac.project.controllers.user;

import hac.project.dto.CurrentPurchase;
import hac.project.model.Book;
import hac.project.service.BookService;
import jakarta.annotation.Resource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Base64;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * REST controller for managing the shopping cart (current purchase) of the user.
 * Handles adding, updating, removing, and retrieving items in the cart.
 */
@RestController("UserCardRestController")
@RequestMapping("/user/card/api/")
public class CardRestController {

    @Autowired
    private BookService bookService;

    @Resource(name = "currentPurchase")
    private CurrentPurchase currentPurchase;

    /**
     * Updates the quantity of a specific book in the user's cart.
     *
     * @param payload a JSON object containing "bookId" and "quantity"
     * @return HTTP 200 on success, or appropriate error with message in Hebrew
     */
    @PostMapping("/update")
    public ResponseEntity<Map<String, Object>> updateQuantityInCart(@RequestBody Map<String, Object> payload) {
        Map<String, Object> response = new HashMap<>();

        try {
            Long bookId = Long.valueOf(payload.get("bookId").toString());
            int quantity = Integer.parseInt(payload.get("quantity").toString());

            Book book = bookService.getBookById(bookId);
            if (book == null) {
                response.put("success", false);
                response.put("error", "הספר לא נמצא");
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
            }

            if (quantity < 0) {
                response.put("success", false);
                response.put("error", "כמות לא יכולה להיות שלילית");
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
            }

            if (quantity > book.getStock()) {
                response.put("success", false);
                response.put("error", "אין מספיק מלאי עבור " + book.getName());
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
            }

            if (quantity == 0) {
                currentPurchase.removeBook(bookId);
            } else {
                currentPurchase.updateQuantity(bookId, quantity);
            }

            response.put("success", true);
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            response.put("success", false);
            response.put("error", "שגיאה בעדכון הכמות:" + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    /**
     * Adds a book to the user's cart with the given quantity.
     *
     * @param payload a JSON object containing "bookId" and "quantity"
     * @return HTTP 200 on success, or error message (in Hebrew) if failed
     */
    @PostMapping("/add")
    public ResponseEntity<Map<String, Object>> addBookToCart(@RequestBody Map<String, Object> payload) {
        Map<String, Object> response = new HashMap<>();
        try {
            Long bookId = Long.valueOf(payload.get("bookId").toString());
            int quantity = Integer.parseInt(payload.get("quantity").toString());

            Book book = bookService.getBookById(bookId);
            currentPurchase.addBook(book, quantity);
            if (book.getStock() == 0) {
                response.put("success", false);
                response.put("error", "הספר " + book.getName() + " אזל מהמלאי");
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
            }
            response.put("success", true);

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("error", "שגיאה בהוספת ספר לעגלה: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    /**
     * Returns the total quantity of items currently in the user's cart.
     *
     * @return a JSON response containing the item count or error
     */
    @GetMapping("/count")
    public ResponseEntity<Map<String, Object>> getItemCount() {
        Map<String, Object> response = new HashMap<>();
        try {
            if (currentPurchase == null || currentPurchase.getItems().isEmpty()) {
                response.put("success", true);
                response.put("count", 0);
                return ResponseEntity.ok(response);
            }

            int totalCount = currentPurchase.getTotalQuantity();

            response.put("success", true);
            response.put("count", totalCount);

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("error", "שגיאה בעת ספירת פריטים בסל");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    /**
     * Deletes a book from the user's cart by its ID.
     *
     * @param id the ID of the book to remove
     * @return HTTP 200 if removed, or 404 if not found in cart
     */
    @DeleteMapping("{id}")
    public ResponseEntity<?> deleteItem(@PathVariable long id) {
        boolean removed = currentPurchase.deleteBookById(id);

        if (removed) {
            return ResponseEntity.ok(Map.of("success", true));
        } else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("success", false, "error", "הספר לא נמצא בעגלה"));
        }
    }

    /**
     * Retrieves all items currently in the user's cart, including base64-encoded images.
     *
     * @return a JSON response with cart items, total price, total quantity, and images
     */
    @GetMapping("/items")
    public ResponseEntity<Map<String, Object>> getItems() {
        Map<String, Object> response = new HashMap<>();
        List<Book> books = currentPurchase.getBooks();
        Map<Long, String> images = new HashMap<>();
        try {
            for (Book book : books) {
                if (book.getImageFile() != null) {
                    String base64 = Base64.getEncoder().encodeToString(book.getImageFile());
                    images.put(book.getId(), base64);
                }
            }
            response.put("totalPrice", currentPurchase.getTotalPrice());
            response.put("count", currentPurchase.getTotalQuantity());
            response.put("items", currentPurchase.getItems());
            response.put("images", images);
            response.put("success", true);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("error", "שגיאה בעת עדכון סל הקניות");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
}

package hac.project.controllers;

//import hac.project.dto.CurrentPurchase;
import hac.project.dto.CurrentPurchase;
import hac.project.model.Book;
        import hac.project.service.BookService;
import hac.project.service.PurchaseService;
import hac.project.service.UserInfoService;
import jakarta.annotation.Resource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.Base64;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/card/api/")
public class CardRestController {

    @Autowired
    private BookService bookService;
    @Autowired
    private PurchaseService purchaseService;//עסקה
    @Autowired
    private UserInfoService userInfoService;

    @Resource(name = "currentPurchase")
    private CurrentPurchase currentPurchase;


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
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response); // 400
            }
            response.put("success", true);

            return ResponseEntity.ok(response); // 200 OK
        } catch (Exception e) {
            response.put("success", false);
            response.put("error", "שגיאה בהוספת ספר לעגלה: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response); // 500
        }
    }


    @GetMapping("/count")
    public ResponseEntity<Map<String, Object>> getItemCount() {
        Map<String, Object> response = new HashMap<>();
        try {
            int totalCount = currentPurchase.getTotalQuantity();
            response.put("success", true);
            response.put("count", totalCount);

            return ResponseEntity.ok(response); // HTTP 200
        } catch (Exception e) {
            response.put("success", false);
            response.put("error", "שגיאה בעת ספירת פריטים בסל");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response); // HTTP 500
        }
    }
    @DeleteMapping("{id}")
    public ResponseEntity<?> deleteItem(@PathVariable long id) {
        boolean removed= currentPurchase.deleteBookById(id);

        if (removed) {
            return ResponseEntity.ok(Map.of("success", true));
        } else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("success", false, "error", "הספר לא נמצא בעגלה"));
        }
    }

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
            response.put("success",true);
            return ResponseEntity.ok(response);
        }
        catch (Exception e) {
            response.put("success", false);
            response.put("error", "שגיאה בעת עדכון סל הקניות");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

}




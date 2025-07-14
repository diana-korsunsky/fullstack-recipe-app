package hac.project.controllers.user;

import hac.project.enums.RecipeMainCategory;
import hac.project.model.Book;
import hac.project.model.Purchase;
import hac.project.model.UserInfo;
import hac.project.service.BookService;
import hac.project.service.PurchaseService;
import hac.project.service.UserInfoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.Base64;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Controller for managing book-related pages and actions for the user.
 * Includes displaying available books, viewing order history, and showing book details.
 */

@Controller("UserBooksController")
@RequestMapping("/user/books/")
public class BooksController {

    @Autowired
    BookService bookService;

    @Autowired
    private UserInfoService userInfoService;

    @Autowired
    private PurchaseService purchaseService;

    /**
     * Displays the book store page with all active books for sale.
     * If an error message exists in the flash attributes, it is also displayed.
     *
     * @param model the model to pass data to the view
     * @param errorMessage optional error message passed as a flash attribute
     * @return the view name "user/books"
     */
    @GetMapping()
    public String booksForSale(Model model, @ModelAttribute("errorMessageInput") String errorMessage) {
        if (errorMessage != null && !errorMessage.isEmpty()) {
            model.addAttribute("errorMessage", errorMessage);
        }
        populateBooksAndImages(model);
        return "user/books";
    }

    /**
     * Displays the current user's order history.
     *
     * @param principal the authenticated user
     * @param model the model to pass data to the view
     * @return the view name "user/orderHistory"
     */
    @GetMapping("/orderHistory")
    public String viewUserOrders(Principal principal, Model model) {
        String username = principal.getName();
        UserInfo user = userInfoService.findByUserName(username);

        List<Purchase> purchases = purchaseService.findAllByUser(user);
        model.addAttribute("purchases", purchases);
        model.addAttribute("categories", RecipeMainCategory.values());

        return "user/orderHistory";
    }

    /**
     * Displays the details of a specific book based on the given book ID.
     *
     * @param bookId the ID of the book
     * @param model the model to pass data to the view
     * @return the view name "user/bookDetails"
     */
    @GetMapping("details")
    public String showBookDetails(@RequestParam("bookId") Long bookId, Model model) {
        Book book = bookService.getBookById(bookId);

        String image = null;
        if (book.getImageFile() != null) {
            image = Base64.getEncoder().encodeToString(book.getImageFile());
        }
        model.addAttribute("book", book);
        model.addAttribute("image", image);
        model.addAttribute("categories", RecipeMainCategory.values());

        return "user/bookDetails";
    }

    /**
     * Helper method to load all active books and their images into the model.
     * Used when displaying the book store page.
     *
     * @param model the model to populate with book and image data
     */
    private void populateBooksAndImages(Model model) {
        List<Book> books = bookService.getAllActiveBooks();
        Map<Long, String> images = new HashMap<>();

        for (Book book : books) {
            if (book.getImageFile() != null) {
                String base64 = Base64.getEncoder().encodeToString(book.getImageFile());
                images.put(book.getId(), base64);
            }
        }
        model.addAttribute("categories", RecipeMainCategory.values());
        model.addAttribute("books", books);
        model.addAttribute("images", images);
    }
}

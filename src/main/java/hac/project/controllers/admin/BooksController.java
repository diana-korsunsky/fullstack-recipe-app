package hac.project.controllers.admin;

import hac.project.model.Book;
import hac.project.service.BookService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;
import java.util.Base64;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Controller for administrative operations on books,
 * including listing, adding, editing, and image validation.
 */

@Controller("AdminBooksController")
public class BooksController {

    @Autowired
    private BookService bookService;

    /**
     * Displays the admin book management page with all active books.
     *
     * @param model the Spring model to populate with books and images
     * @return the "admin/manageBooks" view
     */
    @GetMapping("/admin/manageBooks")
    public String manageBooks(Model model) {
        populateBooksAndImages(model);
        return "admin/manageBooks";
    }

    /**
     * Displays the form for adding a new book.
     *
     * @param model the model to bind the new Book object
     * @return the "admin/addBook" view
     */
    @GetMapping("/admin/addBook")
    public String addBook(Model model) {
        model.addAttribute("book", new Book());
        return "admin/addBook";
    }

    /**
     * Displays the edit form for an existing book.
     *
     * @param id the ID of the book to edit
     * @param model the model to bind the book object
     * @return the "admin/editBook" view
     */
    @GetMapping("/admin/editBook/{id}")
    public String editBook(@PathVariable Long id, Model model) {
        model.addAttribute("book", bookService.getBookById(id));
        return "admin/editBook";
    }

    /**
     * Handles submission of book editing form.
     *
     * @param book the book object with updated fields
     * @param result validation result
     * @param model the model for rendering view
     * @return redirect to book management on success, or return to edit form with errors
     */
    @PostMapping("/admin/editBook")
    public String editBook(@Valid Book book,
                           BindingResult result,
                           Model model) {
        Book existing = bookService.getBookById(book.getId());

        if (existing == null) {
            model.addAttribute("Message", "הספר לא קיים במערכת");
            model.addAttribute("editMode", true);
            model.addAttribute("book", book);
            return "admin/editBook";
        }

        if (result.hasErrors()) {
            model.addAttribute("book", book);
            return "admin/editBook";
        }

        MultipartFile file = book.getImageFileUpload();
        if (file != null && !file.isEmpty()) {
            if (!isValidImageFile(book.getImageFileUpload(), existing, result)) {
                model.addAttribute("book", book);
                return "admin/editBook";
            }
        }

        existing.setName(book.getName());
        existing.setAuthor(book.getAuthor());
        existing.setCategory(book.getCategory());
        existing.setShortDescription(book.getShortDescription());
        existing.setFullDescription(book.getFullDescription());
        existing.setPrice(book.getPrice());
        existing.setStock(book.getStock());

        bookService.saveBook(existing);
        return "redirect:/admin/manageBooks";
    }

    /**
     * Handles submission of new book form.
     *
     * @param book the new book to add
     * @param result validation result
     * @param model the model for errors and data
     * @param redirectAttributes flash attributes for success messages
     * @return redirect to addBook on success, or return to form with errors
     */
    @PostMapping("/admin/addBook")
    public String addBook(@Valid Book book, BindingResult result, Model model, RedirectAttributes redirectAttributes) {
        if (!bookService.validateBookNameNotExists(book.getName())) {
            result.rejectValue("name", null, "הספר כבר קיים במערכת");
        }

        if (result.hasErrors()) {
            model.addAttribute("book", book);
            return "admin/addBook";
        }

        MultipartFile file = book.getImageFileUpload();

        if (file != null && !file.isEmpty()) {
            isValidImageFile(file, book, result);
        } else {
            result.rejectValue("imageFileUpload", null, "יש להעלות תמונה של הספר");
            model.addAttribute("book", book);
            return "admin/addBook";
        }

        try {
            bookService.saveBook(book);
        } catch (Exception e) {
            if (e.getMessage() != null && e.getMessage().contains("Packet for query is too large")) {
                model.addAttribute("errorMessageInput", "גודל הקובץ חורג מהמותר (עד 2MB)");
            } else {
                result.reject("book", "אירעה שגיאה בלתי צפויה בשמירת הספר");
                model.addAttribute("errorMessageInput", "אירעה שגיאה בלתי צפויה בשמירת הספר");
            }
            model.addAttribute("book", book);
            return "admin/addBook";
        }

        redirectAttributes.addFlashAttribute("successMessage", "הספר \"" + book.getName() + "\" התווסף בהצלחה");
        return "redirect:/admin/addBook";
    }

    /**
     * Validates the uploaded image file for size and format (PNG/JPG).
     *
     * @param file the uploaded image file
     * @param book the book object to assign image bytes if valid
     * @param result validation result to append errors
     * @return true if valid, false otherwise
     */
    private boolean isValidImageFile(MultipartFile file, Book book, BindingResult result) {
        try {
            long maxSize = 2 * 1024 * 1024;
            if (file.getSize() > maxSize) {
                result.rejectValue("imageFileUpload", null, "גודל הקובץ חורג מהמותר,נא לצרף קובץ בגודל עד 2MB");
                return false;
            }

            if (file.getContentType() == null ||
                    !(file.getContentType().equals("image/jpeg") || file.getContentType().equals("image/png"))) {
                result.rejectValue("imageFileUpload", null, "רק קבצי PNG או JPG מותרים");
                return false;
            }

            book.setImageFile(file.getBytes());
            return true;

        } catch (IOException e) {
            result.rejectValue("Message", "שגיאה בהעלאת קובץ");
            return false;
        }
    }

    /**
     * Loads all active books and their base64-encoded images into the model.
     *
     * @param model the model to populate with books and image strings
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
        model.addAttribute("books", books);
        model.addAttribute("images", images);
    }
}

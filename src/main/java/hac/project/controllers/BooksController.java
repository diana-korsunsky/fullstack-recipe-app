package hac.project.controllers;

import hac.project.enums.Role;
import hac.project.model.Book;
import hac.project.model.Ingredient;
import hac.project.model.UserInfo;
import hac.project.service.BookService;
import hac.project.service.IngredientService;
import hac.project.service.UserInfoService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller

public class BooksController {


    @Autowired
    private BookService bookService;

    @GetMapping("/manageBooks")
    public String manageBooks(Model model) {
        populateBooksAndImages(model);
        return "admin/manageBooks";
    }

    @GetMapping("/admin/book/fragment")
    public String getIngredientFragment(Model model) {
        populateBooksAndImages(model);
        return "admin/manageBooks :: booksGrid";
    }


    @GetMapping("/addBook")
    public String addBook(Model model) {
        model.addAttribute("book", new Book());

        return "admin/addBook";
    }

    @GetMapping("/editBook/{id}")
    public String editBook(@PathVariable Long id, Model model) {
        model.addAttribute("book", bookService.getBookById(id));
        return "admin/editBook";
    }

    @PostMapping("/editBook")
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

        return "redirect:/manageBooks";

    }

    @PostMapping("/addBook")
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
            isValidImageFile(file,book,result);
        }
        else {
            result.rejectValue("imageFileUpload", null, "יש להעלות תמונה של הספר");
            model.addAttribute("book", book);
            return "admin/addBook";
        }


        try {
            bookService.saveBook(book);
        } catch (Exception e) {
            if (e.getMessage() != null && e.getMessage().contains("Packet for query is too large")) {
                result.rejectValue("imageFileUpload", null, "גודל הקובץ חורג מהמותר (עד 1MB)");
                model.addAttribute("errorMessageInput", "גודל הקובץ חורג מהמותר (עד 2MB)");
            } else {
                result.reject("book", "אירעה שגיאה בלתי צפויה בשמירת הספר");
                model.addAttribute("errorMessageInput", "אירעה שגיאה בלתי צפויה בשמירת הספר");
            }
            model.addAttribute("book", book);
            return "admin/addBook";
        }


        redirectAttributes.addFlashAttribute("successMessage", "הספר \"" + book.getName() + "\" התווסף בהצלחה");
        return "redirect:/addBook";

    }


    private boolean isValidImageFile(MultipartFile file, Book book, BindingResult result) {
        try {
            long maxSize = 2 * 1024 * 1024;
            System.out.println("DEBUG >> גודל הקובץ שמתקבל: " + file.getSize() + " בייטים");
            System.out.println("DEBUG >> סוג הקובץ שמתקבל: " + file.getContentType());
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

    private void populateBooksAndImages(Model model) {
        List<Book> books = bookService.getAllBooks();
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
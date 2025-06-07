package hac.project.controllers;

import hac.project.enums.Role;
import hac.project.model.Book;
import hac.project.model.UserInfo;
import hac.project.service.BookService;
import hac.project.service.UserInfoService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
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
        return "admin/manageBooks";
    }

    @GetMapping("/addBook")
    public String addBook(Model model) {
        model.addAttribute("book", new Book()); // אובייקט ריק כדי לקשר לטופס

        return "admin/addBook";
    }



    @PostMapping("/addBook")
    public String addBook(@Valid Book book, BindingResult result, Model model, RedirectAttributes redirectAttributes){

        if (!bookService.validateBookNameNotExists(book.getName())) {
            result.rejectValue("name", null, "הספר כבר קיים במערכת");
        }

        if (result.hasErrors()) {
            model.addAttribute("book", book);
            return "admin/addBook"; // שם הדף (HTML) להצגה מחדש
        }

        try {
            if (book.getImageFileUpload() != null && !book.getImageFileUpload().isEmpty()) {
                book.setImageFile(book.getImageFileUpload().getBytes());
            }
        } catch (IOException e) {
            result.rejectValue("imageFileUpload", null, "שגיאה בהעלאת קובץ");
            return "admin/addBook";
        }

        bookService.saveBook(book);
        redirectAttributes.addFlashAttribute("successMessage", "הספר \"" + book.getName() + "\" התווסף בהצלחה");
        return "redirect:addBook";

    }

}

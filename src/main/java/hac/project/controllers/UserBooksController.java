package hac.project.controllers;

import hac.project.enums.RecipeMainCategory;
import hac.project.model.Book;
import hac.project.service.BookService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.Base64;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/user/books/")
public class UserBooksController {


    @GetMapping()
    public String booksForSale(Model model) {
        populateBooksAndImages(model);
        return "user/books";
    }

     @Autowired
     BookService bookService;
    private void populateBooksAndImages(Model model) {
        List<Book> books = bookService.getAllBooks();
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



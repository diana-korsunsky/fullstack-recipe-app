package hac.project.controllers;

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
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.security.Principal;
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

    @Autowired
    private UserInfoService userInfoService;

    @Autowired
    private PurchaseService purchaseService;

    @GetMapping("/orderHistory")
    public String viewUserOrders(Principal principal, Model model) {
        String username = principal.getName();
        UserInfo user = userInfoService.findByUserName(username);

        List<Purchase> purchases = purchaseService.findAllByUser(user);
        model.addAttribute("purchases", purchases);

        return "user/orderHistory";
    }


    @PostMapping("details")
    public String showBookDetails(@RequestParam("bookId") Long bookId, Model model) {
        Book book = bookService.getBookById(bookId);

        String image =  null;
        if (book.getImageFile() != null) {
            image = Base64.getEncoder().encodeToString(book.getImageFile());
        }
        model.addAttribute("book", book);
        model.addAttribute("image", image);

        return "user/bookDetails";
    }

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



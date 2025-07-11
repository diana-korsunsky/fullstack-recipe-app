package hac.project.controllers;

import hac.project.model.Book;
import hac.project.service.BookService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


@RestController
@RequestMapping("/admin/book")
public class AdminBooksRestController {
    @Autowired
    private BookService bookService;

    @DeleteMapping("{id}")
    public ResponseEntity<?> deleteBook(@PathVariable Long id) {
        Book book = bookService.getBookById(id);

        if (book == null) {
            throw new IllegalArgumentException("הספר לא נמצא");
        }
        book.setDeleted(true);
        bookService.saveBook(book);


//        bookService.deleteById(id);

        return ResponseEntity.ok().build();
    }
}
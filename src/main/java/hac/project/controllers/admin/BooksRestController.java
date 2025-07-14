package hac.project.controllers.admin;

import hac.project.model.Book;
import hac.project.service.BookService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST controller for administrative operations on books.
 * Currently supports soft-deleting a book by ID.
 */

@RestController("AdminBooksRestController")
@RequestMapping("/admin/book")
public class BooksRestController {

    @Autowired
    private BookService bookService;

    /**
     * Soft-deletes a book by setting its 'deleted' flag to true.
     *
     * @param id the ID of the book to delete
     * @return HTTP 200 OK if successful, or throws an exception if the book is not found
     * @throws IllegalArgumentException if the book with the given ID does not exist
     */
    @DeleteMapping("{id}")
    public ResponseEntity<?> deleteBook(@PathVariable Long id) {
        Book book = bookService.getBookById(id);

        if (book == null) {
            throw new IllegalArgumentException("הספר לא נמצא");
        }

        book.setDeleted(true);
        bookService.saveBook(book);

        return ResponseEntity.ok().build();
    }
}

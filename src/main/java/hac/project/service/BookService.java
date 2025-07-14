package hac.project.service;
import hac.project.model.Book;
import hac.project.repo.BookRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

/**
 * Service class for managing books in the system.
 * Provides methods for retrieving, validating, and saving book entities.
 */
@Service
public class BookService {

    @Autowired
    private BookRepository bookRepository;

    /**
     * Retrieves all books that are not marked as deleted.
     *
     * @return List of active (non-deleted) books.
     */
    public List<Book> getAllActiveBooks() {
        return bookRepository.findAllByDeletedFalse(); // Only books where deleted = false
    }

    /**
     * Retrieves a book by its ID.
     *
     * @param id The unique identifier of the book.
     * @return The book object if found.
     * @throws IllegalArgumentException if the book is not found.
     */
    public Book getBookById(Long id) {
        return bookRepository.findById(id).orElseThrow(() ->
                new IllegalArgumentException("ספר לא נמצא "));
    }

    /**
     * Checks whether a book name already exists in the system.
     *
     * @param name The name of the book to check.
     * @return true if the name does NOT exist (i.e., valid), false if it already exists.
     */
    public boolean validateBookNameNotExists(String name) {
        return !bookRepository.existsByName(name);
    }

    /**
     * Saves a book entity to the database.
     *
     * @param book The book object to be saved.
     * @return The saved book object.
     * @throws RuntimeException if an error occurs during saving.
     * @throws IllegalStateException if the book was not saved correctly.
     */
    public Book saveBook(Book book) {
        try {
            Book saved = bookRepository.save(book);
            if (saved != null && saved.getId() > 0) {
                return saved;
            } else {
                throw new IllegalStateException("הספר לא נשמר כראוי במערכת.");
            }
        } catch (Exception e) {
            throw new RuntimeException("אירעה שגיאה בעת שמירת הספר: " + e.getMessage(), e);
        }
    }
}

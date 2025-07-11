package hac.project.service;

import hac.project.model.Book;
import hac.project.model.UserInfo;
import hac.project.repo.BookRepository;
import hac.project.repo.IngredientRepository;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class BookService {
    @Autowired
    private BookRepository bookRepository;


    public void deleteById(Long id) {
        bookRepository.deleteById(id);
    }

    public List<Book> getAllBooks() {
        return bookRepository.findAll();
    }
    public List<Book> getAllActiveBooks() {
        return bookRepository.findAllByDeletedFalse(); // אם יש לך את השדה deleted
    }




    public Book getBookById(Long id) {
        return bookRepository.findById(id).orElseThrow(()->
                new IllegalArgumentException("ספר לא נמצא "));}

    public boolean validateBookNameNotExists(String name) {
        return !bookRepository.existsByName(name);
    }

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

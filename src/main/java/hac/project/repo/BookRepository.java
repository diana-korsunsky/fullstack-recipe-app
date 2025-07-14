package hac.project.repo;
import hac.project.model.Book;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;


public interface BookRepository extends JpaRepository<Book, Long> {
    boolean existsByName(String Name);

    List<Book> findAllByDeletedFalse();


}
package hac.project.model;

import hac.project.enums.BooksCategory;
import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.Serializable;

/**
 * Entity representing a book in the system.
 * This entity includes validation annotations to enforce data integrity.
 */
@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class Book implements Serializable {

    /** Unique identifier for the book (auto-generated) */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    /** The title of the book, must be unique and not blank */
    @NotBlank(message = "יש להזין שם של ספר")
    @Column(unique = true, nullable = false)
    private String name;

    /** The quantity of books in stock, must be a non-negative number */
    @Min(value = 0, message = "הכמות במלאי לא יכולה להיות שלילית")
    @NotNull(message = "יש להזין כמות רצוייה של ספרים")
    private Integer stock;

    /** Full description of the book (max 2000 characters) */
    @NotBlank(message = "נא להזין תיאור מלא של הספר")
    @Size(message = "התיאור המלא של הספר לא יכול לעלות על 2000 תווים", max = 2000)
    private String fullDescription;

    /** Short description of the book (max 200 characters) */
    @NotBlank(message = "נא להזין תיאור קצר של הספר")
    @Size(message = "התיאור הקצר של הספר לא יכול לעלות על 200 תווים", max = 200)
    private String shortDescription;

    /** Price of the book, must be a non-negative number */
    @Min(value = 0, message = "מחיר לא יכול להיות שלילי")
    @NotNull(message = "יש להזין מחיר")
    private double price;

    /** Category of the book (enum), must not be null */
    @NotNull(message = "יש להזין את הקטגוריה של הספר")
    @Enumerated(EnumType.STRING)
    private BooksCategory category;

    /** Name of the book's author */
    @NotBlank(message = "יש להזין את שם הסופר")
    private String author;

    /**
     * A temporary field for handling image file uploads.
     * Not persisted in the database.
     */
    @Transient
    private MultipartFile imageFileUpload;

    /**
     * The book's image file stored as a binary large object (BLOB).
     * Stored in the database.
     */
    @Lob
    @Column(columnDefinition = "LONGBLOB")
    private byte[] imageFile;

    /** Flag for soft-deletion. True if the book is marked as deleted. */
    private boolean deleted = false;
}

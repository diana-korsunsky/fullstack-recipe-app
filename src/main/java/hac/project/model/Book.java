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

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class Book implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    @NotBlank(message = "יש להזין שם של ספר")
    @Column(unique = true, nullable = false)
    private String name;

    @Min(value = 0, message = "הכמות במלאי לא יכולה להיות שלילית")
    @NotNull(message = "יש להזין כמות רצוייה של ספרים")
    private Integer stock;

    @NotBlank(message = "נא להזין תיאור מלא של הספר")
    @Size(message = "התיאור המלא של הספר לא יכול לעלות על 2000 תווים", max = 2000)
    private String fullDescription;

    @NotBlank(message = "נא להזין תיאור קצר של הספר")
    @Size(message = "התיאור הקצר של הספר לא יכול לעלות על 200 תווים", max = 200)
    private String shortDescription;

    @Min(value = 0, message = "מחיר לא יכול להיות שלילי")
    @NotNull(message = "יש להזין מחיר")
    private double price;

    @NotNull(message = "יש להזין את הקטגוריה של הספר")
    @Enumerated(EnumType.STRING)
    private BooksCategory category;

    @NotBlank(message = "יש להזין את שם הסופר")
    private String author;

    @Transient
    private MultipartFile imageFileUpload;

    @Lob
    @Column(columnDefinition = "LONGBLOB")
    private byte[] imageFile;

    private boolean deleted = false;

}

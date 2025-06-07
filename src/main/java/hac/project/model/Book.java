package hac.project.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.*;
import org.aspectj.bridge.IMessage;
import org.springframework.web.bind.annotation.RequestParam;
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

    @Size(message = "התיאור צריך להיות באורך של עד 100 תווים",max = 100)
    private String description;

    @Min(value = 0, message = "מחיר לא יכול להיות שלילי")
    @NotNull(message = "יש להזין מחיר")
    private double price;

    @NotBlank(message = "יש להזין את הקטגוריה של הספר")
    private String category;

    @NotBlank(message = "יש להזין את שם הסופר")
    private String author;

    @Transient
    private MultipartFile imageFileUpload;

    @Lob
    @Column(columnDefinition = "LONGBLOB")
    private byte[] imageFile;


}

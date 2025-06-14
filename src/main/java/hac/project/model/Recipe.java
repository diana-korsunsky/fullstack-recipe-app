package hac.project.model;

import hac.project.enums.RecipeSubCategory;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class Recipe {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    @Pattern(regexp = "^[ א-ת]+$", message = "יש להשתמש רק באותיות בעברית")
    @NotBlank(message = "יש להזין שם למתכון")
    private String name;


    @Size(message = "התיאור צריך להיות באורך של עד 250 תווים",max = 250)
    private String description;


    @Lob
    @NotBlank(message = "יש להזין לפחות שלב אחד באופן ההכנה")
    @Column(columnDefinition = "LONGTEXT")
    private String instructions;

    @Transient
    private MultipartFile imageFileUpload;

    @Lob
    @Column(columnDefinition = "LONGBLOB")
    private byte[] imageFile;



    @OneToMany(mappedBy = "recipe", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<RecipeIngredient> recipeIngredients;

    @Enumerated(EnumType.STRING)
    private RecipeSubCategory category;
}

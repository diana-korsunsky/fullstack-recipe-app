package hac.project.model;

import hac.project.enums.RecipeMainCategory;
import hac.project.enums.Role;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.*;
import org.springframework.web.multipart.MultipartFile;
import org.hibernate.annotations.Where;


import java.time.LocalDateTime;
import java.util.List;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
@Where(clause = "deleted = false")
public class Recipe {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    @Pattern(regexp = "^[ א-ת]+$", message = "יש להשתמש רק באותיות בעברית")
    @NotBlank(message = "יש להזין שם למתכון")
    private String name;

    private LocalDateTime createdAt;

    @PrePersist
    private void onCreate() {
        this.createdAt = LocalDateTime.now();
    }


    private LocalDateTime updatedAt;

    @PreUpdate
    private void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }


    private String createdBy;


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
    private List<RecipeRating> ratings;

    @OneToMany(mappedBy = "recipe", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<RecipeIngredient> recipeIngredients;

    @Enumerated(EnumType.STRING)
    private RecipeMainCategory category;


    @Column(nullable = false)
    private boolean deleted = false;

}

package hac.project.model;

import hac.project.enums.RecipeMainCategory;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.*;
import org.springframework.web.multipart.MultipartFile;
import org.hibernate.annotations.Where;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Entity representing a recipe created by users or administrators.
 * Includes metadata, image, ingredients, instructions, and ratings.
 */
@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString(exclude = {"ratings", "recipeIngredients", "imageFile"})
@Where(clause = "deleted = false") // Exclude soft-deleted recipes from queries
public class Recipe {

    /**
     * Unique ID for the recipe.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    /**
     * Name of the recipe (Hebrew letters only).
     */
    @Pattern(regexp = "^[ א-ת]+$", message = "יש להשתמש רק באותיות בעברית")
    @NotBlank(message = "יש להזין שם למתכון")
    private String name;

    /**
     * Timestamp when the recipe was created.
     */
    private LocalDateTime createdAt;

    /**
     * Automatically sets the creation time before persisting.
     */
    @PrePersist
    private void onCreate() {
        this.createdAt = LocalDateTime.now();
    }

    /**
     * Timestamp when the recipe was last updated.
     */
    private LocalDateTime updatedAt;

    /**
     * Automatically sets the updated time before update.
     */
    @PreUpdate
    private void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    /**
     * Username or identifier of the creator of the recipe.
     */
    private String createdBy;

    /**
     * Short description (max 250 characters).
     */
    @Size(message = "התיאור צריך להיות באורך של עד 250 תווים", max = 250)
    private String description;

    /**
     * Full instructions for preparing the recipe.
     * Must not be blank. Stored as long text.
     */
    @Lob
    @NotBlank(message = "יש להזין לפחות שלב אחד באופן ההכנה")
    @Column(columnDefinition = "LONGTEXT")
    private String instructions;

    /**
     * Uploaded image file from the frontend (not persisted).
     */
    @Transient
    private MultipartFile imageFileUpload;

    /**
     * Stored image binary data.
     */
    @Lob
    @Column(columnDefinition = "LONGBLOB")
    @Basic(fetch = FetchType.EAGER)
    private byte[] imageFile;

    /**
     * Ratings associated with the recipe.
     */
    @OneToMany(mappedBy = "recipe", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<RecipeRating> ratings;

    /**
     * List of ingredients used in this recipe.
     */
    @OneToMany(mappedBy = "recipe", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<RecipeIngredient> recipeIngredients;

    /**
     * Main category the recipe belongs to (e.g., Bakery, Main Dish).
     */
    @Enumerated(EnumType.STRING)
    private RecipeMainCategory category;

    /**
     * Flag indicating if the recipe is soft-deleted.
     */
    @Column(nullable = false)
    private boolean deleted = false;

}

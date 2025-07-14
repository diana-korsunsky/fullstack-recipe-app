package hac.project.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.*;

/**
 * Entity representing a user's rating for a specific recipe.
 */
@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class RecipeRating {

    /**
     * Unique identifier for the recipe rating.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * The rating value given by the user (between 1 and 5 stars).
     */
    @Min(1)
    @Max(5)
    private int rating;

    /**
     * The user who submitted the rating.
     * Marked with @JsonIgnore to avoid circular references in JSON serialization.
     */
    @ManyToOne(optional = false)
    @JsonIgnore
    private UserInfo user;

    /**
     * The recipe that was rated.
     * Marked with @JsonIgnore to prevent infinite loops during JSON serialization.
     */
    @ManyToOne(optional = false)
    @JsonIgnore
    private Recipe recipe;
}

package hac.project.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.*;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class RecipeRating {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Min(1)
    @Max(5)
    private int rating; // בין 1 ל־5 כוכבים

    @ManyToOne(optional = false)
    @JsonIgnore
    private UserInfo user;

    @ManyToOne(optional = false)
    @JsonIgnore // ← מונע לולאה
    private Recipe recipe;
}

package hac.project.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import hac.project.enums.Role;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Entity representing a user in the system, including authentication and profile information.
 */
@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class UserInfo implements Serializable {

    /**
     * Unique identifier for the user.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    /**
     * Unique username used for login.
     * Must be 5–10 characters long, using Hebrew/English letters or digits.
     */
    @Column(unique = true)
    @Size(message = "שם המשתמש חייב להכיל בין 5 ל-10 תווים", min = 5, max = 10)
    @NotBlank(message = "יש להזין שם משתמש")
    @Pattern(regexp = "^[א-תA-Za-z0-9]+$", message = "יש להשתמש רק באותיות בעברית, אנגלית או ספרות")
    private String userName;

    /**
     * Unique email address used for contact or login.
     */
    @Column(unique = true)
    @NotEmpty(message = "יש להזין כתובת מייל")
    @Email(message = "יש להזין כתובת מייל תקינה")
    private String email;

    /**
     * Encrypted password for the user.
     * Must be at least 6 characters long.
     */
    @NotBlank(message = "יש להזין סיסמה")
    @Size(min = 6, message = "הסיסמה חייבת להכיל לפחות 6 תווים")
    private String password;

    /**
     * Role assigned to the user (e.g., USER or ADMIN).
     */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Role role;

    /**
     * User's first name, in Hebrew only.
     */
    @NotBlank(message = "יש להזין שם פרטי")
    @Pattern(regexp = "^[א-ת ]+$", message = "יש לכתוב את השם הפרטי בעברית")
    private String firstName;

    /**
     * User's last name, in Hebrew only.
     */
    @NotBlank(message = "יש להזין שם משפחה")
    @Pattern(regexp = "^[א-ת ]+$", message = "יש לכתוב את השם המשפחה בעברית")
    private String lastName;

    /**
     * User's home address.
     */
    @NotBlank(message = "יש להזין כתובת מגורים")
    private String address;

    /**
     * The date and time the user was created.
     * Set automatically when the user is persisted.
     */
    private LocalDateTime createdAt;

    /**
     * Sets the creation timestamp before persisting the entity.
     */
    @PrePersist
    @Column(updatable = false)
    private void onCreate() {
        this.createdAt = LocalDateTime.now();
    }

    /**
     * All purchases made by the user.
     * Marked with @JsonIgnore to prevent infinite JSON loops.
     */
    @OneToMany(mappedBy = "userInfo", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonIgnore
    private Set<Purchase> purchases;

    /**
     * List of recipe ratings submitted by the user.
     */
    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<RecipeRating> ratings;

    /**
     * Set of recipes marked as favorites by the user.
     */
    @ManyToMany
    private Set<Recipe> favoriteRecipes = new HashSet<>();

    /**
     * Whether the user account is enabled (active).
     */
    private boolean enabled = true;
}

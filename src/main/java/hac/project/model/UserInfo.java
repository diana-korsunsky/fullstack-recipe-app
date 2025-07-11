package hac.project.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import hac.project.enums.Role;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class UserInfo implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    @Column(unique = true)
    @Size(message = "שם המשתמש חייב להכיל בין 5 ל-10 תווים", min = 5, max = 10)
    @NotBlank(message = "יש להזין שם משתמש")
    @Pattern(regexp = "^[א-תA-Za-z0-9]+$", message = "יש להשתמש רק באותיות בעברית, אנגלית או ספרות")
    private String userName;

    @Column(unique = true)
    @NotEmpty(message = "יש להזין כתובת מייל")
    @Email(message = "יש להזין כתובת מייל תקינה")
    private String email;

    @NotBlank(message = "יש להזין סיסמה")
    @Size(min = 6, message = "הסיסמה חייבת להכיל לפחות 6 תווים")
    private String password;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Role role;

    @NotBlank(message = "יש להזין שם פרטי")
    @Pattern(regexp = "^[א-ת ]+$", message = "יש לכתוב את השם הפרטי בעברית")
    private String firstName;

    @NotBlank(message = "יש להזין שם משפחה")
    @Pattern(regexp = "^[א-ת ]+$", message = "יש לכתוב את השם המשפחה בעברית")
    private String lastName;

    @NotBlank(message = "יש להזין כתובת מגורים")
    private String address;

    private LocalDateTime createdAt;

    @PrePersist
    @Column(updatable = false)
    private void onCreate() {
        this.createdAt = LocalDateTime.now();
    }


    @OneToMany(mappedBy = "userInfo", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonIgnore // ← כדי למנוע user → purchase → user ...
    private Set<Purchase> purchases;

    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<RecipeRating> ratings;

    @ManyToMany
    private Set<Recipe> favoriteRecipes = new HashSet<>();

    private boolean enabled = true;
}

package hac.project.model;

import hac.project.enums.Role;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;

import java.io.Serializable;
import java.time.LocalDateTime;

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

    private LocalDateTime createdAt;

    @PrePersist
    @Column(updatable = false)
    private void onCreate() {
        this.createdAt = LocalDateTime.now();
    }

    private boolean enabled = true;
}

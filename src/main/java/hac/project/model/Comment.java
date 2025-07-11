package hac.project.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.time.LocalDateTime;
@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class Comment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    @NotBlank(message = "התוכן לא יכול להיות ריק")
    @Size(message = "תוכן צריך להיות באורך של עד 250 תווים", max = 250)
    private String description;

    @ManyToOne

    private UserInfo user;

    @ManyToOne(cascade = CascadeType.MERGE)

    private Recipe recipe;

    // 💬 קשר של תגובת בן לתגובה אב (תגובה של אדמין או שרשור עתידי)
    @ManyToOne

    private Comment parent;

    @OneToMany(mappedBy = "parent", cascade = CascadeType.ALL, orphanRemoval = true)
    private java.util.List<Comment> replies = new java.util.ArrayList<>();

    @PrePersist
    @Column(updatable = false)
    private void onCreate() {
        this.createdAt = LocalDateTime.now();
    }

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    @PreUpdate
    private void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    @Column(nullable = false)
    private Boolean approved = false;

    @Column(nullable = false)
    private Boolean favorite = false;

    @Column(nullable = false)
    private Boolean deleted = false;

    // 🧠 אופציונלי: כדי לדעת אם זו תגובת אדמין (נוח בתצוגה)
    @Column(nullable = false)
    private Boolean adminReply = false;
}

package hac.project.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Entity representing a comment on a recipe, written by a user.
 * Supports nested replies (parent-child comment structure).
 */
@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class Comment {

    /** Unique identifier for the comment (auto-generated) */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    /** The content of the comment (up to 250 characters) */
    @NotBlank(message = "התוכן לא יכול להיות ריק")
    @Size(message = "תוכן צריך להיות באורך של עד 250 תווים", max = 250)
    private String description;

    /** The user who posted the comment */
    @ManyToOne
    private UserInfo user;

    /** The recipe that the comment is associated with */
    @ManyToOne(cascade = CascadeType.MERGE)
    private Recipe recipe;

    /** The parent comment if this is a reply; null if it's a root comment */
    @ManyToOne
    private Comment parent;

    /** Replies to this comment (if any), removed if parent is deleted */
    @OneToMany(mappedBy = "parent", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Comment> replies = new ArrayList<>();

    /** Timestamp when the comment was created (set automatically) */
    @PrePersist
    @Column(updatable = false)
    private void onCreate() {
        this.createdAt = LocalDateTime.now();
    }

    /** Timestamp of when the comment was created */
    private LocalDateTime createdAt;

    /** Timestamp of the last update to the comment */
    private LocalDateTime updatedAt;

    /** Automatically updates the updatedAt field before update */
    @PreUpdate
    private void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    /** Whether the comment is approved by an admin (default: false) */
    @Column(nullable = false)
    private Boolean approved = false;

    /** Whether the comment is marked as a favorite (default: false) */
    @Column(nullable = false)
    private Boolean favorite = false;

    /** Whether the comment is marked as deleted (soft delete) */
    @Column(nullable = false)
    private Boolean deleted = false;

    /** Whether this comment is an admin reply (default: false) */
    @Column(nullable = false)
    private Boolean adminReply = false;
}

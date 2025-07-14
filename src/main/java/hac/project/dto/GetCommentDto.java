package hac.project.dto;

import hac.project.enums.CommentStatus;
import lombok.*;

import java.time.LocalDateTime;

/**
 * Data Transfer Object (DTO) used for sending comment information to the client,
 * including metadata such as the user, creation time, and admin reply if exists.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class GetCommentDto {

    /**
     * The unique ID of the comment.
     */
    private Long commentId;

    /**
     * The content of the comment.
     */
    private String description;

    /**
     * The username of the person who submitted the comment.
     */
    private String userName;

    /**
     * The timestamp when the comment was created.
     */
    private LocalDateTime createdAt;

    /**
     * Indicates whether the comment was written by the currently logged-in user.
     */
    private boolean isMine;

    /**
     * Indicates whether the comment was marked as favorite by an admin.
     */
    private boolean favorite;

    /**
     * The admin reply to this comment, if one exists.
     * Represented recursively as another GetCommentDto.
     */
    private GetCommentDto adminReply;

    /**
     * The ID of the recipe that the comment is associated with.
     */
    private Long recipeId;

    /**
     * The name of the recipe that the comment is associated with.
     */
    private String recipeName;

    /**
     * The status of the comment (e.g., PENDING, APPROVED, DELETED).
     */
    private CommentStatus status;
}

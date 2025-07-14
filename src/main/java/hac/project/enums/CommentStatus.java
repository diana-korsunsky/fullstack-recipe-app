package hac.project.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * Enum representing the status of a user comment in the system.
 * This status determines how the comment should be displayed or handled.
 */
@AllArgsConstructor
@Getter
public enum CommentStatus {

    /**
     * The comment has been submitted but not yet reviewed by an admin.
     */
    PENDING,

    /**
     * The comment has been approved by an admin and is visible to users.
     */
    APPROVED,

    /**
     * The comment has been deleted or marked as removed (soft delete).
     */
    DELETED
}

package hac.project.dto;

import lombok.*;

/**
 * Data Transfer Object (DTO) representing an admin's reply to a user comment.
 * <p>
 * This DTO is typically used when an administrator submits a response to a specific user comment
 * by referencing the parent comment ID and providing the reply content.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AdminReplyDto {

    /**
     * The ID of the parent comment that the admin is replying to.
     */
    private Long parentId;

    /**
     * The textual content of the admin's reply.
     */
    private String description;
}

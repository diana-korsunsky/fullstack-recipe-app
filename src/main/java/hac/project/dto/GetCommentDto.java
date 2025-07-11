package hac.project.dto;

import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString

public class GetCommentDto {
    private Long commentId;
    private String description;
    private String userName;
    private LocalDateTime createdAt;
    private boolean isMine;
    private boolean favorite;
    private GetCommentDto adminReply;
    private Long recipeId;
    private String recipeName;
}


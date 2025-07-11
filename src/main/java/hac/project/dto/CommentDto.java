package hac.project.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString

public class CommentDto {
    @NotNull
    private Long recipeId;

    @NotBlank (message ="אין לשלוח הודעה ריקה מתוכן")
    @Size(max = 250,message = "חרגת מהגודל המקסימלי של 250 תויים")
    private String description;
}
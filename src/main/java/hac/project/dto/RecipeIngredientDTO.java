package hac.project.dto;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString

public class RecipeIngredientDto {
    private Long ingredientId;
    private String ingredientName;
    private double quantity;
    private String unit;
}
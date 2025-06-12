package hac.project.dto;

import lombok.*;


@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class RecipeIngredientFormDTO {

    private Long ingredientId;
    private double quantity;


}

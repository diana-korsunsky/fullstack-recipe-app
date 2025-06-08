package hac.project.dto;

public class RecipeIngredientDTO {
    private Long ingredientId;
    private double quantity;

    // קונסטרקטורים
    public RecipeIngredientDTO() {}

    public RecipeIngredientDTO(Long ingredientId, double quantity) {
        this.ingredientId = ingredientId;
        this.quantity = quantity;
    }

    // גטרים וסטרים
    public Long getIngredientId() {
        return ingredientId;
    }

    public void setIngredientId(Long ingredientId) {
        this.ingredientId = ingredientId;
    }

    public double getQuantity() {
        return quantity;
    }

    public void setQuantity(double quantity) {
        this.quantity = quantity;
    }
}

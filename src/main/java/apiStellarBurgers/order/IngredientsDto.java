package apiStellarBurgers.order;

import java.util.ArrayList;
import java.util.List;

public class IngredientsDto {
    private List<String> ingredients = new ArrayList<>();

    public List<String> getIngredients() {
        return ingredients;
    }

    public void add(String id) {
        ingredients.add(id);
    }
}
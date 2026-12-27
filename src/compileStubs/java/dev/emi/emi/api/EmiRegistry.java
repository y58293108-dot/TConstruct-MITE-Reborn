package dev.emi.emi.api;
import dev.emi.emi.api.recipe.EmiRecipe;
import dev.emi.emi.api.recipe.EmiRecipeCategory;
import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.api.stack.serializer.EmiIngredientSerializer;
import java.util.function.Predicate;

public interface EmiRegistry {
    void addCategory(EmiRecipeCategory category);
    void addWorkstation(EmiRecipeCategory category, EmiIngredient workstation);
    void addRecipe(EmiRecipe recipe);
    void addEmiStack(EmiStack stack);
    <T extends EmiIngredient> void addIngredientSerializer(Class<T> type, EmiIngredientSerializer<T> serializer);
    void removeEmiStacks(Predicate<EmiStack> predicate);
    void removeRecipes(Predicate<EmiRecipe> predicate);
}

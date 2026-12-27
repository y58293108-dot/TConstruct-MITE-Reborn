package dev.emi.emi.api.recipe;
import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.stack.EmiStack;
import net.minecraft.ResourceLocation;
import java.util.ArrayList;
import java.util.List;
public abstract class BasicEmiRecipe implements EmiRecipe {
    protected List<EmiIngredient> inputs = new ArrayList<>();
    protected List<EmiIngredient> catalysts = new ArrayList<>();
    protected List<EmiStack> outputs = new ArrayList<>();
    protected EmiRecipeCategory category;
    protected ResourceLocation id;
    protected int width, height;
    public BasicEmiRecipe(EmiRecipeCategory category, ResourceLocation id, int width, int height) {
        this.category = category; this.id = id; this.width = width; this.height = height;
    }
    public EmiRecipeCategory getCategory() { return category; }
    public ResourceLocation getId() { return id; }
    public List<EmiIngredient> getInputs() { return inputs; }
    public List<EmiIngredient> getCatalysts() { return catalysts; }
    public List<EmiStack> getOutputs() { return outputs; }
    public int getDisplayWidth() { return width; }
    public int getDisplayHeight() { return height; }
}

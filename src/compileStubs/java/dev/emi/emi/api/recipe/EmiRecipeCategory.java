package dev.emi.emi.api.recipe;
import dev.emi.emi.api.render.EmiRenderable;
import net.minecraft.ResourceLocation;
import shims.java.net.minecraft.text.Text;
public class EmiRecipeCategory {
    public ResourceLocation id;
    public EmiRecipeCategory(ResourceLocation id, EmiRenderable icon) { this.id = id; }
    public EmiRecipeCategory(ResourceLocation id, EmiRenderable icon, EmiRenderable simplified) { this.id = id; }
    public Text getName() { return Text.literal(id.toString()); }
}

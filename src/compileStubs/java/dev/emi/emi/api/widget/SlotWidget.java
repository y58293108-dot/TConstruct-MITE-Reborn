package dev.emi.emi.api.widget;
import dev.emi.emi.api.recipe.EmiRecipe;
import shims.java.net.minecraft.text.Text;
public class SlotWidget extends Widget {
    public SlotWidget catalyst(boolean b) { return this; }
    public SlotWidget appendTooltip(Text text) { return this; }
    public SlotWidget recipeContext(EmiRecipe recipe) { return this; }
    public SlotWidget drawBack(boolean b) { return this; }
}

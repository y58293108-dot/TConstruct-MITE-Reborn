package dev.emi.emi.api.stack;
import dev.emi.emi.api.render.EmiRenderable;
import java.util.List;
public interface EmiIngredient extends EmiRenderable {
    static EmiIngredient of(List<? extends EmiIngredient> list) { return null; }
    List<EmiStack> getEmiStacks();
    long getAmount();
}

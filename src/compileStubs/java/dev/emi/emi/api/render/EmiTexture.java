package dev.emi.emi.api.render;
import net.minecraft.ResourceLocation;
public class EmiTexture implements EmiRenderable {
    public static final EmiTexture EMPTY_ARROW = new EmiTexture(null, 0, 0, 24, 17);
    public EmiTexture(ResourceLocation texture, int u, int v, int width, int height) {}
}

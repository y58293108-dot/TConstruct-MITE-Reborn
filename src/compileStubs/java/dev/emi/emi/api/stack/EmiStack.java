package dev.emi.emi.api.stack;
import net.minecraft.Block;
import net.minecraft.Item;
import net.minecraft.ItemStack;
import net.minecraft.NBTTagCompound;
import net.minecraft.ResourceLocation;
import shims.java.net.minecraft.client.gui.DrawContext;
import shims.java.net.minecraft.text.Text;
import java.util.Collections;
import java.util.List;

public abstract class EmiStack implements EmiIngredient {
    protected long amount = 1L;
    protected float chance = 1.0f;
    protected Comparison comparison;
    private EmiStack remainder;

    public static EmiStack of(ItemStack stack) { return new DummyItemEmiStack(stack); }
    public static EmiStack of(Item item) { return new DummyItemEmiStack(item != null ? new ItemStack(item) : null); }
    public static EmiStack of(Block block) { return new DummyItemEmiStack(block != null ? new ItemStack(block) : null); }

    public EmiStack setChance(float c) { this.chance = c; return this; }
    public EmiStack getRemainder() { return this.remainder; }
    public EmiStack setRemainder(EmiStack r) { this.remainder = r; return this; }
    public EmiStack comparison(Comparison c) { this.comparison = c; return this; }

    @Override
    public List<EmiStack> getEmiStacks() { return Collections.singletonList(this); }
    @Override
    public long getAmount() { return this.amount; }

    public boolean isEmpty() { return false; }
    public ItemStack getItemStack() { return null; }
    public Object getKey() { return null; }
    public ResourceLocation getId() { return null; }
    public NBTTagCompound getNbt() { return null; }
    public EmiStack copy() { return this; }
    public Text getName() { return Text.literal(""); }
    public List<Text> getTooltipText() { return Collections.emptyList(); }
    public void render(DrawContext context, int x, int y, float delta, int flags) {}

    private static final class DummyItemEmiStack extends EmiStack {
        private final ItemStack stack;
        DummyItemEmiStack(ItemStack s) { this.stack = s; }
        @Override public boolean isEmpty() { return this.stack == null; }
        @Override public ItemStack getItemStack() { return this.stack; }
    }
}

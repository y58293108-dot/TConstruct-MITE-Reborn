/*
 * Tinkers' Construct (tconstruct) - Minecraft 1.6.4-MITE FishModLoader 3.4 Port
 * Original Tinkers' Construct & Mantle Copyright (c) SlimeKnights
 * (boni, KnightMiner, mDiyo, fuj1n, ProgWML6, Sunstrike, Pillbox, Alexbegt)
 *
 * Modified in 2026-12 for Minecraft 1.6.4-MITE (MITE 196) & FishModLoader >= 3.4.0.
 * SPDX-License-Identifier: MIT
 *
 * Permission is hereby granted, free of charge, to any person obtaining a copy
 * of this software and associated documentation files (the "Software"), to deal
 * in the Software without restriction, including without limitation the rights
 * to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
 * copies of the Software, and to permit persons to whom the Software is
 * furnished to do so, subject to the following conditions:
 * The above copyright notice and this permission notice shall be included in all
 * copies or substantial portions of the Software.
 */
package slimeknights.tconstruct.mite.compat.emi;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.api.stack.serializer.EmiIngredientSerializer;
import net.minecraft.Block;
import net.minecraft.Gui;
import net.minecraft.Icon;
import net.minecraft.Item;
import net.minecraft.ItemStack;
import net.minecraft.Minecraft;
import net.minecraft.NBTTagCompound;
import net.minecraft.ResourceLocation;
import net.minecraft.TextureMap;
import org.lwjgl.opengl.GL11;
import shims.java.net.minecraft.client.gui.DrawContext;
import shims.java.net.minecraft.text.Text;
import slimeknights.tconstruct.mite.common.ContainerSmeltery;
import slimeknights.tconstruct.mite.common.TinkerContent;
import slimeknights.tconstruct.mite.lib.CastTierSystem;
import slimeknights.tconstruct.mite.lib.TinkerMaterial;
import slimeknights.tconstruct.mite.lib.TinkerMaterials;

import java.util.ArrayList;
import java.util.List;

public final class TinkerMoltenStack extends EmiStack {
    private static final Gui GUI = new Gui();
    public final String fluid;
    private final ResourceLocation id;

    public TinkerMoltenStack(String fluid, long amountMb) {
        this.fluid = fluid == null ? "iron" : fluid;
        this.amount = Math.max(1L, amountMb);
        this.id = new ResourceLocation("tconstruct", "molten_" + this.fluid.replace(':', '_'));
    }

    @Override
    public boolean isEmpty() {
        return this.amount <= 0L;
    }

    @Override
    public Object getKey() {
        return this.id;
    }

    @Override
    public ResourceLocation getId() {
        return this.id;
    }

    @Override
    public NBTTagCompound getNbt() {
        return null;
    }

    /**
     * Non-null representative ItemStack prevents EmiSearch.bake() NPE without needing any @Redirect Mixin!
     */
    @Override
    public ItemStack getItemStack() {
        TinkerMaterial m = TinkerMaterials.byFluid(this.fluid);
        if (m != null) {
            ItemStack rep = TinkerMaterials.getRepresentativeItem(m.id);
            if (rep != null) return rep;
        }
        if ("blazing_lava".equals(this.fluid) && TinkerContent.blazingLavaBucket != null) {
            return new ItemStack(TinkerContent.blazingLavaBucket, 1, 3);
        }
        if ("fiery_essence".equals(this.fluid)) {
            Item fb = TinkerMaterials.reflectTwilightItem("fiery_blood");
            if (fb != null) return new ItemStack(fb);
        }
        return new ItemStack(TinkerContent.searedBrickItem != null ? TinkerContent.searedBrickItem : Item.brick);
    }

    @Override
    public EmiStack copy() {
        TinkerMoltenStack c = new TinkerMoltenStack(this.fluid, this.amount);
        c.setChance(this.chance);
        c.setRemainder(this.getRemainder());
        if (this.comparison != null) c.comparison(this.comparison);
        return c;
    }

    public int getFluidColor() {
        int code = ContainerSmeltery.encodeFluidKey(this.fluid);
        return code >= 0 ? ContainerSmeltery.decodeFluidColor(code) : 0xFF7718;
    }

    public String getFluidChineseName() {
        int code = ContainerSmeltery.encodeFluidKey(this.fluid);
        if (code >= 0) return ContainerSmeltery.decodeFluidNameCn(code);
        return "熔融" + this.fluid;
    }

    @Override
    public Text getName() {
        return Text.literal(getFluidChineseName());
    }

    @Override
    public List<Text> getTooltipText() {
        List<Text> list = new ArrayList<>();
        list.add(Text.literal(getFluidChineseName() + " — " + this.amount + " mB"));
        if (this.amount >= 16L) {
            String eq = String.format("折合 %.2f 锭 (1锭 = 144 mB, 1块 = 1296 mB)", this.amount / 144.0);
            list.add(Text.literal("§7" + eq));
        }
        if ("blazing_lava".equals(this.fluid)) {
            list.add(Text.literal("§b🔥 2000°C 超高温冶炼燃料 §7(由熔岩桶 + 烈焰棒/烈焰粉合成)"));
            list.add(Text.literal("§e专用于合成【秘银级及以上】高阶合金 (奥利哈刚/玛玉灵/熔岩钢/钴钢/泰坦金)"));
            return list;
        }
        int reqTier = CastTierSystem.getRequiredTierForFluid(this.fluid);
        if (TinkerMaterials.byFluid(this.fluid) != null || "alubrass".equals(this.fluid)) {
            list.add(Text.literal("§e所需浇筑模板等级: §b≥ Lv." + reqTier + " (" + CastTierSystem.getTierShortName(reqTier) + "级及以上铸模可直接浇筑)"));
        }
        return list;
    }

    @Override
    public void render(DrawContext context, int x, int y, float delta, int flags) {
        Minecraft mc = Minecraft.getMinecraft();
        if ((flags & 1) != 0) {
            int rgb = getFluidColor();
            float r = ((rgb >> 16) & 255) / 255.0f;
            float g = ((rgb >> 8) & 255) / 255.0f;
            float b = (rgb & 255) / 255.0f;

            Icon lavaIcon = (Block.lavaStill != null) ? Block.lavaStill.getIcon(1, 0) : null;
            if (mc != null && mc.getTextureManager() != null && lavaIcon != null) {
                GL11.glDisable(GL11.GL_LIGHTING);
                mc.getTextureManager().bindTexture(TextureMap.locationBlocksTexture);
                GL11.glColor4f(r, g, b, 1.0f);
                GUI.drawTexturedModelRectFromIcon(x, y, lavaIcon, 16, 16);
                GL11.glColor4f(1.0f, 1.0f, 1.0f, 1.0f);
            } else {
                Gui.drawRect(x, y, x + 16, y + 16, 0xFF000000 | rgb);
                int hi = ((Math.min(255, ((rgb >> 16) & 255) + 60)) << 16)
                        | ((Math.min(255, ((rgb >> 8) & 255) + 60)) << 8)
                        | Math.min(255, (rgb & 255) + 60);
                Gui.drawRect(x + 1, y + 1, x + 15, y + 5, 0xAA000000 | hi);
            }
        }
        if ((flags & 2) != 0 && this.amount > 1L && mc != null && mc.fontRenderer != null) {
            String label = this.amount >= 1000L && (this.amount % 144L == 0L)
                    ? ((this.amount / 144L) + "锭")
                    : (this.amount + "");
            int w = mc.fontRenderer.getStringWidth(label);
            GL11.glDisable(GL11.GL_LIGHTING);
            GL11.glDisable(GL11.GL_DEPTH_TEST);
            mc.fontRenderer.drawStringWithShadow(label, x + 17 - w, y + 9, 0xFFFFFF);
            GL11.glEnable(GL11.GL_DEPTH_TEST);
        }
    }

    public static final class Serializer implements EmiIngredientSerializer<TinkerMoltenStack> {
        @Override
        public String getType() {
            return "tconstruct_molten_fluid";
        }

        @Override
        public EmiIngredient deserialize(JsonElement element) {
            JsonObject obj = element.getAsJsonObject();
            String fl = obj.get("fluid").getAsString();
            long amt = obj.get("amount").getAsLong();
            return new TinkerMoltenStack(fl, amt);
        }

        @Override
        public JsonElement serialize(TinkerMoltenStack stack) {
            JsonObject obj = new JsonObject();
            obj.addProperty("type", getType());
            obj.addProperty("fluid", stack.fluid);
            obj.addProperty("amount", stack.getAmount());
            return obj;
        }
    }
}

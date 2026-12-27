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

import dev.emi.emi.api.recipe.BasicEmiRecipe;
import dev.emi.emi.api.recipe.EmiRecipeCategory;
import dev.emi.emi.api.render.EmiTexture;
import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.api.widget.SlotWidget;
import dev.emi.emi.api.widget.WidgetHolder;
import net.minecraft.ResourceLocation;
import shims.java.net.minecraft.text.Text;

import java.util.Collections;
import java.util.List;

public class TConstruct2EmiRecipe extends BasicEmiRecipe {
    private final String line1;
    private final String line2;
    private final boolean recipeTree;

    public TConstruct2EmiRecipe(EmiRecipeCategory category, ResourceLocation id,
                                List<EmiIngredient> inputs, List<EmiStack> outputs,
                                String line1, String line2) {
        this(category, id, inputs, Collections.emptyList(), outputs, line1, line2, true);
    }

    public TConstruct2EmiRecipe(EmiRecipeCategory category, ResourceLocation id,
                                List<EmiIngredient> inputs, List<EmiIngredient> catalysts, List<EmiStack> outputs,
                                String line1, String line2, boolean recipeTree) {
        super(category, id, 154, 58);
        this.inputs.addAll(inputs);
        this.catalysts.addAll(catalysts);
        this.outputs.addAll(outputs);
        this.line1 = line1;
        this.line2 = line2;
        this.recipeTree = recipeTree;
    }

    @Override
    public boolean supportsRecipeTree() {
        return this.recipeTree;
    }

    @Override
    public void addWidgets(WidgetHolder widgets) {
        int slotIdx = 0;
        for (int i = 0; i < this.inputs.size() && slotIdx < 4; i++, slotIdx++) {
            widgets.addSlot(this.inputs.get(i), 4 + slotIdx * 19, 5);
        }
        for (int i = 0; i < this.catalysts.size() && slotIdx < 4; i++, slotIdx++) {
            SlotWidget sw = widgets.addSlot(this.catalysts.get(i), 4 + slotIdx * 19, 5);
            sw.catalyst(true);
            EmiIngredient catIng = this.catalysts.get(i);
            boolean isBlazingFuel = !catIng.getEmiStacks().isEmpty()
                    && (catIng.getEmiStacks().get(0) instanceof TinkerMoltenStack)
                    && "blazing_lava".equals(((TinkerMoltenStack) catIng.getEmiStacks().get(0)).fluid);
            sw.appendTooltip(Text.literal(isBlazingFuel
                    ? "§b🔥 必需高温燃料：2000°C【炽焱熔岩】(由熔岩桶 + 烈焰棒/烈焰粉合成注入)"
                    : "§e铸模 / 模板催化剂 (永久金属铸模不消耗)"));
        }
        widgets.addTexture(EmiTexture.EMPTY_ARROW, 86, 6);
        for (int i = 0; i < this.outputs.size() && i < 2; i++) {
            widgets.addSlot(this.outputs.get(i), 118 + i * 18, 5).recipeContext(this);
        }
        if (this.line1 != null && !this.line1.isEmpty()) {
            widgets.addText(Text.literal(this.line1), 4, 29, 0x303030, false);
        }
        if (this.line2 != null && !this.line2.isEmpty()) {
            widgets.addText(Text.literal(this.line2), 4, 41, 0x585858, false);
        }
    }
}

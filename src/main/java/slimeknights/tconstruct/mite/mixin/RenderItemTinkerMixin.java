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
package slimeknights.tconstruct.mite.mixin;

import net.minecraft.FontRenderer;
import net.minecraft.Icon;
import net.minecraft.ItemStack;
import net.minecraft.RenderItem;
import net.minecraft.TextureManager;
import net.minecraft.TextureMap;
import org.lwjgl.opengl.GL11;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import slimeknights.tconstruct.mite.common.IMultiLayerItem;

@Mixin(RenderItem.class)
public abstract class RenderItemTinkerMixin {
    @Shadow public boolean renderWithColor;
    @Shadow public abstract void renderIcon(int x, int y, Icon icon, int width, int height);

    @Inject(method = "renderItemIntoGUI", at = @At("HEAD"), cancellable = true)
    private void tcon2$renderMultiLayerItem(FontRenderer font, TextureManager texMgr, ItemStack stack, int x, int y, CallbackInfo ci) {
        if (stack == null || !(stack.getItem() instanceof IMultiLayerItem)) return;
        IMultiLayerItem multi = (IMultiLayerItem) stack.getItem();
        int layers = multi.getLayerCount(stack);
        if (layers <= 0) return;

        boolean wasBlend = GL11.glIsEnabled(GL11.GL_BLEND);
        boolean wasAlpha = GL11.glIsEnabled(GL11.GL_ALPHA_TEST);
        GL11.glDisable(GL11.GL_LIGHTING);
        GL11.glEnable(GL11.GL_ALPHA_TEST);
        GL11.glAlphaFunc(GL11.GL_GREATER, 0.05f);
        GL11.glEnable(GL11.GL_BLEND);
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        texMgr.bindTexture(TextureMap.locationItemsTexture);

        for (int i = 0; i < layers; i++) {
            Icon ic = multi.getLayerIcon(stack, i);
            if (ic == null) continue;
            int rgb = multi.getLayerColor(stack, i);
            if (this.renderWithColor) {
                GL11.glColor4f(((rgb >> 16) & 255) / 255.0f, ((rgb >> 8) & 255) / 255.0f, (rgb & 255) / 255.0f, 1.0f);
            }
            this.renderIcon(x, y, ic, 16, 16);

            Icon spec = multi.getSpecularIcon(stack, i);
            if (spec != null) {
                int srgb = multi.getSpecularColor(stack, i);
                if (this.renderWithColor) {
                    GL11.glColor4f(((srgb >> 16) & 255) / 255.0f, ((srgb >> 8) & 255) / 255.0f, (srgb & 255) / 255.0f, 1.0f);
                }
                this.renderIcon(x, y, spec, 16, 16);
            }
        }

        GL11.glAlphaFunc(GL11.GL_GREATER, 0.1f);
        if (!wasAlpha) GL11.glDisable(GL11.GL_ALPHA_TEST);
        if (!wasBlend) GL11.glDisable(GL11.GL_BLEND);
        GL11.glColor4f(1.0f, 1.0f, 1.0f, 1.0f);
        GL11.glEnable(GL11.GL_LIGHTING);
        GL11.glEnable(GL11.GL_CULL_FACE);
        ci.cancel();
    }
}

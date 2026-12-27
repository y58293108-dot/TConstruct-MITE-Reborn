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

import net.minecraft.EntityLivingBase;
import net.minecraft.Icon;
import net.minecraft.ItemRenderer;
import net.minecraft.ItemStack;
import net.minecraft.Minecraft;
import net.minecraft.Tessellator;
import net.minecraft.TextureMap;
import org.lwjgl.opengl.GL11;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import slimeknights.tconstruct.mite.common.IMultiLayerItem;

@Mixin(ItemRenderer.class)
public abstract class ItemRendererTinkerMixin {
    @Shadow private Minecraft mc;

    @Inject(method = "renderItem", at = @At("HEAD"), cancellable = true)
    private void tcon2$renderHeldMultiLayer3D(EntityLivingBase entity, ItemStack stack, int pass, CallbackInfo ci) {
        if (stack == null || !(stack.getItem() instanceof IMultiLayerItem)) return;
        if (pass > 0) {
            ci.cancel();
            return;
        }
        IMultiLayerItem multi = (IMultiLayerItem) stack.getItem();
        int layers = multi.getLayerCount(stack);
        if (layers <= 0 || this.mc == null || this.mc.getTextureManager() == null) return;

        GL11.glPushMatrix();
        this.mc.getTextureManager().bindTexture(TextureMap.locationItemsTexture);
        Tessellator tess = Tessellator.instance;
        boolean wasBlend = GL11.glIsEnabled(GL11.GL_BLEND);

        GL11.glEnable(32826); // GL_RESCALE_NORMAL
        GL11.glTranslatef(0.0f, -0.3f, 0.0f);
        GL11.glScalef(1.5f, 1.5f, 1.5f);
        GL11.glRotatef(50.0f, 0.0f, 1.0f, 0.0f);
        GL11.glRotatef(335.0f, 0.0f, 0.0f, 1.0f);
        GL11.glTranslatef(-0.9375f, -0.0625f, 0.0f);

        for (int i = 0; i < layers; i++) {
            Icon ic = multi.getLayerIcon(stack, i);
            if (ic == null) continue;
            int rgb = multi.getLayerColor(stack, i);
            GL11.glColor4f(((rgb >> 16) & 255) / 255.0f, ((rgb >> 8) & 255) / 255.0f, (rgb & 255) / 255.0f, 1.0f);
            ItemRenderer.renderItemIn2D(tess, ic.getMaxU(), ic.getMinV(), ic.getMinU(), ic.getMaxV(),
                    ic.getIconWidth(), ic.getIconHeight(), 0.0625f);

            Icon spec = multi.getSpecularIcon(stack, i);
            if (spec != null) {
                int srgb = multi.getSpecularColor(stack, i);
                GL11.glEnable(GL11.GL_BLEND);
                GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
                GL11.glDepthFunc(GL11.GL_LEQUAL);
                GL11.glColor4f(((srgb >> 16) & 255) / 255.0f, ((srgb >> 8) & 255) / 255.0f, (srgb & 255) / 255.0f, 1.0f);
                ItemRenderer.renderItemIn2D(tess, spec.getMaxU(), spec.getMinV(), spec.getMinU(), spec.getMaxV(),
                        spec.getIconWidth(), spec.getIconHeight(), 0.0628f);
                if (!wasBlend) GL11.glDisable(GL11.GL_BLEND);
            }
        }

        if (wasBlend) GL11.glEnable(GL11.GL_BLEND);
        else GL11.glDisable(GL11.GL_BLEND);
        GL11.glColor4f(1.0f, 1.0f, 1.0f, 1.0f);
        GL11.glDisable(32826);
        GL11.glPopMatrix();
        ci.cancel();
    }
}

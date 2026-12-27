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

import net.minecraft.Block;
import net.minecraft.RenderBlocks;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import slimeknights.tconstruct.mite.client.TinkerBlockRenderHelper;

@Mixin(RenderBlocks.class)
public abstract class RenderBlocksTinkerMixin {
    @Inject(method = "renderBlockByRenderType", at = @At("HEAD"), cancellable = true)
    private void tcon2$renderWorld3DBlocks(Block block, int x, int y, int z, CallbackInfoReturnable<Boolean> cir) {
        if (TinkerBlockRenderHelper.renderWorldBlock((RenderBlocks) (Object) this, block, x, y, z)) {
            cir.setReturnValue(Boolean.TRUE);
        }
    }

    @Inject(method = "renderBlockAsItem", at = @At("HEAD"), cancellable = true)
    private void tcon2$renderItem3DBlocks(Block block, int meta, float brightness, CallbackInfo ci) {
        if (TinkerBlockRenderHelper.renderItemBlock((RenderBlocks) (Object) this, block, meta, brightness)) {
            ci.cancel();
        }
    }
}

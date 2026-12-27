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

import net.minecraft.TileEntityRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import slimeknights.tconstruct.mite.client.TinkerTileEntitySpecialRenderer;
import slimeknights.tconstruct.mite.common.BlockDryingRack;
import slimeknights.tconstruct.mite.common.TileSmeltery;
import slimeknights.tconstruct.mite.common.TileSmelteryPart;

import java.util.Map;

@Mixin(TileEntityRenderer.class)
public abstract class TileEntityRendererTinkerMixin {
    @Shadow private Map specialRendererMap;

    @Inject(method = "<init>()V", at = @At("RETURN"))
    @SuppressWarnings({"unchecked", "rawtypes"})
    private void tcon2$registerTinkerSpecialRenderers(CallbackInfo ci) {
        if (this.specialRendererMap == null) return;
        TinkerTileEntitySpecialRenderer tesr = new TinkerTileEntitySpecialRenderer();
        tesr.setTileEntityRenderer((TileEntityRenderer) (Object) this);
        this.specialRendererMap.put(TileSmelteryPart.class, tesr);
        this.specialRendererMap.put(TileSmeltery.class, tesr);
        this.specialRendererMap.put(BlockDryingRack.TileDryingRack.class, tesr);
    }
}

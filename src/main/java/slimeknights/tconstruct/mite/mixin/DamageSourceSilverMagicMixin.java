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

import net.minecraft.DamageSource;
import net.minecraft.EntityPlayer;
import net.minecraft.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import slimeknights.tconstruct.mite.common.ItemTinkerTool;
import slimeknights.tconstruct.mite.lib.TinkerTraits;
import slimeknights.tconstruct.mite.lib.ToolBuilder;

@Mixin(DamageSource.class)
public abstract class DamageSourceSilverMagicMixin {
    @Inject(method = "causePlayerDamage", at = @At("RETURN"))
    private static void tcon2$applyModularSilverAndMagicAspects(EntityPlayer player, CallbackInfoReturnable<DamageSource> cir) {
        if (player == null) return;
        ItemStack held = player.getHeldItemStack();
        if (held == null || !(held.getItem() instanceof ItemTinkerTool) || ToolBuilder.isBroken(held)) return;
        DamageSource ds = cir.getReturnValue();
        if (ds == null) return;
        if (TinkerTraits.hasSilverPower(held)) {
            ds.setSilverAspect();
        }
        if (TinkerTraits.hasMagicPower(held)) {
            ds.setMagicAspect();
        }
    }
}

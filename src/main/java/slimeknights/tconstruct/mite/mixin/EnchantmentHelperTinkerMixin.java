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

import net.minecraft.EnchantmentHelper;
import net.minecraft.EntityLivingBase;
import net.minecraft.Item;
import net.minecraft.ItemStack;
import net.minecraft.NBTTagList;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import slimeknights.tconstruct.mite.common.ItemTinkerTool;
import slimeknights.tconstruct.mite.lib.TinkerEnchantmentBan;
import slimeknights.tconstruct.mite.lib.ToolBuilder;

import java.util.List;
import java.util.Map;
import java.util.Random;

@Mixin(EnchantmentHelper.class)
public abstract class EnchantmentHelperTinkerMixin {

    @Inject(method = "hasValidEnchantmentForItem", at = @At("HEAD"), cancellable = true)
    private static void tcon2$rejectAllEnchantedBooks(NBTTagList enchList, Item item,
                                                      CallbackInfoReturnable<Boolean> cir) {
        if (TinkerEnchantmentBan.isUnenchantableTinkerItem(item)) {
            cir.setReturnValue(false);
        }
    }

    @Inject(method = "buildEnchantmentList", at = @At("HEAD"), cancellable = true)
    @SuppressWarnings("rawtypes")
    private static void tcon2$rejectEnchantmentTableRoll(Random rand, ItemStack stack, int level,
                                                         CallbackInfoReturnable<List> cir) {
        if (TinkerEnchantmentBan.isUnenchantableTinkerStack(stack)) {
            TinkerEnchantmentBan.stripVanillaEnchantTags(stack);
            cir.setReturnValue(null);
        }
    }

    @Inject(method = "addRandomEnchantment", at = @At("HEAD"), cancellable = true)
    private static void tcon2$rejectRandomEnchantment(Random rand, ItemStack stack, int level,
                                                      CallbackInfoReturnable<ItemStack> cir) {
        if (TinkerEnchantmentBan.isUnenchantableTinkerStack(stack)) {
            TinkerEnchantmentBan.stripVanillaEnchantTags(stack);
            cir.setReturnValue(stack);
        }
    }

    @Inject(method = "setEnchantments", at = @At("HEAD"), cancellable = true)
    @SuppressWarnings("rawtypes")
    private static void tcon2$rejectSetEnchantments(Map enchMap, ItemStack stack, CallbackInfo ci) {
        if (TinkerEnchantmentBan.isUnenchantableTinkerStack(stack)) {
            TinkerEnchantmentBan.stripVanillaEnchantTags(stack);
            ci.cancel();
        }
    }

    @Inject(method = "getFortuneModifier", at = @At("HEAD"), cancellable = true)
    private static void tcon2$tinkerLapisFortune(EntityLivingBase entity, CallbackInfoReturnable<Integer> cir) {
        if (entity == null) return;
        ItemStack held = entity.getHeldItemStack();
        if (held != null && held.getItem() instanceof ItemTinkerTool) {
            cir.setReturnValue(ToolBuilder.isBroken(held) ? 0 : ToolBuilder.getModifierLevel(held, "luck"));
        }
    }

    @Inject(method = "getLootingModifier", at = @At("HEAD"), cancellable = true)
    private static void tcon2$tinkerLapisLooting(EntityLivingBase entity, CallbackInfoReturnable<Integer> cir) {
        if (entity == null) return;
        ItemStack held = entity.getHeldItemStack();
        if (held != null && held.getItem() instanceof ItemTinkerTool) {
            cir.setReturnValue(ToolBuilder.isBroken(held) ? 0 : ToolBuilder.getModifierLevel(held, "luck"));
        }
    }

    @Inject(method = "getSilkTouchModifier", at = @At("HEAD"), cancellable = true)
    private static void tcon2$tinkerSilkyJewelModifier(EntityLivingBase entity, CallbackInfoReturnable<Boolean> cir) {
        if (entity == null) return;
        ItemStack held = entity.getHeldItemStack();
        if (held != null && held.getItem() instanceof ItemTinkerTool) {
            boolean silk = !ToolBuilder.isBroken(held)
                    && (ToolBuilder.getModifierLevel(held, "silktouch") > 0 || ToolBuilder.hasTrait(held, "squeaky"));
            cir.setReturnValue(silk);
        }
    }
}

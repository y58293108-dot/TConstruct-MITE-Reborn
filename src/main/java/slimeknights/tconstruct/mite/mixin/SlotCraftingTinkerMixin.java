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

import net.minecraft.EntityPlayer;
import net.minecraft.IInventory;
import net.minecraft.Item;
import net.minecraft.ItemStack;
import net.minecraft.SlotCrafting;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import slimeknights.tconstruct.mite.common.ItemBlazingLavaBucket;
import slimeknights.tconstruct.mite.common.TileSmeltery;

import java.util.ArrayList;
import java.util.List;

@Mixin(SlotCrafting.class)
public abstract class SlotCraftingTinkerMixin {
    @Shadow
    private IInventory craftMatrix;

    @Unique
    private final List<Item> tcon2$tempClearedBuckets = new ArrayList<>();
    @Unique
    private final List<Item> tcon2$tempSavedContainers = new ArrayList<>();

    @Inject(method = "onPickupFromSlot(Lnet/minecraft/EntityPlayer;Lnet/minecraft/ItemStack;)V", at = @At("HEAD"))
    private void tcon2$beforeBlazingBucketPickup(EntityPlayer player, ItemStack craftedOutput, CallbackInfo ci) {
        this.tcon2$tempClearedBuckets.clear();
        this.tcon2$tempSavedContainers.clear();
        if (craftedOutput == null || !(craftedOutput.getItem() instanceof ItemBlazingLavaBucket) || this.craftMatrix == null) {
            return;
        }
        for (int i = 0; i < this.craftMatrix.getSizeInventory(); i++) {
            ItemStack in = this.craftMatrix.getStackInSlot(i);
            if (in != null && in.getItem() != null && TileSmeltery.getEmptyForLavaBucket(in.getItem()) != null) {
                Item lavaB = in.getItem();
                if (lavaB.hasContainerItem() && !this.tcon2$tempClearedBuckets.contains(lavaB)) {
                    this.tcon2$tempClearedBuckets.add(lavaB);
                    this.tcon2$tempSavedContainers.add(lavaB.getContainerItem());
                    lavaB.setContainerItem(null);
                }
            }
        }
    }

    @Inject(method = "onPickupFromSlot(Lnet/minecraft/EntityPlayer;Lnet/minecraft/ItemStack;)V", at = @At("RETURN"))
    private void tcon2$afterBlazingBucketPickup(EntityPlayer player, ItemStack craftedOutput, CallbackInfo ci) {
        if (!this.tcon2$tempClearedBuckets.isEmpty()) {
            for (int i = 0; i < this.tcon2$tempClearedBuckets.size(); i++) {
                this.tcon2$tempClearedBuckets.get(i).setContainerItem(this.tcon2$tempSavedContainers.get(i));
            }
            this.tcon2$tempClearedBuckets.clear();
            this.tcon2$tempSavedContainers.clear();
        }
    }
}

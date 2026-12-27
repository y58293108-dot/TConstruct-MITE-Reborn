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
import net.minecraft.EnumBlockFX;
import net.minecraft.Item;
import net.minecraft.ItemBucket;
import net.minecraft.ItemStack;
import net.minecraft.RaycastCollision;
import net.minecraft.StatList;
import net.minecraft.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import slimeknights.tconstruct.mite.common.ItemBlazingLavaBucket;
import slimeknights.tconstruct.mite.common.TinkerContent;

@Mixin(ItemBucket.class)
public abstract class ItemBucketBlazingMixin {
    @Shadow public abstract float getChanceOfMeltingWhenFilledWithLava();

    @Inject(method = "onItemRightClick", at = @At("HEAD"), cancellable = true)
    private void tcon2$scoopBlazingLavaBlock(EntityPlayer player, float partialTick, boolean ctrlIsDown,
                                             CallbackInfoReturnable<Boolean> cir) {
        ItemBucket self = (ItemBucket) (Object) this;
        if (player == null || !self.isEmpty() || TinkerContent.blazingLavaBlock == null || TinkerContent.blazingLavaBucket == null) {
            return;
        }
        int sub = ItemBlazingLavaBucket.getSubtypeForEmptyBucket(self);
        if (sub < 0) return;

        RaycastCollision rc = player.getSelectedObject(partialTick, true);
        if (rc == null || !rc.isBlock() || rc.world == null) return;
        World world = rc.world;

        int hx, hy, hz;
        if (world.getBlockId(rc.block_hit_x, rc.block_hit_y, rc.block_hit_z) == TinkerContent.blazingLavaBlock.blockID) {
            hx = rc.block_hit_x;
            hy = rc.block_hit_y;
            hz = rc.block_hit_z;
        } else if (world.getBlockId(rc.neighbor_block_x, rc.neighbor_block_y, rc.neighbor_block_z) == TinkerContent.blazingLavaBlock.blockID) {
            hx = rc.neighbor_block_x;
            hy = rc.neighbor_block_y;
            hz = rc.neighbor_block_z;
        } else {
            return;
        }

        // Only scoop full Blazing Lava source blocks (`meta == 0`); if flowing (`meta > 0`), block vanilla fallback so it doesn't turn into 1000°C lava!
        if (world.getBlockMetadata(hx, hy, hz) != 0) {
            cir.setReturnValue(Boolean.FALSE);
            return;
        }
        if (player.inCreativeMode() && !player.canMineAndEditBlock(hx, hy, hz)) {
            cir.setReturnValue(Boolean.FALSE);
            return;
        }

        if (player.onServer()) {
            // Authentic MITE 196 rule: source block is removed ONLY in Creative Mode or when holding Ctrl!
            if (player.inCreativeMode() || ctrlIsDown) {
                world.setBlockToAir(hx, hy, hz);
            }
            if (!player.inCreativeMode()) {
                if (world.rand.nextFloat() < this.getChanceOfMeltingWhenFilledWithLava()) {
                    if (StatList.objectBreakStats[self.itemID] != null) {
                        player.addStat(StatList.objectBreakStats[self.itemID], 1);
                    }
                    ItemStack held = player.getHeldItemStack();
                    ItemStack slag = self.getItemProducedWhenDestroyed(held, DamageSource.lava);
                    if (slag == null) {
                        world.blockFX(EnumBlockFX.item_consumed_by_lava, hx, hy, hz);
                    }
                    player.convertOneOfHeldItem(slag);
                    cir.setReturnValue(Boolean.TRUE);
                    return;
                }
                player.convertOneOfHeldItem(new ItemStack(TinkerContent.blazingLavaBucket, 1, sub));
            }
            world.playSoundEffect(hx + 0.5, hy + 0.5, hz + 0.5, "liquid.lavapop", 0.65f, 1.2f);
        }
        cir.setReturnValue(Boolean.TRUE);
    }
}

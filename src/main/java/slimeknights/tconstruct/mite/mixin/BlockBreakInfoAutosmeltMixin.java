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
import net.minecraft.BlockBreakInfo;
import net.minecraft.BlockOre;
import net.minecraft.EntityItem;
import net.minecraft.EntityPlayer;
import net.minecraft.FurnaceRecipes;
import net.minecraft.ItemStack;
import net.minecraft.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import slimeknights.tconstruct.mite.common.ItemTinkerTool;
import slimeknights.tconstruct.mite.lib.ToolBuilder;

@Mixin(BlockBreakInfo.class)
public abstract class BlockBreakInfoAutosmeltMixin {
    @Shadow public World world;
    @Shadow public Block block;
    @Shadow public abstract boolean wasHarvestedByPlayer();
    @Shadow public abstract ItemStack getHarvesterItemStack();
    @Shadow public abstract EntityPlayer getResponsiblePlayer();

    @Inject(method = "createEntityItem", at = @At("RETURN"))
    private void tcon2$applyAutosmeltAndSpatialMagnet(ItemStack rawDrop, CallbackInfoReturnable<EntityItem> cir) {
        EntityItem ei = cir.getReturnValue();
        if (ei == null || this.world == null || this.world.isRemote || !this.wasHarvestedByPlayer()) return;
        ItemStack tool = this.getHarvesterItemStack();
        if (tool == null || !(tool.getItem() instanceof ItemTinkerTool) || ToolBuilder.isBroken(tool)) return;

        // 1. Autosmelt (熔岩钢 Magma Steel 'hellfire_leech' OR Firewood 'autosmelt')
        if ((ToolBuilder.hasTrait(tool, "hellfire_leech") || ToolBuilder.hasTrait(tool, "autosmelt") || ToolBuilder.hasTrait(tool, "twilight_twilit_flame"))
                && ToolBuilder.getModifierLevel(tool, "silktouch") == 0
                && !ToolBuilder.hasTrait(tool, "squeaky")) {
            ItemStack cur = ei.getEntityItem();
            if (cur != null) {
                ItemStack smelted = FurnaceRecipes.smelting().getSmeltingResult(cur, 4);
                if (smelted != null) {
                    int outCount = smelted.stackSize * cur.stackSize;
                    int luck = ToolBuilder.getModifierLevel(tool, "luck");
                    if (luck > 0 && this.block instanceof BlockOre) {
                        outCount += this.world.rand.nextInt(luck + 1);
                    }
                    ItemStack outCopy = new ItemStack(smelted.getItem(), Math.min(64, outCount), smelted.getItemSubtype());
                    ei.setEntityItemStack(outCopy);
                }
            }
        }

        // 2. Spatial Magnet (钴钢 Celestial Adamant 'spatial_rift' -> zero-delay direct teleport to player so lava never burns ores!)
        EntityPlayer player = this.getResponsiblePlayer();
        if (player != null && ToolBuilder.hasTrait(tool, "spatial_rift")) {
            ei.setPosition(player.posX, player.posY + 0.25, player.posZ);
            ei.delayBeforeCanPickup = 0;
        }
    }
}

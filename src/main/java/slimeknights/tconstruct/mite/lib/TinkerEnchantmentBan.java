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
package slimeknights.tconstruct.mite.lib;

import net.minecraft.Item;
import net.minecraft.ItemStack;
import net.minecraft.NBTTagCompound;
import slimeknights.tconstruct.mite.common.ItemTinkerGadget;
import slimeknights.tconstruct.mite.common.ItemTinkerMold;
import slimeknights.tconstruct.mite.common.ItemTinkerPart;
import slimeknights.tconstruct.mite.common.ItemTinkerTool;

public final class TinkerEnchantmentBan {
    private TinkerEnchantmentBan() {}

    public static boolean isUnenchantableTinkerItem(Item item) {
        if (item == null) return false;
        if (item instanceof ItemTinkerTool
                || item instanceof ItemTinkerPart
                || item instanceof ItemTinkerMold
                || item instanceof ItemTinkerGadget) {
            return true;
        }
        String cls = item.getClass().getName();
        return cls.equals("c4.conarm.mite.common.ItemTinkersArmor")
                || cls.equals("c4.conarm.mite.common.ItemArmorPart")
                || cls.equals("c4.conarm.mite.common.ItemArmorMold");
    }

    public static boolean isUnenchantableTinkerStack(ItemStack stack) {
        return stack != null && isUnenchantableTinkerItem(stack.getItem());
    }

    /** Purges any vanilla `"ench"` or `"StoredEnchantments"` NBT tags if injected externally. */
    public static void stripVanillaEnchantTags(ItemStack stack) {
        if (stack == null || !stack.hasTagCompound()) return;
        NBTTagCompound tag = stack.getTagCompound();
        if (tag != null) {
            if (tag.hasKey("ench")) tag.removeTag("ench");
            if (tag.hasKey("StoredEnchantments")) tag.removeTag("StoredEnchantments");
            if (tag.hasKey("RepairCost")) tag.removeTag("RepairCost");
        }
    }
}

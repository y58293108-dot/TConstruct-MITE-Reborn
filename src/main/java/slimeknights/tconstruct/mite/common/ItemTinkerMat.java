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
package slimeknights.tconstruct.mite.common;

import net.minecraft.CreativeTabs;
import net.minecraft.EntityPlayer;
import net.minecraft.EnumChatFormatting;
import net.minecraft.Item;
import net.minecraft.ItemStack;
import net.minecraft.Material;
import net.minecraft.Slot;
import slimeknights.tconstruct.mite.client.TinkerClientHooks;

import java.util.List;

public class ItemTinkerMat extends Item {
    public final String key;
    public final String cnDisplay;
    public final String cnTooltip;
    public final boolean isGuideBook;
    public final int foodHeal;

    public ItemTinkerMat(int id, String key, String tex, String cnDisplay, String cnTooltip, boolean isGuideBook, int foodHeal) {
        super(id, tex, 1);
        this.key = key;
        this.cnDisplay = cnDisplay;
        this.cnTooltip = cnTooltip;
        this.isGuideBook = isGuideBook;
        this.foodHeal = foodHeal;
        this.setMaterial(isGuideBook ? Material.paper : (foodHeal > 0 ? Material.meat : Material.stone));
        this.setCraftingDifficultyAsComponent(1.0f);
        this.setUnlocalizedName("tconstruct." + key);
        this.setCreativeTab(isGuideBook ? TinkerCreativeTabs.generalTab() : (foodHeal > 0 ? TinkerCreativeTabs.generalTab() : TinkerCreativeTabs.generalTab()));
        if (isGuideBook) this.setMaxStackSize(1);
    }

    @Override
    public String getItemStackDisplayName(ItemStack stack) {
        return this.cnDisplay;
    }

    @Override
    public String getItemDisplayName(ItemStack stack) {
        return this.cnDisplay;
    }

    @Override
    public boolean onItemRightClick(EntityPlayer player, float partialTick, boolean ctrlDown) {
        if (this.isGuideBook) {
            if (player.worldObj.isRemote) {
                TinkerClientHooks.openTinkerBook();
            }
            return true;
        }
        if (this.foodHeal > 0 && player.getFoodStats().getNutrition() < player.getFoodStats().getNutritionLimit()) {
            if (!player.worldObj.isRemote) {
                player.getFoodStats().addNutrition(this.foodHeal);
                ItemStack held = player.getHeldItemStack();
                if (held != null && !player.capabilities.isCreativeMode) {
                    held.stackSize--;
                    if (held.stackSize <= 0) {
                        player.inventory.setInventorySlotContents(player.inventory.currentItem, null);
                    }
                }
                player.worldObj.playSoundAtEntity(player, "random.burp", 0.5f, 0.95f);
            }
            return true;
        }
        return false;
    }

    @Override
    @SuppressWarnings({"unchecked", "rawtypes"})
    public void addInformation(ItemStack stack, EntityPlayer player, List info, boolean adv, Slot slot) {
        if (this.cnTooltip != null && !this.cnTooltip.isEmpty()) {
            info.add(EnumChatFormatting.GRAY + this.cnTooltip);
        }
        if (this.isGuideBook) {
            info.add(EnumChatFormatting.AQUA + "右键阅读：装配效果、冶炼炉、5种原创特殊合金与全材料图鉴");
        } else if (this.foodHeal > 0) {
            info.add(EnumChatFormatting.GREEN + "右键食用：立即恢复 +" + this.foodHeal + " 饱食营养 (晾晒架风干肉干)");
        }
    }
}

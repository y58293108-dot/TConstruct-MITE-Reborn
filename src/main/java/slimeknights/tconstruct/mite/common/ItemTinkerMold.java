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
import net.minecraft.Icon;
import net.minecraft.IconRegister;
import net.minecraft.Item;
import net.minecraft.ItemStack;
import net.minecraft.Material;
import net.minecraft.Slot;
import slimeknights.tconstruct.mite.lib.CastTierSystem;

import java.util.List;

public class ItemTinkerMold extends Item {
    @Override public int getItemEnchantability() { return 0; }

    public static final int KIND_BLANK = 0;
    public static final int KIND_PATTERN = 1;
    public static final int KIND_CLAY_CAST = 2;
    public static final int KIND_METAL_CAST = 3;

    public final int kind;
    private Icon[] subIcons;

    public ItemTinkerMold(int id, int kind, String nameKey, int numSubtypes) {
        super(id, kind == KIND_BLANK ? "tconstruct:pattern" : "tconstruct:patterns/pick_head", numSubtypes);
        this.kind = kind;
        this.setMaterial(kind == KIND_METAL_CAST ? Material.gold : (kind == KIND_CLAY_CAST ? Material.clay : Material.wood));
        this.setCraftingDifficultyAsComponent(1.0f);
        this.setUnlocalizedName("tconstruct." + nameKey);
        this.setCreativeTab(TinkerCreativeTabs.generalTab());
    }

    @Override
    public void registerIcons(IconRegister reg) {
        if (this.kind == KIND_BLANK) {
            this.itemIcon = reg.registerIcon("tconstruct:pattern");
            return;
        }
        String folder = this.kind == KIND_PATTERN ? "patterns" : (this.kind == KIND_CLAY_CAST ? "clay_casts" : "casts");
        int count = this.kind == KIND_PATTERN ? TinkerContent.PART_KEYS.length : (TinkerContent.PART_KEYS.length + 1);
        this.subIcons = new Icon[count];
        for (int i = 0; i < TinkerContent.PART_KEYS.length; i++) {
            this.subIcons[i] = reg.registerIcon("tconstruct:" + folder + "/" + TinkerContent.PART_KEYS[i]);
        }
        if (count > TinkerContent.PART_KEYS.length) {
            this.subIcons[TinkerContent.PART_KEYS.length] = reg.registerIcon("tconstruct:" + folder + "/ingot");
        }
        this.itemIcon = this.subIcons[0];
    }

    @Override
    public Icon getIconFromSubtype(int sub) {
        if (this.kind == KIND_BLANK || this.subIcons == null) return this.itemIcon;
        if (sub >= 0 && sub < this.subIcons.length) return this.subIcons[sub];
        return this.subIcons[0];
    }

    @Override
    public int getColorFromItemStack(ItemStack stack, int pass) {
        if (this.kind == KIND_METAL_CAST) {
            return CastTierSystem.getTierTintRgb(CastTierSystem.getCastTier(stack));
        }
        return 0xFFFFFF;
    }

    @Override
    public String getItemDisplayName(ItemStack stack) {
        if (this.kind == KIND_BLANK) return "空白模具";
        int sub = stack != null ? stack.getItemSubtype() : 0;
        boolean isIngot = sub >= TinkerContent.PART_CN_NAMES.length;
        String partCn = !isIngot && sub >= 0 ? TinkerContent.PART_CN_NAMES[sub] : "金属锭";
        if (this.kind == KIND_PATTERN) return partCn + "木模具";
        if (this.kind == KIND_CLAY_CAST) return partCn + "粘土铸模 [Lv.2 一次性]";
        if (isIngot) return "金属锭通用永久铸模";
        int tier = CastTierSystem.getCastTier(stack);
        return partCn + CastTierSystem.getTierShortName(tier) + "铸模 [Lv." + tier + "]";
    }

    @Override
    @SuppressWarnings({"unchecked", "rawtypes"})
    public void getSubItems(int itemId, CreativeTabs tab, List list) {
        if (this.kind == KIND_BLANK) {
            list.add(new ItemStack(itemId, 1, 0));
            return;
        }
        if (this.kind == KIND_METAL_CAST) {
            // Universal Ingot Cast
            list.add(CastTierSystem.withCastTier(new ItemStack(this, 1, TinkerContent.PART_KEYS.length), CastTierSystem.TIER_COPPER_GOLD));
            // All 6 MITE 196 Cast Tiers (铜金 Lv.2 -> 精铁 Lv.3 -> 远古 Lv.4 -> 秘银 Lv.5 -> 艾德曼 Lv.6 -> 振金 Lv.7) for all 26 parts!
            for (int tier : CastTierSystem.ALL_METAL_CAST_TIERS) {
                for (int i = 0; i < TinkerContent.PART_KEYS.length; i++) {
                    list.add(CastTierSystem.withCastTier(new ItemStack(this, 1, i), tier));
                }
            }
            return;
        }
        int count = this.kind == KIND_PATTERN ? TinkerContent.PART_KEYS.length : (TinkerContent.PART_KEYS.length + 1);
        for (int i = 0; i < count; i++) {
            list.add(new ItemStack(itemId, 1, i));
        }
    }

    @Override
    @SuppressWarnings({"unchecked", "rawtypes"})
    public void addInformation(ItemStack stack, EntityPlayer player, List info, boolean adv, Slot slot) {
        if (this.kind == KIND_BLANK) {
            info.add(EnumChatFormatting.GRAY + "模具台雕刻为任意部件模板");
            return;
        }
        int sub = stack != null ? stack.getItemSubtype() : 0;
        boolean isIngot = sub >= TinkerContent.PART_INGOT_COSTS.length;
        int cost = !isIngot && sub >= 0 ? TinkerContent.PART_INGOT_COSTS[sub] : 1;
        info.add(EnumChatFormatting.YELLOW + "浇筑消耗: " + cost + "锭 (" + (cost * 144) + "mB)");
        if (this.kind == KIND_PATTERN) {
            info.add(EnumChatFormatting.GRAY + "部件台加工非金属/宝石件");
            info.add(EnumChatFormatting.DARK_GRAY + "配2锭金属可直接制永久铸模");
        } else if (this.kind == KIND_CLAY_CAST) {
            info.add(EnumChatFormatting.GOLD + "品质: [粗陶 Lv.2] (消耗型)");
            info.add(EnumChatFormatting.GRAY + "可浇筑: 铜/银/金/青铜等Lv.2");
        } else if (isIngot) {
            info.add(EnumChatFormatting.GREEN + "全等级通用：可浇筑任意金属锭");
        } else {
            int tier = CastTierSystem.getCastTier(stack);
            info.add(EnumChatFormatting.GREEN + "品质: " + CastTierSystem.getTierBadge(tier) + EnumChatFormatting.GREEN + " 永久");
            info.add(EnumChatFormatting.AQUA + "可浇筑 ≤ Lv." + tier + " 同级及低阶金属");
            if (tier < CastTierSystem.TIER_VIBRANIUM) {
                info.add(EnumChatFormatting.DARK_GRAY + "部件台配2锭高阶金属可升阶");
            }
        }
    }
}

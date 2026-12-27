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
import slimeknights.tconstruct.mite.lib.TinkerMaterial;
import slimeknights.tconstruct.mite.lib.TinkerMaterials;
import slimeknights.tconstruct.mite.lib.TinkerTraits;

import java.util.ArrayList;
import java.util.List;

public class ItemTinkerPart extends Item implements IMultiLayerItem {
    @Override public int getItemEnchantability() { return 0; }

    public final int partIndex;
    public final String partKey;
    public final int ingotCost;

    @Override
    public boolean preventsHandDamage() {
        return "tool_rod".equals(this.partKey) || "tough_tool_rod".equals(this.partKey) || "club_body".equals(this.partKey);
    }
    private Icon iconBase;
    private Icon iconContrast;
    private Icon iconMetal;
    private Icon iconSpec;
    private Icon iconCactus;
    private Icon iconPaper;

    public ItemTinkerPart(int id, int partIndex, String partKey, int ingotCost) {
        super(id, "tconstruct:parts/" + partKey, 256);
        this.partIndex = partIndex;
        this.partKey = partKey;
        this.ingotCost = ingotCost;
        this.setMaterial(Material.iron);
        this.setCraftingDifficultyAsComponent(1.0f);
        this.setUnlocalizedName("tconstruct.part." + partKey);
        this.setCreativeTab(TinkerCreativeTabs.toolsTab());
    }

    @Override
    public void registerIcons(IconRegister reg) {
        String base = "tconstruct:parts/" + this.partKey;
        this.iconBase = reg.registerIcon(base);
        this.itemIcon = this.iconBase;
        this.iconMetal = reg.registerIcon(base + "_metal");
        this.iconSpec = reg.registerIcon(base + "_spec");
        if ("bow_string".equals(this.partKey) || "arrow_shaft".equals(this.partKey) || "fletching".equals(this.partKey)) {
            this.iconContrast = this.iconBase;
            this.iconCactus = this.iconBase;
            this.iconPaper = this.iconBase;
        } else {
            this.iconContrast = reg.registerIcon(base + "_contrast");
            this.iconCactus = "sharpening_kit".equals(this.partKey) ? this.iconBase : reg.registerIcon(base + "_cactus");
            this.iconPaper = "sharpening_kit".equals(this.partKey) ? this.iconBase : reg.registerIcon(base + "_paper");
        }
    }

    public static int getMaterialId(ItemStack stack) {
        if (stack == null) return 0;
        int d = stack.getItemSubtype();
        return (d >= 0 && TinkerMaterials.exists(d)) ? d : 0;
    }

    @Override
    public int getLayerCount(ItemStack stack) {
        return 1;
    }

    @Override
    public Icon getLayerIcon(ItemStack stack, int layer) {
        TinkerMaterial m = TinkerMaterials.get(getMaterialId(stack));
        if (m.hasMetallicSheen() && this.iconMetal != null) return this.iconMetal;
        if ("_contrast".equals(m.texVariant) && this.iconContrast != null) return this.iconContrast;
        if ("_cactus".equals(m.texVariant) && this.iconCactus != null) return this.iconCactus;
        if ("_paper".equals(m.texVariant) && this.iconPaper != null) return this.iconPaper;
        return this.iconBase;
    }

    @Override
    public int getLayerColor(ItemStack stack, int layer) {
        TinkerMaterial m = TinkerMaterials.get(getMaterialId(stack));
        if (!m.texVariant.isEmpty() && !"_contrast".equals(m.texVariant)) {
            return 0xFFFFFF;
        }
        return m.color;
    }

    @Override
    public Icon getSpecularIcon(ItemStack stack, int layer) {
        TinkerMaterial m = TinkerMaterials.get(getMaterialId(stack));
        return m.hasMetallicSheen() ? this.iconSpec : null;
    }

    @Override
    public int getSpecularColor(ItemStack stack, int layer) {
        return TinkerMaterials.get(getMaterialId(stack)).specularColor;
    }

    @Override
    public String getItemDisplayName(ItemStack stack) {
        TinkerMaterial m = TinkerMaterials.get(getMaterialId(stack));
        String partCn = TinkerContent.PART_CN_NAMES[this.partIndex];
        return m.cnName + partCn;
    }

    @Override
    @SuppressWarnings({"unchecked", "rawtypes"})
    public void getSubItems(int itemId, CreativeTabs tab, List list) {
        slimeknights.tconstruct.mite.lib.DynamicModMaterialScanner.ensureScanned();
        if ("bow_string".equals(this.partKey)) {
            list.add(new ItemStack(itemId, 1, TinkerMaterials.STRING));
            return;
        }
        for (TinkerMaterial m : TinkerMaterials.all()) {
            if (TinkerMaterials.isAvailable(m.id) && TinkerMaterials.canMaterialMakePart(m.id, this.partKey)) {
                list.add(new ItemStack(itemId, 1, m.id));
            }
        }
    }

    @Override
    @SuppressWarnings({"unchecked", "rawtypes"})
    public void addInformation(ItemStack stack, EntityPlayer player, List info, boolean adv, Slot slot) {
        TinkerMaterial m = TinkerMaterials.get(getMaterialId(stack));
        info.add(EnumChatFormatting.GRAY + "消耗: " + this.ingotCost + "锭 (" + (this.ingotCost * 144) + "mB)");
        if ("bow_string".equals(this.partKey)) {
            info.add(EnumChatFormatting.AQUA + "强韧弓弦 (耐久 x1.0)");
            return;
        }
        info.add(EnumChatFormatting.YELLOW + "顶端: " + EnumChatFormatting.WHITE + "耐久" + m.headDurability
                + " 等级" + m.miteHarvestLevel);
        info.add(EnumChatFormatting.YELLOW + "效率: " + EnumChatFormatting.WHITE + m.miningSpeed
                + " | 攻击+" + m.attackDamage);
        info.add(EnumChatFormatting.GOLD + "手柄: " + EnumChatFormatting.WHITE + "x" + m.handleModifier
                + "(" + (m.handleDurability >= 0 ? "+" : "") + m.handleDurability + ") 辅+" + m.extraDurability);

        List<TinkerTraits.TraitDef> traits = new ArrayList<>();
        for (String tid : m.headTraits) {
            TinkerTraits.TraitDef td = TinkerTraits.get(tid);
            if (td != null && !traits.contains(td)) traits.add(td);
        }
        for (String tid : m.partTraits) {
            TinkerTraits.TraitDef td = TinkerTraits.get(tid);
            if (td != null && !traits.contains(td)) traits.add(td);
        }
        if (traits.isEmpty()) return;

        if (!TinkerTooltipHelper.isShiftDownSafe()) {
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < traits.size(); i++) {
                if (i > 0) sb.append(" · ");
                sb.append(traits.get(i).cnName);
            }
            TinkerTooltipHelper.addWrapped(info, EnumChatFormatting.AQUA + "特性: ", EnumChatFormatting.AQUA + "  ", sb.toString(), 16);
            info.add(EnumChatFormatting.DARK_GRAY + "[按住 Shift 查看特性]");
        } else {
            for (TinkerTraits.TraitDef td : traits) {
                info.add(EnumChatFormatting.LIGHT_PURPLE + "★ " + td.cnName);
                TinkerTooltipHelper.addWrapped(info, EnumChatFormatting.GRAY + "  ", EnumChatFormatting.GRAY + "  ", td.cnDesc, 19);
            }
        }
    }
}

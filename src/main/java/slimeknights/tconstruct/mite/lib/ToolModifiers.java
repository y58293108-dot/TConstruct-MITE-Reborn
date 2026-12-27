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

import net.minecraft.Block;
import net.minecraft.Item;
import net.minecraft.ItemStack;
import net.minecraft.NBTTagCompound;
import slimeknights.tconstruct.mite.common.ItemTinkerPart;
import slimeknights.tconstruct.mite.common.ItemTinkerTool;
import slimeknights.tconstruct.mite.common.TinkerContent;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class ToolModifiers {
    public static final class ModDef {
        public final String id;
        public final String cnName;
        public final String enName;
        public final String cnDesc;
        public final int color;
        public final int maxLevel;

        public ModDef(String id, String cnName, String enName, String cnDesc, int color, int maxLevel) {
            this.id = id;
            this.cnName = cnName;
            this.enName = enName;
            this.cnDesc = cnDesc;
            this.color = color;
            this.maxLevel = maxLevel;
        }
    }

    private static final Map<String, ModDef> DEFS = new LinkedHashMap<>();
    private static final List<ModDef> ALL = new ArrayList<>();

    static {
        reg("haste", "急速 (红石)", "Haste", "红石块/红石：每级大幅提升挖掘效率", 0xCC1111, 5);
        reg("sharpness", "锋利 (石英)", "Sharpness", "下界石英块/石英：每级提升 +0.75 近战伤害", 0xEAE3DA, 5);
        reg("diamond", "钻石镶嵌", "Diamond", "钻石：+250耐久、+0.5效率、+0.5攻击，采掘至少达3级", 0x55FFFF, 1);
        reg("emerald", "绿宝石镶嵌", "Emerald", "绿宝石：+50%总耐久度，挖掘等级至少达2级", 0x41F384, 1);
        reg("reinforced", "加固", "Reinforced", "加固大板：每级+20%免损耐久，5级达成【不毁】！", 0x5A3F7A, 5);
        reg("luck", "幸运 (青金石)", "Luck", "青金石块：赋予时运 (Fortune) 与抢夺 (Looting) I~III", 0x3355EE, 3);
        reg("silktouch", "精准采集", "Silktouch", "丝绸宝石：完整采集矿石、玻璃与冰块（与幸运互斥）", 0xF7D87C, 1);
        reg("fiery", "炽焰 (烈焰粉)", "Fiery", "烈焰粉：命中点燃敌人持续灼烧", 0xFF7B1A, 5);
        reg("necrotic", "噬魂吸血", "Necrotic", "枯萎骨：每次近战命中直接回复玩家生命值", 0x4F242C, 3);
        reg("mending_moss", "修补苔藓", "Mending Moss", "修补苔藓：吸收经验随时间自动修复工具耐久", 0x49A835, 3);
        reg("beheading", "斩首", "Beheading", "末影珍珠+黑曜石：大幅提高怪物头颅/凋灵骷髅头掉落率", 0x6A3D9A, 3);
        reg("smite", "圣洁破亡", "Smite", "神圣土壤：对全体亡灵生物额外造成每级 +2.5 伤害", 0xF5E06B, 5);
        reg("webbed", "蛛网缠绕", "Webbed", "蜘蛛网：命中令敌人大幅减速", 0xDDDDDD, 1);
        reg("soulbound", "灵魂绑定", "Soulbound", "下界之星：死亡后工具保留在背包不掉落（不占槽）", 0xFFF5CC, 1);
        reg("expander_w", "横向扩掘", "Width Expander", "水平扩展器：扩大采矿工具横向挖掘范围", 0xE67E22, 1);
        reg("expander_h", "纵向扩掘", "Height Expander", "垂直扩展器：扩大采矿工具纵向挖掘范围", 0x9B59B6, 1);
        reg("sharpened", "磨制升级", "Sharpened", "磨制工具+燧石：将工具挖掘等级提升至磨制材质等级（不占槽）", 0x9CE8FF, 1);
        reg("embossed", "特性刻印", "Embossed", "史莱姆结晶+任意工具部件：不占槽永久刻印该材质特性！", 0x66FF99, 1);
    }

    private static void reg(String id, String cn, String en, String desc, int col, int max) {
        ModDef d = new ModDef(id, cn, en, desc, col, max);
        DEFS.put(id, d);
        ALL.add(d);
    }

    public static ModDef get(String id) {
        return DEFS.get(id);
    }

    public static List<ModDef> all() {
        return Collections.unmodifiableList(ALL);
    }

    public static ItemStack tryApplyModifier(ItemStack toolStack, ItemStack[] modSlots, int[] consumeOut) {
        if (toolStack == null || !(toolStack.getItem() instanceof ItemTinkerTool)) return null;
        ItemTinkerTool tool = (ItemTinkerTool) toolStack.getItem();
        NBTTagCompound orig = ToolBuilder.getData(toolStack);
        if (orig == null) return null;

        List<Integer> active = new ArrayList<>();
        for (int i = 0; i < modSlots.length; i++) {
            if (modSlots[i] != null && modSlots[i].stackSize > 0) active.add(i);
        }
        if (active.isEmpty()) return null;

        // 1. Sharpening Kit + Flint (0 modifier cost!)
        if (active.size() == 2) {
            int kitSlot = -1, flintSlot = -1;
            for (int idx : active) {
                ItemStack s = modSlots[idx];
                if (s.getItem() == TinkerContent.sharpeningKit) kitSlot = idx;
                else if (s.itemID == Item.flint.itemID) flintSlot = idx;
            }
            if (kitSlot >= 0 && flintSlot >= 0) {
                int mat = modSlots[kitSlot].getItemSubtype();
                if (orig.getInteger("SharpenMat") == mat) return null;
                ItemStack copy = toolStack.copy();
                NBTTagCompound d = ToolBuilder.getOrCreateData(copy, tool.category);
                d.setInteger("SharpenMat", mat);
                d.getCompoundTag("Modifiers").setInteger("sharpened", 1);
                ToolBuilder.recalculateToolStats(copy, tool.category);
                consumeOut[kitSlot] = 1;
                consumeOut[flintSlot] = 1;
                return copy;
            }

            // 2. Embossment: Slime Crystal + Any ToolPart (0 modifier cost!)
            int crySlot = -1, partSlot = -1;
            for (int idx : active) {
                ItemStack s = modSlots[idx];
                if (s.getItem() == TinkerContent.slimeCrystalGreen
                        || s.getItem() == TinkerContent.slimeCrystalBlue
                        || s.getItem() == TinkerContent.slimeCrystalMagma) {
                    crySlot = idx;
                } else if (s.getItem() instanceof ItemTinkerPart) {
                    partSlot = idx;
                }
            }
            if (crySlot >= 0 && partSlot >= 0 && orig.getInteger("EmbossMat") < 0) {
                int embMat = modSlots[partSlot].getItemSubtype();
                ItemStack copy = toolStack.copy();
                NBTTagCompound d = ToolBuilder.getOrCreateData(copy, tool.category);
                d.setInteger("EmbossMat", embMat);
                d.getCompoundTag("Modifiers").setInteger("embossed", 1);
                ToolBuilder.recalculateToolStats(copy, tool.category);
                consumeOut[crySlot] = 1;
                consumeOut[partSlot] = 1;
                return copy;
            }

            // 3. Beheading: Ender Pearl + Obsidian
            ItemStack a = modSlots[active.get(0)];
            ItemStack b = modSlots[active.get(1)];
            if ((a.itemID == Item.enderPearl.itemID && b.itemID == Block.obsidian.blockID)
                    || (b.itemID == Item.enderPearl.itemID && a.itemID == Block.obsidian.blockID)) {
                return applySingleMod(toolStack, tool, "beheading", active, consumeOut, 1, 1);
            }
        }

        if (active.size() == 1) {
            int s = active.get(0);
            ItemStack in = modSlots[s];
            int id = in.itemID;
            Item it = in.getItem();
            if (id == Block.blockRedstone.blockID) return applySingleMod(toolStack, tool, "haste", active, consumeOut, 1, 0);
            if (id == Item.redstone.itemID && in.stackSize >= 9) return applySingleMod(toolStack, tool, "haste", active, consumeOut, 9, 0);
            if (id == Block.blockNetherQuartz.blockID) return applySingleMod(toolStack, tool, "sharpness", active, consumeOut, 1, 0);
            if (id == Item.netherQuartz.itemID && in.stackSize >= 4) return applySingleMod(toolStack, tool, "sharpness", active, consumeOut, 4, 0);
            if (id == Item.diamond.itemID) return applySingleMod(toolStack, tool, "diamond", active, consumeOut, 1, 0);
            if (id == Item.emerald.itemID) return applySingleMod(toolStack, tool, "emerald", active, consumeOut, 1, 0);
            if (it == TinkerContent.reinforcement) return applySingleMod(toolStack, tool, "reinforced", active, consumeOut, 1, 0);
            if (id == Block.blockLapis.blockID) return applySingleMod(toolStack, tool, "luck", active, consumeOut, 1, 0);
            if (it == TinkerContent.silkyJewel) return applySingleMod(toolStack, tool, "silktouch", active, consumeOut, 1, 0);
            if (id == Item.blazePowder.itemID && in.stackSize >= 4) return applySingleMod(toolStack, tool, "fiery", active, consumeOut, 4, 0);
            if (it == TinkerContent.necroticBone) return applySingleMod(toolStack, tool, "necrotic", active, consumeOut, 1, 0);
            if (it == TinkerContent.mendingMoss) return applySingleMod(toolStack, tool, "mending_moss", active, consumeOut, 1, 0);
            if (TinkerContent.consecratedSoil != null && id == TinkerContent.consecratedSoil.blockID) return applySingleMod(toolStack, tool, "smite", active, consumeOut, 1, 0);
            if (id == Block.web.blockID) return applySingleMod(toolStack, tool, "webbed", active, consumeOut, 1, 0);
            if (id == Item.netherStar.itemID) return applySingleMod(toolStack, tool, "soulbound", active, consumeOut, 1, 0);
            if (it == TinkerContent.expanderW) return applySingleMod(toolStack, tool, "expander_w", active, consumeOut, 1, 0);
            if (it == TinkerContent.expanderH) return applySingleMod(toolStack, tool, "expander_h", active, consumeOut, 1, 0);
        }
        return null;
    }

    private static ItemStack applySingleMod(ItemStack toolStack, ItemTinkerTool tool, String modId,
                                            List<Integer> slots, int[] consumeOut, int c0, int c1) {
        ModDef def = DEFS.get(modId);
        if (def == null) return null;
        ItemStack copy = toolStack.copy();
        NBTTagCompound d = ToolBuilder.getOrCreateData(copy, tool.category);
        NBTTagCompound mods = d.getCompoundTag("Modifiers");
        int cur = mods.getInteger(modId);
        if (cur >= def.maxLevel) return null;

        // Fortune/Luck vs Silk Touch exclusivity
        if ("luck".equals(modId) && (mods.getInteger("silktouch") > 0 || ToolBuilder.hasTrait(copy, "squeaky"))) return null;
        if ("silktouch".equals(modId) && mods.getInteger("luck") > 0) return null;

        boolean free = "soulbound".equals(modId);
        if (!free && d.getInteger("FreeModifiers") <= 0) return null;

        mods.setInteger(modId, cur + 1);
        if (!free) d.setInteger("UsedModifiers", d.getInteger("UsedModifiers") + 1);
        ToolBuilder.recalculateToolStats(copy, tool.category);

        consumeOut[slots.get(0)] = c0;
        if (slots.size() > 1) consumeOut[slots.get(1)] = c1;
        return copy;
    }
}

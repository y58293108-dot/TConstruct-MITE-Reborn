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

import net.minecraft.Enchantment;
import net.minecraft.EnchantmentHelper;
import net.minecraft.Item;
import net.minecraft.ItemStack;
import net.minecraft.NBTTagCompound;
import net.minecraft.NBTTagList;
import net.minecraft.NBTTagString;
import slimeknights.tconstruct.mite.common.ItemTinkerTool;
import slimeknights.tconstruct.mite.common.ToolCategory;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class ToolBuilder {
    public static final String TAG_TINKER = "Tinker2Data";
    public static final int DEFAULT_MODIFIERS = 3;

    private ToolBuilder() {}

    public static ItemStack buildTool(Item toolItem, ToolCategory cat, int[] partMats) {
        if (toolItem == null || !TinkerMaterials.canAssembleTool(cat, partMats)) return null;
        ItemStack stack = new ItemStack(toolItem, 1, 0);
        NBTTagCompound root = new NBTTagCompound();
        NBTTagCompound d = new NBTTagCompound();
        d.setIntArray("PartMats", partMats.clone());
        d.setInteger("SharpenMat", -1);
        d.setInteger("EmbossMat", -1);
        d.setBoolean("Broken", false);
        d.setInteger("ToolLevel", 0);
        d.setInteger("ToolXP", 0);
        d.setInteger("UsedModifiers", 0);
        d.setCompoundTag("Modifiers", new NBTTagCompound());
        root.setCompoundTag(TAG_TINKER, d);
        stack.setTagCompound(root);
        recalculateToolStats(stack, cat);
        return stack;
    }

    private static final ThreadLocal<Boolean> RECALC_GUARD = new ThreadLocal<>();

    public static NBTTagCompound getData(ItemStack stack) {
        if (stack == null || !stack.hasTagCompound()) return null;
        if (!stack.getTagCompound().hasKey(TAG_TINKER)) return null;
        NBTTagCompound d = stack.getTagCompound().getCompoundTag(TAG_TINKER);
        int epoch = TwilightHardcoreLinkage.getCurrentStatEpoch();
        if (d.getInteger("StatEpoch") != epoch && !Boolean.TRUE.equals(RECALC_GUARD.get())
                && stack.getItem() instanceof ItemTinkerTool) {
            RECALC_GUARD.set(Boolean.TRUE);
            try {
                recalculateToolStats(stack, ((ItemTinkerTool) stack.getItem()).category);
            } finally {
                RECALC_GUARD.remove();
            }
        }
        return d;
    }

    public static NBTTagCompound getOrCreateData(ItemStack stack, ToolCategory cat) {
        if (!stack.hasTagCompound()) stack.setTagCompound(new NBTTagCompound());
        if (!stack.getTagCompound().hasKey(TAG_TINKER)) {
            int n = cat.requiredParts.length;
            int[] def = new int[n];
            for (int i = 0; i < n; i++) {
                def[i] = "bow_string".equals(cat.requiredParts[i]) ? TinkerMaterials.STRING : TinkerMaterials.IRON;
            }
            ItemStack fresh = buildTool(stack.getItem(), cat, def);
            stack.getTagCompound().setCompoundTag(TAG_TINKER, fresh.getTagCompound().getCompoundTag(TAG_TINKER));
        }
        return stack.getTagCompound().getCompoundTag(TAG_TINKER);
    }

    public static void recalculateToolStats(ItemStack stack, ToolCategory cat) {
        NBTTagCompound d = getOrCreateData(stack, cat);
        int[] mats = d.getIntArray("PartMats");
        if (mats == null || mats.length < cat.requiredParts.length) {
            mats = new int[cat.requiredParts.length];
            for (int i = 0; i < mats.length; i++) mats[i] = TinkerMaterials.IRON;
            d.setIntArray("PartMats", mats);
        }

        // Exact TiC 2.13.0.183 Multi-Part Aggregation:
        // Role per part in ToolCategory: 0=HEAD, 1=HANDLE, 2=EXTRA, 3=BOWSTRING
        int headCount = 0, handleCount = 0, extraCount = 0;
        float sumHeadDur = 0, sumSpeed = 0, sumAttack = 0;
        int maxHarvest = 0;
        float sumHandleMod = 0, sumHandleDur = 0;
        float sumExtraDur = 0;
        Set<String> traitSet = new LinkedHashSet<>();
        int bonusModSlots = 0;

        for (int i = 0; i < cat.requiredParts.length; i++) {
            int role = cat.partRoles[i];
            TinkerMaterial m = TinkerMaterials.get(mats[i]);
            if (role == 0) {
                headCount++;
                sumHeadDur += m.headDurability;
                sumSpeed += m.miningSpeed;
                sumAttack += m.attackDamage;
                if (m.miteHarvestLevel > maxHarvest) maxHarvest = m.miteHarvestLevel;
                for (String t : m.headTraits) traitSet.add(t);
            } else if (role == 1) {
                handleCount++;
                sumHandleMod += m.handleModifier;
                sumHandleDur += m.handleDurability;
                for (String t : m.partTraits) traitSet.add(t);
            } else if (role == 2) {
                extraCount++;
                sumExtraDur += m.extraDurability;
                for (String t : m.partTraits) traitSet.add(t);
            }
        }

        int embossId = d.hasKey("EmbossMat") ? d.getInteger("EmbossMat") : -1;
        if (embossId >= 0) {
            TinkerMaterial emb = TinkerMaterials.get(embossId);
            for (String t : emb.headTraits) traitSet.add(t);
            for (String t : emb.partTraits) traitSet.add(t);
        }

        int sharpenId = d.hasKey("SharpenMat") ? d.getInteger("SharpenMat") : -1;
        if (sharpenId >= 0) {
            maxHarvest = TinkerMaterials.get(sharpenId).miteHarvestLevel;
        }

        float baseDur = headCount > 0 ? (sumHeadDur / headCount) : 150.0f;
        if (extraCount > 0) baseDur += (sumExtraDur / extraCount);
        float handleMod = handleCount > 0 ? (sumHandleMod / handleCount) : 1.0f;
        float handleAdd = handleCount > 0 ? (sumHandleDur / handleCount) : 0.0f;

        int durability = Math.max(10, Math.round((baseDur * handleMod + handleAdd) * cat.durabilityMult));
        float speed = (headCount > 0 ? (sumSpeed / headCount) : 4.0f) * cat.miningSpeedMult;
        float attack = ((headCount > 0 ? (sumAttack / headCount) : 2.0f) * cat.damageMult) + cat.baseDamageAdd;

        if (traitSet.contains("cheapskate")) durability = Math.max(10, Math.round(durability * 0.80f));
        if (traitSet.contains("fractured")) attack += 0.5f;
        if (traitSet.contains("lightweight")) speed *= 1.10f;

        // Per-part bonus modifier slots (Paper, Gold, Ancient Metal, Uru, Vibranium, Astral Orichalcum!)
        for (int i = 0; i < cat.requiredParts.length; i++) {
            int mid = mats[i];
            if (mid == TinkerMaterials.PAPER) bonusModSlots += (cat.partRoles[i] == 0 ? 2 : 1);
        }
        if (traitSet.contains("golden_grace")) bonusModSlots += 1;
        if (traitSet.contains("ancient_relic") && mats[0] == TinkerMaterials.ANCIENT_METAL) bonusModSlots += 1;
        if (traitSet.contains("uru_thunder") && mats[0] == TinkerMaterials.URU) bonusModSlots += 1;
        if (traitSet.contains("vibranium_kinetic") && mats[0] == TinkerMaterials.VIBRANIUM) bonusModSlots += 2;
        if (traitSet.contains("astral_conduit")) bonusModSlots += 2;

        NBTTagCompound mods = d.getCompoundTag("Modifiers");
        if (mods.getInteger("emerald") > 0) {
            durability = Math.round(durability * 1.5f);
            if (maxHarvest < 2) maxHarvest = 2;
        }
        if (mods.getInteger("diamond") > 0) {
            durability += 250;
            speed += 0.5f;
            attack += 0.5f;
            if (maxHarvest < 3) maxHarvest = 3;
        }
        int haste = mods.getInteger("haste");
        if (haste > 0) speed += haste * 1.0f;

        int sharp = mods.getInteger("sharpness");
        if (sharp > 0) attack += sharp * 0.75f;

        if (traitSet.contains("squeaky")) {
            attack = 0.0f;
        }

        int totalMods = DEFAULT_MODIFIERS + bonusModSlots + d.getInteger("ToolLevel");
        int freeMods = Math.max(0, totalMods - d.getInteger("UsedModifiers"));

        d.setInteger("MaxDurability", durability);
        d.setFloat("MiningSpeed", speed);
        d.setFloat("AttackDamage", attack);
        d.setInteger("HarvestLevel", maxHarvest);
        d.setInteger("TotalModifiers", totalMods);
        d.setInteger("FreeModifiers", freeMods);
        d.setInteger("StatEpoch", TwilightHardcoreLinkage.getCurrentStatEpoch());

        NBTTagList tl = new NBTTagList();
        for (String tr : traitSet) tl.appendTag(new NBTTagString(tr, tr));
        d.setTag("Traits", tl);

        // Strict Zero-Vanilla-Enchanting Rule: NEVER attach vanilla "ench" tags!
        // Tinkers' Lapis (luck) & Silky Jewel (silktouch) hook directly via EnchantmentHelperTinkerMixin & EntityPlayerTinkerMixin!
        TinkerEnchantmentBan.stripVanillaEnchantTags(stack);

        if (stack.getItemDamage() >= durability) {
            stack.setItemDamage(durability);
            d.setBoolean("Broken", true);
        }
    }

    public static int getMaxDurability(ItemStack stack) {
        NBTTagCompound d = getData(stack);
        return d != null && d.getInteger("MaxDurability") > 0 ? d.getInteger("MaxDurability") : 200;
    }

    public static boolean isBroken(ItemStack stack) {
        NBTTagCompound d = getData(stack);
        if (d == null) return false;
        return d.getBoolean("Broken") || stack.getItemDamage() >= getMaxDurability(stack);
    }

    public static void setBroken(ItemStack stack, boolean broken) {
        NBTTagCompound d = getData(stack);
        if (d != null) d.setBoolean("Broken", broken);
    }

    public static int getHarvestLevel(ItemStack stack) {
        if (isBroken(stack)) return -1;
        NBTTagCompound d = getData(stack);
        return d != null ? d.getInteger("HarvestLevel") : 0;
    }

    public static float getMiningSpeed(ItemStack stack) {
        if (isBroken(stack)) return 0.0f;
        NBTTagCompound d = getData(stack);
        if (d == null) return 1.0f;
        float sp = d.getFloat("MiningSpeed");
        // Stonebound dynamic bonus as durability wears down!
        if (hasTrait(stack, "stonebound")) {
            sp += (float) Math.log(stack.getItemDamage() / 72.0 + 1.0) * 2.0f;
        }
        return sp;
    }

    public static float getAttackDamage(ItemStack stack) {
        if (isBroken(stack)) return 0.0f;
        NBTTagCompound d = getData(stack);
        if (d == null) return 1.0f;
        float atk = d.getFloat("AttackDamage");
        // Jagged dynamic bonus as durability wears down!
        if (hasTrait(stack, "jagged")) {
            atk += (float) Math.log(stack.getItemDamage() / 72.0 + 1.0) * 1.8f;
        }
        return atk;
    }

    public static int[] getPartMaterials(ItemStack stack) {
        NBTTagCompound d = getData(stack);
        return d != null ? d.getIntArray("PartMats") : new int[]{TinkerMaterials.IRON, TinkerMaterials.IRON, TinkerMaterials.IRON};
    }

    public static List<String> getTraits(ItemStack stack) {
        List<String> out = new ArrayList<>();
        NBTTagCompound d = getData(stack);
        if (d == null || !d.hasKey("Traits")) return out;
        NBTTagList tl = d.getTagList("Traits");
        for (int i = 0; i < tl.tagCount(); i++) {
            if (tl.tagAt(i) instanceof NBTTagString) {
                out.add(((NBTTagString) tl.tagAt(i)).data);
            }
        }
        return out;
    }

    public static boolean hasTrait(ItemStack stack, String traitId) {
        return getTraits(stack).contains(traitId);
    }

    public static int getModifierLevel(ItemStack stack, String modId) {
        NBTTagCompound d = getData(stack);
        if (d == null || !d.hasKey("Modifiers")) return 0;
        return d.getCompoundTag("Modifiers").getInteger(modId);
    }

    public static int getXpForNextLevel(int lvl) {
        int req = 100;
        for (int i = 0; i < lvl; i++) req = Math.round(req * 1.8f);
        return req;
    }

    public static boolean addToolXP(ItemStack stack, int xpGain) {
        if (stack == null || !(stack.getItem() instanceof ItemTinkerTool) || isBroken(stack) || xpGain <= 0) return false;
        ItemTinkerTool tool = (ItemTinkerTool) stack.getItem();
        NBTTagCompound d = getOrCreateData(stack, tool.category);
        int lvl = d.getInteger("ToolLevel");
        if (lvl >= 6) return false;
        int xp = d.getInteger("ToolXP") + xpGain;
        int req = getXpForNextLevel(lvl);
        if (xp >= req) {
            d.setInteger("ToolLevel", lvl + 1);
            d.setInteger("ToolXP", xp - req);
            recalculateToolStats(stack, tool.category);
            return true;
        }
        d.setInteger("ToolXP", xp);
        return false;
    }

    public static int repairTool(ItemStack stack, int units) {
        if (stack == null || units <= 0) return 0;
        int dmg = stack.getItemDamage();
        if (dmg <= 0 && !isBroken(stack)) return 0;
        int max = getMaxDurability(stack);
        float mult = 1.0f;
        if (hasTrait(stack, "cheap") || hasTrait(stack, "cheapskate")) mult += 0.25f;
        if (hasTrait(stack, "relentless")) mult += 0.40f;
        int heal = Math.max(1, Math.round((max * units / 27.0f) * mult));
        int next = Math.max(0, dmg - heal);
        stack.setItemDamage(next);
        if (next < max) setBroken(stack, false);
        return dmg - next;
    }
}

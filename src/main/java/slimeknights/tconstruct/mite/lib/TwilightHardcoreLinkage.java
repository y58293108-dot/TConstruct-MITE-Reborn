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

import net.minecraft.Entity;
import net.minecraft.Item;
import net.minecraft.ItemStack;

public final class TwilightHardcoreLinkage {
    private static Boolean cachedHardcoreFlag = null;

    private TwilightHardcoreLinkage() {}

    private static boolean classPresentOnClasspath(String fqcn) {
        try {
            ClassLoader cl = TwilightHardcoreLinkage.class.getClassLoader();
            Class.forName(fqcn, false, cl);
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    /**
     * Returns true when the High-Difficulty Special Twilight Forest is installed (or forced via
     * `-Dtconstruct.hardTwilight=true/false` for dual-mode verification).
     */
    public static boolean isHardcoreTwilightLoaded() {
        String prop = System.getProperty("tconstruct.hardTwilight");
        if ("true".equalsIgnoreCase(prop)) return true;
        if ("false".equalsIgnoreCase(prop)) return false;
        if (cachedHardcoreFlag != null) return cachedHardcoreFlag.booleanValue();
        boolean detected = classPresentOnClasspath("twilightforest.entity.boss.BossBalance")
                || classPresentOnClasspath("twilightforest.entity.boss.BossEncounterHealth")
                || classPresentOnClasspath("twilightforest.entity.boss.EntityTFCrimsonWitch")
                || classPresentOnClasspath("port.twilight.content.RadiantArmorSet")
                || classPresentOnClasspath("port.twilight.mixin.EnderDragonBalanceMixin");
        cachedHardcoreFlag = Boolean.valueOf(detected);
        return detected;
    }

    public static void clearDetectionCache() {
        cachedHardcoreFlag = null;
    }

    /**
     * Stat epoch tag stored in assembled Tool & Armor NBT so even ALREADY-CRAFTED gear in existing saves
     * refreshes automatically when entering a world with High-Difficulty Special Twilight Forest installed!
     */
    public static int getCurrentStatEpoch() {
        return isHardcoreTwilightLoaded() ? 1601 : 1600;
    }

    public static float getMaxEndgameProtection() {
        return isHardcoreTwilightLoaded() ? 15.0f : 13.0f;
    }

    public static boolean isTwilightBossEntity(Entity entity) {
        if (entity == null) return false;
        String cn = entity.getClass().getName();
        return cn.startsWith("twilightforest.entity.boss.")
                || cn.contains("EntityTFNaga") || cn.contains("EntityTFLich")
                || cn.contains("EntityTFMinoshroom") || cn.contains("EntityTFHydra")
                || cn.contains("EntityTFKnightPhantom") || cn.contains("EntityTFYetiAlpha")
                || cn.contains("EntityTFUrGhast") || cn.contains("EntityTFSnowQueen")
                || cn.contains("EntityTFCrimsonWitch");
    }

    public static boolean isTwilightFieryCatalyst(ItemStack stack) {
        if (stack == null || stack.getItem() == null) return false;
        Item fb = TinkerMaterials.reflectTwilightItem("fiery_blood");
        Item ft = TinkerMaterials.reflectTwilightItem("fiery_tears");
        return (fb != null && stack.itemID == fb.itemID) || (ft != null && stack.itemID == ft.itemID);
    }

    /**
     * Scales selected mid-to-endgame Smeltery Alloys & Twilight Boss Metals when High-Difficulty Special Twilight
     * Forest is loaded, while keeping ALL vanilla MITE 196 base metals (Gold/Copper/Silver/Iron/Ancient/Mithril/Adamantium)
     * 100% untouched!
     *
     * Hardcore Twilight Alloy Progression (every 0.333 Chestplate = 1 MITE tier):
     *   - 青铜 (bronze):            8.0级 ->  8.5级 (胸甲 2.83 | 阔剑  8.4 | 镐耐久  160 | 胸耐久  192)
     *   - 铁木 (twilight_ironwood): 8.0级 ->  8.8级 (胸甲 2.93 | 阔剑  8.8 | 镐耐久  490 | 胸耐久  672)
     *   - 钢叶 (twilight_steeleaf): 8.5级 ->  9.6级 (胸甲 3.20 | 阔剑  9.6 | 镐耐久  660 | 胸耐久 1024)
     *   - 精钢 (steel):             9.0级 ->  9.8级 (胸甲 3.27 | 阔剑  9.8 | 镐耐久  420 | 胸耐久  768)
     *   - 骑士金属 (knightmetal):   9.0级 -> 10.2级 (胸甲 3.40 | 阔剑 10.2 | 镐耐久 1020 | 胸耐久 1792)
     *   - 辉银 (sterlingsilver):    9.5级 -> 10.5级 (胸甲 3.50 | 阔剑 10.5 | 棍棒  9.5 | 劈刀 11.65 | 镐耐久  680 | 胸耐久  960)
     *   - 暮色炽铁 (twilight_fiery):10.0级 -> 11.8级 (胸甲 3.93 | 阔剑 11.8 | 棍棒 10.8 | 劈刀 13.08 | 镐耐久 1680 | 胸耐久 2560)
     *   - 奥利哈刚 (aetherium):     10.5级 -> 12.0级 (胸甲 4.00 | 阔剑 12.0 | 棍棒 11.0 | 劈刀 13.30 | 镐耐久 1450 | 胸耐久 2160)
     *   - 玛玉灵 (manyullyn):       10.5级 -> 12.0级 (胸甲 4.00 | 阔剑 12.0 | 棍棒 11.0 | 劈刀 13.30 | 镐耐久 1950 | 胸耐久 2688)
     *   - 熔岩钢 (hellsteel):       10.8级 -> 12.5级 (胸甲 4.17 | 阔剑 12.5 | 棍棒 11.5 | 劈刀 13.85 | 镐耐久 1880 | 胸耐久 2688)
     *   - 乌鲁 (uru):               11.5级 -> 13.0级 (胸甲 4.33 | 阔剑 13.0 | 镐耐久 3200 | 胸耐久 5120)
     *   - 钴钢 (celestial):         12.0级 -> 14.0级 (胸甲 4.67 | 阔剑 14.0 | 棍棒 13.0 | 劈刀 15.50 | 镐耐久 3950 | 胸耐久 6400)
     *   - 振金 (vibranium):         12.5级 -> 14.5级 (胸甲 4.83 | 阔剑 14.5 | 镐耐久 4750 | 胸耐久 7360)
     *   - 泰坦金 (primordial):      13.0级 -> 15.0级 (胸甲 5.00 | 全套15.00 | 阔剑 15.0 | 棍棒 14.0 | 劈刀 16.60 | 镐耐久 5400 | 胸耐久 8192)
     */
    public static TinkerMaterial adaptTinkerMaterial(TinkerMaterial m) {
        if (m == null || !isHardcoreTwilightLoaded()) return m;
        switch (m.key) {
            case "bronze":
                return rebuild(m, 145, 8.2f, 4.4f, 3, 1.06f, 20, 22, 9.00f, 8.5f, 1.00f, 2.16f, 0.5f, 0.84f);
            case "steel":
                return rebuild(m, 370, 9.6f, 5.8f, 4, 1.08f, 38, 48, 36.00f, 9.8f, 1.00f, 8.64f, 1.1f, 3.36f);
            case "sterlingsilver":
                return rebuild(m, 580, 10.4f, 6.5f, 4, 1.10f, 52, 72, 45.00f, 10.5f, 1.00f, 10.80f, 1.2f, 4.20f);
            case "twilight_ironwood":
                return rebuild(m, 445, 8.8f, 4.8f, 3, 1.06f, 46, 64, 31.50f, 8.8f, 1.00f, 7.56f, 0.7f, 2.94f);
            case "twilight_steeleaf":
                return rebuild(m, 595, 10.0f, 5.6f, 4, 1.08f, 56, 82, 48.00f, 9.6f, 1.00f, 11.52f, 0.9f, 4.48f);
            case "twilight_knightmetal":
                return rebuild(m, 890, 10.2f, 6.2f, 4, 1.10f, 72, 130, 84.00f, 10.2f, 1.00f, 20.16f, 1.3f, 7.84f);
            case "twilight_fiery":
                return rebuild(m, 1440, 12.0f, 7.8f, 5, 1.14f, 105, 190, 120.00f, 11.8f, 1.00f, 28.80f, 1.7f, 11.20f);
            case "aetherium":
                return rebuild(m, 1220, 12.8f, 8.0f, 5, 1.15f, 95, 160, 101.25f, 12.0f, 1.00f, 24.30f, 1.6f, 9.45f);
            case "manyullyn":
                return rebuild(m, 1650, 12.5f, 8.0f, 5, 1.15f, 115, 210, 126.00f, 12.0f, 1.00f, 30.24f, 1.8f, 11.76f);
            case "hellsteel":
                return rebuild(m, 1590, 12.6f, 8.5f, 5, 1.15f, 110, 200, 126.00f, 12.5f, 1.00f, 30.24f, 1.9f, 11.76f);
            case "uru":
                return rebuild(m, 2680, 14.8f, 9.0f, 5, 1.17f, 155, 360, 240.00f, 13.0f, 1.00f, 57.60f, 2.2f, 22.40f);
            case "celestial":
                return rebuild(m, 3260, 15.6f, 10.0f, 6, 1.18f, 185, 420, 300.00f, 14.0f, 1.00f, 72.00f, 2.6f, 28.00f);
            case "vibranium":
                return rebuild(m, 3880, 16.5f, 10.5f, 6, 1.20f, 210, 480, 345.00f, 14.5f, 1.00f, 82.80f, 2.8f, 32.20f);
            case "primordial":
                return rebuild(m, 4380, 17.5f, 11.0f, 6, 1.22f, 240, 540, 384.00f, 15.0f, 1.00f, 92.16f, 3.2f, 35.84f);
            default:
                return m;
        }
    }

    private static TinkerMaterial rebuild(
            TinkerMaterial m, int headDur, float speed, float attack, int harv,
            float handleMod, int handleDur, int extraDur,
            float armCoreDur, float armCoreDef, float armPlateMod, float armPlateDur, float armTough, float armTrimDur) {
        return new TinkerMaterial(
                m.id, m.key, m.cnName, m.enName, m.color, m.texVariant, m.castFluid,
                headDur, speed, attack, harv,
                handleMod, handleDur, extraDur,
                m.bowDrawSpeed, m.bowRangeMult, Math.max(m.bowBonusDamage, attack * 0.30f),
                armCoreDur, armCoreDef, armPlateMod, armPlateDur, armTough, armTrimDur,
                m.headTraits, m.partTraits, m.sourceMod
        );
    }
}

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
import net.minecraft.BlockLog;
import net.minecraft.Item;
import net.minecraft.ItemStack;
import net.xiaoyu233.fml.FishModLoader;
import slimeknights.tconstruct.mite.api.TinkerAddonApi;
import slimeknights.tconstruct.mite.common.TinkerContent;
import slimeknights.tconstruct.mite.common.ToolCategory;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class TinkerMaterials {
    // 0..23: Classic TiC 2.13.0.183 Materials
    public static final int WOOD = 0;
    public static final int STONE = 1;
    public static final int FLINT = 2;
    public static final int CACTUS = 3;
    public static final int BONE = 4;
    public static final int OBSIDIAN = 5;
    public static final int PRISMARINE = 6;
    public static final int ENDSTONE = 7;
    public static final int PAPER = 8;
    public static final int SPONGE = 9;
    public static final int FIREWOOD = 10;
    public static final int SLIME = 11;
    public static final int BLUESLIME = 12;
    public static final int KNIGHTSLIME = 13;
    public static final int MAGMASLIME = 14;
    public static final int NETHERRACK = 15;
    public static final int COBALT = 16;
    public static final int ARDITE = 17;
    public static final int MANYULLYN = 18;
    public static final int PIGIRON = 19;
    public static final int ALUBRASS = 20;
    public static final int BRONZE = 21;
    public static final int STEEL = 22;
    public static final int ELECTRUM = 23;

    // 24..38: MITE + MITE-ITE 2.0.31 + MITE-ITF-Reborn 17.3.4 Materials
    public static final int IRON = 24;
    public static final int COPPER = 25;
    public static final int SILVER = 26;
    public static final int GOLD = 27;
    public static final int ANCIENT_METAL = 28;
    public static final int MITHRIL = 29;
    public static final int ADAMANTIUM = 30;
    public static final int NICKEL = 31;
    public static final int TUNGSTEN = 32;
    public static final int URU = 33;
    public static final int VIBRANIUM = 34;
    public static final int SACRED_ANCIENT_METAL = 35;
    public static final int FAKE_VIBRANIUM = 36;
    public static final int WOLF_FUR = 37;
    public static final int ICE_CHUNK = 38;

    // 39..43: 5 Custom MITE Special Smeltery Alloys
    public static final int STERLINGSILVER = 39;
    public static final int AETHERIUM = 40;
    public static final int HELLSTEEL = 41;
    public static final int CELESTIAL = 42;
    public static final int PRIMORDIAL = 43;

    // 44: Bowstring dedicated fiber material
    public static final int STRING = 44;

    // 45..50: Twilight Forest MITE (twilight_mite) Native Materials!
    public static final int TWILIGHT_IRONWOOD = 45;
    public static final int TWILIGHT_STEELEAF = 46;
    public static final int TWILIGHT_KNIGHTMETAL = 47;
    public static final int TWILIGHT_FIERY = 48;
    public static final int TWILIGHT_NAGASCALE = 49;
    public static final int TWILIGHT_YETIFUR = 50;

    // Dynamic third-party mineral associations (populated automatically by DynamicModMaterialScanner!)
    public static final class DynamicMetalBinding {
        public final int matId;
        public final Item ingotItem;
        public Item nuggetItem;
        public Block storageBlock;
        public int oreItemId;
        public final boolean allowPartBuilder;

        public DynamicMetalBinding(int matId, Item ingotItem, Item nuggetItem, Block storageBlock, int oreItemId) {
            this(matId, ingotItem, nuggetItem, storageBlock, oreItemId, false);
        }

        public DynamicMetalBinding(int matId, Item ingotItem, Item nuggetItem, Block storageBlock, int oreItemId, boolean allowPartBuilder) {
            this.matId = matId;
            this.ingotItem = ingotItem;
            this.nuggetItem = nuggetItem;
            this.storageBlock = storageBlock;
            this.oreItemId = oreItemId;
            this.allowPartBuilder = allowPartBuilder;
        }
    }

    private static final Map<Integer, TinkerMaterial> BY_ID = new LinkedHashMap<>();
    private static final Map<String, TinkerMaterial> BY_KEY = new LinkedHashMap<>();
    private static final Map<String, TinkerMaterial> BY_FLUID = new LinkedHashMap<>();
    private static final List<TinkerMaterial> ALL_LIST = new ArrayList<>();
    private static final List<TinkerMaterial> BASE_BUILTINS = new ArrayList<>();
    private static final Map<Integer, DynamicMetalBinding> DYNAMIC_BINDINGS = new LinkedHashMap<>();
    private static final Map<Integer, String> DYNAMIC_ORE_TO_FLUID = new HashMap<>();
    private static int nextDynamicId = 60;

    static {
        // =====================================================================
        // Authentic MITE 196 White-Board Stat Calibration (v1.4.0):
        // - attackDamage = exact MITE Material.getDamageVsEntity() (0.0 .. 7.0)
        //   (Broadsword = 4.0 + dmg -> Copper 7, Iron 8, Mithril 9, Adamantium 10, Titan Gold 11)
        //   (Club       = 3.0 + dmg -> Copper 6, Iron 7, Mithril 8, Adamantium 9,  Titan Gold 10)
        //   (Pickaxe    = 2.0 + dmg -> Copper 5, Iron 6, Mithril 7, Adamantium 8,  Titan Gold 9)
        // - miteHarvestLevel = exact MITE ItemTool.getMaterialHarvestLevel() (0 .. 6)
        // - miningSpeed = exact MITE 4.0 * harvestEfficiency (4.0 .. 14.0)
        // - armorCoreDefense = exact MITE full-set matProt (1.0 .. 11.0; Chestplate = matProt * 8/24 = matProt/3)
        // - armor durabilities (core 75% + plate 18% + trim 7% = 100% of MITE mat.durability; Chestplate = 16 * mat.dur)
        // =====================================================================

        // --- Tier 0..1: Non-Metal Early Materials ---
        reg(new TinkerMaterial(WOOD, "wood", "木", "Wood", 0x8E661B, "", null,
                24, 4.0f, 0.0f, 0, 1.00f, 4, 4, 1.0f, 1.0f, 0.0f,
                0.75f, 2.0f, 1.00f, 0.18f, 0.0f, 0.07f,
                new String[]{"ecological"}, new String[]{"ecological"}, "base"));
        reg(new TinkerMaterial(STONE, "stone", "石", "Stone", 0x999999, "", "seared_stone",
                36, 4.5f, 1.0f, 1, 0.80f, -4, 4, 0.5f, 0.6f, 0.0f,
                1.20f, 3.5f, 0.90f, 0.25f, 0.0f, 0.10f,
                new String[]{"cheapskate"}, new String[]{"cheap"}, "base"));
        reg(new TinkerMaterial(FLINT, "flint", "燧石", "Flint", 0x696969, "_contrast", null,
                44, 5.0f, 1.0f, 1, 0.90f, 3, 6, 0.6f, 0.8f, 0.2f,
                1.50f, 4.0f, 0.95f, 0.36f, 0.2f, 0.14f,
                new String[]{"crude2"}, new String[]{"crude1"}, "base"));
        reg(new TinkerMaterial(CACTUS, "cactus", "仙人掌", "Cactus", 0x00A10F, "_cactus", null,
                52, 5.0f, 1.5f, 1, 0.95f, 6, 8, 1.0f, 0.9f, 0.3f,
                1.80f, 4.5f, 0.95f, 0.43f, 0.0f, 0.17f,
                new String[]{"prickly"}, new String[]{"prickly"}, "base"));
        reg(new TinkerMaterial(BONE, "bone", "骨", "Bone", 0xEDE6BF, "", null,
                56, 5.0f, 1.5f, 1, 1.05f, 8, 10, 0.95f, 1.05f, 0.4f,
                2.10f, 5.0f, 1.02f, 0.50f, 0.3f, 0.20f,
                new String[]{"splintering"}, new String[]{"fractured"}, "base"));
        reg(new TinkerMaterial(PAPER, "paper", "纸", "Paper", 0xFFFFFF, "_paper", null,
                12, 2.0f, 0.0f, 0, 0.35f, 2, 4, 1.2f, 0.5f, 0.0f,
                0.50f, 1.0f, 0.60f, 0.12f, 0.0f, 0.05f,
                new String[]{"writable2"}, new String[]{"writable1"}, "base"));
        reg(new TinkerMaterial(SPONGE, "sponge", "海绵", "Sponge", 0xCACA4E, "", null,
                90, 4.0f, 0.0f, 0, 1.05f, 16, 16, 1.05f, 0.75f, 0.0f,
                1.50f, 2.0f, 1.00f, 0.36f, 0.0f, 0.14f,
                new String[]{"squeaky"}, new String[]{"squeaky"}, "base"));
        reg(new TinkerMaterial(SLIME, "slime", "绿史莱姆", "Green Slime", 0x82C873, "", null,
                150, 4.5f, 1.0f, 1, 0.90f, 20, 30, 0.90f, 1.15f, 0.2f,
                4.50f, 3.0f, 0.95f, 1.08f, 0.4f, 0.42f,
                new String[]{"slimey_green"}, new String[]{"slimey_green"}, "tic"));
        reg(new TinkerMaterial(BLUESLIME, "blueslime", "蓝史莱姆", "Blue Slime", 0x74C8C7, "", null,
                130, 4.5f, 1.0f, 1, 1.12f, 10, 24, 1.00f, 1.05f, 0.2f,
                4.00f, 3.0f, 1.10f, 0.96f, 0.4f, 0.38f,
                new String[]{"slimey_blue"}, new String[]{"slimey_blue"}, "tic"));
        reg(new TinkerMaterial(MAGMASLIME, "magmaslime", "岩浆史莱姆", "Magma Slime", 0xFF960D, "", null,
                140, 5.2f, 1.8f, 1, 0.95f, 12, 22, 1.05f, 1.05f, 0.4f,
                4.20f, 5.0f, 1.00f, 1.00f, 0.5f, 0.40f,
                new String[]{"superheat"}, new String[]{"flammable"}, "tic"));
        reg(new TinkerMaterial(NETHERRACK, "netherrack", "地狱岩", "Netherrack", 0xB84F4F, "", null,
                60, 5.2f, 1.5f, 1, 0.90f, -4, 8, 0.75f, 0.85f, 0.3f,
                2.00f, 4.5f, 0.92f, 0.48f, 0.0f, 0.18f,
                new String[]{"aridiculous", "hellish"}, new String[]{"hellish"}, "base"));
        reg(new TinkerMaterial(WOLF_FUR, "wolf_fur", "狼皮", "Wolf Fur", 0xB5ACA0, "", null,
                56, 5.0f, 1.5f, 1, 1.08f, 12, 12, 1.05f, 1.00f, 0.3f,
                2.40f, 5.0f, 1.05f, 0.58f, 0.2f, 0.22f,
                new String[]{"warm_grip"}, new String[]{"warm_grip"}, "itf"));
        reg(new TinkerMaterial(ICE_CHUNK, "ice_chunk", "寒冰块", "Ice Chunk", 0x9FD8FF, "", null,
                52, 5.2f, 1.5f, 1, 0.95f, 6, 8, 0.95f, 1.00f, 0.4f,
                1.80f, 4.5f, 0.95f, 0.43f, 0.2f, 0.17f,
                new String[]{"frostbite_edge"}, new String[]{"frostbite_edge"}, "itf"));

        // --- Tier 2 (Lv.2 铜金/黑曜石级): harv=2, eff=6.0..7.5, dmg=2.0..3.5, matProt=6.0..7.5 (Chest 2.00..2.50) ---
        reg(new TinkerMaterial(OBSIDIAN, "obsidian", "黑曜石", "Obsidian", 0x601CC4, "_contrast", "obsidian",
                56, 6.0f, 2.0f, 2, 0.90f, 0, 10, 0.65f, 0.90f, 0.5f,
                2.40f, 6.0f, 0.95f, 0.58f, 0.8f, 0.22f,
                new String[]{"duritos"}, new String[]{"duritos"}, "base"));
        reg(new TinkerMaterial(PRISMARINE, "prismarine", "海晶石", "Prismarine", 0x7ED6C1, "_contrast", null,
                95, 6.2f, 2.5f, 2, 0.90f, -4, 15, 0.80f, 0.95f, 0.5f,
                3.60f, 6.0f, 0.95f, 0.86f, 0.4f, 0.34f,
                new String[]{"jagged", "aquadynamic"}, new String[]{"aquadynamic"}, "base"));
        reg(new TinkerMaterial(ENDSTONE, "endstone", "末地石", "End Stone", 0xE0D89B, "", null,
                105, 6.0f, 2.5f, 2, 0.95f, 5, 15, 0.85f, 0.95f, 0.5f,
                3.80f, 6.0f, 0.95f, 0.90f, 0.4f, 0.36f,
                new String[]{"alien"}, new String[]{"enderference"}, "base"));
        reg(new TinkerMaterial(FIREWOOD, "firewood", "烈焰木", "Lavawood", 0xCC5300, "", null,
                120, 6.5f, 2.5f, 2, 1.00f, 10, 20, 1.00f, 1.00f, 0.6f,
                4.20f, 6.0f, 1.00f, 1.00f, 0.3f, 0.40f,
                new String[]{"autosmelt"}, new String[]{"autosmelt"}, "tic"));
        reg(new TinkerMaterial(FAKE_VIBRANIUM, "fake_vibranium", "伪振金", "Pseudo-Vibranium", 0x7A8EC2, "_contrast", "fake_vibranium",
                64, 6.5f, 2.0f, 2, 0.95f, 6, 10, 0.90f, 1.00f, 0.5f,
                3.00f, 6.0f, 1.00f, 0.72f, 0.3f, 0.28f,
                new String[]{"resonant_echo"}, new String[]{"resonant_echo"}, "itf"));
        reg(new TinkerMaterial(GOLD, "gold", "金", "Gold", 0xEDD02A, "_contrast", "gold",
                42, 7.0f, 2.0f, 2, 0.95f, 3, 6, 1.15f, 0.95f, 0.4f,
                3.00f, 6.0f, 1.00f, 0.72f, 0.0f, 0.28f,
                new String[]{"golden_grace"}, new String[]{"golden_grace"}, "mite"));
        reg(new TinkerMaterial(COPPER, "copper", "铜", "Copper", 0xC97818, "_contrast", "copper",
                54, 7.0f, 3.0f, 2, 1.00f, 10, 8, 0.85f, 1.05f, 0.6f,
                3.00f, 7.0f, 1.00f, 0.72f, 0.0f, 0.28f,
                new String[]{"established"}, new String[]{"established"}, "mite"));
        reg(new TinkerMaterial(SILVER, "silver", "银", "Silver", 0xDCE2E8, "_contrast", "silver",
                54, 7.0f, 3.0f, 2, 1.00f, 10, 8, 1.00f, 1.05f, 0.8f,
                3.00f, 7.0f, 1.00f, 0.72f, 0.2f, 0.28f,
                new String[]{"holy_silver"}, new String[]{"holy_silver"}, "mite"));
        reg(new TinkerMaterial(ALUBRASS, "alubrass", "铝黄铜", "Aluminum Brass", 0xE6B43C, "_contrast", "alubrass",
                80, 7.5f, 3.4f, 2, 1.02f, 14, 12, 0.95f, 1.08f, 0.7f,
                4.50f, 7.5f, 1.00f, 1.08f, 0.2f, 0.42f,
                new String[]{"relentless"}, new String[]{"relentless"}, "tic"));
        reg(new TinkerMaterial(ELECTRUM, "electrum", "琥珀金", "Electrum", 0xF0D84E, "_contrast", "electrum",
                76, 8.5f, 3.8f, 2, 1.05f, 12, 12, 1.25f, 1.12f, 0.9f,
                4.50f, 7.8f, 1.00f, 1.08f, 0.3f, 0.42f,
                new String[]{"shocking", "holy_silver"}, new String[]{"shocking", "holy_silver"}, "tic"));
        reg(new TinkerMaterial(BRONZE, "bronze", "青铜", "Bronze", 0xCD8E3C, "_contrast", "bronze",
                105, 7.8f, 3.8f, 2, 1.05f, 15, 16, 0.88f, 1.12f, 0.9f,
                5.40f, 8.0f, 1.00f, 1.30f, 0.4f, 0.50f,
                new String[]{"dense"}, new String[]{"dense"}, "tic"));

        // --- Tier 3 (Lv.3 精铁级): harv=3, eff=8.0..8.5, dmg=4.0..4.5, matProt=8.0..8.5 (Chest 2.67..2.83) ---
        reg(new TinkerMaterial(IRON, "iron", "铁", "Iron", 0xC4C4CA, "_contrast", "iron",
                110, 8.0f, 4.0f, 3, 1.00f, 16, 18, 0.85f, 1.15f, 1.0f,
                6.00f, 8.0f, 1.00f, 1.44f, 0.0f, 0.56f,
                new String[]{"magnetic2"}, new String[]{"magnetic1"}, "mite"));
        reg(new TinkerMaterial(NICKEL, "nickel", "镍", "Nickel", 0xB8C8E6, "_contrast", "nickel",
                120, 8.0f, 4.0f, 3, 1.00f, 18, 20, 0.90f, 1.15f, 1.0f,
                6.75f, 8.0f, 1.00f, 1.62f, 0.3f, 0.63f,
                new String[]{"nickel_slimeproof"}, new String[]{"nickel_slimeproof"}, "itf"));
        reg(new TinkerMaterial(PIGIRON, "pigiron", "生铁", "Pig Iron", 0xF0A8A4, "_contrast", "pigiron",
                175, 8.4f, 4.5f, 3, 1.06f, 24, 28, 0.88f, 1.18f, 1.1f,
                10.50f, 8.5f, 1.00f, 2.52f, 0.5f, 0.98f,
                new String[]{"baconlicious", "tasty"}, new String[]{"tasty"}, "tic"));
        reg(new TinkerMaterial(KNIGHTSLIME, "knightslime", "骑士史莱姆", "Knightslime", 0xAC65E8, "_contrast", "knightslime",
                210, 8.5f, 4.5f, 3, 1.04f, 30, 32, 0.85f, 1.22f, 1.1f,
                12.00f, 8.5f, 1.00f, 2.88f, 0.6f, 1.12f,
                new String[]{"crumbling"}, new String[]{"unnatural"}, "tic"));
        reg(new TinkerMaterial(TWILIGHT_NAGASCALE, "twilight_nagascale", "娜迦鳞片", "Naga Scale", 0x3E742B, "", null,
                150, 8.2f, 4.0f, 3, 1.05f, 20, 22, 1.20f, 1.20f, 1.0f,
                9.00f, 8.0f, 1.00f, 2.16f, 0.4f, 0.84f,
                new String[]{"twilight_precipitate"}, new String[]{"twilight_precipitate"}, "twilight"));
        reg(new TinkerMaterial(TWILIGHT_YETIFUR, "twilight_yetifur", "雪怪毛皮", "Alpha Yeti Fur", 0x7BA4E0, "", null,
                135, 8.0f, 4.0f, 3, 1.05f, 20, 20, 1.05f, 1.10f, 0.9f,
                8.50f, 8.0f, 1.00f, 2.04f, 0.4f, 0.79f,
                new String[]{"twilight_chill_aura"}, new String[]{"twilight_chill_aura"}, "twilight"));
        reg(new TinkerMaterial(STEEL, "steel", "钢", "Steel", 0x7E848C, "_contrast", "steel",
                245, 8.8f, 5.0f, 3, 1.06f, 28, 36, 0.85f, 1.28f, 1.3f,
                15.00f, 9.0f, 1.00f, 3.60f, 0.9f, 1.40f,
                new String[]{"sharp"}, new String[]{"stiff"}, "tic"));

        // --- Tier 4 (Lv.4 远古/暮色级): harv=3..4, eff=8.0..9.6, dmg=4.0..5.5, matProt=8.0..9.0 (Chest 2.67..3.00) ---
        reg(new TinkerMaterial(ANCIENT_METAL, "ancient_metal", "远古金属", "Ancient Metal", 0x9CA696, "_contrast", "ancient_metal",
                215, 8.0f, 4.0f, 3, 1.05f, 26, 35, 0.95f, 1.20f, 1.1f,
                12.00f, 8.0f, 1.00f, 2.88f, 0.5f, 1.12f,
                new String[]{"ancient_relic"}, new String[]{"ancient_relic"}, "mite"));
        reg(new TinkerMaterial(STERLINGSILVER, "sterlingsilver", "辉银", "Gleaming Silver", 0xCCE6FA, "_contrast", "sterlingsilver",
                365, 9.2f, 5.5f, 3, 1.08f, 40, 55, 1.10f, 1.28f, 1.5f,
                26.25f, 9.5f, 1.00f, 6.30f, 0.9f, 2.45f,
                new String[]{"eclipse_silver", "holy_silver", "nickel_slimeproof"},
                new String[]{"eclipse_silver", "holy_silver", "nickel_slimeproof"}, "alloy"));
        reg(new TinkerMaterial(SACRED_ANCIENT_METAL, "sacred_ancient_metal", "神圣远古金属", "Sacred Ancient Metal", 0xB8BA7C, "_contrast", "sacred_ancient_metal",
                260, 8.5f, 4.5f, 3, 1.05f, 32, 42, 1.00f, 1.25f, 1.3f,
                15.00f, 9.0f, 1.00f, 3.60f, 0.7f, 1.40f,
                new String[]{"sacred_purge", "holy_silver"}, new String[]{"sacred_purge", "holy_silver"}, "itf"));
        reg(new TinkerMaterial(TWILIGHT_IRONWOOD, "twilight_ironwood", "铁木", "Ironwood", 0x83764B, "_contrast", "twilight_ironwood",
                380, 8.0f, 4.0f, 3, 1.05f, 40, 55, 1.00f, 1.20f, 1.1f,
                36.00f, 8.0f, 1.00f, 8.64f, 0.5f, 3.36f,
                new String[]{"twilight_vitalroot", "ecological"},
                new String[]{"twilight_vitalroot", "ecological"}, "twilight"));
        reg(new TinkerMaterial(TWILIGHT_STEELEAF, "twilight_steeleaf", "钢叶", "Steeleaf", 0x5E9648, "_contrast", "twilight_steeleaf",
                500, 9.2f, 5.0f, 4, 1.05f, 50, 70, 1.10f, 1.28f, 1.4f,
                54.00f, 8.5f, 1.00f, 12.96f, 0.7f, 5.04f,
                new String[]{"twilight_synergy"}, new String[]{"twilight_synergy"}, "twilight"));
        reg(new TinkerMaterial(TWILIGHT_KNIGHTMETAL, "twilight_knightmetal", "骑士金属", "Knightmetal", 0xA3B391, "_contrast", "twilight_knightmetal",
                760, 8.8f, 5.0f, 4, 1.08f, 60, 110, 0.90f, 1.30f, 1.5f,
                96.00f, 9.0f, 1.00f, 23.04f, 1.0f, 8.96f,
                new String[]{"twilight_stalwart"}, new String[]{"twilight_stalwart"}, "twilight"));
        reg(new TinkerMaterial(TWILIGHT_FIERY, "twilight_fiery", "炽铁", "Fiery Metal", 0xD6621E, "_contrast", "twilight_fiery",
                1150, 10.2f, 6.0f, 4, 1.10f, 85, 155, 1.08f, 1.35f, 1.8f,
                144.00f, 10.0f, 1.00f, 34.56f, 1.3f, 13.44f,
                new String[]{"twilight_twilit_flame", "autosmelt"},
                new String[]{"twilight_twilit_flame"}, "twilight"));

        // --- Tier 5 (Lv.5 秘银/下界合金级): harv=4, eff=9.5..11.0, dmg=5.0..5.5, matProt=9.0..9.5 (Chest 3.00..3.17) ---
        reg(new TinkerMaterial(MITHRIL, "mithril", "秘银", "Mithril", 0xA4BBD0, "_contrast", "mithril",
                580, 10.0f, 5.0f, 4, 1.08f, 50, 85, 1.05f, 1.32f, 1.5f,
                48.00f, 9.0f, 1.00f, 11.52f, 0.8f, 4.48f,
                new String[]{"mithril_arcane"}, new String[]{"mithril_arcane"}, "mite"));
        reg(new TinkerMaterial(AETHERIUM, "aetherium", "奥利哈刚", "Orichalcum", 0x5EE0D6, "_contrast", "aetherium",
                780, 11.5f, 6.5f, 4, 1.12f, 68, 110, 1.22f, 1.42f, 1.9f,
                67.50f, 10.5f, 1.00f, 16.20f, 1.2f, 6.30f,
                new String[]{"astral_conduit", "mithril_arcane"},
                new String[]{"astral_conduit", "mithril_arcane"}, "alloy"));
        reg(new TinkerMaterial(COBALT, "cobalt", "钴", "Cobalt", 0x2882D4, "_contrast", "cobalt",
                680, 11.0f, 5.0f, 4, 1.08f, 55, 95, 1.10f, 1.32f, 1.5f,
                54.00f, 9.0f, 1.00f, 12.96f, 0.6f, 5.04f,
                new String[]{"momentum"}, new String[]{"lightweight"}, "tic"));
        reg(new TinkerMaterial(ARDITE, "ardite", "阿迪特", "Ardite", 0xE05414, "_contrast", "ardite",
                820, 9.5f, 5.0f, 4, 1.12f, 65, 120, 0.85f, 1.25f, 1.4f,
                63.75f, 9.0f, 1.00f, 15.30f, 1.2f, 5.95f,
                new String[]{"stonebound"}, new String[]{"petramor"}, "tic"));
        reg(new TinkerMaterial(TUNGSTEN, "tungsten", "钨", "Tungsten", 0x585860, "_contrast", "tungsten",
                920, 11.0f, 5.0f, 4, 1.10f, 70, 130, 0.90f, 1.35f, 1.6f,
                75.00f, 9.0f, 1.00f, 18.00f, 1.2f, 7.00f,
                new String[]{"tungsten_heavy"}, new String[]{"tungsten_heavy"}, "itf"));
        reg(new TinkerMaterial(HELLSTEEL, "hellsteel", "熔岩钢", "Magma Steel", 0xC22820, "_contrast", "hellsteel",
                1040, 11.2f, 6.8f, 4, 1.12f, 80, 145, 1.00f, 1.40f, 2.0f,
                90.00f, 10.8f, 1.00f, 21.60f, 1.5f, 8.40f,
                new String[]{"hellfire_leech", "autosmelt"},
                new String[]{"hellfire_leech"}, "alloy"));
        reg(new TinkerMaterial(MANYULLYN, "manyullyn", "玛玉灵", "Manyullyn", 0xA93DF5, "_contrast", "manyullyn",
                1120, 11.0f, 6.5f, 4, 1.12f, 85, 155, 1.00f, 1.40f, 2.0f,
                90.00f, 10.5f, 1.00f, 21.60f, 1.4f, 8.40f,
                new String[]{"insatiable"}, new String[]{"coldblooded"}, "tic"));

        // --- Tier 6 (Lv.6 艾德曼级): harv=5, eff=12.0..13.5, dmg=6.0..6.5, matProt=10.0..10.5 (Chest 3.33..3.50) ---
        reg(new TinkerMaterial(ADAMANTIUM, "adamantium", "艾德曼", "Adamantium", 0x7B7BA0, "_contrast", "adamantium",
                1760, 12.0f, 6.0f, 5, 1.15f, 100, 240, 0.95f, 1.45f, 2.0f,
                192.00f, 10.0f, 1.00f, 46.08f, 1.5f, 17.92f,
                new String[]{"adamant_edge"}, new String[]{"adamant_edge"}, "mite"));
        reg(new TinkerMaterial(CELESTIAL, "celestial", "钴钢", "Cobalt Steel", 0x5E7EEF, "_contrast", "celestial",
                2260, 14.0f, 8.0f, 5, 1.16f, 135, 310, 1.15f, 1.52f, 2.4f,
                225.00f, 12.0f, 1.00f, 54.00f, 2.0f, 21.00f,
                new String[]{"dimensional_rend", "adamant_edge"},
                new String[]{"dimensional_rend"}, "alloy"));
        reg(new TinkerMaterial(URU, "uru", "乌鲁", "Uru", 0xB2BAE0, "_contrast", "uru",
                2350, 13.8f, 7.5f, 5, 1.16f, 130, 310, 1.05f, 1.52f, 2.3f,
                232.50f, 11.5f, 1.00f, 55.80f, 1.9f, 21.70f,
                new String[]{"uru_thunder"}, new String[]{"uru_thunder"}, "itf"));

        // --- Tier 7 (Lv.7 泰坦金/振金 终局级): harv=6, eff=14.0, dmg=7.0, matProt=11.0 (11级: Chest 3.67, Set 11.00) ---
        reg(new TinkerMaterial(VIBRANIUM, "vibranium", "振金", "Vibranium", 0x6886B8, "_contrast", "vibranium",
                2750, 15.0f, 8.5f, 6, 1.18f, 160, 370, 1.18f, 1.58f, 2.7f,
                270.00f, 12.5f, 1.00f, 64.80f, 2.2f, 25.20f,
                new String[]{"vibranium_kinetic"}, new String[]{"vibranium_kinetic"}, "ite"));
        reg(new TinkerMaterial(PRIMORDIAL, "primordial", "泰坦金", "Titan Gold", 0xB24CEF, "_contrast", "primordial",
                3000, 15.5f, 9.0f, 6, 1.20f, 180, 400, 1.22f, 1.62f, 3.0f,
                300.00f, 13.0f, 1.00f, 72.00f, 2.5f, 28.00f,
                new String[]{"singularity_core", "holy_silver", "mithril_arcane", "nickel_slimeproof"},
                new String[]{"singularity_core", "holy_silver", "mithril_arcane", "nickel_slimeproof"}, "alloy"));

        // Bowstring material
        reg(new TinkerMaterial(STRING, "string", "弓弦丝线", "Bowstring", 0xEEEEEE, "", null,
                40, 1.0f, 0.0f, 0, 1.0f, 0, 0, 1.0f, 1.0f, 0.0f,
                1.0f, 1.0f, 1.0f, 0.0f, 0.0f, 0.1f,
                new String[0], new String[0], "base"));
    }

    private static void reg(TinkerMaterial raw) {
        if (raw.id < 60) {
            BASE_BUILTINS.add(raw);
        }
        TinkerMaterial m = TwilightHardcoreLinkage.adaptTinkerMaterial(raw);
        BY_ID.put(m.id, m);
        BY_KEY.put(m.key, m);
        ALL_LIST.add(m);
        if (m.castFluid != null && !m.castFluid.isEmpty()) {
            BY_FLUID.put(m.castFluid, m);
        }
    }

    public static synchronized void reloadForCurrentEnvironment() {
        TwilightHardcoreLinkage.clearDetectionCache();
        List<TinkerMaterial> dynBackup = new ArrayList<>();
        for (TinkerMaterial cur : ALL_LIST) {
            if (cur.id >= 60) dynBackup.add(cur);
        }
        BY_ID.clear();
        BY_KEY.clear();
        BY_FLUID.clear();
        ALL_LIST.clear();
        for (TinkerMaterial base : BASE_BUILTINS) {
            TinkerMaterial m = TwilightHardcoreLinkage.adaptTinkerMaterial(base);
            BY_ID.put(m.id, m);
            BY_KEY.put(m.key, m);
            ALL_LIST.add(m);
            if (m.castFluid != null && !m.castFluid.isEmpty()) {
                BY_FLUID.put(m.castFluid, m);
            }
        }
        for (TinkerMaterial dyn : dynBackup) {
            BY_ID.put(dyn.id, dyn);
            BY_KEY.put(dyn.key, dyn);
            ALL_LIST.add(dyn);
            if (dyn.castFluid != null && !dyn.castFluid.isEmpty()) {
                BY_FLUID.put(dyn.castFluid, dyn);
            }
        }
    }

    public static synchronized TinkerMaterial registerDynamicMaterial(
            String key, String cnName, String enName, int rgbColor,
            int headDur, float speed, float attack, int harvestLvl,
            float handleMod, int handleDur, int extraDur,
            float armCoreDur, float armCoreDef, float armPlateMod, float armPlateDur, float armTough, float armTrimDur,
            String[] traits, Item ingotItem, Item nuggetItem, Block storageBlock, int oreItemId) {
        return registerDynamicMaterial(key, cnName, enName, rgbColor, headDur, speed, attack, harvestLvl,
                handleMod, handleDur, extraDur, armCoreDur, armCoreDef, armPlateMod, armPlateDur, armTough, armTrimDur,
                traits, ingotItem, nuggetItem, storageBlock, oreItemId, false);
    }

    public static synchronized TinkerMaterial registerDynamicMaterial(
            String key, String cnName, String enName, int rgbColor,
            int headDur, float speed, float attack, int harvestLvl,
            float handleMod, int handleDur, int extraDur,
            float armCoreDur, float armCoreDef, float armPlateMod, float armPlateDur, float armTough, float armTrimDur,
            String[] traits, Item ingotItem, Item nuggetItem, Block storageBlock, int oreItemId, boolean allowPartBuilder) {
        if (BY_KEY.containsKey(key)) return BY_KEY.get(key);
        if (nextDynamicId >= 250) return null;
        int id = nextDynamicId++;
        TinkerMaterial mat = new TinkerMaterial(
                id, key, cnName, enName, rgbColor, "_contrast", key,
                headDur, speed, attack, harvestLvl,
                handleMod, handleDur, extraDur,
                0.9f, 1.4f, Math.min(2.5f, Math.max(0.4f, attack * 0.35f)),
                armCoreDur, armCoreDef, armPlateMod, armPlateDur, armTough, armTrimDur,
                traits, traits, "dynamic"
        );
        reg(mat);
        DYNAMIC_BINDINGS.put(id, new DynamicMetalBinding(id, ingotItem, nuggetItem, storageBlock, oreItemId, allowPartBuilder));
        if (oreItemId > 0) {
            DYNAMIC_ORE_TO_FLUID.put(oreItemId, key);
        }
        TinkerAddonApi.notifyDynamicMaterial(mat);
        return mat;
    }

    public static synchronized void updateDynamicBindingExtras(int matId, Item nug, Block blk, int oreId) {
        DynamicMetalBinding db = DYNAMIC_BINDINGS.get(matId);
        if (db == null) return;
        if (db.nuggetItem == null && nug != null) db.nuggetItem = nug;
        if (db.storageBlock == null && blk != null) db.storageBlock = blk;
        if (db.oreItemId <= 0 && oreId > 0) {
            db.oreItemId = oreId;
            TinkerMaterial m = BY_ID.get(matId);
            if (m != null) DYNAMIC_ORE_TO_FLUID.put(oreId, m.key);
        }
    }

    public static DynamicMetalBinding getDynamicBinding(int matId) {
        return DYNAMIC_BINDINGS.get(matId);
    }

    /**
     * Authentic MITE 196 Wooden Part Rule:
     * In MITE, wooden tools ONLY exist as Wooden Club (`棍棒`) and Wooden Shovel (`铲子`),
     * plus wooden handles/bindings/guards/bow limbs used to assemble tools & bows!
     * Wood CANNOT make pick_head, axe_head, sword_blade, hammer_head, excavator_head, large_plate, sharpening_kit, etc.!
     */
    public static boolean isWoodenPartAllowed(String partKey) {
        if (partKey == null) return false;
        switch (partKey) {
            case "club_body":
            case "shovel_head":
            case "tool_rod":
            case "tough_tool_rod":
            case "binding":
            case "tough_binding":
            case "wide_guard":
            case "hand_guard":
            case "cross_guard":
            case "bow_limb":
                return true;
            default:
                return false;
        }
    }

    /**
     * Authentic MITE 196 Material -> Part Rule:
     * - Stone (`STONE`) is 100% disabled for ALL tool parts & tools (MITE has zero stone tools!).
     * - Wood (`WOOD`) is restricted strictly to `isWoodenPartAllowed(partKey)`.
     */
    public static boolean canMaterialMakePart(int matId, String partKey) {
        if (partKey == null) return false;
        if ("bow_string".equals(partKey)) return matId == STRING;
        if (matId == STRING || matId == STONE) return false;
        if (matId == WOOD) return isWoodenPartAllowed(partKey);
        return BY_ID.containsKey(matId);
    }

    /**
     * Authentic MITE 196 Tool Assembly Rule:
     * - ZERO stone parts allowed in any tool.
     * - Wooden primary/head parts (`role == 0`) are ONLY allowed on `ToolCategory.CLUB` (`木棍棒`),
     *   `ToolCategory.SHOVEL` (`木铲`), and Bows/Crossbows (`bow_limb` 弓臂)!
     */
    public static boolean canAssembleTool(ToolCategory cat, int[] partMats) {
        if (cat == null || partMats == null || partMats.length < cat.requiredParts.length) return false;
        for (int i = 0; i < cat.requiredParts.length; i++) {
            int mid = partMats[i];
            String pk = cat.requiredParts[i];
            if (!canMaterialMakePart(mid, pk)) return false;
            if (cat.partRoles[i] == 0 && mid == WOOD) {
                if (cat != ToolCategory.CLUB && cat != ToolCategory.SHOVEL && !cat.isBowOrRanged()) {
                    return false;
                }
            }
        }
        return true;
    }

    public static boolean isPartBuilderAllowed(int matId) {
        if (matId == STONE) return false;
        TinkerMaterial m = get(matId);
        if (m == null) return false;
        if (!m.isCastableMetal() || matId == OBSIDIAN || matId == TWILIGHT_STEELEAF) return true;
        DynamicMetalBinding db = DYNAMIC_BINDINGS.get(matId);
        return db != null && db.allowPartBuilder;
    }

    public static String getDynamicFluidForOre(int itemId) {
        return DYNAMIC_ORE_TO_FLUID.get(itemId);
    }

    public static boolean exists(int id) {
        return BY_ID.containsKey(id);
    }

    public static List<TinkerMaterial> all() {
        return Collections.unmodifiableList(ALL_LIST);
    }

    public static TinkerMaterial get(int id) {
        TinkerMaterial m = BY_ID.get(id);
        return m != null ? m : BY_ID.get(IRON);
    }

    public static TinkerMaterial byKey(String key) {
        return BY_KEY.get(key);
    }

    public static TinkerMaterial byFluid(String fluid) {
        if (fluid == null) return null;
        String clean = fluid.startsWith("molten_") ? fluid.substring(7) : fluid;
        if (clean.contains(":")) clean = clean.substring(clean.indexOf(':') + 1);
        return BY_FLUID.get(clean);
    }

    public static boolean hasModSafe(String modId) {
        try {
            return FishModLoader.hasMod(modId);
        } catch (Throwable t) {
            return false;
        }
    }

    @SuppressWarnings("unchecked")
    public static Item reflectTwilightItem(String key) {
        try {
            Class<?> c = Class.forName("port.twilight.content.TwilightContent");
            Field f = c.getField("ITEMS");
            Map<String, Item> m = (Map<String, Item>) f.get(null);
            return m != null ? m.get(key) : null;
        } catch (Throwable ignored) {
            return null;
        }
    }

    @SuppressWarnings("unchecked")
    public static Block reflectTwilightBlock(String key) {
        try {
            Class<?> c = Class.forName("port.twilight.content.TwilightContent");
            Field f = c.getField("BLOCKS");
            Map<String, Block> m = (Map<String, Block>) f.get(null);
            return m != null ? m.get(key) : null;
        } catch (Throwable ignored) {
            return null;
        }
    }

    public static boolean isAvailable(int id) {
        if (id == STONE) return false; // Authentic MITE 196: Stone tools & stone tool parts do not exist!
        TinkerMaterial m = BY_ID.get(id);
        if (m == null) return false;
        if ("ite".equals(m.sourceMod)) return hasModSafe("mite_ite") || getRepresentativeItem(id) != null;
        if ("itf".equals(m.sourceMod)) return hasModSafe("mite-itf-reborn") || getRepresentativeItem(id) != null;
        if ("twilight".equals(m.sourceMod)) return hasModSafe("twilight_mite") || getRepresentativeItem(id) != null;
        if ("dynamic".equals(m.sourceMod)) return getRepresentativeItem(id) != null;
        return true;
    }

    public static Item reflectExternalItem(String clsName, String fieldName) {
        try {
            Class<?> c = Class.forName(clsName);
            Field f = c.getField(fieldName);
            Object v = f.get(null);
            if (v instanceof Item) return (Item) v;
            if (v instanceof Block) return Item.itemsList[((Block) v).blockID];
        } catch (Throwable ignored) {}
        return null;
    }

    public static Block reflectExternalBlock(String clsName, String fieldName) {
        try {
            Class<?> c = Class.forName(clsName);
            Field f = c.getField(fieldName);
            Object v = f.get(null);
            if (v instanceof Block) return (Block) v;
        } catch (Throwable ignored) {}
        return null;
    }

    public static Block getStorageBlock(int matId) {
        switch (matId) {
            case IRON: return Block.blockIron;
            case COPPER: return Block.blockCopper;
            case SILVER: return Block.blockSilver;
            case GOLD: return Block.blockGold;
            case ANCIENT_METAL: return Block.blockAncientMetal;
            case MITHRIL: return Block.blockMithril;
            case ADAMANTIUM: return Block.blockAdamantium;
            case OBSIDIAN: return Block.obsidian;
            case VIBRANIUM: return reflectExternalBlock("net.xiaoyu233.mitemod.miteite.block.MITEITEBlockRegistryInit", "blockVibranium");
            case TWILIGHT_IRONWOOD: return reflectTwilightBlock("ironwood_block");
            case TWILIGHT_STEELEAF: return reflectTwilightBlock("steeleaf_block");
            case TWILIGHT_KNIGHTMETAL: return reflectTwilightBlock("knightmetal_block");
            case TWILIGHT_FIERY: return reflectTwilightBlock("fiery_block");
        }
        DynamicMetalBinding dyn = DYNAMIC_BINDINGS.get(matId);
        if (dyn != null && dyn.storageBlock != null) return dyn.storageBlock;
        TinkerMaterial m = BY_ID.get(matId);
        return m != null ? TinkerContent.ALLOY_BLOCKS.get(m.key) : null;
    }

    public static ItemStack getRepresentativeItem(int matId) {
        switch (matId) {
            case WOOD: return new ItemStack(Block.planks);
            case STONE: return new ItemStack(Block.cobblestone);
            case FLINT: return new ItemStack(Item.flint);
            case CACTUS: return new ItemStack(Block.cactus);
            case BONE: return new ItemStack(Item.bone);
            case OBSIDIAN: return new ItemStack(Block.obsidian);
            case PRISMARINE: return new ItemStack(Item.emerald);
            case ENDSTONE: return new ItemStack(Block.whiteStone);
            case PAPER: return new ItemStack(Item.paper);
            case SPONGE: return new ItemStack(Block.sponge);
            case FIREWOOD: return TinkerContent.lavawood != null ? new ItemStack(TinkerContent.lavawood) : new ItemStack(Item.blazeRod);
            case SLIME: return TinkerContent.slimeCrystalGreen != null ? new ItemStack(TinkerContent.slimeCrystalGreen) : new ItemStack(Item.slimeBall);
            case BLUESLIME: return TinkerContent.slimeCrystalBlue != null ? new ItemStack(TinkerContent.slimeCrystalBlue) : new ItemStack(Item.slimeBall);
            case MAGMASLIME: return TinkerContent.slimeCrystalMagma != null ? new ItemStack(TinkerContent.slimeCrystalMagma) : new ItemStack(Item.magmaCream);
            case NETHERRACK: return new ItemStack(Block.netherrack);
            case IRON: return new ItemStack(Item.ingotIron);
            case COPPER: return new ItemStack(Item.ingotCopper);
            case SILVER: return new ItemStack(Item.ingotSilver);
            case GOLD: return new ItemStack(Item.ingotGold);
            case ANCIENT_METAL: return new ItemStack(Item.ingotAncientMetal);
            case MITHRIL: return new ItemStack(Item.ingotMithril);
            case ADAMANTIUM: return new ItemStack(Item.ingotAdamantium);
            case STRING: return new ItemStack(Item.silk);
            case NICKEL: {
                Item it = reflectExternalItem("net.oilcake.mitelros.registry.item.Items", "nickelIngot");
                return it != null ? new ItemStack(it) : null;
            }
            case TUNGSTEN: {
                Item it = reflectExternalItem("net.oilcake.mitelros.registry.item.Items", "tungstenIngot");
                return it != null ? new ItemStack(it) : null;
            }
            case URU: {
                Item it = reflectExternalItem("net.oilcake.mitelros.registry.item.Items", "uruIngot");
                return it != null ? new ItemStack(it) : null;
            }
            case VIBRANIUM: {
                Item it = reflectExternalItem("net.xiaoyu233.mitemod.miteite.item.MITEITEItemRegistryInit", "VIBRANIUM_INGOT");
                return it != null ? new ItemStack(it) : null;
            }
            case SACRED_ANCIENT_METAL: {
                Item it = reflectExternalItem("net.oilcake.mitelros.registry.item.Items", "ancientMetalArmorPiece");
                return it != null ? new ItemStack(it) : null;
            }
            case FAKE_VIBRANIUM: {
                Item it = reflectExternalItem("net.oilcake.mitelros.registry.item.Items", "vibraniumSword");
                return it != null ? new ItemStack(it) : null;
            }
            case WOLF_FUR: {
                Item it = reflectExternalItem("net.oilcake.mitelros.registry.item.Items", "wolf_fur");
                return it != null ? new ItemStack(it) : null;
            }
            case ICE_CHUNK: {
                Item it = reflectExternalItem("net.oilcake.mitelros.registry.item.Items", "iceChunk");
                return it != null ? new ItemStack(it) : null;
            }
            case TWILIGHT_IRONWOOD: {
                Item it = reflectTwilightItem("ironwood_ingot");
                return it != null ? new ItemStack(it) : null;
            }
            case TWILIGHT_STEELEAF: {
                Item it = reflectTwilightItem("steeleaf_ingot");
                return it != null ? new ItemStack(it) : null;
            }
            case TWILIGHT_KNIGHTMETAL: {
                Item it = reflectTwilightItem("knightmetal_ingot");
                return it != null ? new ItemStack(it) : null;
            }
            case TWILIGHT_FIERY: {
                Item it = reflectTwilightItem("fiery_ingot");
                return it != null ? new ItemStack(it) : null;
            }
            case TWILIGHT_NAGASCALE: {
                Item it = reflectTwilightItem("naga_scale");
                return it != null ? new ItemStack(it) : null;
            }
            case TWILIGHT_YETIFUR: {
                Item it = reflectTwilightItem("alpha_yeti_fur");
                return it != null ? new ItemStack(it) : null;
            }
            default: {
                DynamicMetalBinding dyn = DYNAMIC_BINDINGS.get(matId);
                if (dyn != null && dyn.ingotItem != null) {
                    return new ItemStack(dyn.ingotItem);
                }
                TinkerMaterial m = BY_ID.get(matId);
                if (m != null) {
                    Item alloyIngot = TinkerContent.ALLOY_INGOTS.get(m.key);
                    if (alloyIngot != null) return new ItemStack(alloyIngot);
                }
                return null;
            }
        }
    }


    /**
     * Converts excess half-ingot material units left over after Part Builder carving
     * (e.g. carving a 1-plank or 3-plank wooden part out of a 4-plank Log!) into refund ItemStacks:
     * - WOOD: 2 half-units -> 1 Block.planks (preserving exact Oak/Spruce/Birch/Jungle subtype `meta & 3`!),
     *         1 leftover half-unit -> 1 Item.stick.
     * - PAPER: 1 half-unit -> 1 Item.paper (e.g. carving a 2-unit part from a 3-unit Book).
     * - Dynamic Storage Blocks (18 half-units = 9 ingots): 2 half-units -> 1 dynamic ingot.
     */
    public static List<ItemStack> createPartBuilderRefunds(int matId, int excessHalfUnits, ItemStack sampleInput) {
        List<ItemStack> refunds = new ArrayList<>();
        if (excessHalfUnits <= 0) return refunds;
        if (matId == WOOD) {
            int plankSub = 0;
            if (sampleInput != null && (sampleInput.itemID == Block.wood.blockID || sampleInput.itemID == Block.planks.blockID)) {
                plankSub = sampleInput.getItemSubtype() & 3;
            }
            int planks = excessHalfUnits / 2;
            while (planks > 0) {
                int batch = Math.min(64, planks);
                refunds.add(new ItemStack(Block.planks, batch, plankSub));
                planks -= batch;
            }
            int sticks = excessHalfUnits % 2;
            if (sticks > 0) {
                refunds.add(new ItemStack(Item.stick, sticks, 0));
            }
        } else if (matId == PAPER) {
            int papers = excessHalfUnits;
            while (papers > 0) {
                int batch = Math.min(64, papers);
                refunds.add(new ItemStack(Item.paper, batch, 0));
                papers -= batch;
            }
        } else {
            DynamicMetalBinding db = DYNAMIC_BINDINGS.get(matId);
            if (db != null && db.ingotItem != null) {
                int ingots = excessHalfUnits / 2;
                while (ingots > 0) {
                    int batch = Math.min(64, ingots);
                    refunds.add(new ItemStack(db.ingotItem, batch, 0));
                    ingots -= batch;
                }
            }
        }
        return refunds;
    }

    /** Resolves non-metal Part Builder input stack -> int[]{materialId, halfIngotUnits (2 = 1 ingot)}. */
    public static int[] matchPartBuilderInput(ItemStack stack) {
        if (stack == null || stack.getItem() == null) return null;
        int id = stack.itemID;
        if (id == Block.planks.blockID) return new int[]{WOOD, 2};
        if (id == Block.wood.blockID || (id >= 0 && id < Block.blocksList.length && Block.blocksList[id] instanceof BlockLog)) return new int[]{WOOD, 8};
        if (id == Item.stick.itemID) return new int[]{WOOD, 1};
        // MITE 196 has NO stone tools: cobblestone/stone cannot be carved into tool parts in Part Builder!
        if (id == Item.flint.itemID) return new int[]{FLINT, 2};
        if (id == Block.cactus.blockID) return new int[]{CACTUS, 2};
        if (id == Item.bone.itemID) return new int[]{BONE, 2};
        if (id == Block.obsidian.blockID) return new int[]{OBSIDIAN, 2};
        if (id == Block.whiteStone.blockID) return new int[]{ENDSTONE, 2};
        if (id == Item.paper.itemID) return new int[]{PAPER, 1};
        if (id == Item.book.itemID) return new int[]{PAPER, 3};
        if (id == Block.sponge.blockID) return new int[]{SPONGE, 2};
        if (TinkerContent.lavawood != null && id == TinkerContent.lavawood.blockID) return new int[]{FIREWOOD, 2};
        if (TinkerContent.slimeCrystalGreen != null && id == TinkerContent.slimeCrystalGreen.itemID) return new int[]{SLIME, 2};
        if (TinkerContent.slimeCrystalBlue != null && id == TinkerContent.slimeCrystalBlue.itemID) return new int[]{BLUESLIME, 2};
        if (TinkerContent.slimeCrystalMagma != null && id == TinkerContent.slimeCrystalMagma.itemID) return new int[]{MAGMASLIME, 2};
        if (id == Block.netherrack.blockID || id == Item.netherrackBrick.itemID) return new int[]{NETHERRACK, 2};

        Item wolfFur = reflectExternalItem("net.oilcake.mitelros.registry.item.Items", "wolf_fur");
        if (wolfFur != null && id == wolfFur.itemID) return new int[]{WOLF_FUR, 2};
        Item iceChunk = reflectExternalItem("net.oilcake.mitelros.registry.item.Items", "iceChunk");
        if (iceChunk != null && id == iceChunk.itemID) return new int[]{ICE_CHUNK, 2};
        if (id == Block.ice.blockID) return new int[]{ICE_CHUNK, 2};

        // Twilight Forest Part Builder non-metal & leaf materials!
        Item nagaScale = reflectTwilightItem("naga_scale");
        if (nagaScale != null && id == nagaScale.itemID) return new int[]{TWILIGHT_NAGASCALE, 2};
        Item yetiFur = reflectTwilightItem("alpha_yeti_fur");
        if (yetiFur != null && id == yetiFur.itemID) return new int[]{TWILIGHT_YETIFUR, 2};
        Item steeleaf = reflectTwilightItem("steeleaf_ingot");
        if (steeleaf != null && id == steeleaf.itemID) return new int[]{TWILIGHT_STEELEAF, 2};

        DynamicModMaterialScanner.ensureScanned();
        for (DynamicMetalBinding db : DYNAMIC_BINDINGS.values()) {
            if (db != null && db.allowPartBuilder) {
                if (db.ingotItem != null && id == db.ingotItem.itemID) return new int[]{db.matId, 2};
                if (db.storageBlock != null && id == db.storageBlock.blockID) return new int[]{db.matId, 18};
            }
        }

        return null;
    }

    /** Returns repair units (nugget/shard = 1, ingot/unit = 9, block = 81) if stack repairs matId. */
    public static int getRepairUnits(ItemStack stack, int matId) {
        if (stack == null || stack.getItem() == null) return 0;
        int id = stack.itemID;
        ItemStack rep = getRepresentativeItem(matId);
        if (rep != null && id == rep.itemID) return 9;

        Block storage = getStorageBlock(matId);
        if (storage != null && id == storage.blockID) return 81;

        DynamicMetalBinding dyn = DYNAMIC_BINDINGS.get(matId);
        if (dyn != null && dyn.nuggetItem != null && id == dyn.nuggetItem.itemID) return 1;

        TinkerMaterial m = BY_ID.get(matId);
        if (m != null) {
            Item nug = TinkerContent.ALLOY_NUGGETS.get(m.key);
            if (nug != null && id == nug.itemID) return 1;
        }
        switch (matId) {
            case WOOD:
                if (id == Item.stick.itemID) return 4;
                if (id == Block.wood.blockID) return 36;
                break;
            case IRON:
                if (id == Item.ironNugget.itemID) return 1;
                break;
            case COPPER:
                if (id == Item.copperNugget.itemID) return 1;
                break;
            case SILVER:
                if (id == Item.silverNugget.itemID) return 1;
                break;
            case GOLD:
                if (id == Item.goldNugget.itemID) return 1;
                break;
            case ANCIENT_METAL:
                if (id == Item.ancientMetalNugget.itemID) return 1;
                break;
            case MITHRIL:
                if (id == Item.mithrilNugget.itemID) return 1;
                break;
            case ADAMANTIUM:
                if (id == Item.adamantiumNugget.itemID) return 1;
                break;
            case NICKEL: {
                Item n = reflectExternalItem("net.oilcake.mitelros.registry.item.Items", "nickelNugget");
                if (n != null && id == n.itemID) return 1;
                break;
            }
            case TUNGSTEN: {
                Item n = reflectExternalItem("net.oilcake.mitelros.registry.item.Items", "tungstenNugget");
                if (n != null && id == n.itemID) return 1;
                break;
            }
            case URU: {
                Item n = reflectExternalItem("net.oilcake.mitelros.registry.item.Items", "uruNugget");
                if (n != null && id == n.itemID) return 1;
                break;
            }
            case VIBRANIUM: {
                Item n = reflectExternalItem("net.xiaoyu233.mitemod.miteite.item.MITEITEItemRegistryInit", "VIBRANIUM_NUGGET");
                if (n != null && id == n.itemID) return 1;
                break;
            }
            case TWILIGHT_IRONWOOD: {
                Item raw = reflectTwilightItem("raw_ironwood");
                if (raw != null && id == raw.itemID) return 18; // 2 ingots (288 mB)!
                break;
            }
            case TWILIGHT_KNIGHTMETAL: {
                Item shard = reflectTwilightItem("armor_shard");
                if (shard != null && id == shard.itemID) return 1; // 16 mB!
                Item cluster = reflectTwilightItem("armor_shard_cluster");
                if (cluster != null && id == cluster.itemID) return 9; // 144 mB!
                break;
            }
        }
        return 0;
    }
}


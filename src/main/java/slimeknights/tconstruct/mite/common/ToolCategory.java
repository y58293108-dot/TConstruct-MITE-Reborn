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

import net.minecraft.Block;
import net.minecraft.BlockCrops;
import net.minecraft.BlockLeaves;
import net.minecraft.BlockLog;
import net.minecraft.Material;

public enum ToolCategory {
    PICKAXE("pickaxe", "镐", "Pickaxe", false,
            new String[]{"pick_head", "tool_rod", "binding"},
            new int[]{0, 1, 2}, 1.0f, 1.0f, 1.0f, 2.0f,
            new String[]{"tconstruct:pickaxe/handle", "tconstruct:pickaxe/head", "tconstruct:pickaxe/binding"},
            new int[]{1, 0, 2}, 1, "tconstruct:pickaxe/broken_head"),

    SHOVEL("shovel", "铲", "Shovel", false,
            new String[]{"shovel_head", "tool_rod", "binding"},
            new int[]{0, 1, 2}, 1.0f, 1.0f, 1.0f, 1.0f,
            new String[]{"tconstruct:shovel/handle", "tconstruct:shovel/head", "tconstruct:shovel/binding"},
            new int[]{1, 0, 2}, 1, "tconstruct:shovel/broken_head"),

    HATCHET("hatchet", "手斧", "Hatchet", false,
            new String[]{"axe_head", "tool_rod", "binding"},
            new int[]{0, 1, 2}, 1.0f, 1.0f, 1.0f, 3.0f,
            new String[]{"tconstruct:pickaxe/handle", "tconstruct:hatchet/head", "tconstruct:hatchet/binding"},
            new int[]{1, 0, 2}, 1, "tconstruct:hatchet/broken_head"),

    MATTOCK("mattock", "鹤嘴锄", "Mattock", false,
            new String[]{"axe_head", "shovel_head", "tool_rod"},
            new int[]{0, 0, 1}, 1.15f, 0.95f, 1.0f, 2.5f,
            new String[]{"tconstruct:mattock/handle", "tconstruct:mattock/back", "tconstruct:mattock/head"},
            new int[]{2, 1, 0}, 2, "tconstruct:mattock/broken_head"),

    KAMA("kama", "短镰", "Kama", false,
            new String[]{"kama_head", "tool_rod", "binding"},
            new int[]{0, 1, 2}, 1.0f, 1.05f, 1.0f, 2.0f,
            new String[]{"tconstruct:pickaxe/handle", "tconstruct:kama/head", "tconstruct:kama/binding"},
            new int[]{1, 0, 2}, 1, "tconstruct:kama/broken_head"),

    HAMMER("hammer", "锤 (3x3采矿)", "Hammer", true,
            new String[]{"hammer_head", "tough_tool_rod", "large_plate", "large_plate"},
            new int[]{0, 1, 0, 0}, 2.2f, 0.45f, 1.0f, 3.0f,
            new String[]{"tconstruct:hammer/handle", "tconstruct:hammer/head", "tconstruct:hammer/front", "tconstruct:hammer/back"},
            new int[]{1, 0, 2, 3}, 0, "tconstruct:hammer/broken_handle"),

    EXCAVATOR("excavator", "开掘铲 (3x3掘土)", "Excavator", true,
            new String[]{"excavator_head", "tough_tool_rod", "large_plate", "tough_binding"},
            new int[]{0, 1, 0, 2}, 2.0f, 0.45f, 1.0f, 2.0f,
            new String[]{"tconstruct:excavator/handle", "tconstruct:excavator/head", "tconstruct:excavator/binding", "tconstruct:excavator/grip"},
            new int[]{1, 0, 3, 2}, 1, "tconstruct:excavator/broken_head"),

    LUMBERAXE("lumberaxe", "伐木斧 (整树砍伐)", "Lumber Axe", true,
            new String[]{"broad_axe_head", "tough_tool_rod", "large_plate", "tough_binding"},
            new int[]{0, 1, 0, 2}, 2.0f, 0.55f, 1.0f, 3.5f,
            new String[]{"tconstruct:lumberaxe/handle", "tconstruct:lumberaxe/head", "tconstruct:lumberaxe/shield", "tconstruct:lumberaxe/binding"},
            new int[]{1, 0, 2, 3}, 1, "tconstruct:lumberaxe/broken_head"),

    SCYTHE("scythe", "镰刀 (3x3收割/横扫)", "Scythe", true,
            new String[]{"scythe_head", "tough_tool_rod", "tough_binding", "tough_tool_rod"},
            new int[]{0, 1, 2, 2}, 1.9f, 0.65f, 1.0f, 2.5f,
            new String[]{"tconstruct:scythe/handle", "tconstruct:scythe/head", "tconstruct:scythe/binding", "tconstruct:scythe/accessory"},
            new int[]{1, 0, 2, 3}, 1, "tconstruct:scythe/broken_head"),

    BROADSWORD("broadsword", "阔剑", "Broadsword", false,
            new String[]{"sword_blade", "tool_rod", "wide_guard"},
            new int[]{0, 1, 2}, 1.0f, 1.0f, 1.0f, 4.0f,
            new String[]{"tconstruct:broadsword/handle", "tconstruct:broadsword/blade", "tconstruct:broadsword/guard"},
            new int[]{1, 0, 2}, 1, "tconstruct:broadsword/broken_blade"),

    LONGSWORD("longsword", "长剑 (蓄力突进)", "Longsword", false,
            new String[]{"sword_blade", "tool_rod", "hand_guard"},
            new int[]{0, 1, 2}, 1.0f, 1.0f, 1.0f, 4.0f,
            new String[]{"tconstruct:broadsword/handle", "tconstruct:longsword/blade", "tconstruct:longsword/guard"},
            new int[]{1, 0, 2}, 1, "tconstruct:longsword/broken_blade"),

    RAPIER("rapier", "西洋剑 (穿甲后跳)", "Rapier", false,
            new String[]{"sword_blade", "tool_rod", "cross_guard"},
            new int[]{0, 1, 2}, 0.85f, 1.0f, 0.75f, 2.0f,
            new String[]{"tconstruct:broadsword/handle", "tconstruct:rapier/blade", "tconstruct:rapier/guard"},
            new int[]{1, 0, 2}, 1, "tconstruct:rapier/broken_blade"),

    CLUB("club", "棍棒", "Club", false,
            new String[]{"club_body", "tool_rod", "binding"},
            new int[]{0, 1, 2}, 1.20f, 1.0f, 1.0f, 3.0f,
            new String[]{"tconstruct:club/handle", "tconstruct:club/head", "tconstruct:club/binding"},
            new int[]{1, 0, 2}, 1, "tconstruct:club/broken_head"),

    FRYPAN("frypan", "煎锅 (重击击晕)", "Frying Pan", false,
            new String[]{"pan_head", "tool_rod"},
            new int[]{0, 1}, 1.10f, 1.0f, 1.0f, 2.0f,
            new String[]{"tconstruct:pickaxe/handle", "tconstruct:frypan/head"},
            new int[]{1, 0}, 1, "tconstruct:frypan/broken_head"),

    BATTLESIGN("battlesign", "战斗路牌 (格挡反伤)", "Battlesign", false,
            new String[]{"sign_head", "tool_rod"},
            new int[]{0, 1}, 1.15f, 1.0f, 1.0f, 1.5f,
            new String[]{"tconstruct:battlesign/handle", "tconstruct:battlesign/head"},
            new int[]{1, 0}, 1, "tconstruct:battlesign/broken_head"),

    CLEAVER("cleaver", "劈刀 (高伤斩首)", "Cleaver", true,
            new String[]{"large_sword_blade", "tough_tool_rod", "large_plate", "tough_tool_rod"},
            new int[]{0, 1, 0, 2}, 1.80f, 1.0f, 1.10f, 4.5f,
            new String[]{"tconstruct:lumberaxe/handle", "tconstruct:cleaver/head", "tconstruct:cleaver/shield", "tconstruct:cleaver/guard"},
            new int[]{1, 0, 2, 3}, 1, "tconstruct:cleaver/broken_head"),

    BATTLEAXE("battleaxe", "战斧 (右键狂暴)", "Battleaxe", true,
            new String[]{"broad_axe_head", "broad_axe_head", "tough_tool_rod", "tough_binding"},
            new int[]{0, 0, 1, 2}, 1.75f, 0.75f, 1.05f, 4.2f,
            new String[]{"tconstruct:battleaxe/handle", "tconstruct:battleaxe/fronthead", "tconstruct:battleaxe/backhead", "tconstruct:battleaxe/binding"},
            new int[]{2, 0, 1, 3}, 1, "tconstruct:battleaxe/broken_fronthead"),

    SHURIKEN("shuriken", "手里剑 (四刃飞镖)", "Shuriken", true,
            new String[]{"knife_blade", "knife_blade", "knife_blade", "knife_blade"},
            new int[]{0, 0, 0, 0}, 0.6f, 1.0f, 0.85f, 1.5f,
            new String[]{"tconstruct:shuriken/shuriken", "tconstruct:shuriken/shuriken2", "tconstruct:shuriken/shuriken3", "tconstruct:shuriken/shuriken4"},
            new int[]{0, 1, 2, 3}, 0, "tconstruct:shuriken/shuriken"),

    SHORTBOW("shortbow", "短弓", "Shortbow", false,
            new String[]{"bow_limb", "bow_limb", "bow_string"},
            new int[]{0, 0, 3}, 1.0f, 1.0f, 0.75f, 1.0f,
            new String[]{"tconstruct:shortbow/limb_bottom", "tconstruct:shortbow/limb_top", "tconstruct:shortbow/bowstring"},
            new int[]{0, 1, 2}, 2, "tconstruct:shortbow/bowstring_broken"),

    LONGBOW("longbow", "长弓 (重箭高伤)", "Longbow", true,
            new String[]{"bow_limb", "bow_limb", "large_plate", "bow_string"},
            new int[]{0, 0, 2, 3}, 1.35f, 1.0f, 0.85f, 1.0f,
            new String[]{"tconstruct:longbow/limb_bottom", "tconstruct:longbow/limb_top", "tconstruct:longbow/grip", "tconstruct:longbow/bowstring"},
            new int[]{0, 1, 2, 3}, 3, "tconstruct:longbow/bowstring_broken"),

    CROSSBOW("crossbow", "十字弩 (上膛速射)", "Crossbow", true,
            new String[]{"tough_tool_rod", "bow_limb", "tough_binding", "bow_string"},
            new int[]{1, 0, 2, 3}, 1.40f, 1.0f, 0.90f, 1.0f,
            new String[]{"tconstruct:crossbow/body", "tconstruct:crossbow/limb", "tconstruct:crossbow/binding", "tconstruct:crossbow/bowstring"},
            new int[]{0, 1, 2, 3}, 3, "tconstruct:crossbow/bowstring_broken");

    public final String key;
    public final String cnName;
    public final String enName;
    public final boolean forgeOnly;
    public final String[] requiredParts;
    public final int[] partRoles;
    public final float durabilityMult;
    public final float miningSpeedMult;
    public final float damageMult;
    public final float baseDamageAdd;
    public final String[] layerIcons;
    public final int[] layerPartIndices;
    public final int brokenLayerIndex;
    public final String brokenLayerIcon;

    ToolCategory(String key, String cnName, String enName, boolean forgeOnly,
                 String[] requiredParts, int[] partRoles,
                 float durMult, float speedMult, float dmgMult, float baseAdd,
                 String[] layerIcons, int[] layerPartIndices, int brokenLayerIndex, String brokenLayerIcon) {
        this.key = key;
        this.cnName = cnName;
        this.enName = enName;
        this.forgeOnly = forgeOnly;
        this.requiredParts = requiredParts;
        this.partRoles = partRoles;
        this.durabilityMult = durMult;
        this.miningSpeedMult = speedMult;
        this.damageMult = dmgMult;
        this.baseDamageAdd = baseAdd;
        this.layerIcons = layerIcons;
        this.layerPartIndices = layerPartIndices;
        this.brokenLayerIndex = brokenLayerIndex;
        this.brokenLayerIcon = brokenLayerIcon;
    }

    public boolean isBowOrRanged() {
        return this == SHORTBOW || this == LONGBOW || this == CROSSBOW;
    }

    public boolean isAoe3x3Miner() {
        return this == HAMMER || this == EXCAVATOR;
    }

    public boolean isEffectiveOn(Block block) {
        if (block == null) return false;
        Material m = block.blockMaterial;
        switch (this) {
            case PICKAXE:
            case HAMMER:
                return m == Material.stone || m == Material.netherrack || m == Material.obsidian || m == Material.quartz
                        || m == Material.iron || m == Material.copper || m == Material.silver || m == Material.gold
                        || m == Material.ancient_metal || m == Material.mithril || m == Material.adamantium
                        || m == Material.anvil || m == Material.ice || m == Material.piston || m == Material.emerald || m == Material.diamond
                        || m == Material.redstoneLight || m == Material.circuits || block == Block.obsidian;
            case SHOVEL:
            case EXCAVATOR:
                return m == Material.dirt || m == Material.grass || m == Material.sand
                        || m == Material.snow || m == Material.craftedSnow || m == Material.clay;
            case HATCHET:
            case LUMBERAXE:
            case BATTLEAXE:
                return m == Material.wood || block instanceof BlockLog || m == Material.plants || m == Material.vine || m == Material.pumpkin;
            case MATTOCK:
                return m == Material.wood || block instanceof BlockLog || m == Material.dirt
                        || m == Material.grass || m == Material.sand || m == Material.clay || m == Material.plants;
            case KAMA:
            case SCYTHE:
                return m == Material.tree_leaves || block instanceof BlockLeaves || block instanceof BlockCrops
                        || m == Material.plants || m == Material.vine || m == Material.cloth || m == Material.web;
            case CLUB:
                return m == Material.cake || m == Material.coral || m == Material.glass
                        || m == Material.ice || m == Material.pumpkin || m == Material.web
                        || m == Material.plants || block == Block.web;
            case BROADSWORD:
            case LONGSWORD:
            case RAPIER:
            case CLEAVER:
                return block == Block.web || m == Material.web || m == Material.plants || m == Material.vine;
            default:
                return false;
        }
    }
}

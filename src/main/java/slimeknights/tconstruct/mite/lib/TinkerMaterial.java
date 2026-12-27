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

public final class TinkerMaterial {
    public final int id;
    public final String key;
    public final String cnName;
    public final String enName;
    public final int color;
    public final int specularColor;
    public final String texVariant; // "", "_contrast", "_cactus", "_paper"
    public final String castFluid;  // null = Part Builder non-metal; non-null = Smeltery molten fluid

    // Tool Stats (exact TiC 2.13.0.183 Head / Handle / Extra + MITE Harvest Level)
    public final int headDurability;
    public final float miningSpeed;
    public final float attackDamage;
    public final int miteHarvestLevel;
    public final float handleModifier;
    public final int handleDurability;
    public final int extraDurability;
    public final float bowDrawSpeed;
    public final float bowRangeMult;
    public final float bowBonusDamage;

    // ConArm Armor Stats (shared seamlessly with Construct's Armory Addon!)
    public final float armorCoreDurability;
    public final float armorCoreDefense;
    public final float armorPlateModifier;
    public final float armorPlateDurability;
    public final float armorPlateToughness;
    public final float armorTrimDurability;

    // Per-Part Traits (Head vs Handle/Extra, plus Armor Core vs Plate/Trim)
    public final String[] headTraits;
    public final String[] partTraits;
    public final String sourceMod; // "base", "tic", "mite", "ite", "itf", "alloy"

    public TinkerMaterial(
            int id, String key, String cnName, String enName, int color, String texVariant, String castFluid,
            int headDur, float speed, float attack, int harvestLvl,
            float handleMod, int handleDur, int extraDur,
            float bowDraw, float bowRange, float bowDmg,
            float armCoreDur, float armCoreDef, float armPlateMod, float armPlateDur, float armTough, float armTrimDur,
            String[] headTraits, String[] partTraits, String sourceMod) {
        this.id = id;
        this.key = key;
        this.cnName = cnName;
        this.enName = enName;
        this.color = color;
        this.specularColor = computeDefaultSpecular(color, texVariant, castFluid);
        this.texVariant = texVariant == null ? "" : texVariant;
        this.castFluid = castFluid;
        this.headDurability = headDur;
        this.miningSpeed = speed;
        this.attackDamage = attack;
        this.miteHarvestLevel = harvestLvl;
        this.handleModifier = handleMod;
        this.handleDurability = handleDur;
        this.extraDurability = extraDur;
        this.bowDrawSpeed = bowDraw;
        this.bowRangeMult = bowRange;
        this.bowBonusDamage = bowDmg;
        this.armorCoreDurability = armCoreDur;
        this.armorCoreDefense = armCoreDef;
        this.armorPlateModifier = armPlateMod;
        this.armorPlateDurability = armPlateDur;
        this.armorPlateToughness = armTough;
        this.armorTrimDurability = armTrimDur;
        this.headTraits = headTraits == null ? new String[0] : headTraits;
        this.partTraits = partTraits == null ? new String[0] : partTraits;
        this.sourceMod = sourceMod;
    }

    public boolean isCastableMetal() {
        return this.castFluid != null && !this.castFluid.isEmpty();
    }

    public boolean hasMetallicSheen() {
        return "_contrast".equals(this.texVariant) || this.isCastableMetal();
    }

    private static int computeDefaultSpecular(int baseRgb, String variant, String fluid) {
        if (!"_contrast".equals(variant) && (fluid == null || fluid.isEmpty() || "seared_stone".equals(fluid))) {
            return baseRgb;
        }
        int r = (baseRgb >> 16) & 255;
        int g = (baseRgb >> 8) & 255;
        int b = baseRgb & 255;
        // Lift 65% towards pure specular white while preserving warm/cool metallic hue!
        int hr = Math.min(255, r + (int) ((255 - r) * 0.68f));
        int hg = Math.min(255, g + (int) ((255 - g) * 0.68f));
        int hb = Math.min(255, b + (int) ((255 - b) * 0.68f));
        return (hr << 16) | (hg << 8) | hb;
    }
}

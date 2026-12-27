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

import net.minecraft.EnumChatFormatting;
import net.minecraft.Item;
import net.minecraft.ItemStack;
import net.minecraft.NBTTagCompound;

public final class CastTierSystem {
    public static final String NBT_CAST_TIER = "CastTier";

    public static final int TIER_COPPER_GOLD = 2; // 铜/银/金/铝黄铜/青铜/琥珀金/镍 (Clay Cast is single-use Lv.2)
    public static final int TIER_IRON        = 3; // 精铁/钢/生铁/骑士史莱姆/暮色铁木
    public static final int TIER_ANCIENT     = 4; // 远古金属/神圣远古/辉银/奥利哈刚/钢叶/骑士金属/炽铁
    public static final int TIER_MITHRIL     = 5; // 秘银/钴/阿迪特/钨/玛玉灵/熔岩钢
    public static final int TIER_ADAMANTIUM  = 6; // 艾德曼/钴钢
    public static final int TIER_VIBRANIUM   = 7; // 振金/乌鲁金属/泰坦金

    public static final int[] ALL_METAL_CAST_TIERS = new int[]{
            TIER_COPPER_GOLD, TIER_IRON, TIER_ANCIENT, TIER_MITHRIL, TIER_ADAMANTIUM, TIER_VIBRANIUM
    };

    private CastTierSystem() {}

    public static int clampMetalTier(int tier) {
        if (tier < TIER_COPPER_GOLD) return TIER_COPPER_GOLD;
        if (tier > TIER_VIBRANIUM) return TIER_VIBRANIUM;
        return tier;
    }

    public static int getCastTier(ItemStack castStack) {
        if (castStack == null) return TIER_COPPER_GOLD;
        NBTTagCompound tag = castStack.getTagCompound();
        if (tag != null && tag.hasKey(NBT_CAST_TIER)) {
            return clampMetalTier(tag.getInteger(NBT_CAST_TIER));
        }
        return TIER_COPPER_GOLD; // Default backward-compatible Gold/Alubrass cast = Lv.2 铜金级
    }

    public static ItemStack withCastTier(ItemStack castStack, int tier) {
        if (castStack == null) return null;
        int clamped = clampMetalTier(tier);
        NBTTagCompound tag = castStack.getTagCompound();
        if (tag == null) {
            tag = new NBTTagCompound();
            castStack.setTagCompound(tag);
        }
        tag.setInteger(NBT_CAST_TIER, clamped);
        return castStack;
    }

    public static ItemStack createTieredCast(Item castItem, int subtype, int tier) {
        return withCastTier(new ItemStack(castItem, 1, subtype), tier);
    }

    public static String getTierShortName(int tier) {
        switch (clampMetalTier(tier)) {
            case TIER_COPPER_GOLD: return "铜金";
            case TIER_IRON:        return "精铁";
            case TIER_ANCIENT:     return "远古";
            case TIER_MITHRIL:     return "秘银";
            case TIER_ADAMANTIUM:  return "艾德曼";
            default:               return "泰坦";
        }
    }

    public static String getTierBadge(int tier) {
        int t = clampMetalTier(tier);
        return getTierChatColor(t) + "[" + getTierShortName(t) + " Lv." + t + "]";
    }

    public static EnumChatFormatting getTierChatColor(int tier) {
        switch (clampMetalTier(tier)) {
            case TIER_COPPER_GOLD: return EnumChatFormatting.GOLD;
            case TIER_IRON:        return EnumChatFormatting.WHITE;
            case TIER_ANCIENT:     return EnumChatFormatting.YELLOW;
            case TIER_MITHRIL:     return EnumChatFormatting.AQUA;
            case TIER_ADAMANTIUM:  return EnumChatFormatting.RED;
            default:               return EnumChatFormatting.LIGHT_PURPLE;
        }
    }

    public static int getTierTintRgb(int tier) {
        switch (clampMetalTier(tier)) {
            case TIER_COPPER_GOLD: return 0xF5C542; // Classic Gold/Brass
            case TIER_IRON:        return 0xDCE4EE; // Forged Steel-Iron
            case TIER_ANCIENT:     return 0xDDA15E; // Ancient Amber-Bronze
            case TIER_MITHRIL:     return 0x72F2FF; // Radiant Mithril Cyan
            case TIER_ADAMANTIUM:  return 0xFF5A5F; // Crimson Adamantium
            default:               return 0xC77DFF; // Royal Vibranium Violet
        }
    }

    public static String getRepresentativeCastFluidForTier(int tier) {
        switch (clampMetalTier(tier)) {
            case TIER_COPPER_GOLD: return "gold";
            case TIER_IRON:        return "iron";
            case TIER_ANCIENT:     return "ancient_metal";
            case TIER_MITHRIL:     return "mithril";
            case TIER_ADAMANTIUM:  return "adamantium";
            default:
                return TinkerMaterials.isAvailable(TinkerMaterials.VIBRANIUM) ? "vibranium" : "primordial";
        }
    }

    /**
     * Maps every TinkerMaterial (built-in MITE, ITE, ITF, TiC2, Custom Alloys, Twilight Forest & Dynamic Minerals)
     * to its MITE 196 Workbench quality tier (Lv.2 .. Lv.7).
     */
    public static int getRequiredTierForMaterial(TinkerMaterial mat) {
        if (mat == null) return TIER_COPPER_GOLD;
        switch (mat.id) {
            case TinkerMaterials.COPPER:
            case TinkerMaterials.SILVER:
            case TinkerMaterials.GOLD:
            case TinkerMaterials.ALUBRASS:
            case TinkerMaterials.BRONZE:
            case TinkerMaterials.ELECTRUM:
            case TinkerMaterials.FAKE_VIBRANIUM:
            case TinkerMaterials.OBSIDIAN:
                return TIER_COPPER_GOLD; // Lv.2 铜金级

            case TinkerMaterials.IRON:
            case TinkerMaterials.NICKEL:
            case TinkerMaterials.STEEL:
            case TinkerMaterials.PIGIRON:
            case TinkerMaterials.KNIGHTSLIME:
                return TIER_IRON; // Lv.3 精铁级

            case TinkerMaterials.ANCIENT_METAL:
            case TinkerMaterials.SACRED_ANCIENT_METAL:
            case TinkerMaterials.STERLINGSILVER:
            case TinkerMaterials.TWILIGHT_IRONWOOD:
            case TinkerMaterials.TWILIGHT_STEELEAF:
            case TinkerMaterials.TWILIGHT_KNIGHTMETAL:
            case TinkerMaterials.TWILIGHT_FIERY:
                return TIER_ANCIENT; // Lv.4 远古级

            case TinkerMaterials.MITHRIL:
            case TinkerMaterials.AETHERIUM:
            case TinkerMaterials.COBALT:
            case TinkerMaterials.ARDITE:
            case TinkerMaterials.TUNGSTEN:
            case TinkerMaterials.HELLSTEEL:
            case TinkerMaterials.MANYULLYN:
                return TIER_MITHRIL; // Lv.5 秘银级

            case TinkerMaterials.ADAMANTIUM:
            case TinkerMaterials.CELESTIAL:
            case TinkerMaterials.URU:
                return TIER_ADAMANTIUM; // Lv.6 艾德曼级

            case TinkerMaterials.VIBRANIUM:
            case TinkerMaterials.PRIMORDIAL:
                return TIER_VIBRANIUM; // Lv.7 泰坦/振金级

            default: {
                // Auto-discovered third-party mod minerals!
                int hl = mat.miteHarvestLevel;
                if (hl <= 2) return TIER_COPPER_GOLD;
                if (hl == 3) return mat.headDurability >= 200 ? TIER_ANCIENT : TIER_IRON;
                if (hl == 4) return TIER_MITHRIL;
                if (hl == 5) return TIER_ADAMANTIUM;
                return TIER_VIBRANIUM;
            }
        }
    }

    public static int getRequiredTierForFluid(String fluid) {
        if (fluid == null || fluid.isEmpty()) return TIER_COPPER_GOLD;
        if ("alubrass".equals(fluid)) return TIER_COPPER_GOLD;
        TinkerMaterial m = TinkerMaterials.byFluid(fluid);
        if (m != null) return getRequiredTierForMaterial(m);
        return TIER_COPPER_GOLD;
    }

    /**
     * If `fluid` is a valid molten metal that can forge a Permanent Metal Cast when poured (288 mB, or 144 mB for Alubrass)
     * over a template part on the Casting Table, returns the resulting Cast Tier (Lv.2..Lv.7); otherwise returns 0.
     */
    public static int getForgedCastTierFromFluid(String fluid) {
        if (fluid == null || fluid.isEmpty()) return 0;
        if ("alubrass".equals(fluid)) return TIER_COPPER_GOLD;
        TinkerMaterial m = TinkerMaterials.byFluid(fluid);
        if (m != null && m.isCastableMetal() && m.id != TinkerMaterials.OBSIDIAN) {
            return getRequiredTierForMaterial(m);
        }
        return 0;
    }

    public static int getMakeCastFluidCostMb(String fluid) {
        return "alubrass".equals(fluid) ? 144 : 288;
    }

    /**
     * Resolves an Ingot ItemStack placed in the Part Builder / Worktable to upgrade a Wood Pattern or lower-tier Cast
     * directly into a Tier-T Permanent Metal Cast (consumes 2 ingots). Returns 0 if not a cast-forging metal ingot.
     */
    public static int getUpgradeTierFromIngotStack(ItemStack ingotStack) {
        if (ingotStack == null || ingotStack.getItem() == null) return 0;
        DynamicModMaterialScanner.ensureScanned();
        for (TinkerMaterial m : TinkerMaterials.all()) {
            if (!m.isCastableMetal() || m.id == TinkerMaterials.OBSIDIAN) continue;
            ItemStack rep = TinkerMaterials.getRepresentativeItem(m.id);
            if (rep != null && rep.itemID == ingotStack.itemID && rep.getItemSubtype() == ingotStack.getItemSubtype()) {
                return getRequiredTierForMaterial(m);
            }
        }
        return 0;
    }

    public static boolean canCastFluidWithTier(int effectiveCastTier, String fluid, boolean isUniversalIngotCast) {
        if (isUniversalIngotCast) return true;
        int req = getRequiredTierForFluid(fluid);
        return effectiveCastTier >= req;
    }

    public static String formatTierMismatchReason(int castTier, boolean isClayCast, String fluid) {
        int req = getRequiredTierForFluid(fluid);
        TinkerMaterial m = TinkerMaterials.byFluid(fluid);
        String matName = m != null ? m.cnName : fluid;
        String curLabel = isClayCast ? "一次性粘土铸模 (Lv.2)" : (getTierShortName(castTier) + "永久铸模 (Lv." + castTier + ")");
        String reqLabel = getTierShortName(req) + "级铸模 (Lv." + req + ")";
        return EnumChatFormatting.RED + "[铸模等级不足] " + EnumChatFormatting.YELLOW
                + "当前为【" + curLabel + "】，无法浇筑【" + matName + " (Lv." + req + ")】！需至少【" + reqLabel
                + "】或更高品质铸模 (将任意木/石部件放上浇铸台浇注2锭" + matName + "液，或在部件制造台用2锭升级铸模)。";
    }
}

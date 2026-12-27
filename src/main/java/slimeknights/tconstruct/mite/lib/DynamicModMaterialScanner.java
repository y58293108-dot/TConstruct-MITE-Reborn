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
import net.minecraft.BlockOre;
import net.minecraft.CraftingManager;
import net.minecraft.ShapedRecipes;
import java.util.Collections;
import net.minecraft.FurnaceRecipes;
import net.minecraft.IRecipe;
import net.minecraft.Item;
import net.minecraft.ItemArmor;
import net.minecraft.ItemBlock;
import net.minecraft.ItemFood;
import net.minecraft.ItemSeeds;
import net.minecraft.ItemStack;
import net.minecraft.ItemSword;
import net.minecraft.ItemTool;
import net.minecraft.Material;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.InputStream;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

public final class DynamicModMaterialScanner {
    private static int lastScannedSignature = -1;

    private static final String[] GEM_EN_TOKENS = new String[]{
            "gem", "crystal", "ruby", "sapphire", "amethyst", "topaz", "jade", "opal",
            "amber", "peridot", "zircon", "spinel", "tourmaline", "malachite", "onyx",
            "agate", "garnet", "beryl", "corundum", "tanzanite", "aquamarine", "citrine", "fluorite"
    };
    private static final String[] GEM_CN_TOKENS = new String[]{
            "宝石", "水晶", "晶石", "矿晶", "翡翠", "玛瑙", "琥珀", "黄玉", "紫晶", "刚玉", "碧玺"
    };
    private static final String[] EXCLUDE_TOKENS = new String[]{
            "nugget", "brick", "cast", "pattern", "mold", "dust", "powder", "seed", "wheat",
            "food", "apple", "carrot", "potato", "melon", "bread", "meat", "jerky", "potion",
            "bottle", "bucket", "book", "scroll", "coin", "arrow", "bolt", "bow", "rod", "stick",
            "handle", "helmet", "chestplate", "leggings", "boots", "pickaxe", "shovel", "hatchet",
            "axe", "sword", "dagger", "knife", "club", "cudgel", "scythe", "hammer", "mattock",
            "hoe", "shears", "fishing", "record", "disc", "dye", "coal", "charcoal", "ash", "slime"
    };

    private DynamicModMaterialScanner() {}

    public static synchronized void ensureScanned() {
        int sig = computeRegistrySignature();
        if (sig == lastScannedSignature) return;
        lastScannedSignature = sig;
        scanAndRegister();
    }

    private static int computeRegistrySignature() {
        if (Item.itemsList == null) return 0;
        int c = 0;
        for (int i = 256; i < Item.itemsList.length; i++) {
            if (Item.itemsList[i] != null) c++;
        }
        int r = 0;
        try {
            List<?> rl = CraftingManager.getInstance().getRecipeList();
            if (rl != null) r = rl.size();
        } catch (Throwable ignored) {}
        return (c * 31) ^ r;
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    public static synchronized int scanAndRegister() {
        if (Item.itemsList == null || Block.blocksList == null) return 0;

        // 1. Collect all item/block IDs & MITE Materials already handled by built-in TinkerMaterials
        Set<Integer> knownIds = new HashSet<>(Arrays.asList(
                Item.brick.itemID, Item.netherrackBrick.itemID, Item.diamond.itemID, Item.emerald.itemID,
                Item.netherQuartz.itemID, Item.coal.itemID, Item.redstone.itemID, Item.dyePowder.itemID,
                Item.glowstone.itemID, Item.clay.itemID, Item.flint.itemID, Item.bone.itemID,
                Item.enderPearl.itemID, Item.eyeOfEnder.itemID, Item.blazeRod.itemID, Item.blazePowder.itemID,
                Item.ghastTear.itemID, Item.netherStalkSeeds.itemID, Item.netherStar.itemID,
                Item.wheat.itemID, Item.reed.itemID, Item.paper.itemID, Item.leather.itemID,
                Item.feather.itemID, Item.silk.itemID, Item.slimeBall.itemID, Item.snowball.itemID,
                Item.rottenFlesh.itemID, Item.gunpowder.itemID, Item.sugar.itemID, Item.melon.itemID
        ));
        Set<Material> knownMaterials = new HashSet<>(Arrays.asList(
                Material.wood, Material.stone, Material.flint, Material.obsidian,
                Material.copper, Material.silver, Material.gold, Material.iron, Material.rusted_iron,
                Material.ancient_metal, Material.mithril, Material.adamantium,
                Material.diamond, Material.emerald, Material.quartz, Material.leather, Material.cloth,
                Material.glass, Material.ice, Material.clay, Material.sand, Material.dirt
        ));

        for (TinkerMaterial m : TinkerMaterials.all()) {
            ItemStack rep = TinkerMaterials.getRepresentativeItem(m.id);
            if (rep != null) {
                knownIds.add(rep.itemID);
                Material em = extractItemMaterial(rep.getItem());
                if (em != null) knownMaterials.add(em);
            }
            Block sb = TinkerMaterials.getStorageBlock(m.id);
            if (sb != null) {
                knownIds.add(sb.blockID);
                if (sb.blockMaterial != null) knownMaterials.add(sb.blockMaterial);
            }
            TinkerMaterials.DynamicMetalBinding db = TinkerMaterials.getDynamicBinding(m.id);
            if (db != null) {
                if (db.ingotItem != null) knownIds.add(db.ingotItem.itemID);
                if (db.nuggetItem != null) knownIds.add(db.nuggetItem.itemID);
                if (db.storageBlock != null) knownIds.add(db.storageBlock.blockID);
                if (db.oreItemId > 0) knownIds.add(db.oreItemId);
            }
        }
        // Also exclude Twilight special reagent items that have dedicated alloying rules
        for (String twSpecial : new String[]{"fiery_blood", "fiery_tears", "liveroot", "raw_ironwood",
                "armor_shard", "armor_shard_cluster", "borer_essence", "carminite"}) {
            Item twIt = TinkerMaterials.reflectTwilightItem(twSpecial);
            if (twIt != null) knownIds.add(twIt.itemID);
        }

        // 2. Index Furnace smelting (smeltedItemId -> oreItemId)
        Map<Integer, Integer> smeltedToOreId = new HashMap<>();
        try {
            Map smeltMap = FurnaceRecipes.smelting().getSmeltingList();
            if (smeltMap != null) {
                for (Object eObj : smeltMap.entrySet()) {
                    Map.Entry en = (Map.Entry) eObj;
                    if (en.getKey() instanceof Integer && en.getValue() instanceof ItemStack) {
                        int inId = (Integer) en.getKey();
                        ItemStack out = (ItemStack) en.getValue();
                        if (out != null && isLikelyOre(inId)) {
                            smeltedToOreId.put(out.itemID, inId);
                        }
                    }
                }
            }
        } catch (Throwable ignored) {}

        // 3. Index CraftingManager 9-to-1 and 1-to-9 compression recipes (mineral <-> Block, mineral <-> Nugget)!
        Map<Integer, Block> recipeBlockByMineralId = new HashMap<>();
        Map<Integer, Item> recipeNuggetByMineralId = new HashMap<>();
        Set<Integer> nineCompressedMineralIds = new HashSet<>();
        try {
            List<?> recipes = CraftingManager.getInstance().getRecipeList();
            if (recipes != null) {
                for (Object rObj : recipes) {
                    if (!(rObj instanceof IRecipe)) continue;
                    IRecipe rec = (IRecipe) rObj;
                    ItemStack out = rec.getRecipeOutput();
                    ItemStack[] comps = rec.getComponents();
                    if (out == null || comps == null || comps.length == 0) continue;

                    int nonNull = 0;
                    int uniformInId = -1;
                    boolean allSame = true;
                    for (ItemStack c : comps) {
                        if (c == null) continue;
                        nonNull++;
                        if (uniformInId == -1) uniformInId = c.itemID;
                        else if (uniformInId != c.itemID) allSame = false;
                    }
                    if (!allSame || uniformInId <= 0) continue;

                    // 9x X -> 1x Y
                    if (nonNull == 9 && out.stackSize == 1) {
                        if (out.itemID > 0 && out.itemID < Block.blocksList.length && Block.blocksList[out.itemID] != null
                                && uniformInId >= 256 && !(Item.itemsList[uniformInId] instanceof ItemBlock)) {
                            recipeBlockByMineralId.putIfAbsent(uniformInId, Block.blocksList[out.itemID]);
                            nineCompressedMineralIds.add(uniformInId);
                        } else if (out.itemID >= 256 && !(Item.itemsList[out.itemID] instanceof ItemBlock)
                                && uniformInId >= 256 && !(Item.itemsList[uniformInId] instanceof ItemBlock)) {
                            recipeNuggetByMineralId.putIfAbsent(out.itemID, Item.itemsList[uniformInId]);
                            nineCompressedMineralIds.add(out.itemID);
                        }
                    }
                    // 1x Y -> 9x X
                    else if (nonNull == 1 && out.stackSize == 9) {
                        if (uniformInId < Block.blocksList.length && Block.blocksList[uniformInId] != null
                                && out.itemID >= 256 && !(Item.itemsList[out.itemID] instanceof ItemBlock)) {
                            recipeBlockByMineralId.putIfAbsent(out.itemID, Block.blocksList[uniformInId]);
                            nineCompressedMineralIds.add(out.itemID);
                        } else if (uniformInId >= 256 && !(Item.itemsList[uniformInId] instanceof ItemBlock)
                                && out.itemID >= 256 && !(Item.itemsList[out.itemID] instanceof ItemBlock)) {
                            recipeNuggetByMineralId.putIfAbsent(uniformInId, Item.itemsList[out.itemID]);
                            nineCompressedMineralIds.add(uniformInId);
                        }
                    }
                }
            }
        } catch (Throwable ignored) {}

        // 4. Index ItemTool (including ItemCudgel), ItemSword, ItemArmor & Nuggets/Blocks by stem and Material!
        Map<Material, ItemTool> toolByMaterial = new HashMap<>();
        Map<Material, ItemArmor> armorByMaterial = new HashMap<>();
        Set<Material> customEquipMaterials = new HashSet<>();
        Map<String, Item> nuggetByStem = new HashMap<>();
        Map<String, Block> blockByStem = new HashMap<>();
        Map<Material, Block> blockByMaterial = new HashMap<>();
        Map<String, Integer> oreByStem = new HashMap<>();

        for (int i = 256; i < Item.itemsList.length; i++) {
            Item it = Item.itemsList[i];
            if (it == null) continue;
            if (it instanceof ItemTool) {
                Material tm = ((ItemTool) it).getToolMaterial();
                if (tm != null) {
                    toolByMaterial.putIfAbsent(tm, (ItemTool) it);
                    if (!knownMaterials.contains(tm)) customEquipMaterials.add(tm);
                }
            } else if (it instanceof ItemArmor) {
                Material am = ((ItemArmor) it).getArmorMaterial();
                if (am != null) {
                    armorByMaterial.putIfAbsent(am, (ItemArmor) it);
                    if (!knownMaterials.contains(am)) customEquipMaterials.add(am);
                }
            } else if (!(it instanceof ItemBlock)) {
                String u = safeLower(it.getUnlocalizedName());
                String ic = safeLower(getIconStringSafe(it));
                String disp = safeDisplayName(it);
                if (u.contains("nugget") || ic.contains("nugget") || disp.endsWith("粒")) {
                    String stem = extractMetalStem(u, ic);
                    if (!stem.isEmpty()) nuggetByStem.putIfAbsent(stem, it);
                }
            }
        }

        for (int b = 160; b < Block.blocksList.length; b++) {
            Block blk = Block.blocksList[b];
            Item ib = Item.itemsList[b];
            if (blk == null || ib == null) continue;
            String uBlk = safeLower(blk.getUnlocalizedName());
            String uItem = safeLower(ib.getUnlocalizedName());
            String u = (!uBlk.isEmpty() && !"tile.null".equals(uBlk)) ? uBlk : uItem;
            String texBlk = safeLower(getBlockTextureSafe(blk));
            String texItem = safeLower(getIconStringSafe(ib));
            String tex = !texBlk.isEmpty() ? texBlk : texItem;
            String localName = extractLocalId(!uItem.isEmpty() && !"item.null".equals(uItem) ? uItem : u, tex);
            boolean isOre = isOreLocalName(localName) || blk instanceof BlockOre;
            if (isOre && !knownIds.contains(b)) {
                String oStem = extractMetalStem(!uItem.isEmpty() && !"item.null".equals(uItem) ? uItem : u, tex);
                if (!oStem.isEmpty()) oreByStem.putIfAbsent(oStem, b);
            }
            if ((localName.contains("block") || u.contains("_block") || tex.contains("_block")) && !isOre) {
                String stem = extractMetalStem(!uItem.isEmpty() && !"item.null".equals(uItem) ? uItem : u, tex);
                if (!stem.isEmpty()) blockByStem.putIfAbsent(stem, blk);
            }
            if (blk.blockMaterial != null && !knownMaterials.contains(blk.blockMaterial) && !knownIds.contains(b)
                    && !isOre && !localName.contains("anvil") && !localName.contains("stairs") && !localName.contains("slab")) {
                blockByMaterial.putIfAbsent(blk.blockMaterial, blk);
            }
        }

        // 4b. Backfill nugget / storageBlock / ore on any already-registered dynamic materials after FML flushes RecipeRegistryEvent!
        for (TinkerMaterial existing : TinkerMaterials.all()) {
            TinkerMaterials.DynamicMetalBinding db = TinkerMaterials.getDynamicBinding(existing.id);
            if (db != null && db.ingotItem != null) {
                int iid = db.ingotItem.itemID;
                Item bNug = recipeNuggetByMineralId.get(iid);
                Block bBlk = recipeBlockByMineralId.get(iid);
                int bOre = smeltedToOreId.getOrDefault(iid, -1);
                TinkerMaterials.updateDynamicBindingExtras(existing.id, bNug, bBlk, bOre);
                if (bNug != null) knownIds.add(bNug.itemID);
                if (bBlk != null) knownIds.add(bBlk.blockID);
            }
        }

        // 5. Discover unknown mod Minerals across all 4 channels!
        int discovered = 0;
        Set<Integer> nuggetCandidateIds = new HashSet<>();
        for (Item nugIt : recipeNuggetByMineralId.values()) {
            if (nugIt != null) nuggetCandidateIds.add(nugIt.itemID);
        }

        for (int i = 256; i < Item.itemsList.length; i++) {
            Item it = Item.itemsList[i];
            if (it == null || knownIds.contains(i) || nuggetCandidateIds.contains(i)) continue;
            if (it instanceof ItemBlock || it instanceof ItemTool || it instanceof ItemArmor
                    || it instanceof ItemSword || it instanceof ItemFood || it instanceof ItemSeeds) continue;

            String ns = getItemNamespaceSafe(it);
            if ("tconstruct".equals(ns) || "conarm".equals(ns) || "minecraft".equals(ns)) continue;

            String unloc = safeLower(it.getUnlocalizedName());
            String iconStr = getIconStringSafe(it);
            String iconLow = safeLower(iconStr);
            String localId = extractLocalId(unloc, iconLow);
            String disp = safeDisplayName(it);

            if (disp.endsWith("粒") || disp.endsWith("粉") || disp.endsWith("尘") || disp.endsWith("种子")) continue;
            if (hasExcludedToken(localId)) continue;

            Material mat = extractItemMaterial(it);

            // Channel 1: Metal / Alloy Ingot
            boolean isNamedMetal = localId.contains("ingot") || localId.contains("alloy")
                    || (disp.endsWith("锭") && disp.length() >= 2)
                    || (disp.endsWith("合金") && disp.length() >= 3);
            boolean isOreSmelted = smeltedToOreId.containsKey(i);
            boolean isMetalMat = mat != null && mat.isMetal();

            // Channel 2: Gem / Crystal / Jade / Mineral Stone
            boolean isGemOrCrystal = isGemOrCrystalName(localId, disp);

            // Channel 3: Base repair mineral of a custom mod Equipment Material (Tool/Cudgel/Armor)!
            boolean isCustomEquipMineral = mat != null && customEquipMaterials.contains(mat) && !knownMaterials.contains(mat);

            // Channel 4: Has 9-to-1 Storage Block recipe AND either ore/metal/gem/custom-material backing
            boolean isNineBlockMineral = nineCompressedMineralIds.contains(i)
                    && (isOreSmelted || isMetalMat || isGemOrCrystal || isCustomEquipMineral || (mat != null && !knownMaterials.contains(mat)));

            if (!isNamedMetal && !(isOreSmelted && (isMetalMat || isGemOrCrystal || mat != null))
                    && !isGemOrCrystal && !isCustomEquipMineral && !isNineBlockMineral) {
                continue;
            }

            String stem = extractMetalStem(unloc, iconLow);
            if (stem.isEmpty()) stem = "mineral_" + i;
            String key = ("auto_" + (ns.isEmpty() ? "" : (ns + "_")) + stem).replaceAll("[^a-z0-9_]", "_");
            if (TinkerMaterials.byKey(key) != null) continue;

            String cnName = cleanCnMineralName(disp, stem);
            String enName = capitalizeStem(stem);

            ItemTool refTool = mat != null ? toolByMaterial.get(mat) : null;
            ItemArmor refArmor = mat != null ? armorByMaterial.get(mat) : null;
            float mDur = 8.0f;
            int harvestLvl = 3;
            float speed = 8.0f;
            float attack = 4.0f;
            float matProt = 8.0f;
            int enchant = isGemOrCrystal ? 24 : 18;
            boolean lavaImmune = false;

            if (mat != null && mat != Material.stone && mat != Material.wood) {
                mDur = Math.max(2.0f, Math.min(320.0f, readFloatField(mat, "durability", isGemOrCrystal ? 12.0f : 8.0f)));
                int mHarv = readIntField(mat, "min_harvest_level", harvestLvl);
                enchant = readIntField(mat, "enchantability", enchant);
                harvestLvl = Math.max(1, Math.min(6, mHarv));
                try {
                    float mdmg = mat.getDamageVsEntity();
                    if (mdmg > 0.0f) attack = Math.min(9.0f, mdmg);
                    else attack = Math.min(7.0f, 1.0f + harvestLvl);
                } catch (Throwable ignored) {
                    attack = Math.min(7.0f, 1.0f + harvestLvl);
                }
                speed = Math.min(14.0f, 4.0f + harvestLvl * 1.5f);
                matProt = Math.min(11.0f, 5.0f + harvestLvl);
                lavaImmune = !mat.isHarmedByLava();
            }
            if (refTool != null) {
                harvestLvl = Math.max(1, Math.min(6, refTool.getMaterialHarvestLevel()));
                try {
                    float eff = refTool.getMaterialHarvestEfficiency();
                    if (eff > 0.5f) speed = Math.min(14.0f, eff * 4.0f);
                } catch (Throwable ignored) {}
                try {
                    float td = refTool.getMaterialDamageVsEntity();
                    if (td > 0.0f) attack = Math.min(9.0f, td);
                } catch (Throwable ignored) {}
            }
            if (refArmor != null) {
                try {
                    int ap = refArmor.getMaterialProtection();
                    if (ap > 0) matProt = Math.max(2.0f, Math.min(TwilightHardcoreLinkage.getMaxEndgameProtection() - 0.5f, (float) ap));
                } catch (Throwable ignored) {}
            }

            int headDur = Math.max(48, Math.min(2560, Math.round(mDur * 10.5f)));
            float handleMod = Math.min(1.18f, 0.96f + harvestLvl * 0.035f);
            int handleDur = 8 + harvestLvl * 16;
            int extraDur = 8 + Math.round(headDur * 0.14f);
            float armCoreDur = 0.75f * mDur;
            float armPlateDur = 0.18f * mDur;
            float armTrimDur = 0.07f * mDur;
            float armCoreDef = Math.max(2.0f, Math.min(TwilightHardcoreLinkage.getMaxEndgameProtection() - 0.5f, matProt));
            float armTough = Math.min(2.0f, Math.max(0.0f, (harvestLvl - 2) * 0.45f));

            List<String> tr = new ArrayList<>();
            if (lavaImmune) tr.add("hellfire_leech");
            if (enchant >= 30) tr.add("mithril_arcane");
            if (isGemOrCrystal) tr.add("jagged");
            if (harvestLvl >= 4) tr.add("adamant_edge");
            if (tr.isEmpty()) tr.add("dense");

            int rgb = sampleItemTextureColor(iconStr, key);
            Item nug = recipeNuggetByMineralId.get(i);
            if (nug == null) nug = nuggetByStem.get(stem);
            Block blk = recipeBlockByMineralId.get(i);
            if (blk == null) blk = blockByStem.get(stem);
            if (blk == null && mat != null && !knownMaterials.contains(mat)) blk = blockByMaterial.get(mat);
            int oreId = smeltedToOreId.getOrDefault(i, oreByStem.getOrDefault(stem, -1));

            // Non-metal Gems / Crystals / Stones can be crafted DIRECTLY in Part Builder AND melted/cast in Smeltery!
            boolean allowPartBuilder = isGemOrCrystal || (!isNamedMetal && !isMetalMat);

            TinkerMaterial registered = TinkerMaterials.registerDynamicMaterial(
                    key, cnName, enName, rgb,
                    headDur, speed, attack, harvestLvl,
                    handleMod, handleDur, extraDur,
                    armCoreDur, armCoreDef, 1.00f, armPlateDur, armTough, armTrimDur,
                    tr.toArray(new String[0]),
                    it, nug, blk, oreId, allowPartBuilder
            );
            if (registered != null) {
                knownIds.add(i);
                if (mat != null && isCustomEquipMineral) knownMaterials.add(mat);
                discovered++;
            }
        }
        return discovered;
    }

    private static boolean hasExcludedToken(String localId) {
        if (localId == null || localId.isEmpty()) return false;
        if (isOreLocalName(localId) || localId.endsWith("_block") || localId.startsWith("block_")) return true;
        for (String ex : EXCLUDE_TOKENS) {
            if (localId.equals(ex) || localId.endsWith("_" + ex) || localId.startsWith(ex + "_")) {
                return true;
            }
        }
        return false;
    }

    private static boolean isGemOrCrystalName(String localId, String disp) {
        for (String g : GEM_EN_TOKENS) {
            if (localId.equals(g) || localId.endsWith("_" + g) || localId.startsWith(g + "_") || localId.contains(g)) {
                return true;
            }
        }
        if (disp != null && !disp.isEmpty()) {
            for (String cg : GEM_CN_TOKENS) {
                if (disp.contains(cg)) return true;
            }
            if (disp.endsWith("玉") && disp.length() >= 2) return true;
        }
        return false;
    }

    private static String extractLocalId(String unloc, String tex) {
        String src = (tex != null && !tex.isEmpty()) ? tex : (unloc != null ? unloc : "");
        src = safeLower(src);
        int colon = src.indexOf(':');
        if (colon >= 0) src = src.substring(colon + 1);
        int slash = src.lastIndexOf('/');
        if (slash >= 0) src = src.substring(slash + 1);
        src = src.replace("item.", "").replace("tile.", "").replace(".name", "");
        int dot = src.lastIndexOf('.');
        if (dot >= 0) src = src.substring(dot + 1);
        return src;
    }

    private static boolean isOreLocalName(String local) {
        if (local == null || local.isEmpty()) return false;
        return local.endsWith("_ore") || local.startsWith("ore_") || (local.startsWith("ore") && local.length() > 3)
                || local.contains("_ore_") || local.startsWith("raw_");
    }

    private static boolean isLikelyOre(int id) {
        if (id > 0 && id < Block.blocksList.length && Block.blocksList[id] != null) {
            if (Block.blocksList[id] instanceof BlockOre) return true;
            String u = safeLower(Block.blocksList[id].getUnlocalizedName());
            String ui = Item.itemsList[id] != null ? safeLower(Item.itemsList[id].getUnlocalizedName()) : "";
            String ti = Item.itemsList[id] != null ? safeLower(getIconStringSafe(Item.itemsList[id])) : "";
            String loc = extractLocalId(!ui.isEmpty() && !"item.null".equals(ui) ? ui : u, ti);
            return isOreLocalName(loc);
        }
        if (id > 0 && id < Item.itemsList.length && Item.itemsList[id] != null) {
            Item it = Item.itemsList[id];
            String loc = extractLocalId(it.getUnlocalizedName(), getIconStringSafe(it));
            return isOreLocalName(loc);
        }
        return false;
    }

    private static Material extractItemMaterial(Item it) {
        if (it == null) return null;
        try {
            Material rep = it.getMaterialForRepairs();
            if (rep != null) return rep;
        } catch (Throwable ignored) {}
        try {
            Field f = Item.class.getDeclaredField("materials");
            f.setAccessible(true);
            Object v = f.get(it);
            if (v instanceof List && !((List<?>) v).isEmpty() && ((List<?>) v).get(0) instanceof Material) {
                return (Material) ((List<?>) v).get(0);
            }
        } catch (Throwable ignored) {}
        return null;
    }

    private static int readIntField(Object target, String name, int defVal) {
        Class<?> c = target.getClass();
        while (c != null && c != Object.class) {
            try {
                Field f = c.getDeclaredField(name);
                f.setAccessible(true);
                return f.getInt(target);
            } catch (Throwable ignored) {
                c = c.getSuperclass();
            }
        }
        return defVal;
    }

    private static float readFloatField(Object target, String name, float defVal) {
        Class<?> c = target.getClass();
        while (c != null && c != Object.class) {
            try {
                Field f = c.getDeclaredField(name);
                f.setAccessible(true);
                return f.getFloat(target);
            } catch (Throwable ignored) {
                c = c.getSuperclass();
            }
        }
        return defVal;
    }

    private static String getItemNamespaceSafe(Item it) {
        try {
            Method m = it.getClass().getMethod("getNamespace");
            Object v = m.invoke(it);
            if (v instanceof String) return ((String) v).toLowerCase(Locale.ROOT);
        } catch (Throwable ignored) {}
        String ic = getIconStringSafe(it);
        int colon = ic.indexOf(':');
        return colon > 0 ? ic.substring(0, colon).toLowerCase(Locale.ROOT) : "";
    }

    private static String getIconStringSafe(Item it) {
        try {
            Method m = Item.class.getDeclaredMethod("getIconString");
            m.setAccessible(true);
            Object v = m.invoke(it);
            return v instanceof String ? (String) v : "";
        } catch (Throwable ignored) {
            return "";
        }
    }

    private static String getBlockTextureSafe(Block b) {
        try {
            Method m = Block.class.getDeclaredMethod("getTextureName");
            m.setAccessible(true);
            Object v = m.invoke(b);
            return v instanceof String ? (String) v : "";
        } catch (Throwable ignored) {
            return "";
        }
    }

    private static String safeDisplayName(Item it) {
        try {
            String d = new ItemStack(it, 1, 0).getDisplayName();
            return d != null ? d.trim() : "";
        } catch (Throwable ignored) {
            return "";
        }
    }

    private static String safeLower(String s) {
        return s == null ? "" : s.toLowerCase(Locale.ROOT);
    }

    private static String extractMetalStem(String unloc, String tex) {
        String src = extractLocalId(unloc, tex);
        src = src.replace("ingot_", "").replace("_ingot", "")
                .replace("nugget_", "").replace("_nugget", "")
                .replace("block_", "").replace("_block", "")
                .replace("ore_", "").replace("_ore", "")
                .replace("gem_", "").replace("_gem", "")
                .replace("crystal_", "").replace("_crystal", "")
                .replace("raw_", "");
        if (src.startsWith("ingot") && src.length() > 5) src = src.substring(5);
        if (src.startsWith("nugget") && src.length() > 6) src = src.substring(6);
        if (src.startsWith("block") && src.length() > 5) src = src.substring(5);
        if (src.startsWith("ore") && src.length() > 3) src = src.substring(3);
        if (src.startsWith("gem") && src.length() > 3) src = src.substring(3);
        return src.replaceAll("[^a-z0-9_]", "").trim();
    }

    private static String cleanCnMineralName(String disp, String stem) {
        if (disp != null && !disp.isEmpty() && !disp.startsWith("item.") && !disp.endsWith(".name")) {
            if (disp.endsWith("锭") && disp.length() > 1) return disp.substring(0, disp.length() - 1);
            if (disp.toLowerCase(Locale.ROOT).endsWith(" ingot") && disp.length() > 6) {
                return disp.substring(0, disp.length() - 6).trim();
            }
            if (disp.toLowerCase(Locale.ROOT).endsWith(" gem") && disp.length() > 4) {
                return disp.substring(0, disp.length() - 4).trim();
            }
            return disp;
        }
        return capitalizeStem(stem);
    }

    private static String capitalizeStem(String stem) {
        if (stem == null || stem.isEmpty()) return "ModMineral";
        return Character.toUpperCase(stem.charAt(0)) + stem.substring(1).replace('_', ' ');
    }

    private static int sampleItemTextureColor(String iconStr, String fallbackSeed) {
        if (iconStr != null && !iconStr.isEmpty()) {
            String ns = "minecraft";
            String path = iconStr;
            int colon = iconStr.indexOf(':');
            if (colon > 0) {
                ns = iconStr.substring(0, colon);
                path = iconStr.substring(colon + 1);
            }
            String resPath = "/assets/" + ns + "/textures/items/" + path + ".png";
            try (InputStream is = DynamicModMaterialScanner.class.getResourceAsStream(resPath)) {
                if (is != null) {
                    BufferedImage img = ImageIO.read(is);
                    if (img != null) {
                        long sr = 0, sg = 0, sb = 0, cnt = 0;
                        for (int y = 0; y < img.getHeight(); y++) {
                            for (int x = 0; x < img.getWidth(); x++) {
                                int argb = img.getRGB(x, y);
                                int a = (argb >>> 24) & 255;
                                if (a < 80) continue;
                                int r = (argb >> 16) & 255;
                                int g = (argb >> 8) & 255;
                                int b = argb & 255;
                                int lum = (r * 30 + g * 59 + b * 11) / 100;
                                if (lum >= 40 && lum <= 240) {
                                    sr += r; sg += g; sb += b; cnt++;
                                }
                            }
                        }
                        if (cnt > 0) {
                            return (((int) (sr / cnt)) << 16) | (((int) (sg / cnt)) << 8) | ((int) (sb / cnt));
                        }
                    }
                }
            } catch (Throwable ignored) {}
        }
        int h = Math.abs(fallbackSeed.hashCode());
        int r = 105 + (h % 130);
        int g = 105 + ((h / 7) % 130);
        int b = 105 + ((h / 49) % 130);
        return (r << 16) | (g << 8) | b;
    }
}

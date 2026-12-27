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
package slimeknights.tconstruct.mite.compat.emi;

import dev.emi.emi.api.EmiPlugin;
import dev.emi.emi.api.EmiRegistry;
import dev.emi.emi.api.recipe.EmiRecipeCategory;
import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.stack.EmiStack;
import net.minecraft.Block;
import net.minecraft.Item;
import net.minecraft.ItemStack;
import net.minecraft.ResourceLocation;
import shims.java.net.minecraft.text.Text;
import slimeknights.tconstruct.mite.common.ContainerSmeltery;
import slimeknights.tconstruct.mite.common.ItemTinkerTool;
import slimeknights.tconstruct.mite.common.TinkerContent;
import slimeknights.tconstruct.mite.common.ToolCategory;
import slimeknights.tconstruct.mite.lib.DynamicModMaterialScanner;
import slimeknights.tconstruct.mite.lib.CastTierSystem;
import slimeknights.tconstruct.mite.lib.TinkerMaterial;
import slimeknights.tconstruct.mite.lib.TinkerMaterials;
import slimeknights.tconstruct.mite.lib.TwilightHardcoreLinkage;
import slimeknights.tconstruct.mite.lib.ToolBuilder;
import slimeknights.tconstruct.mite.lib.ToolModifiers;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

public final class TConstruct2EmiPlugin implements EmiPlugin {
    @Override
    public void register(EmiRegistry registry) {
        if (TinkerContent.toolStation == null || TinkerContent.smelteryController == null) return;

        // Ensure any newly loaded third-party mineral mods are auto-discovered before generating EMI recipes!
        DynamicModMaterialScanner.ensureScanned();

        // Register Molten Fluid Stack serializer
        registry.addIngredientSerializer(TinkerMoltenStack.class, new TinkerMoltenStack.Serializer());

        EmiStack stencilStation = EmiStack.of(TinkerContent.stencilTable);
        EmiStack partBuilder = EmiStack.of(TinkerContent.partBuilder);
        EmiStack toolStation = EmiStack.of(TinkerContent.toolStation);
        EmiStack toolForge = EmiStack.of(TinkerContent.toolForge);
        EmiStack smeltery = EmiStack.of(TinkerContent.smelteryController);
        EmiStack drain = EmiStack.of(TinkerContent.smelteryDrain);
        EmiStack faucet = EmiStack.of(TinkerContent.searedFaucet);
        EmiStack castTable = EmiStack.of(TinkerContent.castingTable);
        EmiStack castBasin = EmiStack.of(TinkerContent.castingBasin);
        EmiStack wetBrick = EmiStack.of(TinkerContent.wetCementBrick);
        EmiStack dryingRack = EmiStack.of(TinkerContent.dryingRack);

        EmiRecipeCategory catMelting = makeCat("melting", "匠魂熔炼", smeltery);
        EmiRecipeCategory catAlloying = makeCat("alloying", "匠魂合金", smeltery);
        EmiRecipeCategory catTable = makeCat("casting_table", "浇铸台工序", castTable);
        EmiRecipeCategory catBasin = makeCat("casting_basin", "铸造盆工序", castBasin);
        EmiRecipeCategory catPartBuild = makeCat("part_builder", "模具与部件制造", partBuilder);
        EmiRecipeCategory catDrying = makeCat("sun_and_rack_drying", "日晒砖与晾晒架", wetBrick);
        EmiRecipeCategory catTools = makeCat("tool_assembly_and_mods", "匠魂工具组装与强化", toolForge);

        for (EmiRecipeCategory c : new EmiRecipeCategory[]{catMelting, catAlloying, catTable, catBasin, catPartBuild, catDrying, catTools}) {
            registry.addCategory(c);
        }

        registry.addWorkstation(catMelting, smeltery);
        registry.addWorkstation(catAlloying, smeltery);
        registry.addWorkstation(catTable, castTable);
        registry.addWorkstation(catTable, drain);
        registry.addWorkstation(catTable, faucet);
        registry.addWorkstation(catBasin, castBasin);
        registry.addWorkstation(catBasin, drain);
        registry.addWorkstation(catBasin, faucet);
        registry.addWorkstation(catPartBuild, stencilStation);
        registry.addWorkstation(catPartBuild, partBuilder);
        registry.addWorkstation(catDrying, wetBrick);
        registry.addWorkstation(catDrying, dryingRack);
        registry.addWorkstation(catTools, toolStation);
        registry.addWorkstation(catTools, toolForge);

        Set<String> registeredFluids = new LinkedHashSet<>();

        // =========================================================================
        // 1. SMELTERY MELTING (匠魂熔炼) & EMI SIDEBAR FLUID STACKS
        // =========================================================================
        addMelt(registry, catMelting, registeredFluids, "ore_cobalt", new ItemStack(TinkerContent.oreCobalt), "cobalt", 288, "下界钴矿双倍熔炼 (2锭)");
        addMelt(registry, catMelting, registeredFluids, "ore_ardite", new ItemStack(TinkerContent.oreArdite), "ardite", 288, "下界阿迪特矿双倍熔炼 (2锭)");
        addMelt(registry, catMelting, registeredFluids, "ore_copper", new ItemStack(Block.oreCopper), "copper", 288, "矿石双倍产出: 288 mB (2锭)");
        addMelt(registry, catMelting, registeredFluids, "ore_silver", new ItemStack(Block.oreSilver), "silver", 288, "矿石双倍产出: 288 mB (2锭)");
        addMelt(registry, catMelting, registeredFluids, "ore_gold", new ItemStack(Block.oreGold), "gold", 288, "矿石双倍产出: 288 mB (2锭)");
        addMelt(registry, catMelting, registeredFluids, "ore_iron", new ItemStack(Block.oreIron), "iron", 288, "矿石双倍产出: 288 mB (2锭)");
        addMelt(registry, catMelting, registeredFluids, "ore_mithril", new ItemStack(Block.oreMithril), "mithril", 288, "矿石双倍产出: 288 mB (2锭)");
        addMelt(registry, catMelting, registeredFluids, "ore_adamantium", new ItemStack(Block.oreAdamantium), "adamantium", 288, "矿石双倍产出: 288 mB (2锭)");
        addMelt(registry, catMelting, registeredFluids, "melt_cobble", new ItemStack(Block.cobblestone), "stone", 72, "圆石/石头熔炼为焦黑熔石");
        addMelt(registry, catMelting, registeredFluids, "melt_clay", new ItemStack(Item.clay), "clay", 144, "粘土球熔炼用于浇铸一次性粘土铸模");
        addMelt(registry, catMelting, registeredFluids, "melt_flesh", new ItemStack(Item.rottenFlesh), "blood", 40, "腐肉提炼鲜血 (用于合成生铁合金)");
        addMelt(registry, catMelting, registeredFluids, "melt_slime", new ItemStack(Item.slimeBall), "purpleslime", 250, "粘液提炼液态紫史莱姆 (用于骑士史莱姆)");
        addMelt(registry, catMelting, registeredFluids, "melt_coal", new ItemStack(Item.coal), "coal", 100, "煤炭提炼富碳煤液 (与铁液炼钢)");
        addMelt(registry, catMelting, registeredFluids, "melt_sand", new ItemStack(Block.sand), "aluminum", 144, "沙子提炼铝土液 (与铜液合成铝黄铜铸模合金)");
        addMelt(registry, catMelting, registeredFluids, "melt_gravel", new ItemStack(Block.gravel), "tin", 72, "沙砾提炼锡石液 (与铜液3:1合成青铜)");

        // Twilight special melting reagents (Fiery Blood, Fiery Tears, Raw Ironwood, Armor Shard, Armor Shard Cluster)
        Item fBlood = TinkerMaterials.reflectTwilightItem("fiery_blood");
        if (fBlood != null) addMelt(registry, catMelting, registeredFluids, "tw_fiery_blood", new ItemStack(fBlood), "fiery_essence", 144, "九头蛇炽热之血 (与铁液1:1冶炼炽铁)");
        Item fTears = TinkerMaterials.reflectTwilightItem("fiery_tears");
        if (fTears != null) addMelt(registry, catMelting, registeredFluids, "tw_fiery_tears", new ItemStack(fTears), "fiery_essence", 144, "暮初恶魂炽热之泪 (与铁液1:1冶炼炽铁)");
        Item rawIw = TinkerMaterials.reflectTwilightItem("raw_ironwood");
        if (rawIw != null) addMelt(registry, catMelting, registeredFluids, "tw_raw_ironwood", new ItemStack(rawIw), "twilight_ironwood", 288, "粗铁木双倍熔炼 -> 288 mB (2锭铁木)");
        Item armShard = TinkerMaterials.reflectTwilightItem("armor_shard");
        if (armShard != null) addMelt(registry, catMelting, registeredFluids, "tw_armor_shard", new ItemStack(armShard), "twilight_knightmetal", 16, "装甲碎片熔炼 -> 16 mB (9片=1锭骑士金属)");
        Item armCluster = TinkerMaterials.reflectTwilightItem("armor_shard_cluster");
        if (armCluster != null) addMelt(registry, catMelting, registeredFluids, "tw_armor_cluster", new ItemStack(armCluster), "twilight_knightmetal", 144, "装甲碎片堆熔炼 -> 144 mB (1锭骑士金属)");

        // Every available castable metal's Ingot, Storage Block, and Dynamic Ore/Nugget
        for (TinkerMaterial m : TinkerMaterials.all()) {
            if (!m.isCastableMetal() || "seared_stone".equals(m.castFluid) || !TinkerMaterials.isAvailable(m.id)) continue;
            ItemStack rep = TinkerMaterials.getRepresentativeItem(m.id);
            if (rep != null) {
                addMelt(registry, catMelting, registeredFluids, "ingot_" + m.key, rep, m.castFluid, 144,
                        "熔化【" + m.cnName + "】 -> 144 mB");
            }
            Block sb = TinkerMaterials.getStorageBlock(m.id);
            if (sb != null && Item.itemsList[sb.blockID] != null && sb != Block.obsidian) {
                addMelt(registry, catMelting, registeredFluids, "block_" + m.key, new ItemStack(sb), m.castFluid, 1296,
                        "熔化【" + m.cnName + "块】 -> 1296 mB (9锭)");
            }
            TinkerMaterials.DynamicMetalBinding db = TinkerMaterials.getDynamicBinding(m.id);
            if (db != null) {
                if (db.oreItemId > 0 && db.oreItemId < Item.itemsList.length && Item.itemsList[db.oreItemId] != null) {
                    addMelt(registry, catMelting, registeredFluids, "dyn_ore_" + m.key,
                            new ItemStack(Item.itemsList[db.oreItemId]), m.castFluid, 288,
                            "[自动联动矿石] 双倍熔炼 -> 288 mB (2锭)");
                }
                if (db.nuggetItem != null) {
                    addMelt(registry, catMelting, registeredFluids, "dyn_nug_" + m.key,
                            new ItemStack(db.nuggetItem), m.castFluid, 16,
                            "[自动联动金属粒] 熔炼 -> 16 mB");
                }
            }
        }

        // Register 2000°C Blazing Lava fuel conversion cards in Melting category + EMI sidebar!
        if (TinkerContent.blazingLavaBucket != null) {
            registeredFluids.add("blazing_lava");
            registry.addRecipe(new TConstruct2EmiRecipe(catMelting,
                    new ResourceLocation("tconstruct", "blazing_fuel_bucket"),
                    Collections.<EmiIngredient>singletonList(EmiStack.of(new ItemStack(TinkerContent.blazingLavaBucket, 1, 3))),
                    Collections.<EmiStack>singletonList(new TinkerMoltenStack("blazing_lava", 4000)),
                    "炽焱熔岩桶 -> 4000 mB 炽焱熔岩 (2000°C，返还原空桶)",
                    "由【任意金属熔岩桶 + 烈焰棒(或2烈焰粉)】合成，解锁秘银及以上合金！"));
        }
        if (TinkerContent.blazingPyrotheum != null) {
            registry.addRecipe(new TConstruct2EmiRecipe(catMelting,
                    new ResourceLocation("tconstruct", "blazing_fuel_pyrotheum"),
                    Collections.<EmiIngredient>singletonList(EmiStack.of(new ItemStack(TinkerContent.blazingPyrotheum, 1, 0))),
                    Collections.<EmiStack>singletonList(new TinkerMoltenStack("blazing_lava", 2000)),
                    "炽焱烈焰剂 -> 2000 mB 炽焱熔岩 (2000°C)",
                    "由【烈焰棒 + 2烈焰粉】合成，可直接把炉内普通熔岩升温为炽焱熔岩！"));
        }

        // Add all discovered Molten Fluid Stacks into EMI sidebar index!
        for (String fl : registeredFluids) {
            registry.addEmiStack(new TinkerMoltenStack(fl, "blazing_lava".equals(fl) ? 4000L : 144L));
        }

        // =========================================================================
        // 2. SMELTERY ALLOYING (匠魂合金: Lv.5+ 秘银级及以上合金需 2000°C 炽焱熔岩燃料!)
        // =========================================================================
        addFluidAlloy(registry, catAlloying, "sterlingsilver",
                new TinkerMoltenStack[]{new TinkerMoltenStack("silver", 72), new TinkerMoltenStack("copper", 36),
                        new TinkerMoltenStack(TinkerMaterials.isAvailable(TinkerMaterials.NICKEL) ? "nickel" : "iron", 36)},
                new TinkerMoltenStack("sterlingsilver", 144), false, 0,
                "辉银(" + TinkerMaterials.get(TinkerMaterials.STERLINGSILVER).armorCoreDefense + "级): 银2 + 铜1 + 镍/铁1 -> 4锭 [1000°C]", "1.6x破尸妖/暗影免疫 + 100%免史莱姆酸蚀");
        addFluidAlloy(registry, catAlloying, "aetherium",
                new TinkerMoltenStack[]{new TinkerMoltenStack("mithril", 36), new TinkerMoltenStack("gold", 72), new TinkerMoltenStack("ancient_metal", 36)},
                new TinkerMoltenStack("aetherium", 108), true, 15,
                "奥利哈刚(" + TinkerMaterials.get(TinkerMaterials.AETHERIUM).armorCoreDefense + "级): 秘银1+金2+远古1->3锭 [需炽焱]", "🔥2000°C炽焱燃料 | 单件+2强化槽+破魔+降35%饥饿");
        addFluidAlloy(registry, catAlloying, "hellsteel",
                new TinkerMoltenStack[]{new TinkerMoltenStack("iron", 72), new TinkerMoltenStack("ardite", 36), new TinkerMoltenStack("obsidian", 36)},
                new TinkerMoltenStack("hellsteel", 108), true, 15,
                "熔岩钢(" + TinkerMaterials.get(TinkerMaterials.HELLSTEEL).armorCoreDefense + "级): 铁2+阿迪特1+黑曜石1->3锭 [需炽焱]", "🔥2000°C炽焱燃料 | 挖矿自动熔炼(享时运)+20%吸血");
        addFluidAlloy(registry, catAlloying, "celestial",
                new TinkerMoltenStack[]{new TinkerMoltenStack("adamantium", 36), new TinkerMoltenStack("cobalt", 36), new TinkerMoltenStack("mithril", 36)},
                new TinkerMoltenStack("celestial", 72), true, 20,
                "钴钢(" + TinkerMaterials.get(TinkerMaterials.CELESTIAL).armorCoreDefense + "级): 艾德曼1+钴1+秘银1->2锭 [需炽焱]", "🔥2000°C炽焱燃料 | 掉落跨空间防岩浆+25%穿甲真伤");
        addFluidAlloy(registry, catAlloying, "primordial",
                new TinkerMoltenStack[]{
                        new TinkerMoltenStack("manyullyn", 36),
                        new TinkerMoltenStack("adamantium", 36),
                        new TinkerMoltenStack("ancient_metal", 36)},
                new TinkerMoltenStack("primordial", 72), true, 25,
                "泰坦金(" + TinkerMaterials.get(TinkerMaterials.PRIMORDIAL).armorCoreDefense + "级屠龙前毕业): 玛玉灵1+艾德曼1+远古1->2锭",
                (TwilightHardcoreLinkage.isHardcoreTwilightLoaded() ? "🔥高难暮色联动15级(胸甲5.00/阔剑15)+首领破障15%" : "🔥需2000°C炽焱熔岩 | 胸甲4.33/阔剑13+银魔双破+免酸免火"));
        if (TwilightHardcoreLinkage.isHardcoreTwilightLoaded() && TinkerMaterials.isAvailable(TinkerMaterials.TWILIGHT_FIERY)) {
            addFluidAlloy(registry, catAlloying, "twilight_hellsteel_fiery",
                    new TinkerMoltenStack[]{new TinkerMoltenStack("iron", 72), new TinkerMoltenStack("fiery_essence", 36), new TinkerMoltenStack("obsidian", 36)},
                    new TinkerMoltenStack("hellsteel", 108), true, 15,
                    "[高难暮色联动] 熔岩钢(12.5级): 铁2 + 炽热龙血1 + 黑曜石1 -> 3锭",
                    "🔥2000°C炽焱燃料 | 九头蛇炽血/恶魂炽泪直炼熔岩钢！");
            addFluidAlloy(registry, catAlloying, "twilight_primordial_fiery",
                    new TinkerMoltenStack[]{new TinkerMoltenStack("twilight_fiery", 36), new TinkerMoltenStack("adamantium", 36), new TinkerMoltenStack("mithril", 36)},
                    new TinkerMoltenStack("primordial", 72), true, 25,
                    "[高难暮色联动] 泰坦金(15.0级): 暮色炽铁1 + 艾德曼1 + 秘银1 -> 2锭",
                    "🔥2000°C炽焱燃料 | 暮色首领路线锻造15级(胸甲5.00/阔剑15)泰坦金！");
        }
        if (TinkerMaterials.isAvailable(TinkerMaterials.TWILIGHT_FIERY)) {
            addFluidAlloy(registry, catAlloying, "twilight_fiery",
                    new TinkerMoltenStack[]{new TinkerMoltenStack("iron", 144), new TinkerMoltenStack("fiery_essence", 144)},
                    new TinkerMoltenStack("twilight_fiery", 144), false, 0,
                    "暮色炽铁(" + TinkerMaterials.get(TinkerMaterials.TWILIGHT_FIERY).armorCoreDefense + "级): 铁液144mB + 炽热龙血144mB -> 1锭", "1000°C普通熔岩即可 | 自动熔炼 + 点燃15秒 + 免火");
        }
        addFluidAlloy(registry, catAlloying, "manyullyn",
                new TinkerMoltenStack[]{new TinkerMoltenStack("cobalt", 36), new TinkerMoltenStack("ardite", 36)},
                new TinkerMoltenStack("manyullyn", 36), true, 10,
                "玛玉灵(" + TinkerMaterials.get(TinkerMaterials.MANYULLYN).armorCoreDefense + "级): 钴 1 : 阿迪特 1 -> 1锭 [需炽焱熔岩]", "🔥需2000°C炽焱熔岩燃料 | 高攻主刃合金(傲慢+冷血)");
        addFluidAlloy(registry, catAlloying, "bronze",
                new TinkerMoltenStack[]{new TinkerMoltenStack("copper", 108), new TinkerMoltenStack("tin", 36)},
                new TinkerMoltenStack("bronze", 144),
                "青铜: 铜液 3 : 锡石液(沙砾) 1 -> 青铜 4", "2级采掘实用过渡金属 (致密省耐久)");
        addFluidAlloy(registry, catAlloying, "alubrass",
                new TinkerMoltenStack[]{new TinkerMoltenStack("copper", 36), new TinkerMoltenStack("aluminum", 108)},
                new TinkerMoltenStack("alubrass", 144),
                "铝黄铜: 铜液 1 : 铝土液(沙子) 3 -> 铝黄铜 4", "浇铸永久金属铸模仅需144mB(1锭)，比金液省一半！");
        addFluidAlloy(registry, catAlloying, "steel",
                new TinkerMoltenStack[]{new TinkerMoltenStack("iron", 36), new TinkerMoltenStack("coal", 50)},
                new TinkerMoltenStack("steel", 36),
                "精钢: 铁液 36mB + 富碳煤液 50mB -> 钢 36mB", "3级采掘坚硬锋利合金");
        addFluidAlloy(registry, catAlloying, "electrum",
                new TinkerMoltenStack[]{new TinkerMoltenStack("gold", 36), new TinkerMoltenStack("silver", 36)},
                new TinkerMoltenStack("electrum", 72),
                "琥珀金: 金液 1 : 银液 1 -> 琥珀金 2", "超高采掘效率 + 银质破亡灵 + 雷击充能");
        addFluidAlloy(registry, catAlloying, "pigiron",
                new TinkerMoltenStack[]{new TinkerMoltenStack("iron", 36), new TinkerMoltenStack("blood", 20), new TinkerMoltenStack("clay", 36)},
                new TinkerMoltenStack("pigiron", 36),
                "生铁: 铁液 + 鲜血 + 液态粘土 -> 生铁", "挖掘与战斗时概率掉落培根回复饱食度");
        addFluidAlloy(registry, catAlloying, "knightslime",
                new TinkerMoltenStack[]{new TinkerMoltenStack("iron", 36), new TinkerMoltenStack("purpleslime", 62), new TinkerMoltenStack("stone", 36)},
                new TinkerMoltenStack("knightslime", 36),
                "骑士史莱姆: 铁液 + 紫史莱姆 + 焦黑熔石", "3级采掘高额外耐久合金");

        // =========================================================================
        // 3. CASTING TABLE (浇铸台: 永久金/铝黄铜铸模、一次性粘土铸模、全25种部件与金属锭浇铸!)
        // =========================================================================
        // 3a. Mold creation for all 25 tool parts + Ingot Cast
        for (int pIdx = 0; pIdx < TinkerContent.PART_KEYS.length; pIdx++) {
            if ("bow_string".equals(TinkerContent.PART_KEYS[pIdx])) continue;
            ItemStack stoneSample = new ItemStack(TinkerContent.PARTS[pIdx], 1, TinkerMaterials.FLINT);
            ItemStack metalCastOut = new ItemStack(TinkerContent.metalCast, 1, pIdx);
            ItemStack clayCastOut = new ItemStack(TinkerContent.clayCast, 1, pIdx);
            registry.addRecipe(new TConstruct2EmiRecipe(catTable,
                    new ResourceLocation("tconstruct", "make_cast_gold_" + pIdx),
                    Arrays.asList(EmiStack.of(stoneSample), new TinkerMoltenStack("gold", 288)),
                    Collections.singletonList(EmiStack.of(metalCastOut)),
                    "制作永久【" + TinkerContent.PART_CN_NAMES[pIdx] + "金属铸模】",
                    "燧石/骨/铜部件置于浇铸台，浇入288mB金液(或144mB铝黄铜)"));
            registry.addRecipe(new TConstruct2EmiRecipe(catTable,
                    new ResourceLocation("tconstruct", "make_cast_clay_" + pIdx),
                    Arrays.asList(EmiStack.of(stoneSample), new TinkerMoltenStack("clay", 288)),
                    Collections.singletonList(EmiStack.of(clayCastOut)),
                    "制作一次性【" + TinkerContent.PART_CN_NAMES[pIdx] + "粘土铸模】",
                    "燧石/骨/木部件置于浇铸台，浇入288mB粘土液(不消耗原部件)"));
        }
        ItemStack ingotCastStack = new ItemStack(TinkerContent.metalCast, 1, TinkerContent.PART_KEYS.length);
        registry.addRecipe(new TConstruct2EmiRecipe(catTable,
                new ResourceLocation("tconstruct", "make_ingot_cast"),
                Arrays.asList(EmiStack.of(new ItemStack(Item.brick)), new TinkerMoltenStack("gold", 288)),
                Collections.singletonList(EmiStack.of(ingotCastStack)),
                "制作永久【锭金属铸模】", "红砖/焦黑砖/铁锭置于浇铸台，浇入288mB金液或144mB铝黄铜"));
        registry.addRecipe(new TConstruct2EmiRecipe(catTable,
                new ResourceLocation("tconstruct", "cast_seared_brick"),
                Collections.singletonList(new TinkerMoltenStack("stone", 144)),
                Collections.singletonList(EmiStack.of(new ItemStack(TinkerContent.searedBrickItem))),
                "浇铸焦黑砖: 144 mB 焦黑熔石 -> 1 焦黑砖", "空浇铸台直接通过排液口+浇铸口浇入焦黑熔石"));

        // 3b. Cast ALL 25 parts + Ingot for EVERY available castable metal (including Twilight & Dynamic Mod Metals!)
        for (TinkerMaterial m : TinkerMaterials.all()) {
            if (!m.isCastableMetal() || "seared_stone".equals(m.castFluid) || !TinkerMaterials.isAvailable(m.id)) continue;
            ItemStack rep = TinkerMaterials.getRepresentativeItem(m.id);
            if (rep != null) {
                registry.addRecipe(new TConstruct2EmiRecipe(catTable,
                        new ResourceLocation("tconstruct", "cast_ingot_" + m.key),
                        Collections.<EmiIngredient>singletonList(new TinkerMoltenStack(m.castFluid, 144)),
                        Collections.<EmiIngredient>singletonList(EmiStack.of(ingotCastStack)),
                        Collections.singletonList(EmiStack.of(new ItemStack(rep.getItem(), 1, rep.getItemSubtype()))),
                        "锭铸模浇铸: 144 mB -> " + m.cnName + "锭",
                        "排液口外接浇铸口，下方浇铸台放置【锭金属铸模】", true));
            }
            for (int pIdx = 0; pIdx < TinkerContent.PART_KEYS.length; pIdx++) {
                String pk = TinkerContent.PART_KEYS[pIdx];
                if ("bow_string".equals(pk)) continue;
                int mbCost = TinkerContent.PART_INGOT_COSTS[pIdx] * 144;
                ItemStack castCatalyst = new ItemStack(TinkerContent.metalCast, 1, pIdx);
                ItemStack partOut = new ItemStack(TinkerContent.PARTS[pIdx], 1, m.id);
                registry.addRecipe(new TConstruct2EmiRecipe(catTable,
                        new ResourceLocation("tconstruct", "cast_part_" + m.key + "_" + pk),
                        Collections.<EmiIngredient>singletonList(new TinkerMoltenStack(m.castFluid, mbCost)),
                        Collections.<EmiIngredient>singletonList(EmiStack.of(castCatalyst)),
                        Collections.singletonList(EmiStack.of(partOut)),
                        m.cnName + TinkerContent.PART_CN_NAMES[pIdx] + " (" + mbCost + " mB)",
                        "采掘Lv." + m.miteHarvestLevel + " | 耐久" + m.headDurability + " | 攻击+" + m.attackDamage,
                        pIdx == 0));
            }
        }

        // =========================================================================
        // 4. CASTING BASIN (铸造盆: 1296 mB -> 全部原版/匠魂/暮色森林/动态模组金属块 + 熔岩木)
        // =========================================================================
        if (TinkerContent.lavawood != null) {
            registry.addRecipe(new TConstruct2EmiRecipe(catBasin,
                    new ResourceLocation("tconstruct", "basin_lavawood"),
                    Collections.<EmiIngredient>singletonList(EmiStack.of(new ItemStack(Block.planks))),
                    Collections.singletonList(EmiStack.of(new ItemStack(TinkerContent.lavawood))),
                    "铸造盆注入 250mB 熔岩燃料 + 木板 -> 熔岩木",
                    "防火建材，也可制作【烈焰木】自动熔炼工具部件"));
        }
        for (TinkerMaterial m : TinkerMaterials.all()) {
            if (!m.isCastableMetal() || !TinkerMaterials.isAvailable(m.id)) continue;
            Block sb = TinkerMaterials.getStorageBlock(m.id);
            if (sb == null || Item.itemsList[sb.blockID] == null) continue;
            registry.addRecipe(new TConstruct2EmiRecipe(catBasin,
                    new ResourceLocation("tconstruct", "basin_block_" + m.key),
                    Collections.<EmiIngredient>singletonList(new TinkerMoltenStack(m.castFluid, 1296)),
                    Collections.singletonList(EmiStack.of(new ItemStack(sb))),
                    "铸造盆浇铸: 1296 mB (9锭) -> " + m.cnName + "块",
                    "排液口+浇铸口下方放置空【焦黑铸造盆】冷却成型"));
        }

        // =========================================================================
        // 5. STENCIL TABLE & PART BUILDER (模具雕刻 + 非金属部件制造)
        // =========================================================================
        for (int pIdx = 0; pIdx < TinkerContent.PART_KEYS.length; pIdx++) {
            ItemStack pat = new ItemStack(TinkerContent.stencilPattern, 1, pIdx);
            registry.addRecipe(new TConstruct2EmiRecipe(catPartBuild,
                    new ResourceLocation("tconstruct", "stencil_" + pIdx),
                    Collections.<EmiIngredient>singletonList(EmiStack.of(new ItemStack(TinkerContent.blankPattern))),
                    Collections.singletonList(EmiStack.of(pat)),
                    "模具加工台左侧点选 -> " + TinkerContent.PART_CN_NAMES[pIdx] + "木模板",
                    "消耗1张空白模板；也可放入已有模板直接改刻"));
        }
        registry.addRecipe(new TConstruct2EmiRecipe(catPartBuild,
                new ResourceLocation("tconstruct", "part_bowstring"),
                Collections.<EmiIngredient>singletonList(EmiStack.of(new ItemStack(Item.silk, 3))),
                Collections.<EmiIngredient>singletonList(EmiStack.of(new ItemStack(TinkerContent.stencilPattern, 1, findPartIndex("bow_string")))),
                Collections.singletonList(EmiStack.of(new ItemStack(TinkerContent.PARTS[findPartIndex("bow_string")], 1, TinkerMaterials.STRING))),
                "部件制造台: 蜘蛛丝 x3 -> 弓弦", "用于组装短弓、长弓与十字弩", true));

        for (TinkerMaterial m : TinkerMaterials.all()) {
            boolean partBuildable = m.id != TinkerMaterials.STRING && TinkerMaterials.isPartBuilderAllowed(m.id);
            if (!partBuildable || !TinkerMaterials.isAvailable(m.id)) continue;
            ItemStack rep = TinkerMaterials.getRepresentativeItem(m.id);
            if (rep == null) continue;
            for (int pIdx = 0; pIdx < TinkerContent.PART_KEYS.length; pIdx++) {
                String pk = TinkerContent.PART_KEYS[pIdx];
                if ("bow_string".equals(pk) || !TinkerMaterials.canMaterialMakePart(m.id, pk)) continue;
                int count = Math.max(1, TinkerContent.PART_INGOT_COSTS[pIdx]);
                ItemStack inMat = new ItemStack(rep.getItem(), count, rep.getItemSubtype());
                ItemStack pat = new ItemStack(TinkerContent.stencilPattern, 1, pIdx);
                ItemStack outPart = new ItemStack(TinkerContent.PARTS[pIdx], 1, m.id);
                registry.addRecipe(new TConstruct2EmiRecipe(catPartBuild,
                        new ResourceLocation("tconstruct", "pb_" + m.key + "_" + pk),
                        Collections.<EmiIngredient>singletonList(EmiStack.of(inMat)),
                        Collections.<EmiIngredient>singletonList(EmiStack.of(pat)),
                        Collections.singletonList(EmiStack.of(outPart)),
                        "部件制造台: " + m.cnName + " x" + count + " -> " + m.cnName + TinkerContent.PART_CN_NAMES[pIdx],
                        "木模板不消耗；金属类材料请使用冶炼炉浇铸",
                        false));
            }
        }

        // =========================================================================
        // 6. SUN DRYING & DRYING RACK (露天晒砖[空手可撸] + 晾晒架)
        // =========================================================================
        if (TinkerContent.wetCementBrick != null && TinkerContent.driedCementBrick != null) {
            registry.addRecipe(new TConstruct2EmiRecipe(catDrying,
                    new ResourceLocation("tconstruct", "sun_dry_cement_brick"),
                    Collections.<EmiIngredient>singletonList(EmiStack.of(new ItemStack(TinkerContent.wetCementBrick))),
                    Collections.singletonList(EmiStack.of(new ItemStack(TinkerContent.driedCementBrick))),
                    "露天晒砖: 湿水泥砖坯 -> 干水泥砖坯 (烧制得焦黑砖)",
                    "放置在露天白天阳光下自动晒干，空手即可无损敲下回收！"));
        }
        addRackRecipe(registry, catDrying, "monster_jerky", new ItemStack(Item.rottenFlesh), new ItemStack(TinkerContent.monsterJerky), "晾晒架风干15秒: 腐肉 -> 怪物肉干 (无饥饿debuff)");
        addRackRecipe(registry, catDrying, "beef_jerky", new ItemStack(Item.beefRaw), new ItemStack(TinkerContent.beefJerky), "晾晒架风干15秒: 生肉 -> 高饱食度肉干");
        addRackRecipe(registry, catDrying, "dried_brick", new ItemStack(Item.clay), new ItemStack(TinkerContent.driedBrick), "晾晒架风干15秒: 粘土球 -> 干粘土砖");
        addRackRecipe(registry, catDrying, "slime_leather", new ItemStack(Item.slimeBall), new ItemStack(Item.leather), "晾晒架风干15秒: 粘液球 -> 皮革");

        // =========================================================================
        // 7. MODULAR TOOL ASSEMBLY & ALL TOOL MODIFIERS (全20种工具 + 全部强化配方)
        // =========================================================================
        for (ToolCategory cat : ToolCategory.values()) {
            ItemTinkerTool tool = TinkerContent.TOOLS.get(cat);
            if (tool == null) continue;
            List<EmiIngredient> ins = new ArrayList<>();
            int[] mats = new int[cat.requiredParts.length];
            for (int i = 0; i < cat.requiredParts.length; i++) {
                String pk = cat.requiredParts[i];
                int pIdx = findPartIndex(pk);
                int mid = "bow_string".equals(pk) ? TinkerMaterials.STRING
                        : (i == 0 ? TinkerMaterials.SILVER : (TinkerMaterials.isAvailable(TinkerMaterials.NICKEL) ? TinkerMaterials.NICKEL : TinkerMaterials.MITHRIL));
                mats[i] = mid;
                if (pIdx >= 0) ins.add(EmiStack.of(new ItemStack(TinkerContent.PARTS[pIdx], 1, mid)));
            }
            ItemStack built = ToolBuilder.buildTool(tool, cat, mats);
            registry.addRecipe(new TConstruct2EmiRecipe(catTools,
                    new ResourceLocation("tconstruct", "assemble_" + cat.key),
                    ins, Collections.singletonList(EmiStack.of(built)),
                    cat.cnName + (cat.forgeOnly ? " [需工具锻造台]" : " [工具装配台左侧图标点选]"),
                    "自由混搭任意材质部件：银破尸妖暗影 / 镍免酸蚀 / 秘银破魔"));
        }

        // Tool Modifier Showcase Recipes
        ItemTinkerTool demoPick = TinkerContent.TOOLS.get(ToolCategory.PICKAXE);
        if (demoPick != null) {
            ItemStack basePick = ToolBuilder.buildTool(demoPick, ToolCategory.PICKAXE,
                    new int[]{TinkerMaterials.MITHRIL, TinkerMaterials.WOOD, TinkerMaterials.SILVER});
            addToolModEmi(registry, catTools, basePick, "haste", new ItemStack(Block.blockRedstone), "红石/红石块：大幅提升采掘与拉弓速度");
            addToolModEmi(registry, catTools, basePick, "sharpness", new ItemStack(Block.blockNetherQuartz), "下界石英/石英块：提升近战与箭矢锋利伤害");
            addToolModEmi(registry, catTools, basePick, "luck", new ItemStack(Block.blockLapis), "青金石/青金石块：赋予采掘【时运】与战斗【抢夺】");
            addToolModEmi(registry, catTools, basePick, "diamond", new ItemStack(Item.diamond), "钻石强化：+500耐久、采掘等级提升、效率与攻击强化");
            addToolModEmi(registry, catTools, basePick, "emerald", new ItemStack(Item.emerald), "绿宝石强化：最大耐久度 +50%，采掘等级保底提升");
            addToolModEmi(registry, catTools, basePick, "reinforced", new ItemStack(TinkerContent.reinforcement), "黑曜石加固板：每级+20%免损耐久，5级达成【不毁】！");
            addToolModEmi(registry, catTools, basePick, "mending_moss", new ItemStack(TinkerContent.mendingMoss), "修补苔藓：吸收经验在背包内自动缓慢修复工具耐久");
            addToolModEmi(registry, catTools, basePick, "silktouch", new ItemStack(TinkerContent.silkyJewel), "丝绸宝石：赋予【精准采集 (Silk Touch)】");
            addToolModEmi(registry, catTools, basePick, "necrotic", new ItemStack(TinkerContent.necroticBone), "凋灵死灵骨：近战命中按等级汲取生命值");
            addToolModEmi(registry, catTools, basePick, "fiery", new ItemStack(Item.blazePowder, 4), "烈焰粉：近战与箭矢引燃目标");
            addToolModEmi(registry, catTools, basePick, "beheading", new ItemStack(Item.enderPearl), "末影珍珠+黑曜石：提升怪物头颅斩首掉率");
            addToolModEmi(registry, catTools, basePick, "web", new ItemStack(Block.web), "蜘蛛网：命中目标施加缠绕减速");
        }
    }

    private static EmiRecipeCategory makeCat(String path, String cnTitle, EmiStack icon) {
        return new EmiRecipeCategory(new ResourceLocation("tconstruct", path), icon) {
            @Override
            public Text getName() {
                return Text.literal(cnTitle);
            }
        };
    }

    private static void addMelt(EmiRegistry reg, EmiRecipeCategory cat, Set<String> fluids,
                                String idSuffix, ItemStack input, String fluid, long mb, String desc) {
        if (input == null || input.getItem() == null) return;
        fluids.add(fluid);
        TinkerMoltenStack out = new TinkerMoltenStack(fluid, mb);
        reg.addRecipe(new TConstruct2EmiRecipe(cat,
                new ResourceLocation("tconstruct", "melt_" + idSuffix),
                Collections.<EmiIngredient>singletonList(EmiStack.of(input)),
                Collections.<EmiStack>singletonList(out),
                input.getDisplayName() + " -> " + out.getFluidChineseName() + " " + mb + " mB",
                desc));
    }

    private static void addFluidAlloy(EmiRegistry reg, EmiRecipeCategory cat, String key,
                                      TinkerMoltenStack[] ins, TinkerMoltenStack out, String l1, String l2) {
        addFluidAlloy(reg, cat, key, ins, out, false, 0, l1, l2);
    }

    private static void addFluidAlloy(EmiRegistry reg, EmiRecipeCategory cat, String key,
                                      TinkerMoltenStack[] ins, TinkerMoltenStack out,
                                      boolean requiresBlazingLava, long blazingCostMb, String l1, String l2) {
        List<EmiIngredient> list = new ArrayList<>(Arrays.asList(ins));
        List<EmiIngredient> cats = requiresBlazingLava
                ? Collections.<EmiIngredient>singletonList(new TinkerMoltenStack("blazing_lava", Math.max(10L, blazingCostMb)))
                : Collections.<EmiIngredient>emptyList();
        reg.addRecipe(new TConstruct2EmiRecipe(cat,
                new ResourceLocation("tconstruct", "alloy_" + key),
                list, cats, Collections.<EmiStack>singletonList(out), l1, l2, true));
    }

    private static void addRackRecipe(EmiRegistry reg, EmiRecipeCategory cat, String key,
                                      ItemStack in, ItemStack out, String desc) {
        if (in == null || out == null || out.getItem() == null) return;
        reg.addRecipe(new TConstruct2EmiRecipe(cat,
                new ResourceLocation("tconstruct", "rack_" + key),
                Collections.<EmiIngredient>singletonList(EmiStack.of(in)),
                Collections.singletonList(EmiStack.of(out)),
                in.getDisplayName() + " -> " + out.getDisplayName(), desc));
    }

    private static void addToolModEmi(EmiRegistry reg, EmiRecipeCategory cat, ItemStack basePick,
                                      String modId, ItemStack reagent, String desc) {
        if (reagent == null || reagent.getItem() == null) return;
        ToolModifiers.ModDef def = ToolModifiers.get(modId);
        String name = def != null ? def.cnName : modId;
        ItemStack out = basePick.copy();
        ToolBuilder.getOrCreateData(out, ToolCategory.PICKAXE).getCompoundTag("Modifiers").setInteger(modId, 1);
        reg.addRecipe(new TConstruct2EmiRecipe(cat,
                new ResourceLocation("tconstruct", "toolmod_" + modId),
                Arrays.<EmiIngredient>asList(EmiStack.of(basePick), EmiStack.of(reagent)),
                Collections.<EmiIngredient>emptyList(),
                Collections.singletonList(EmiStack.of(out)),
                "工具强化【" + name + "】(工具装配台/锻造台修理模式)", desc, false));
    }

    private static int findPartIndex(String key) {
        for (int i = 0; i < TinkerContent.PART_KEYS.length; i++) {
            if (TinkerContent.PART_KEYS[i].equals(key)) return i;
        }
        return 0;
    }
}

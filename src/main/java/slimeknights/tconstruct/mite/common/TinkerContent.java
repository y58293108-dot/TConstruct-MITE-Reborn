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

import com.google.common.eventbus.Subscribe;
import net.minecraft.Block;
import net.minecraft.ChatMessageComponent;
import net.minecraft.EnumChatFormatting;
import net.minecraft.FurnaceRecipes;
import net.minecraft.Item;
import net.minecraft.ItemStack;
import net.minecraft.Material;
import net.minecraft.ServerPlayer;
import net.xiaoyu233.fml.reload.event.ItemRegistryEvent;
import net.xiaoyu233.fml.reload.event.LanguageResourceReloadEvent;
import net.xiaoyu233.fml.reload.event.PlayerLoggedInEvent;
import net.xiaoyu233.fml.reload.event.RecipeRegistryEvent;
import net.xiaoyu233.fml.reload.event.TileEntityRegisterEvent;
import net.xiaoyu233.fml.reload.utils.IdUtil;
import slimeknights.tconstruct.mite.lib.TinkerMaterial;
import slimeknights.tconstruct.mite.lib.TinkerMaterials;
import slimeknights.tconstruct.mite.lib.TwilightHardcoreLinkage;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.Map;

public final class TinkerContent {
    public static final String MOD_ID = "tconstruct";

    // All 25 Modular Tool Parts (index 24 = sharpening_kit)
    public static final String[] PART_KEYS = new String[]{
            "pick_head", "shovel_head", "axe_head", "sword_blade", "kama_head",
            "pan_head", "sign_head", "tool_rod", "binding", "wide_guard",
            "hand_guard", "cross_guard", "knife_blade", "hammer_head", "excavator_head",
            "broad_axe_head", "large_sword_blade", "scythe_head", "large_plate", "tough_tool_rod",
            "tough_binding", "bow_limb", "bow_string", "arrow_head", "sharpening_kit", "club_body"
    };
    public static final String[] PART_CN_NAMES = new String[]{
            "镐头", "铲头", "斧刃", "剑刃", "短镰头",
            "煎锅面", "路牌板", "手柄", "绑定结", "宽护手",
            "护手", "十字护手", "刀刃", "大锤头", "开掘铲头",
            "阔斧刃", "巨剑刃", "镰刀头", "大板", "坚韧手柄",
            "坚韧绑定结", "弓臂", "弓弦", "箭头", "磨制套件", "棒身"
    };
    public static final int[] PART_INGOT_COSTS = new int[]{
            2, 2, 2, 2, 2,
            3, 3, 1, 1, 1,
            1, 1, 1, 8, 8,
            8, 8, 8, 8, 3,
            3, 3, 1, 2, 2, 3
    };

    // Blocks
    public static BlockTinkerTable stencilTable;
    public static BlockTinkerTable partBuilder;
    public static BlockTinkerTable toolStation;
    public static BlockTinkerTable toolForge;

    public static BlockSmelteryController smelteryController;
    public static BlockSmelteryPart searedTank;
    public static BlockSmelteryPart smelteryDrain;
    public static BlockSmelteryPart searedFaucet;
    public static BlockSmelteryPart castingTable;
    public static BlockSmelteryPart castingBasin;

    public static BlockTinkerSimple oreCobalt;
    public static BlockTinkerSimple oreArdite;
    public static BlockTinkerSimple groutBlock;
    public static BlockTinkerSimple searedBricksBlock;
    public static BlockTinkerSimple searedGlassBlock;
    public static BlockTinkerSimple clearGlassBlock;
    public static BlockTinkerSimple lavawood;
    public static BlockTinkerSimple consecratedSoil;
    public static BlockTinkerSimple slimyMudGreen;
    public static BlockTinkerSimple slimyMudBlue;
    public static BlockTinkerSimple slimyMudMagma;
    public static BlockTinkerSimple.BlockStoneTorch stoneTorch;
    public static BlockTinkerSimple punjiSticks;
    public static BlockDryingRack dryingRack;
    public static BlockCementBrick.Wet wetCementBrick;
    public static BlockCementBrick.Dried driedCementBrick;
    public static BlockBlazingLava blazingLavaBlock;

    public static final String[] ALLOY_KEYS = new String[]{
            "cobalt", "ardite", "manyullyn", "knightslime", "pigiron",
            "alubrass", "bronze", "steel", "electrum",
            "sterlingsilver", "aetherium", "hellsteel", "celestial", "primordial"
    };
    public static final Map<String, Block> ALLOY_BLOCKS = new LinkedHashMap<>();
    public static final Map<String, Item> ALLOY_INGOTS = new LinkedHashMap<>();
    public static final Map<String, Item> ALLOY_NUGGETS = new LinkedHashMap<>();

    // Items: Molds, Parts, 20 Tools, Modifier Materials, Gadgets, Book
    public static ItemTinkerMold blankPattern;
    public static ItemTinkerMold stencilPattern;
    public static ItemTinkerMold clayCast;
    public static ItemTinkerMold metalCast;

    public static final ItemTinkerPart[] PARTS = new ItemTinkerPart[PART_KEYS.length];
    public static ItemTinkerPart sharpeningKit;
    public static final Map<ToolCategory, ItemTinkerTool> TOOLS = new EnumMap<>(ToolCategory.class);

    public static ItemTinkerMat tinkerBook;
    public static ItemTinkerMat searedBrickItem;
    public static ItemTinkerMat driedBrick;
    public static ItemTinkerMat slimeCrystalGreen;
    public static ItemTinkerMat slimeCrystalBlue;
    public static ItemTinkerMat slimeCrystalMagma;
    public static ItemTinkerMat reinforcement;
    public static ItemTinkerMat silkyCloth;
    public static ItemTinkerMat silkyJewel;
    public static ItemTinkerMat necroticBone;
    public static ItemTinkerMat mossBall;
    public static ItemTinkerMat mendingMoss;
    public static ItemTinkerMat expanderW;
    public static ItemTinkerMat expanderH;
    public static ItemTinkerMat monsterJerky;
    public static ItemTinkerMat beefJerky;
    public static ItemBlazingLavaBucket blazingLavaBucket;
    public static ItemTinkerMat blazingPyrotheum;

    public static ItemTinkerGadget slimeSling;
    public static ItemTinkerGadget.ItemSlimeBoots slimeBoots;
    public static ItemTinkerGadget eflnBomb;
    public static ItemTinkerGadget glowBall;

    public static synchronized void ensureBlocksInitialized() {
        if (stencilTable != null) return;

        stencilTable = new BlockTinkerTable(IdUtil.getNextBlockID(), BlockTinkerTable.TYPE_STENCIL, "stencil_table", "tconstruct:stenciltable_top");
        partBuilder = new BlockTinkerTable(IdUtil.getNextBlockID(), BlockTinkerTable.TYPE_PART_BUILDER, "part_builder", "tconstruct:partbuilder_top");
        toolStation = new BlockTinkerTable(IdUtil.getNextBlockID(), BlockTinkerTable.TYPE_TOOL_STATION, "tool_station", "tconstruct:toolstation_top");
        toolForge = new BlockTinkerTable(IdUtil.getNextBlockID(), BlockTinkerTable.TYPE_TOOL_FORGE, "tool_forge", "tconstruct:toolforge_top");

        smelteryController = new BlockSmelteryController(IdUtil.getNextBlockID());
        searedTank = new BlockSmelteryPart(IdUtil.getNextBlockID(), BlockSmelteryPart.PART_SEARED_TANK, "seared_tank");
        smelteryDrain = new BlockSmelteryPart(IdUtil.getNextBlockID(), BlockSmelteryPart.PART_DRAIN, "smeltery_drain");
        searedFaucet = new BlockSmelteryPart(IdUtil.getNextBlockID(), BlockSmelteryPart.PART_FAUCET, "seared_faucet");
        castingTable = new BlockSmelteryPart(IdUtil.getNextBlockID(), BlockSmelteryPart.PART_CASTING_TABLE, "casting_table");
        castingBasin = new BlockSmelteryPart(IdUtil.getNextBlockID(), BlockSmelteryPart.PART_CASTING_BASIN, "casting_basin");

        oreCobalt = new BlockTinkerSimple(IdUtil.getNextBlockID(), Material.stone, "ore_cobalt", "tconstruct:ore_cobalt", 6.0f, 15.0f, 4, false, false, 0xFFFFFF);
        oreArdite = new BlockTinkerSimple(IdUtil.getNextBlockID(), Material.stone, "ore_ardite", "tconstruct:ore_ardite", 6.0f, 15.0f, 4, false, false, 0xFFFFFF);
        groutBlock = new BlockTinkerSimple(IdUtil.getNextBlockID(), Material.sand, "grout", "tconstruct:grout", 1.2f, 3.0f, 0, false, false, 0xFFFFFF);
        searedBricksBlock = new BlockTinkerSimple(IdUtil.getNextBlockID(), Material.stone, "seared_bricks", "tconstruct:smeltery/seared_brick", 3.0f, 12.0f, 1, false, false, 0xFFFFFF);
        searedGlassBlock = new BlockTinkerSimple(IdUtil.getNextBlockID(), Material.glass, "seared_glass", "tconstruct:connected/seared_glass/normal", 2.0f, 8.0f, 0, true, false, 0xFFFFFF);
        clearGlassBlock = new BlockTinkerSimple(IdUtil.getNextBlockID(), Material.glass, "clear_glass", "tconstruct:connected/clear_glass/normal", 0.5f, 2.0f, 0, true, false, 0xFFFFFF);
        lavawood = new BlockTinkerSimple(IdUtil.getNextBlockID(), Material.wood, "lavawood", "tconstruct:lavawood", 2.5f, 8.0f, 0, false, false, 0xFFFFFF);
        consecratedSoil = new BlockTinkerSimple(IdUtil.getNextBlockID(), Material.dirt, "consecrated_soil", "tconstruct:consecrated_soil", 1.0f, 3.0f, 0, false, false, 0xFFFFFF);
        slimyMudGreen = new BlockTinkerSimple(IdUtil.getNextBlockID(), Material.dirt, "slimy_mud_green", "tconstruct:slimy_mud_green", 1.0f, 2.0f, 0, false, false, 0xFFFFFF);
        slimyMudBlue = new BlockTinkerSimple(IdUtil.getNextBlockID(), Material.dirt, "slimy_mud_blue", "tconstruct:slimy_mud_blue", 1.0f, 2.0f, 0, false, false, 0xFFFFFF);
        slimyMudMagma = new BlockTinkerSimple(IdUtil.getNextBlockID(), Material.dirt, "slimy_mud_magma", "tconstruct:slimy_mud_magma", 1.0f, 2.0f, 0, false, false, 0xFFFFFF);
        stoneTorch = new BlockTinkerSimple.BlockStoneTorch(IdUtil.getNextBlockID());
        punjiSticks = new BlockTinkerSimple(IdUtil.getNextBlockID(), Material.plants, "punji", "tconstruct:punji", 0.6f, 1.0f, 0, false, true, 0xFFFFFF);
        dryingRack = new BlockDryingRack(IdUtil.getNextBlockID());
        wetCementBrick = new BlockCementBrick.Wet(IdUtil.getNextBlockID());
        driedCementBrick = new BlockCementBrick.Dried(IdUtil.getNextBlockID());
        blazingLavaBlock = new BlockBlazingLava(IdUtil.getNextBlockID());

        ALLOY_BLOCKS.clear();
        for (String ak : ALLOY_KEYS) {
            TinkerMaterial tm = TinkerMaterials.byKey(ak);
            int hl = tm != null ? Math.min(4, tm.miteHarvestLevel) : 2;
            BlockTinkerSimple blk = new BlockTinkerSimple(IdUtil.getNextBlockID(), Material.iron,
                    "block_" + ak, "tconstruct:alloys/block_" + ak, 5.0f, 15.0f, hl, false, false, 0xFFFFFF);
            ALLOY_BLOCKS.put(ak, blk);
        }
    }

    private static void regItemBlock(ItemRegistryEvent event, Block block) {
        event.registerItemBlock(MOD_ID, block);
        Item ib = Item.itemsList[block.blockID];
        if (ib != null) {
            ib.setCraftingDifficultyAsComponent(1.0f);
        }
    }

    @Subscribe
    public void onTileEntityRegister(TileEntityRegisterEvent event) {
        event.register(TileTinkerTable.class, "tconstruct:table");
        event.register(TileSmeltery.class, "tconstruct:smeltery");
        event.register(BlockDryingRack.TileDryingRack.class, "tconstruct:drying_rack");
        event.register(TileSmelteryPart.class, "tconstruct:smeltery_part");
        event.register(BlockCementBrick.TileWetCementBrick.class, "tconstruct:wet_cement_brick");
    }

    @Subscribe
    public void onItemRegister(ItemRegistryEvent event) {
        // In FishModLoader 3.4.x, ItemRegistryEvent fires FIRST inside CraftingManager.<init>!
        // Register all 38 placeable blocks via 2-arg registerItemBlock(MOD_ID, block) here so
        // every block has a valid ItemBlock and single-locked WriteLockField namespace without overwriting custom textures.
        ensureBlocksInitialized();
        regItemBlock(event, stencilTable);
        regItemBlock(event, partBuilder);
        regItemBlock(event, toolStation);
        regItemBlock(event, toolForge);

        regItemBlock(event, smelteryController);
        regItemBlock(event, searedTank);
        regItemBlock(event, smelteryDrain);
        regItemBlock(event, searedFaucet);
        regItemBlock(event, castingTable);
        regItemBlock(event, castingBasin);

        regItemBlock(event, oreCobalt);
        regItemBlock(event, oreArdite);
        regItemBlock(event, groutBlock);
        regItemBlock(event, searedBricksBlock);
        regItemBlock(event, searedGlassBlock);
        regItemBlock(event, clearGlassBlock);
        regItemBlock(event, lavawood);
        regItemBlock(event, consecratedSoil);
        regItemBlock(event, slimyMudGreen);
        regItemBlock(event, slimyMudBlue);
        regItemBlock(event, slimyMudMagma);
        regItemBlock(event, stoneTorch);
        regItemBlock(event, punjiSticks);
        regItemBlock(event, dryingRack);
        regItemBlock(event, wetCementBrick);
        regItemBlock(event, driedCementBrick);
        regItemBlock(event, blazingLavaBlock);

        for (Block blk : ALLOY_BLOCKS.values()) {
            regItemBlock(event, blk);
        }

        // Register all Items via 2-arg event.register(MOD_ID, item) to preserve exact subfolder texture paths!
        tinkerBook = new ItemTinkerMat(IdUtil.getNextItemID(), "book", "tconstruct:book",
                "材料与你 (匠魂2宝典)", "SlimeKnights 原版匠魂2 & MITE特殊装配图鉴", true, 0);
        event.register(MOD_ID, tinkerBook);

        blankPattern = new ItemTinkerMold(IdUtil.getNextItemID(), ItemTinkerMold.KIND_BLANK, "blank_pattern", 1);
        stencilPattern = new ItemTinkerMold(IdUtil.getNextItemID(), ItemTinkerMold.KIND_PATTERN, "pattern", PART_KEYS.length);
        clayCast = new ItemTinkerMold(IdUtil.getNextItemID(), ItemTinkerMold.KIND_CLAY_CAST, "clay_cast", PART_KEYS.length + 1);
        metalCast = new ItemTinkerMold(IdUtil.getNextItemID(), ItemTinkerMold.KIND_METAL_CAST, "cast", PART_KEYS.length + 1);

        event.register(MOD_ID, blankPattern);
        event.register(MOD_ID, stencilPattern);
        event.register(MOD_ID, clayCast);
        event.register(MOD_ID, metalCast);

        // Register all 25 Modular Parts
        for (int i = 0; i < PART_KEYS.length; i++) {
            ItemTinkerPart part = new ItemTinkerPart(IdUtil.getNextItemID(), i, PART_KEYS[i], PART_INGOT_COSTS[i]);
            PARTS[i] = part;
            if ("sharpening_kit".equals(PART_KEYS[i])) sharpeningKit = part;
            event.register(MOD_ID, part);
        }

        // Register all 20 Modular Tools & Weapons
        TOOLS.clear();
        for (ToolCategory cat : ToolCategory.values()) {
            ItemTinkerTool tool = new ItemTinkerTool(IdUtil.getNextItemID(), cat);
            TOOLS.put(cat, tool);
            event.register(MOD_ID, tool);
        }

        // Register all 14 TiC2 + Custom MITE Alloy Ingots & Nuggets
        ALLOY_INGOTS.clear();
        ALLOY_NUGGETS.clear();
        for (String ak : ALLOY_KEYS) {
            TinkerMaterial tm = TinkerMaterials.byKey(ak);
            String cn = tm != null ? tm.cnName : ak;
            boolean custom = tm != null && "alloy".equals(tm.sourceMod);
            String tip = custom ? "MITE冶炼炉原创特殊合金：可用于铸造全部20种匠魂工具部件与护甲部件！" : "匠魂冶炼炉金属材料";
            ItemTinkerMat ingot = new ItemTinkerMat(IdUtil.getNextItemID(), "ingot_" + ak, "tconstruct:alloys/ingot_" + ak, cn + "锭", tip, false, 0);
            ItemTinkerMat nugget = new ItemTinkerMat(IdUtil.getNextItemID(), "nugget_" + ak, "tconstruct:alloys/nugget_" + ak, cn + "粒", tip, false, 0);
            ALLOY_INGOTS.put(ak, ingot);
            ALLOY_NUGGETS.put(ak, nugget);
            event.register(MOD_ID, ingot);
            event.register(MOD_ID, nugget);
        }

        // Modifier & Smeltery Materials
        searedBrickItem = new ItemTinkerMat(IdUtil.getNextItemID(), "seared_brick", "tconstruct:materials/seared_brick", "焦黑砖", "由水泥烧制，用于建造冶炼炉控制器与组件", false, 0);
        driedBrick = new ItemTinkerMat(IdUtil.getNextItemID(), "dried_brick", "tconstruct:materials/dried_brick", "风干砖", "粘土在晾晒架风干制成", false, 0);
        slimeCrystalGreen = new ItemTinkerMat(IdUtil.getNextItemID(), "slimecrystal_green", "tconstruct:materials/slimecrystal_green", "绿色史莱姆水晶", "用于制造史莱姆部件或【特性刻印】", false, 0);
        slimeCrystalBlue = new ItemTinkerMat(IdUtil.getNextItemID(), "slimecrystal_blue", "tconstruct:materials/slimecrystal_blue", "蓝色史莱姆水晶", "用于制造蓝史莱姆部件或【特性刻印】", false, 0);
        slimeCrystalMagma = new ItemTinkerMat(IdUtil.getNextItemID(), "slimecrystal_magma", "tconstruct:materials/slimecrystal_magma", "岩浆史莱姆水晶", "用于制造岩浆史莱姆部件或【特性刻印】", false, 0);
        reinforcement = new ItemTinkerMat(IdUtil.getNextItemID(), "reinforcement", "tconstruct:materials/reinforcement", "黑曜石加固板", "工具强化：每级+20%免损耐久，5级达成【不毁】！", false, 0);
        silkyCloth = new ItemTinkerMat(IdUtil.getNextItemID(), "silky_cloth", "tconstruct:materials/silky_cloth", "丝绸布", "金锭与丝线织成，用于合成丝绸宝石", false, 0);
        silkyJewel = new ItemTinkerMat(IdUtil.getNextItemID(), "silky_jewel", "tconstruct:materials/silky_jewel", "丝绸宝石", "工具强化：赋予【精准采集】", false, 0);
        necroticBone = new ItemTinkerMat(IdUtil.getNextItemID(), "necrotic_bone", "tconstruct:materials/necrotic_bone", "凋灵枯萎骨", "工具强化：赋予【死灵吸血】", false, 0);
        mossBall = new ItemTinkerMat(IdUtil.getNextItemID(), "moss", "tconstruct:materials/moss", "苔藓球", "在书架旁点击或合成转化为修补苔藓", false, 0);
        mendingMoss = new ItemTinkerMat(IdUtil.getNextItemID(), "mending_moss", "tconstruct:materials/mending_moss", "修补苔藓", "工具强化：吸收经验自动修复耐久", false, 0);
        expanderW = new ItemTinkerMat(IdUtil.getNextItemID(), "expander_w", "tconstruct:materials/expander_w", "水平范围拓展器", "工具强化：扩大锤/开掘铲水平采掘宽度", false, 0);
        expanderH = new ItemTinkerMat(IdUtil.getNextItemID(), "expander_h", "tconstruct:materials/expander_h", "垂直范围拓展器", "工具强化：扩大锤/开掘铲垂直采掘高度", false, 0);
        monsterJerky = new ItemTinkerMat(IdUtil.getNextItemID(), "jerky_monster", "tconstruct:food/jerky_monster", "怪物肉干", "腐肉在晾晒架风干脱毒制成，安全充饥无饥饿DEBUFF", false, 4);
        beefJerky = new ItemTinkerMat(IdUtil.getNextItemID(), "jerky_beef", "tconstruct:food/jerky_beef", "风干优质肉干", "生肉在晾晒架风干制成，耐储存高营养", false, 8);

        event.register(MOD_ID, searedBrickItem);
        event.register(MOD_ID, driedBrick);
        event.register(MOD_ID, slimeCrystalGreen);
        event.register(MOD_ID, slimeCrystalBlue);
        event.register(MOD_ID, slimeCrystalMagma);
        event.register(MOD_ID, reinforcement);
        event.register(MOD_ID, silkyCloth);
        event.register(MOD_ID, silkyJewel);
        event.register(MOD_ID, necroticBone);
        event.register(MOD_ID, mossBall);
        event.register(MOD_ID, mendingMoss);
        event.register(MOD_ID, expanderW);
        event.register(MOD_ID, expanderH);
        event.register(MOD_ID, monsterJerky);
        event.register(MOD_ID, beefJerky);
        blazingLavaBucket = new ItemBlazingLavaBucket(IdUtil.getNextItemID());
        blazingPyrotheum = new ItemTinkerMat(IdUtil.getNextItemID(), "blazing_pyrotheum", "tconstruct:materials/blazing_pyrotheum",
                "炽焱烈焰剂", "2000°C高温助燃剂：投入燃料槽或右键熔岩储罐可转出2000mB炽焱熔岩，解锁秘银及以上合金", false, 0);
        event.register(MOD_ID, blazingLavaBucket);
        event.register(MOD_ID, blazingPyrotheum);

        // Gadgets
        slimeSling = new ItemTinkerGadget(IdUtil.getNextItemID(), ItemTinkerGadget.GADGET_SLIMESLING, "slimesling", "tconstruct:gadgets/slimesling");
        slimeBoots = new ItemTinkerGadget.ItemSlimeBoots(IdUtil.getNextItemID());
        slimeBoots.setCraftingDifficultyAsComponent(1.0f);
        eflnBomb = new ItemTinkerGadget(IdUtil.getNextItemID(), ItemTinkerGadget.GADGET_EFLN, "efln", "tconstruct:gadgets/efln");
        glowBall = new ItemTinkerGadget(IdUtil.getNextItemID(), ItemTinkerGadget.GADGET_GLOWBALL, "glowball", "tconstruct:gadgets/glowball");

        event.register(MOD_ID, slimeSling);
        event.register(MOD_ID, slimeBoots);
        event.register(MOD_ID, eflnBomb);
        event.register(MOD_ID, glowBall);
        syncLanguageNowToStringTranslate();
    }

    private static void ensureIngredientDifficulty(Object... inputs) {
        if (inputs == null) return;
        for (Object o : inputs) {
            Item it = null;
            ItemStack st = null;
            if (o instanceof Item) {
                it = (Item) o;
                st = new ItemStack(it, 1, 0);
            } else if (o instanceof Block) {
                it = Item.itemsList[((Block) o).blockID];
                if (it != null) st = new ItemStack(it, 1, 0);
            } else if (o instanceof ItemStack) {
                st = (ItemStack) o;
                it = st.getItem();
            }
            if (it != null && st != null && st.getCraftingDifficultyAsComponent() < 0.0f
                    && it.getLowestCraftingDifficultyToProduce() == Float.MAX_VALUE) {
                it.setCraftingDifficultyAsComponent(25.0f);
            }
        }
    }

    private static void addShaped(RecipeRegistryEvent event, ItemStack out, boolean includeDiff, Object... inputs) {
        ensureIngredientDifficulty(inputs);
        event.registerShapedRecipe(out, includeDiff, inputs);
    }

    private static void addShapeless(RecipeRegistryEvent event, ItemStack out, boolean includeDiff, Object... inputs) {
        ensureIngredientDifficulty(inputs);
        event.registerShapelessRecipe(out, includeDiff, inputs);
    }

    @Subscribe
    public void onRecipeRegister(RecipeRegistryEvent event) {
        // 1. Blank Pattern & Book
        addShaped(event, new ItemStack(blankPattern, 4), true, "PS", "SP", 'P', Block.planks, 'S', Item.stick);
        addShapeless(event, new ItemStack(tinkerBook, 1), true, Item.book, blankPattern);

        // 2. Grout, Seared Bricks & Smeltery Blocks (registered before Tool Forge so component difficulties are known)
        addShapeless(event, new ItemStack(groutBlock, 2), true, Item.clay, Block.sand, Block.gravel);
        addShaped(event, new ItemStack(groutBlock, 8), true, "CSC", "SGS", "CSC",
                'C', Item.clay, 'S', Block.sand, 'G', Block.gravel);
        // Sun-Dried Seared Brick workflow (Sand+Gravel+Clay -> 2 Wet Cement Bricks -> Sunlight -> Dried Cement Brick [bare-hand harvestable!] -> Furnace -> Seared Brick)
        addShapeless(event, new ItemStack(wetCementBrick, 2), true, Item.clay, Block.sand, Block.gravel);
        addShapeless(event, new ItemStack(wetCementBrick, 1), false, groutBlock);
        FurnaceRecipes.smelting().addSmelting(driedCementBrick.blockID, new ItemStack(searedBrickItem, 1));
        FurnaceRecipes.smelting().addSmelting(groutBlock.blockID, new ItemStack(searedBrickItem, 1));
        FurnaceRecipes.smelting().addSmelting(Block.glass.blockID, new ItemStack(clearGlassBlock, 1));
        FurnaceRecipes.smelting().addSmelting(slimyMudGreen.blockID, new ItemStack(slimeCrystalGreen, 1));
        FurnaceRecipes.smelting().addSmelting(slimyMudBlue.blockID, new ItemStack(slimeCrystalBlue, 1));
        FurnaceRecipes.smelting().addSmelting(slimyMudMagma.blockID, new ItemStack(slimeCrystalMagma, 1));

        addShaped(event, new ItemStack(searedBricksBlock, 1), true, "BB", "BB", 'B', searedBrickItem);
        addShaped(event, new ItemStack(smelteryController, 1), true, "BBB", "B B", "BBB", 'B', searedBrickItem);
        addShaped(event, new ItemStack(searedTank, 1), true, "BBB", "BGB", "BBB", 'B', searedBrickItem, 'G', Block.glass);
        addShaped(event, new ItemStack(searedGlassBlock, 1), true, " B ", "BGB", " B ", 'B', searedBrickItem, 'G', Block.glass);
        addShaped(event, new ItemStack(smelteryDrain, 1), true, "B B", "B B", "B B", 'B', searedBrickItem);
        addShaped(event, new ItemStack(searedFaucet, 1), true, "B B", " B ", 'B', searedBrickItem);
        addShaped(event, new ItemStack(castingTable, 1), true, "BBB", "B B", "B B", 'B', searedBrickItem);
        addShaped(event, new ItemStack(castingBasin, 1), true, "B B", "B B", "BBB", 'B', searedBrickItem);

        // 3. Alloy Block <-> Ingot <-> Nugget conversions (false on dismantling recipes per MITE RecipesIngots convention)
        for (String ak : ALLOY_KEYS) {
            Block blk = ALLOY_BLOCKS.get(ak);
            Item ing = ALLOY_INGOTS.get(ak);
            Item nug = ALLOY_NUGGETS.get(ak);
            addShaped(event, new ItemStack(ing, 1), true, "NNN", "NNN", "NNN", 'N', nug);
            addShapeless(event, new ItemStack(nug, 9), false, ing);
            addShaped(event, new ItemStack(blk, 1), true, "III", "III", "III", 'I', ing);
            addShapeless(event, new ItemStack(ing, 9), false, blk);
        }

        // 4. Worktables & Tool Forge (supports Iron, Silver, Mithril, Adamantium, Ancient Metal, or any TiC2 Alloy Block!)
        addShaped(event, new ItemStack(stencilTable, 1), true, "P", "W", 'P', blankPattern, 'W', Block.planks);
        addShaped(event, new ItemStack(partBuilder, 1), true, "P", "L", 'P', blankPattern, 'L', Block.wood);
        addShaped(event, new ItemStack(toolStation, 1), true, "P", "C", 'P', blankPattern, 'C', Block.workbench);
        Block[] forgeBlocks = new Block[]{Block.blockIron, Block.blockSilver, Block.blockMithril, Block.blockAdamantium, Block.blockAncientMetal};
        for (Block fb : forgeBlocks) {
            addShaped(event, new ItemStack(toolForge, 1), true, "BBB", "MTM", "M M",
                    'B', searedBricksBlock, 'T', toolStation, 'M', fb);
        }
        for (Block ab : ALLOY_BLOCKS.values()) {
            addShaped(event, new ItemStack(toolForge, 1), true, "BBB", "MTM", "M M",
                    'B', searedBricksBlock, 'T', toolStation, 'M', ab);
        }

        // 5. Clay Casts: Any Stencil Pattern + Clay Ball -> Single-Use Clay Cast (plus Clay + Ingot -> Ingot Clay Cast)
        for (int i = 0; i < PART_KEYS.length; i++) {
            addShapeless(event, new ItemStack(clayCast, 1, i), true,
                    new ItemStack(stencilPattern, 1, i), Item.clay);
        }
        addShapeless(event, new ItemStack(clayCast, 1, PART_KEYS.length), true, Item.ingotIron, Item.clay);

        // 6. Modifiers, Slime Muds & Gadgets
        addShapeless(event, new ItemStack(slimyMudGreen, 1), true, Item.slimeBall, Item.slimeBall, Block.sand, Block.dirt);
        addShapeless(event, new ItemStack(slimyMudBlue, 1), true, Item.slimeBall, new ItemStack(Item.dyePowder, 1, 4), Block.sand, Block.dirt);
        addShapeless(event, new ItemStack(slimyMudMagma, 1), true, Item.magmaCream, Item.blazePowder, Block.sand, Block.netherrack);
        addShapeless(event, new ItemStack(consecratedSoil, 2), true, Block.dirt, Item.bone, Item.rottenFlesh);

        addShaped(event, new ItemStack(reinforcement, 1), true, "OOO", "OGO", "OOO", 'O', Block.obsidian, 'G', Item.ingotGold);
        addShaped(event, new ItemStack(silkyCloth, 1), true, "SSS", "SIS", "SSS", 'S', Item.silk, 'I', Item.ingotGold);
        addShaped(event, new ItemStack(silkyJewel, 1), true, " C ", "CEC", " C ", 'C', silkyCloth, 'E', Item.emerald);
        addShapeless(event, new ItemStack(necroticBone, 1), true, Item.bone, Item.coal, Item.rottenFlesh, Item.spiderEye);
        addShaped(event, new ItemStack(mossBall, 1), true, "VVV", "VVV", "VVV", 'V', Block.vine);
        addShapeless(event, new ItemStack(mendingMoss, 1), true, mossBall, Item.expBottle);
        addShapeless(event, new ItemStack(mendingMoss, 1), true, mossBall, Block.bookShelf);
        addShaped(event, new ItemStack(expanderW, 1), true, " P ", "GCG", " P ", 'P', Block.pistonBase, 'G', Item.ingotGold, 'C', slimeCrystalBlue);
        addShaped(event, new ItemStack(expanderH, 1), true, " G ", "PCP", " G ", 'P', Block.pistonBase, 'G', Item.ingotGold, 'C', slimeCrystalMagma);

        addShaped(event, new ItemStack(dryingRack, 1), true, "SSS", 'S', Block.woodSingleSlab);
        addShaped(event, new ItemStack(stoneTorch, 4), true, "C", "S", 'C', Item.coal, 'S', Block.cobblestone);
        addShaped(event, new ItemStack(punjiSticks, 3), true, "R R", " R ", "R R", 'R', Item.reed);
        addShaped(event, new ItemStack(slimeSling, 1), true, "ISI", "B B", " B ", 'I', Item.silk, 'S', Item.slimeBall, 'B', slimeCrystalGreen);
        addShaped(event, new ItemStack(slimeBoots, 1), true, "S S", "C C", 'S', Item.slimeBall, 'C', slimeCrystalGreen);
        addShapeless(event, new ItemStack(eflnBomb, 2), true, Item.flint, Item.gunpowder);
        addShaped(event, new ItemStack(glowBall, 8), true, "SSS", "SGS", "SSS", 'S', Item.snowball, 'G', Item.glowstone);

        // 7. v1.5.0 Upgraded Superheated Blazing Lava (2000°C) for Mithril-Tier (Lv.5+) & Above Alloys!
        //    Preserves all 7 MITE Metal Buckets 1:1 (Copper, Silver, Gold, Iron, Ancient Metal, Mithril, Adamantium)!
        for (int sub = 0; sub < ItemBlazingLavaBucket.VESSEL_KEYS.length; sub++) {
            Item miteLavaB = ItemBlazingLavaBucket.getMiteLavaBucket(sub);
            if (miteLavaB == null) continue;
            ensureIngredientDifficulty(miteLavaB, Item.blazeRod, Item.blazePowder, Item.magmaCream);
            ItemStack outBlazingBucket = new ItemStack(blazingLavaBucket, 1, sub);
            // Recipe A (2x2 inventory craftable!): 1x MITE Metal Lava Bucket + 1x Blaze Rod -> 1x Matching Blazing Lava Bucket (4000 mB, 2000°C)
            event.registerShapelessRecipe(outBlazingBucket, true, miteLavaB, Item.blazeRod).difficulty(25.0f);
            // Recipe B: 1x MITE Metal Lava Bucket + 2x Blaze Powder -> 1x Matching Blazing Lava Bucket (4000 mB, 2000°C)
            event.registerShapelessRecipe(outBlazingBucket.copy(), false, miteLavaB, Item.blazePowder, Item.blazePowder).difficulty(25.0f);
            // Recipe C: 1x MITE Metal Lava Bucket + 1x Blaze Powder + 1x Magma Cream -> 1x Matching Blazing Lava Bucket (4000 mB, 2000°C)
            event.registerShapelessRecipe(outBlazingBucket.copy(), false, miteLavaB, Item.blazePowder, Item.magmaCream).difficulty(25.0f);
        }
        // Stackable Blazing Pyrotheum (2000 mB of 2000°C Blazing Lava / upgrades ordinary lava already inside the Smeltery tank!)
        ensureIngredientDifficulty(Item.blazeRod, Item.blazePowder, Item.magmaCream);
        event.registerShapelessRecipe(new ItemStack(blazingPyrotheum, 2), true,
                Item.blazeRod, Item.blazePowder, Item.blazePowder).difficulty(25.0f);
        event.registerShapelessRecipe(new ItemStack(blazingPyrotheum, 2), false,
                Item.blazePowder, Item.blazePowder, Item.blazePowder, Item.magmaCream).difficulty(25.0f);
        // Special Twilight Forest Fuel Linkage: Hydra Fiery Blood / Ur-Ghast Fiery Tears / Carminite can also craft 2000°C Blazing Lava!
        Item twBlood = TinkerMaterials.reflectTwilightItem("fiery_blood");
        Item twTears = TinkerMaterials.reflectTwilightItem("fiery_tears");
        Item twCarminite = TinkerMaterials.reflectTwilightItem("carminite");
        for (Item fieryReagent : new Item[]{twBlood, twTears}) {
            if (fieryReagent == null) continue;
            ensureIngredientDifficulty(fieryReagent, Item.blazePowder);
            for (int sub = 0; sub < ItemBlazingLavaBucket.VESSEL_KEYS.length; sub++) {
                Item miteLavaB = ItemBlazingLavaBucket.getMiteLavaBucket(sub);
                if (miteLavaB != null) {
                    ensureIngredientDifficulty(miteLavaB);
                    event.registerShapelessRecipe(new ItemStack(blazingLavaBucket, 1, sub), false,
                            miteLavaB, fieryReagent).difficulty(25.0f);
                }
            }
            event.registerShapelessRecipe(new ItemStack(blazingPyrotheum, 2), false,
                    fieryReagent, Item.blazePowder).difficulty(25.0f);
        }
        if (twCarminite != null) {
            ensureIngredientDifficulty(twCarminite, Item.blazePowder);
            event.registerShapelessRecipe(new ItemStack(blazingPyrotheum, 2), false,
                    twCarminite, twCarminite, Item.blazePowder).difficulty(25.0f);
        }
    }

    @Subscribe
    @SuppressWarnings({"unchecked", "rawtypes"})
    public void onLanguageReload(LanguageResourceReloadEvent event) {
        // NOTE: In FishModLoader 3.4.2, event.getLanguageKey() is "lang/zh_CN.lang" (NOT "zh_CN")!
        String rawKey = event.getLanguageKey();
        String lang = (rawKey != null && rawKey.toLowerCase().contains("zh")) ? "zh_CN" : "en_US";
        String path = "/assets/tconstruct/lang/" + lang + ".lang";
        Map<String, String> map = event.getTranslation();
        loadLangStreamIntoMap(path, map);
        // Also synchronize directly into StringTranslate so StatCollector.translateToLocal (used by ItemBlock.getItemDisplayName!) always resolves Chinese!
        if ("zh_CN".equals(lang)) {
            syncIntoStringTranslate(map);
        }
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    public static void syncLanguageNowToStringTranslate() {
        java.util.Map<String, String> tmp = new java.util.HashMap<>();
        loadLangStreamIntoMap("/assets/tconstruct/lang/zh_CN.lang", tmp);
        syncIntoStringTranslate(tmp);
    }

    private static void loadLangStreamIntoMap(String path, Map<String, String> map) {
        if (map == null) return;
        try (InputStream is = TinkerContent.class.getResourceAsStream(path)) {
            if (is == null) return;
            BufferedReader br = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8));
            String line;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty() || line.startsWith("#")) continue;
                int eq = line.indexOf('=');
                if (eq > 0) {
                    map.put(line.substring(0, eq).trim(), line.substring(eq + 1).trim());
                }
            }
        } catch (Throwable ignored) {}
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static void syncIntoStringTranslate(Map<String, String> entries) {
        try {
            Class<?> stCls = Class.forName("net.minecraft.StringTranslate");
            Object inst = null;
            for (java.lang.reflect.Field f : stCls.getDeclaredFields()) {
                if (f.getType() == stCls) {
                    f.setAccessible(true);
                    inst = f.get(null);
                    break;
                }
            }
            if (inst != null) {
                for (java.lang.reflect.Field f : stCls.getDeclaredFields()) {
                    if (Map.class.isAssignableFrom(f.getType())) {
                        f.setAccessible(true);
                        Map m = (Map) f.get(inst);
                        if (m != null) m.putAll(entries);
                    }
                }
            }
        } catch (Throwable ignored) {}
    }

    @Subscribe
    public void onPlayerLoggedIn(PlayerLoggedInEvent event) {
        ServerPlayer sp = event.getPlayer();
        if (sp == null || tinkerBook == null) return;
        slimeknights.tconstruct.mite.lib.DynamicModMaterialScanner.scanAndRegister();
        if (TwilightHardcoreLinkage.isHardcoreTwilightLoaded()) {
            sp.sendChatToPlayer(ChatMessageComponent.createFromText(
                    EnumChatFormatting.AQUA + "[匠魂 × 高难暮色联动] 已激活高难特殊暮色森林平衡：精钢/辉银/炽铁/奥利哈刚/玛玉灵/熔岩钢/钴钢/泰坦金已整体上调至 9.8~15.0 级（最高胸甲5.00/阔剑15.0），九头蛇炽血与恶魂炽泪可催化2000°C炽焱熔岩！"));
        }
        if (((Object) sp) instanceof ITinkerPlayer) {
            ITinkerPlayer tp = (ITinkerPlayer) (Object) sp;
            if (tp.tcon2$hasReceivedBook()) return;
            tp.tcon2$setReceivedBook(true);
        }
        for (ItemStack inv : sp.inventory.mainInventory) {
            if (inv != null && inv.getItem() == tinkerBook) return;
        }
        ItemStack book = new ItemStack(tinkerBook, 1, 0);
        sp.inventory.addItemStackToInventoryOrDropIt(book);
        sp.sendChatToPlayer(ChatMessageComponent.createFromText(
                EnumChatFormatting.GOLD + "[匠魂 MITE 1.0] 已发放《材料与你》宝典！高自由部件装配与阳光晒砖机制已启用。"));
        // Automatically discover & link any third-party mineral mods!
        slimeknights.tconstruct.mite.lib.DynamicModMaterialScanner.scanAndRegister();
    }
}

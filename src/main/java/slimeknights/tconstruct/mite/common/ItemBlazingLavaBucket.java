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
import net.minecraft.CreativeTabs;
import net.minecraft.EntityPlayer;
import net.minecraft.EnumChatFormatting;
import net.minecraft.Icon;
import net.minecraft.IconRegister;
import net.minecraft.Item;
import net.minecraft.ItemStack;
import net.minecraft.Material;
import net.minecraft.RaycastCollision;
import net.minecraft.Slot;
import net.minecraft.World;

import java.util.List;

public class ItemBlazingLavaBucket extends Item {
    public static final String[] VESSEL_KEYS = new String[]{
            "copper", "silver", "gold", "iron", "ancient_metal", "mithril", "adamantium"
    };
    public static final String[] VESSEL_CN = new String[]{
            "铜", "银", "金", "铁", "远古金属", "秘银", "艾德曼"
    };
    public static final int BLAZING_BUCKET_MB = 4000;

    private Icon[] icons;

    public ItemBlazingLavaBucket(int id) {
        super(id, "tconstruct:buckets/blazing_lava_iron", VESSEL_KEYS.length);
        this.setMaterial(Material.lava);
        this.setMaxStackSize(1);
        this.setCraftingDifficultyAsComponent(25.0f);
        this.setUnlocalizedName("tconstruct.blazing_lava_bucket");
        this.setCreativeTab(TinkerCreativeTabs.generalTab());
    }

    @Override
    public int getItemEnchantability() {
        return 0;
    }

    public static int clampSub(int sub) {
        return (sub >= 0 && sub < VESSEL_KEYS.length) ? sub : 3;
    }

    public static Item getMiteLavaBucket(int sub) {
        switch (clampSub(sub)) {
            case 0: return Item.bucketCopperLava;
            case 1: return Item.bucketSilverLava;
            case 2: return Item.bucketGoldLava;
            case 3: return Item.bucketIronLava;
            case 4: return Item.bucketAncientMetalLava;
            case 5: return Item.bucketMithrilLava;
            case 6: return Item.bucketAdamantiumLava;
            default: return Item.bucketIronLava;
        }
    }

    public static Item getMiteEmptyBucket(int sub) {
        switch (clampSub(sub)) {
            case 0: return Item.bucketCopperEmpty;
            case 1: return Item.bucketSilverEmpty;
            case 2: return Item.bucketGoldEmpty;
            case 3: return Item.bucketIronEmpty;
            case 4: return Item.bucketAncientMetalEmpty;
            case 5: return Item.bucketMithrilEmpty;
            case 6: return Item.bucketAdamantiumEmpty;
            default: return Item.bucketIronEmpty;
        }
    }

    public static int getSubtypeForEmptyBucket(Item emptyBucket) {
        if (emptyBucket == null) return -1;
        for (int i = 0; i < VESSEL_KEYS.length; i++) {
            if (getMiteEmptyBucket(i) == emptyBucket) return i;
        }
        return -1;
    }

    public static int getSubtypeForLavaBucket(Item lavaBucket) {
        if (lavaBucket == null) return -1;
        for (int i = 0; i < VESSEL_KEYS.length; i++) {
            if (getMiteLavaBucket(i) == lavaBucket) return i;
        }
        return -1;
    }

    @Override
    public boolean onItemRightClick(EntityPlayer player, float partialTick, boolean ctrlIsDown) {
        if (player == null || TinkerContent.blazingLavaBlock == null) return false;
        RaycastCollision rc = player.getSelectedObject(partialTick, false);
        if (rc == null || !rc.isBlock() || rc.world == null) return false;

        World world = rc.world;
        Block hitBlock = rc.getBlockHit();
        // Let Seared Tank / Smeltery Controller / Worktables handle direct block right-clicks first!
        if (hitBlock instanceof BlockSmelteryPart || hitBlock instanceof BlockSmelteryController || hitBlock instanceof BlockTinkerTable) {
            return false;
        }

        int tx, ty, tz;
        if (hitBlock != null && (hitBlock.isLiquid() || rc.isBlockHitReplaceableBy(TinkerContent.blazingLavaBlock, 0))) {
            tx = rc.block_hit_x;
            ty = rc.block_hit_y;
            tz = rc.block_hit_z;
        } else {
            tx = rc.neighbor_block_x;
            ty = rc.neighbor_block_y;
            tz = rc.neighbor_block_z;
        }
        if (ty < 0 || ty >= 256) return false;

        ItemStack held = player.getHeldItemStack();
        if (!player.canPlayerEdit(tx, ty, tz, held)) return false;

        Material targetMat = world.getBlockMaterial(tx, ty, tz);
        if (targetMat != null && targetMat.isSolid()) return false;

        if (player.onServer()) {
            if (targetMat == Material.water) {
                world.tryConvertWaterToCobblestone(tx, ty, tz);
            } else {
                if (targetMat != null && !targetMat.isLiquid() && !world.isAirBlock(tx, ty, tz)) {
                    world.setBlockToAir(tx, ty, tz);
                }
                world.setBlock(tx, ty, tz, TinkerContent.blazingLavaBlock.blockID, 0, 3);
                world.scheduleBlockUpdate(tx, ty, tz, TinkerContent.blazingLavaBlock.blockID, BlockBlazingLava.FLOW_TICK_RATE);
                world.playSoundEffect(tx + 0.5, ty + 0.5, tz + 0.5, "liquid.lava", 0.7f, 1.15f);
                world.playSoundEffect(tx + 0.5, ty + 0.5, tz + 0.5, "mob.blaze.breathe", 0.55f, 1.25f);
            }
            if (!player.inCreativeMode()) {
                int sub = held != null ? clampSub(held.getItemSubtype()) : 3;
                Item emptyB = getMiteEmptyBucket(sub);
                if (emptyB != null) {
                    player.convertOneOfHeldItem(new ItemStack(emptyB, 1, 0));
                }
            }
        }
        return true;
    }

    @Override
    public void registerIcons(IconRegister reg) {
        this.icons = new Icon[VESSEL_KEYS.length];
        for (int i = 0; i < VESSEL_KEYS.length; i++) {
            this.icons[i] = reg.registerIcon("tconstruct:buckets/blazing_lava_" + VESSEL_KEYS[i]);
        }
        this.itemIcon = this.icons[3];
    }

    @Override
    public Icon getIconFromSubtype(int sub) {
        if (this.icons == null) return this.itemIcon;
        return this.icons[clampSub(sub)];
    }

    @Override
    public String getItemDisplayName(ItemStack stack) {
        int sub = stack != null ? clampSub(stack.getItemSubtype()) : 3;
        return "炽焱" + VESSEL_CN[sub] + "熔岩桶";
    }

    @Override
    public String getItemStackDisplayName(ItemStack stack) {
        return getItemDisplayName(stack);
    }

    @Override
    @SuppressWarnings({"unchecked", "rawtypes"})
    public void getSubItems(int itemId, CreativeTabs tab, List list) {
        for (int i = 0; i < VESSEL_KEYS.length; i++) {
            list.add(new ItemStack(itemId, 1, i));
        }
    }

    @Override
    @SuppressWarnings({"unchecked", "rawtypes"})
    public void addInformation(ItemStack stack, EntityPlayer player, List info, boolean adv, Slot slot) {
        int sub = stack != null ? clampSub(stack.getItemSubtype()) : 3;
        info.add(EnumChatFormatting.GOLD + "炉温: " + EnumChatFormatting.AQUA + "2000°C "
                + EnumChatFormatting.YELLOW + "(4000mB 炽焱熔岩)");
        info.add(EnumChatFormatting.GREEN + "右键地面: 放置炽焱熔岩源方块");
        info.add(EnumChatFormatting.AQUA + "空桶右键源方块可无限盛取(2x2亦无限)");
        info.add(EnumChatFormatting.GRAY + "用完返还: 空" + VESSEL_CN[sub] + "桶 (Ctrl+右键移除源)");
    }
}

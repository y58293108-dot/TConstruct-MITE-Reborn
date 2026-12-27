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
import net.minecraft.BlockBreakInfo;
import net.minecraft.CreativeTabs;
import net.minecraft.EntityPlayer;
import net.minecraft.EnumChatFormatting;
import net.minecraft.Item;
import net.minecraft.ItemArmor;
import net.minecraft.ItemStack;
import net.minecraft.Material;
import net.minecraft.MathHelper;
import net.minecraft.RaycastCollision;
import net.minecraft.Slot;
import net.minecraft.Vec3;
import net.minecraft.World;

import java.util.List;

public class ItemTinkerGadget extends Item {
    @Override public int getItemEnchantability() { return 0; }

    public static final int GADGET_SLIMESLING = 0;
    public static final int GADGET_EFLN = 1;
    public static final int GADGET_GLOWBALL = 2;

    public final int gadgetType;

    public ItemTinkerGadget(int id, int gadgetType, String key, String tex) {
        super(id, tex, 1);
        this.gadgetType = gadgetType;
        this.setMaterial(Material.cloth);
        this.setCraftingDifficultyAsComponent(1.0f);
        this.setUnlocalizedName("tconstruct." + key);
        this.setCreativeTab(TinkerCreativeTabs.generalTab());
        this.setMaxStackSize(gadgetType == GADGET_SLIMESLING ? 1 : 16);
    }

    public static class ItemSlimeBoots extends ItemArmor {
        public ItemSlimeBoots(int id) {
            super(id, Material.leather, 3, false);
            this.setTextureName("tconstruct:armor/slime_boots");
            this.setUnlocalizedName("tconstruct.slime_boots");
                this.setCreativeTab(TinkerCreativeTabs.generalTab());
        }

        @Override
        public String getArmorType() {
            return "boots";
        }

        @Override
        public int getNumComponentsForDurability() {
            return 4;
        }

        @Override
        public String getTextureFilenamePrefix() {
            return "leather";
        }

        @Override
        public String getItemDisplayName(ItemStack stack) {
            return "史莱姆弹性靴";
        }

        @Override
        @SuppressWarnings({"unchecked", "rawtypes"})
        public void addInformation(ItemStack stack, EntityPlayer player, List info, boolean adv, Slot slot) {
            info.add(EnumChatFormatting.GREEN + "完全免疫摔落伤害，落地弹性弹跳（配合史莱姆弹弓高速赶路！）");
            info.add(EnumChatFormatting.AQUA + "按住 Shift 潜行落地可停稳不弹起");
        }
    }

    @Override
    public String getItemDisplayName(ItemStack stack) {
        if (this.gadgetType == GADGET_SLIMESLING) return "史莱姆弹弓";
        if (this.gadgetType == GADGET_EFLN) return "安全采矿炸弹";
        return "荧光投掷球";
    }

    @Override
    public boolean onItemRightClick(EntityPlayer player, float partialTick, boolean ctrlDown) {
        World world = player.worldObj;
        ItemStack held = player.getHeldItemStack();
        if (this.gadgetType == GADGET_SLIMESLING) {
            if (player.onGround) {
                Vec3 look = player.getLookVec();
                player.motionX -= look.xCoord * 1.85;
                player.motionY = Math.max(0.75, -look.yCoord * 1.45 + 0.35);
                player.motionZ -= look.zCoord * 1.85;
                player.isAirBorne = true;
                player.fallDistance = 0.0f;
                world.playSoundAtEntity(player, "mob.slime.big", 1.0f, 1.1f);
            }
            return true;
        }
        if (this.gadgetType == GADGET_GLOWBALL) {
            RaycastCollision mop = raytraceFromPlayer(world, player, 24.0);
            if (mop != null && mop.isBlock() && !world.isRemote && TinkerContent.stoneTorch != null) {
                int tx = mop.neighbor_block_x;
                int ty = mop.neighbor_block_y;
                int tz = mop.neighbor_block_z;
                if (world.isAirBlock(tx, ty, tz)) {
                    world.setBlock(tx, ty, tz, TinkerContent.stoneTorch.blockID, 0, 3);
                    world.playSoundEffect(tx + 0.5, ty + 0.5, tz + 0.5, "dig.stone", 0.8f, 1.2f);
                    consumeOne(player, held);
                }
            }
            return true;
        }
        if (this.gadgetType == GADGET_EFLN) {
            RaycastCollision mop = raytraceFromPlayer(world, player, 14.0);
            if (mop != null && mop.isBlock() && !world.isRemote) {
                int cx = mop.block_hit_x;
                int cy = mop.block_hit_y;
                int cz = mop.block_hit_z;
                world.playSoundEffect(cx + 0.5, cy + 0.5, cz + 0.5, "random.explode", 1.0f, 1.15f);
                for (int dx = -2; dx <= 2; dx++) {
                    for (int dy = -2; dy <= 2; dy++) {
                        for (int dz = -2; dz <= 2; dz++) {
                            if (dx * dx + dy * dy + dz * dz > 6) continue;
                            int bx = cx + dx, by = cy + dy, bz = cz + dz;
                            Block b = world.getBlock(bx, by, bz);
                            if (b != null && b != Block.bedrock && b != Block.mantleOrCore && world.getBlockTileEntity(bx, by, bz) == null) {
                                float h = world.getBlockHardness(bx, by, bz);
                                if (h >= 0.0f && h <= 25.0f) {
                                    BlockBreakInfo info = new BlockBreakInfo(world, bx, by, bz).setHarvestedBy(player);
                                    b.dropBlockAsEntityItem(info);
                                    world.setBlockToAir(bx, by, bz);
                                }
                            }
                        }
                    }
                }
                consumeOne(player, held);
            }
            return true;
        }
        return false;
    }

    private static void consumeOne(EntityPlayer player, ItemStack held) {
        if (held != null && !player.capabilities.isCreativeMode) {
            held.stackSize--;
            if (held.stackSize <= 0) {
                player.inventory.setInventorySlotContents(player.inventory.currentItem, null);
            }
        }
    }

    public static RaycastCollision raytraceFromPlayer(World world, EntityPlayer p, double range) {
        float pitch = p.rotationPitch;
        float yaw = p.rotationYaw;
        double px = p.posX;
        double py = p.posY + 1.62 - p.yOffset;
        double pz = p.posZ;
        Vec3 start = world.getWorldVec3Pool().getVecFromPool(px, py, pz);
        float cy = MathHelper.cos(-yaw * 0.017453292f - (float) Math.PI);
        float sy = MathHelper.sin(-yaw * 0.017453292f - (float) Math.PI);
        float cp = -MathHelper.cos(-pitch * 0.017453292f);
        float sp = MathHelper.sin(-pitch * 0.017453292f);
        Vec3 end = start.addVector((sy * cp) * range, sp * range, (cy * cp) * range);
        return world.getBlockCollisionForSelection(start, end, false);
    }

    @Override
    @SuppressWarnings({"unchecked", "rawtypes"})
    public void addInformation(ItemStack stack, EntityPlayer player, List info, boolean adv, Slot slot) {
        if (this.gadgetType == GADGET_SLIMESLING) {
            info.add(EnumChatFormatting.GREEN + "站在地面朝反方向低头右键：高速弹射飞行（搭配史莱姆靴子免摔伤！）");
        } else if (this.gadgetType == GADGET_EFLN) {
            info.add(EnumChatFormatting.GOLD + "瞄准矿脉右键引爆：100%掉落全部矿石方块，且绝不伤害玩家与生物！");
        } else {
            info.add(EnumChatFormatting.YELLOW + "瞄准远处洞壁/穹顶右键：远程直接安放石质火把照明！");
        }
    }
}

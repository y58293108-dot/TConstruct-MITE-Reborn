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
import net.minecraft.BlockConstants;
import net.minecraft.BlockContainer;
import net.minecraft.ChatMessageComponent;
import net.minecraft.EntityItem;
import net.minecraft.EntityPlayer;
import net.minecraft.EnumChatFormatting;
import net.minecraft.EnumFace;
import net.minecraft.IBlockAccess;
import net.minecraft.ItemStack;
import net.minecraft.Material;
import net.minecraft.NBTTagCompound;
import net.minecraft.TileEntity;
import net.minecraft.World;

public final class BlockCementBrick {
    /** 4000 ticks (~3.3 minutes of direct sunlight, or faster near fire/lava/desert) */
    public static final long REQUIRED_SUN_TICKS = 4000L;

    private BlockCementBrick() {}

    /** Wet Cement Brick (湿水泥砖坯): place under sunlight to dry into Dried Cement Brick, 100% bare-hand harvestable! */
    public static class Wet extends BlockContainer {
        public Wet(int id) {
            super(id, Material.clay, new BlockConstants().setNeverHidesAdjacentFaces());
            this.setUnlocalizedName("tconstruct.wet_cement_brick");
            this.setTextureName("tconstruct:wet_cement_brick");
            this.setHardness(0.25f);
            this.setResistance(2.0f);
            this.setBlockBoundsForAllThreads(0.125, 0.0, 0.25, 0.875, 0.375, 0.75);
            this.setCreativeTab(TinkerCreativeTabs.generalTab());
        }

        @Override
        public TileEntity createNewTileEntity(World world) {
            return new TileWetCementBrick();
        }

        @Override
        public boolean isValidMetadata(int meta) { return meta == 0; }

        @Override
        public String getMetadataNotes() { return "0=wet"; }

        @Override
        public int getMinHarvestLevel(int meta) { return 0; }

        @Override
        public boolean isStandardFormCube(boolean[] is_standard_form_cube, int metadata) { return false; }

        @Override
        public void setBlockBoundsBasedOnStateAndNeighbors(IBlockAccess access, int x, int y, int z) {
            this.setBlockBoundsForCurrentThread(0.125, 0.0, 0.25, 0.875, 0.375, 0.75);
        }

        @Override
        public void setBlockBoundsForItemRender(int itemDamage) {
            this.setBlockBoundsForCurrentThread(0.125, 0.0, 0.25, 0.875, 0.375, 0.75);
        }

        @Override
        public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, EnumFace face, float dx, float dy, float dz) {
            if (world.isRemote) return true;
            TileEntity te = world.getBlockTileEntity(x, y, z);
            if (te instanceof TileWetCementBrick) {
                TileWetCementBrick tile = (TileWetCementBrick) te;
                int pct = (int) Math.min(100L, (tile.sunlightTicks * 100L) / REQUIRED_SUN_TICKS);
                boolean sun = world.isInSunlight(x, y, z);
                player.sendChatToPlayer(ChatMessageComponent.createFromText(
                        (sun ? EnumChatFormatting.GOLD + "[晒砖中] " : EnumChatFormatting.YELLOW + "[未受阳光直射] ")
                        + "当前晒干进度: " + pct + "% (晒干后空手即可敲下回收，放入熔炉烧成焦黑砖)"));
            }
            return true;
        }

        @Override
        public int dropBlockAsEntityItem(BlockBreakInfo info) {
            if (info != null && info.world != null && !info.world.isRemote) {
                EntityItem ei = new EntityItem(info.world, info.drop_x + 0.5, info.drop_y + 0.25, info.drop_z + 0.5,
                        new ItemStack(this, 1, 0));
                ei.delayBeforeCanPickup = 5;
                info.world.spawnEntityInWorld(ei);
                return 1;
            }
            return 0;
        }
    }

    /** Dried Cement Brick (干水泥砖坯): 100% bare-hand harvestable (空手撸掉即可掉落!), smelt into Seared Brick! */
    public static class Dried extends Block {
        public Dried(int id) {
            super(id, Material.clay, new BlockConstants().setNeverHidesAdjacentFaces());
            this.setUnlocalizedName("tconstruct.dried_cement_brick");
            this.setTextureName("tconstruct:dried_cement_brick");
            this.setHardness(0.25f);
            this.setResistance(3.0f);
            this.setBlockBoundsForAllThreads(0.125, 0.0, 0.25, 0.875, 0.375, 0.75);
            this.setCreativeTab(TinkerCreativeTabs.generalTab());
        }

        @Override
        public boolean isValidMetadata(int meta) { return meta == 0; }

        @Override
        public String getMetadataNotes() { return "0=dried"; }

        @Override
        public int getMinHarvestLevel(int meta) { return 0; }

        @Override
        public boolean canSilkHarvest(int meta) { return false; }

        @Override
        public boolean isStandardFormCube(boolean[] is_standard_form_cube, int metadata) { return false; }

        @Override
        public void setBlockBoundsBasedOnStateAndNeighbors(IBlockAccess access, int x, int y, int z) {
            this.setBlockBoundsForCurrentThread(0.125, 0.0, 0.25, 0.875, 0.375, 0.75);
        }

        @Override
        public void setBlockBoundsForItemRender(int itemDamage) {
            this.setBlockBoundsForCurrentThread(0.125, 0.0, 0.25, 0.875, 0.375, 0.75);
        }

        @Override
        public int dropBlockAsEntityItem(BlockBreakInfo info) {
            // Bare-hand harvestable per user design ("后面空手撸掉就行了") — always drops 1 Dried Cement Brick!
            if (info != null && info.world != null && !info.world.isRemote) {
                EntityItem ei = new EntityItem(info.world, info.drop_x + 0.5, info.drop_y + 0.25, info.drop_z + 0.5,
                        new ItemStack(this, 1, 0));
                ei.delayBeforeCanPickup = 5;
                info.world.spawnEntityInWorld(ei);
                return 1;
            }
            return 0;
        }
    }

    public static class TileWetCementBrick extends TileEntity {
        public long sunlightTicks = 0L;
        private long lastWorldTime = Long.MIN_VALUE;

        @Override
        public void updateEntity() {
            if (this.worldObj == null || this.worldObj.isRemote || this.isInvalid()) return;
            long now = this.worldObj.getTotalWorldTime();
            if (this.lastWorldTime == Long.MIN_VALUE) {
                this.lastWorldTime = now;
                return;
            }
            long delta = now - this.lastWorldTime;
            this.lastWorldTime = now;
            if (delta <= 0L || delta > 200L) return;

            int rate = 0;
            if (this.worldObj.isInSunlight(this.xCoord, this.yCoord, this.zCoord)) {
                rate = 1;
            }
            // Nearby lava or fire also bakes wet bricks gently (2x speed in sunlight + heat!)
            if (now % 20L == 0L || rate > 0) {
                for (int dx = -1; dx <= 1; dx++) {
                    for (int dz = -1; dz <= 1; dz++) {
                        int bid = this.worldObj.getBlockId(this.xCoord + dx, this.yCoord, this.zCoord + dz);
                        if (bid == Block.fire.blockID || bid == Block.lavaStill.blockID || bid == Block.lavaMoving.blockID
                                || (TinkerContent.blazingLavaBlock != null && bid == TinkerContent.blazingLavaBlock.blockID)) {
                            rate += 2;
                            break;
                        }
                    }
                }
            }
            if (rate <= 0) return;

            this.sunlightTicks = Math.min(REQUIRED_SUN_TICKS, this.sunlightTicks + delta * rate);
            if (this.sunlightTicks >= REQUIRED_SUN_TICKS && TinkerContent.driedCementBrick != null) {
                this.worldObj.setBlock(this.xCoord, this.yCoord, this.zCoord, TinkerContent.driedCementBrick.blockID, 0, 3);
            } else if (this.sunlightTicks % 600L == 0L) {
                this.onInventoryChanged();
            }
        }

        @Override
        public void readFromNBT(NBTTagCompound nbt) {
            super.readFromNBT(nbt);
            this.sunlightTicks = Math.max(0L, Math.min(REQUIRED_SUN_TICKS, nbt.getLong("SunlightTicks")));
            this.lastWorldTime = Long.MIN_VALUE;
        }

        @Override
        public void writeToNBT(NBTTagCompound nbt) {
            super.writeToNBT(nbt);
            nbt.setLong("SunlightTicks", this.sunlightTicks);
        }
    }
}

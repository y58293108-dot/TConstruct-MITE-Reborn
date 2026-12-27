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
import net.minecraft.BlockFluid;
import net.minecraft.Damage;
import net.minecraft.DamageSource;
import net.minecraft.Entity;
import net.minecraft.EntityLivingBase;
import net.minecraft.Icon;
import net.minecraft.IconRegister;
import net.minecraft.Material;
import net.minecraft.World;

import java.lang.reflect.Field;
import java.util.Random;

public class BlockBlazingLava extends BlockFluid {
    public static final int FLOW_TICK_RATE = 15;
    public Icon stillIcon;
    public Icon flowIcon;

    public BlockBlazingLava(int id) {
        super(id, Material.lava);
        this.setHardness(100.0f);
        this.setLightValue(1.0f);
        this.setUnlocalizedName("tconstruct.blazing_lava");
        this.setTextureName("tconstruct:fluids/blazing_lava_still");
        this.disableStats();
    }

    @Override
    public void registerIcons(IconRegister reg) {
        this.stillIcon = reg.registerIcon("tconstruct:fluids/blazing_lava_still");
        this.flowIcon = reg.registerIcon("tconstruct:fluids/blazing_lava_flow");
        this.blockIcon = this.stillIcon;
        try {
            Field f = BlockFluid.class.getDeclaredField("theIcon");
            f.setAccessible(true);
            f.set(this, new Icon[]{this.stillIcon, this.flowIcon});
        } catch (Throwable ignored) {}
    }

    @Override
    public void onBlockAdded(World world, int x, int y, int z) {
        super.onBlockAdded(world, x, y, z);
        if (world != null && !world.isRemote) {
            world.scheduleBlockUpdate(x, y, z, this.blockID, FLOW_TICK_RATE);
        }
    }

    @Override
    public boolean onNeighborBlockChange(World world, int x, int y, int z, int neighborId) {
        boolean changed = super.onNeighborBlockChange(world, x, y, z, neighborId);
        if (world != null && !world.isRemote && world.getBlockId(x, y, z) == this.blockID) {
            world.scheduleBlockUpdate(x, y, z, this.blockID, FLOW_TICK_RATE);
        }
        return changed;
    }

    public int countHorizontalSources(World world, int x, int y, int z) {
        int count = 0;
        if (world.getBlockId(x - 1, y, z) == this.blockID && world.getBlockMetadata(x - 1, y, z) == 0) count++;
        if (world.getBlockId(x + 1, y, z) == this.blockID && world.getBlockMetadata(x + 1, y, z) == 0) count++;
        if (world.getBlockId(x, y, z - 1) == this.blockID && world.getBlockMetadata(x, y, z - 1) == 0) count++;
        if (world.getBlockId(x, y, z + 1) == this.blockID && world.getBlockMetadata(x, y, z + 1) == 0) count++;
        return count;
    }

    private boolean canFlowReplace(World world, int x, int y, int z) {
        if (y < 0 || y >= 256) return false;
        int id = world.getBlockId(x, y, z);
        if (id == 0) return true;
        if (id == this.blockID) return false;
        Material m = world.getBlockMaterial(x, y, z);
        if (m == null || m.isSolid() || m.isLiquid() || m == Material.portal) return false;
        Block b = Block.blocksList[id];
        return b != null;
    }

    @Override
    public boolean updateTick(World world, int x, int y, int z, Random rand) {
        if (world == null || world.isRemote || world.getBlockId(x, y, z) != this.blockID) return false;
        int meta = world.getBlockMetadata(x, y, z);
        boolean changed = false;

        // 1. Non-source flowing block: check 2x2 / 1x3 Infinite Blazing Lava Source Formation FIRST!
        if (meta > 0) {
            int adjSources = countHorizontalSources(world, x, y, z);
            Material belowMat = y > 0 ? world.getBlockMaterial(x, y - 1, z) : Material.stone;
            boolean supportedBelow = (belowMat != null && belowMat.isSolid())
                    || (y > 0 && world.getBlockId(x, y - 1, z) == this.blockID && world.getBlockMetadata(x, y - 1, z) == 0);
            if (adjSources >= 2 && supportedBelow) {
                world.setBlockMetadataWithNotify(x, y, z, 0, 3);
                meta = 0;
                changed = true;
            } else {
                boolean fedFromAbove = (y < 255 && world.getBlockId(x, y + 1, z) == this.blockID);
                int minDecay = 99;
                int[][] dirs = new int[][]{{-1, 0}, {1, 0}, {0, -1}, {0, 1}};
                for (int[] d : dirs) {
                    int nx = x + d[0], nz = z + d[1];
                    if (world.getBlockId(nx, y, nz) == this.blockID) {
                        int nm = world.getBlockMetadata(nx, y, nz);
                        int eff = (nm >= 8) ? 0 : nm;
                        if (eff < minDecay) minDecay = eff;
                    }
                }
                int nextMeta = fedFromAbove ? 8 : (minDecay + 1);
                if (!fedFromAbove && (minDecay >= 3 || nextMeta >= 4)) {
                    world.setBlockToAir(x, y, z);
                    return true;
                }
                if (nextMeta != meta) {
                    world.setBlockMetadataWithNotify(x, y, z, nextMeta, 3);
                    meta = nextMeta;
                    changed = true;
                }
            }
        }

        // 2. Spread downward if space below is open, else spread horizontally (up to 3 blocks reach)
        if (y > 0) {
            if (canFlowReplace(world, x, y - 1, z)) {
                world.setBlock(x, y - 1, z, this.blockID, 8, 3);
                world.scheduleBlockUpdate(x, y - 1, z, this.blockID, FLOW_TICK_RATE);
                return true;
            }
            if (world.getBlockId(x, y - 1, z) == this.blockID && world.getBlockMetadata(x, y - 1, z) != 0) {
                return changed;
            }
        }

        int curDecay = (meta >= 8) ? 0 : meta;
        if (curDecay < 3) {
            int spreadMeta = curDecay + 1;
            int[][] dirs = new int[][]{{-1, 0}, {1, 0}, {0, -1}, {0, 1}};
            for (int[] d : dirs) {
                int nx = x + d[0], nz = z + d[1];
                if (canFlowReplace(world, nx, y, nz)) {
                    world.setBlock(nx, y, nz, this.blockID, spreadMeta, 3);
                    world.scheduleBlockUpdate(nx, y, nz, this.blockID, FLOW_TICK_RATE);
                    changed = true;
                } else if (world.getBlockId(nx, y, nz) == this.blockID) {
                    int nm = world.getBlockMetadata(nx, y, nz);
                    if (nm > spreadMeta && nm < 8) {
                        // Also check if neighbor now qualifies as an infinite source!
                        if (countHorizontalSources(world, nx, y, nz) >= 2
                                && (y == 0 || world.getBlockMaterial(nx, y - 1, nz).isSolid())) {
                            world.setBlockMetadataWithNotify(nx, y, nz, 0, 3);
                        } else {
                            world.setBlockMetadataWithNotify(nx, y, nz, spreadMeta, 3);
                        }
                        world.scheduleBlockUpdate(nx, y, nz, this.blockID, FLOW_TICK_RATE);
                        changed = true;
                    }
                }
            }
        }
        return changed;
    }

    @Override
    public void onEntityCollidedWithBlock(World world, int x, int y, int z, Entity entity) {
        if (entity != null) {
            entity.setFire(15);
            if (world != null && !world.isRemote && entity instanceof EntityLivingBase) {
                entity.attackEntityFrom(new Damage(DamageSource.lava, 6.0f));
            }
        }
    }
}

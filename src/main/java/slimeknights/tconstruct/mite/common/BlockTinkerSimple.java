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

import net.minecraft.AxisAlignedBB;
import net.minecraft.Block;
import net.minecraft.BlockConstants;
import net.minecraft.BlockTorch;
import net.minecraft.CreativeTabs;
import net.minecraft.Damage;
import net.minecraft.DamageSource;
import net.minecraft.Entity;
import net.minecraft.EntityLivingBase;
import net.minecraft.Material;
import net.minecraft.Potion;
import net.minecraft.PotionEffect;
import net.minecraft.World;

public class BlockTinkerSimple extends Block {
    public final int minHarvestLvl;
    public final boolean isPunji;
    public final boolean isGlass;
    private final int tintColor;

    public BlockTinkerSimple(int id, Material mat, String key, String tex, float hardness, float resist,
                             int minHarvestLvl, boolean isGlass, boolean isPunji, int tintColor) {
        super(id, mat, (isGlass || isPunji) ? new BlockConstants().setNeverHidesAdjacentFaces() : new BlockConstants());
        this.minHarvestLvl = minHarvestLvl;
        this.isGlass = isGlass;
        this.isPunji = isPunji;
        this.tintColor = tintColor;
        this.setUnlocalizedName("tconstruct." + key);
        this.setTextureName(tex);
        this.setHardness(hardness);
        this.setResistance(resist);
        this.setCreativeTab(TinkerCreativeTabs.generalTab());
        if (isPunji) {
            this.setBlockBoundsForAllThreads(0.125, 0.0, 0.125, 0.875, 0.375, 0.875);
        }
    }

    public static class BlockStoneTorch extends BlockTorch {
        public BlockStoneTorch(int id) {
            super(id);
            this.setUnlocalizedName("tconstruct.stone_torch");
            this.setTextureName("tconstruct:stone_torch");
            this.setHardness(0.0f);
            this.setLightValue(0.9375f);
            this.setCreativeTab(TinkerCreativeTabs.generalTab());
        }

        @Override
        public String getItemIconName() {
            return "tconstruct:stone_torch";
        }
    }

    @Override
    public boolean isValidMetadata(int meta) {
        return meta == 0;
    }

    @Override
    public String getMetadataNotes() {
        return "0=default";
    }

    @Override
    public int getMinHarvestLevel(int meta) {
        return this.minHarvestLvl;
    }

    @Override
    public int getBlockColor() {
        return this.tintColor;
    }

    @Override
    public int getRenderColor(int meta) {
        return this.tintColor;
    }

    @Override
    public boolean isStandardFormCube(boolean[] is_standard_form_cube, int metadata) {
        return !this.isGlass && !this.isPunji;
    }



    @Override
    public void onEntityCollidedWithBlock(World world, int x, int y, int z, Entity entity) {
        if (this.isPunji && !world.isRemote && entity instanceof EntityLivingBase) {
            EntityLivingBase elb = (EntityLivingBase) entity;
            elb.attackEntityFrom(new Damage(DamageSource.cactus, 3.0f));
            elb.addPotionEffect(new PotionEffect(Potion.moveSlowdown.id, 40, 1));
        }
    }
}

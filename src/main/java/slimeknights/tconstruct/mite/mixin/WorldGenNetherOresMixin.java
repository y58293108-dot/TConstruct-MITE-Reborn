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
package slimeknights.tconstruct.mite.mixin;

import net.minecraft.Block;
import net.minecraft.ChunkProviderHell;
import net.minecraft.IChunkProvider;
import net.minecraft.World;
import net.minecraft.WorldGenMinable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import slimeknights.tconstruct.mite.common.TinkerContent;

import java.util.Random;

@Mixin(ChunkProviderHell.class)
public abstract class WorldGenNetherOresMixin {
    @Shadow private World worldObj;

    @Inject(method = "populate", at = @At("TAIL"))
    private void tcon2$generateCobaltAndArditeOres(IChunkProvider provider, int chunkX, int chunkZ, CallbackInfo ci) {
        if (this.worldObj == null || TinkerContent.oreCobalt == null || TinkerContent.oreArdite == null) return;
        Random rng = new Random(this.worldObj.getSeed() ^ (((long) chunkX * 341873128712L) + ((long) chunkZ * 132897987541L) + 0x54434F4E32L));
        int baseX = chunkX * 16;
        int baseZ = chunkZ * 16;

        WorldGenMinable genCobalt = new WorldGenMinable(TinkerContent.oreCobalt.blockID, 5, Block.netherrack.blockID);
        WorldGenMinable genArdite = new WorldGenMinable(TinkerContent.oreArdite.blockID, 5, Block.netherrack.blockID);

        for (int i = 0; i < 4; i++) {
            int x = baseX + rng.nextInt(16);
            int y = 16 + rng.nextInt(96);
            int z = baseZ + rng.nextInt(16);
            genCobalt.generate(this.worldObj, rng, x, y, z);
        }
        for (int i = 0; i < 4; i++) {
            int x = baseX + rng.nextInt(16);
            int y = 16 + rng.nextInt(96);
            int z = baseZ + rng.nextInt(16);
            genArdite.generate(this.worldObj, rng, x, y, z);
        }
    }
}

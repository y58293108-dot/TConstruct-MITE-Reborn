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
package port.tconstruct.tool;

import net.minecraft.Block;
import net.minecraft.ItemTool;
import net.minecraft.Material;

/** Legacy bytecode-verifier compatibility bridge for twilight_mite testing hooks. */
public final class GameTool extends ItemTool {
    protected GameTool(int id, Material mat) {
        super(id, mat);
    }
    @Override public float getBaseDamageVsEntity() { return 1.0f; }
    @Override public float getBaseDecayRateForBreakingBlock(Block block) { return 1.0f; }
    @Override public float getBaseDecayRateForAttackingEntity(net.minecraft.ItemStack stack) { return 1.0f; }
    @Override public String getToolType() { return "tinker"; }
    @Override public int getNumComponentsForDurability() { return 1; }
}

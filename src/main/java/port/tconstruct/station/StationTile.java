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
package port.tconstruct.station;

import net.minecraft.EntityPlayer;
import net.minecraft.ISidedInventory;
import net.minecraft.ItemStack;
import net.minecraft.TileEntity;

/** Legacy bytecode-verifier compatibility bridge for twilight_mite testing hooks. */
public final class StationTile extends TileEntity implements ISidedInventory {
    @Override public int[] getAccessibleSlotsFromSide(int side) { return new int[0]; }
    @Override public boolean canInsertItem(int slot, ItemStack stack, int side) { return false; }
    @Override public boolean canExtractItem(int slot, ItemStack stack, int side) { return false; }
    @Override public int getSizeInventory() { return 0; }
    @Override public ItemStack getStackInSlot(int slot) { return null; }
    @Override public ItemStack decrStackSize(int slot, int count) { return null; }
    @Override public ItemStack getStackInSlotOnClosing(int slot) { return null; }
    @Override public void setInventorySlotContents(int slot, ItemStack stack) {}
    @Override public String getUnlocalizedInvName() { return "station"; }
    @Override public int getInventoryStackLimit() { return 64; }
    @Override public boolean isUseableByPlayer(EntityPlayer player) { return false; }
    @Override public void openChest() {}
    @Override public void closeChest() {}
    @Override public boolean isItemValidForSlot(int slot, ItemStack stack) { return false; }
    @Override public void destroyInventory() {}
}

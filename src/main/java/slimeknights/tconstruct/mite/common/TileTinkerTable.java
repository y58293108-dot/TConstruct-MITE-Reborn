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

import net.minecraft.EntityPlayer;
import net.minecraft.IInventory;
import net.minecraft.ItemStack;
import net.minecraft.NBTTagCompound;
import net.minecraft.NBTTagList;
import net.minecraft.TileEntity;

public class TileTinkerTable extends TileEntity implements IInventory {
    public int tableType;
    public final ItemStack[] slots = new ItemStack[7]; // 0..5 inputs, 6 preview output

    public TileTinkerTable() {
        this(BlockTinkerTable.TYPE_TOOL_STATION);
    }

    public TileTinkerTable(int tableType) {
        this.tableType = tableType;
    }

    @Override
    public int getSizeInventory() { return this.slots.length; }

    @Override
    public ItemStack getStackInSlot(int idx) {
        return (idx >= 0 && idx < this.slots.length) ? this.slots[idx] : null;
    }

    @Override
    public ItemStack decrStackSize(int idx, int count) {
        if (idx < 0 || idx >= this.slots.length || this.slots[idx] == null) return null;
        if (this.slots[idx].stackSize <= count) {
            ItemStack s = this.slots[idx];
            this.slots[idx] = null;
            this.onInventoryChanged();
            return s;
        }
        ItemStack s = this.slots[idx].splitStack(count);
        if (this.slots[idx].stackSize == 0) this.slots[idx] = null;
        this.onInventoryChanged();
        return s;
    }

    @Override
    public ItemStack getStackInSlotOnClosing(int idx) {
        if (idx < 0 || idx >= this.slots.length || this.slots[idx] == null) return null;
        ItemStack s = this.slots[idx];
        this.slots[idx] = null;
        return s;
    }

    @Override
    public void setInventorySlotContents(int idx, ItemStack stack) {
        if (idx < 0 || idx >= this.slots.length) return;
        this.slots[idx] = stack;
        if (stack != null && stack.stackSize > this.getInventoryStackLimit()) {
            stack.stackSize = this.getInventoryStackLimit();
        }
        this.onInventoryChanged();
    }

    @Override
    public String getUnlocalizedInvName() {
        return "container.tconstruct.table";
    }

    @Override
    public int getInventoryStackLimit() { return 64; }

    @Override
    public boolean isUseableByPlayer(EntityPlayer player) {
        if (this.worldObj == null) return true;
        if (this.worldObj.getBlockTileEntity(this.xCoord, this.yCoord, this.zCoord) != this) return false;
        return player.getDistanceSq(this.xCoord + 0.5, this.yCoord + 0.5, this.zCoord + 0.5) <= 64.0;
    }

    @Override
    public void openChest() {}

    @Override
    public void closeChest() {}

    @Override
    public boolean isItemValidForSlot(int idx, ItemStack stack) {
        return idx != 6;
    }

    @Override
    public void destroyInventory() {
        for (int i = 0; i < this.slots.length; i++) this.slots[i] = null;
    }

    @Override
    public void readFromNBT(NBTTagCompound nbt) {
        super.readFromNBT(nbt);
        this.tableType = nbt.getInteger("TableType");
        NBTTagList list = nbt.getTagList("Items");
        for (int i = 0; i < this.slots.length; i++) this.slots[i] = null;
        for (int i = 0; i < list.tagCount(); i++) {
            NBTTagCompound tag = (NBTTagCompound) list.tagAt(i);
            int s = tag.getByte("Slot") & 255;
            if (s < 6) this.slots[s] = ItemStack.loadItemStackFromNBT(tag);
        }
    }

    @Override
    public void writeToNBT(NBTTagCompound nbt) {
        super.writeToNBT(nbt);
        nbt.setInteger("TableType", this.tableType);
        NBTTagList list = new NBTTagList();
        for (int i = 0; i < 6; i++) {
            if (this.slots[i] != null) {
                NBTTagCompound tag = new NBTTagCompound();
                tag.setByte("Slot", (byte) i);
                this.slots[i].writeToNBT(tag);
                list.appendTag(tag);
            }
        }
        nbt.setTag("Items", list);
    }
}

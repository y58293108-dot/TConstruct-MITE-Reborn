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

import net.minecraft.BlockConstants;
import net.minecraft.BlockContainer;
import net.minecraft.CreativeTabs;
import net.minecraft.EntityItem;
import net.minecraft.EntityPlayer;
import net.minecraft.EnumChatFormatting;
import net.minecraft.EnumFace;
import net.minecraft.ChatMessageComponent;
import net.minecraft.Item;
import net.minecraft.ItemStack;
import net.minecraft.Material;
import net.minecraft.NBTTagCompound;
import net.minecraft.Packet;
import net.minecraft.Packet132TileEntityData;
import net.minecraft.TileEntity;
import net.minecraft.World;

public class BlockDryingRack extends BlockContainer {
    public BlockDryingRack(int id) {
        super(id, Material.wood, new BlockConstants().setNeverHidesAdjacentFaces());
        this.setUnlocalizedName("tconstruct.drying_rack");
        this.setTextureName("planks_oak");
        this.setHardness(1.5f);
        this.setResistance(4.0f);
        this.setBlockBoundsForAllThreads(0.0, 0.75, 0.0, 1.0, 1.0, 1.0);
        this.setCreativeTab(TinkerCreativeTabs.generalTab());
    }

    @Override
    public boolean isValidMetadata(int meta) { return meta == 0; }

    @Override
    public String getMetadataNotes() { return "0=default"; }

    @Override
    public boolean isStandardFormCube(boolean[] is_standard_form_cube, int metadata) { return false; }

    @Override
    public TileEntity createNewTileEntity(World world) {
        return new TileDryingRack();
    }

    @Override
    public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, EnumFace face, float dx, float dy, float dz) {
        if (world.isRemote) return true;
        TileEntity te = world.getBlockTileEntity(x, y, z);
        if (!(te instanceof TileDryingRack)) return false;
        TileDryingRack rack = (TileDryingRack) te;

        if (rack.hanging != null) {
            EntityItem ei = new EntityItem(world, x + 0.5, y + 0.5, z + 0.5, rack.hanging.copy());
            ei.delayBeforeCanPickup = 0;
            world.spawnEntityInWorld(ei);
            rack.hanging = null;
            rack.dryTicks = 0;
            world.markBlockForUpdate(x, y, z);
            return true;
        }

        ItemStack held = player.getHeldItemStack();
        if (held != null && TileDryingRack.getDryingOutput(held) != null) {
            rack.hanging = new ItemStack(held.getItem(), 1, held.getItemSubtype());
            rack.dryTicks = 0;
            world.markBlockForUpdate(x, y, z);
            if (!player.capabilities.isCreativeMode) {
                held.stackSize--;
                if (held.stackSize <= 0) player.inventory.setInventorySlotContents(player.inventory.currentItem, null);
            }
            player.sendChatToPlayer(ChatMessageComponent.createFromText(
                    EnumChatFormatting.YELLOW + "[晾晒架] 已悬挂风干物品 (约 15 秒完成风干)..."));
            return true;
        }
        return false;
    }

    @Override
    public void breakBlock(World world, int x, int y, int z, int blockId, int meta) {
        if (!world.isRemote) {
            TileEntity te = world.getBlockTileEntity(x, y, z);
            if (te instanceof TileDryingRack && ((TileDryingRack) te).hanging != null) {
                world.spawnEntityInWorld(new EntityItem(world, x + 0.5, y + 0.5, z + 0.5, ((TileDryingRack) te).hanging.copy()));
            }
        }
        super.breakBlock(world, x, y, z, blockId, meta);
    }

    public static class TileDryingRack extends TileEntity {
        public ItemStack hanging;

        @Override
        public double getMaxRenderDistanceSquared() {
            return 4096.0D;
        }
        public int dryTicks;

        public static ItemStack getDryingOutput(ItemStack in) {
            if (in == null) return null;
            int id = in.itemID;
            if (id == Item.rottenFlesh.itemID) return new ItemStack(TinkerContent.monsterJerky, 1, 0);
            if (id == Item.beefRaw.itemID || id == Item.porkRaw.itemID || id == Item.chickenRaw.itemID || id == Item.fishRaw.itemID) {
                return new ItemStack(TinkerContent.beefJerky, 1, 0);
            }
            if (id == Item.clay.itemID) return new ItemStack(TinkerContent.driedBrick, 1, 0);
            if (id == Item.slimeBall.itemID) return new ItemStack(Item.leather, 1, 0);
            return null;
        }

        @Override
        public void updateEntity() {
            if (this.worldObj == null || this.worldObj.isRemote || this.hanging == null) return;
            ItemStack out = getDryingOutput(this.hanging);
            if (out != null) {
                this.dryTicks++;
                if (this.dryTicks >= 300) {
                    this.hanging = out.copy();
                    this.dryTicks = 0;
                    this.worldObj.markBlockForUpdate(this.xCoord, this.yCoord, this.zCoord);
                    this.worldObj.playSoundEffect(this.xCoord + 0.5, this.yCoord + 0.5, this.zCoord + 0.5, "random.pop", 0.5f, 1.2f);
                }
            }
        }

        @Override
        public Packet getDescriptionPacket() {
            NBTTagCompound tag = new NBTTagCompound();
            this.writeToNBT(tag);
            return new Packet132TileEntityData(this.xCoord, this.yCoord, this.zCoord, 77, tag);
        }

        @Override
        public void readFromNBT(NBTTagCompound nbt) {
            super.readFromNBT(nbt);
            this.dryTicks = nbt.getInteger("DryTicks");
            this.hanging = nbt.hasKey("Hanging") ? ItemStack.loadItemStackFromNBT(nbt.getCompoundTag("Hanging")) : null;
        }

        @Override
        public void writeToNBT(NBTTagCompound nbt) {
            super.writeToNBT(nbt);
            nbt.setInteger("DryTicks", this.dryTicks);
            if (this.hanging != null) {
                NBTTagCompound c = new NBTTagCompound();
                this.hanging.writeToNBT(c);
                nbt.setCompoundTag("Hanging", c);
            }
        }
    }
}

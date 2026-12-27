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
import net.minecraft.Container;
import net.minecraft.ContainerChest;
import net.minecraft.CreativeTabs;
import net.minecraft.EntityItem;
import net.minecraft.EntityPlayer;
import net.minecraft.EnumFace;
import net.minecraft.Icon;
import net.minecraft.IconRegister;
import net.minecraft.ItemStack;
import net.minecraft.Material;
import net.minecraft.ServerPlayer;
import net.minecraft.TileEntity;
import net.minecraft.World;

public class BlockTinkerTable extends BlockContainer {
    public static final int TYPE_STENCIL = 0;
    public static final int TYPE_PART_BUILDER = 1;
    public static final int TYPE_TOOL_STATION = 2;
    public static final int TYPE_TOOL_FORGE = 3;

    public final int tableType;
    private Icon iconTop;
    private Icon iconSide;
    private Icon iconBottom;

    public BlockTinkerTable(int id, int tableType, String key, String topTex) {
        super(id, tableType == TYPE_TOOL_FORGE ? Material.iron : Material.wood, new BlockConstants().setNeverHidesAdjacentFaces());
        this.tableType = tableType;
        this.setUnlocalizedName("tconstruct." + key);
        this.setTextureName(topTex);
        this.setHardness(tableType == TYPE_TOOL_FORGE ? 3.5f : 2.0f);
        this.setResistance(tableType == TYPE_TOOL_FORGE ? 12.0f : 5.0f);
        this.setCreativeTab(TinkerCreativeTabs.generalTab());
    }

    @Override
    public boolean isValidMetadata(int meta) { return meta == 0; }

    @Override
    public String getMetadataNotes() { return "0=default"; }

    @Override
    public boolean isStandardFormCube(boolean[] is_standard_form_cube, int metadata) { return false; }

    @Override
    public void registerIcons(IconRegister reg) {
        this.iconTop = reg.registerIcon(this.getTextureName());
        this.iconSide = reg.registerIcon("tconstruct:table_side");
        this.iconBottom = reg.registerIcon(this.tableType == TYPE_TOOL_FORGE ? "iron_block" : "planks_oak");
        this.blockIcon = this.iconSide;
    }

    @Override
    public Icon getIcon(int side, int meta) {
        if (side == 1) return this.iconTop;
        if (side == 0) return this.iconBottom;
        return this.iconSide;
    }

    @Override
    public TileEntity createNewTileEntity(World world) {
        return new TileTinkerTable(this.tableType);
    }

    @Override
    public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, EnumFace face, float dx, float dy, float dz) {
        if (world.isRemote) return true;
        TileEntity te = world.getBlockTileEntity(x, y, z);
        if (!(te instanceof TileTinkerTable)) return false;
        TileTinkerTable tile = (TileTinkerTable) te;
        tile.tableType = this.tableType;
        String marker = "TCON2|T" + this.tableType + "@" + x + "," + y + "," + z;
        tile.setCustomInvName(marker);
        player.displayGUIChest(x, y, z, tile);
        if (player instanceof ServerPlayer && player.openContainer instanceof ContainerChest) {
            ServerPlayer sp = (ServerPlayer) player;
            Container old = player.openContainer;
            old.removeCraftingFromCrafters(sp);
            ContainerTinkerTable custom = new ContainerTinkerTable(player, tile);
            custom.windowId = old.windowId;
            player.openContainer = custom;
            custom.addCraftingToCrafters(sp);
        }
        return true;
    }

    @Override
    public void breakBlock(World world, int x, int y, int z, int blockId, int meta) {
        if (!world.isRemote) {
            TileEntity te = world.getBlockTileEntity(x, y, z);
            if (te instanceof TileTinkerTable) {
                TileTinkerTable tile = (TileTinkerTable) te;
                for (int i = 0; i < 6; i++) { // don't drop preview output slot 6
                    ItemStack st = tile.getStackInSlot(i);
                    if (st != null) {
                        EntityItem ei = new EntityItem(world, x + 0.5, y + 0.5, z + 0.5, st.copy());
                        ei.delayBeforeCanPickup = 10;
                        world.spawnEntityInWorld(ei);
                    }
                }
                tile.destroyInventory();
            }
        }
        super.breakBlock(world, x, y, z, blockId, meta);
    }
}

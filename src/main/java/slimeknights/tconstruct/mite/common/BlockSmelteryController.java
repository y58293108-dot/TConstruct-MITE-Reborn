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
import net.minecraft.ChatMessageComponent;
import net.minecraft.Container;
import net.minecraft.ContainerChest;
import net.minecraft.Entity;
import net.minecraft.EntityItem;
import net.minecraft.EntityPlayer;
import net.minecraft.EnumChatFormatting;
import net.minecraft.EnumFace;
import net.minecraft.Icon;
import net.minecraft.IconRegister;
import net.minecraft.ItemStack;
import net.minecraft.Material;
import net.minecraft.MathHelper;
import net.minecraft.ServerPlayer;
import net.minecraft.TileEntity;
import net.minecraft.World;

public class BlockSmelteryController extends BlockContainer {
    private Icon iconFrontActive;
    private Icon iconFrontInactive;
    private Icon iconBrick;

    public BlockSmelteryController(int id) {
        super(id, Material.stone, new BlockConstants());
        this.setUnlocalizedName("tconstruct.smeltery_controller");
        this.setTextureName("tconstruct:smeltery/smeltery_inactive");
        this.setHardness(3.5f);
        this.setResistance(15.0f);
        this.setCreativeTab(TinkerCreativeTabs.generalTab());
    }

    @Override
    public boolean isValidMetadata(int meta) {
        return meta >= 0 && meta <= 15;
    }

    @Override
    public String getMetadataNotes() {
        return "bits 0..2=facing(2..5), bit 3=active";
    }

    @Override
    public ItemStack createStackedBlock(int meta) {
        return new ItemStack(this, 1, 0);
    }

    @Override
    public int getMetadataForPlacement(World world, int x, int y, int z, ItemStack stack, Entity entity,
                                       EnumFace face, float dx, float dy, float dz) {
        if (entity == null) return 3;
        int h = MathHelper.floor_double((double) (entity.rotationYaw * 4.0f / 360.0f) + 0.5) & 3;
        switch (h) {
            case 0: return 2; // North (-Z)
            case 1: return 5; // East (+X)
            case 2: return 3; // South (+Z)
            default: return 4; // West (-X)
        }
    }

    public static int getFacing(int meta) {
        int f = meta & 7;
        return (f >= 2 && f <= 5) ? f : 3;
    }

    public static boolean isActiveMeta(int meta) {
        return (meta & 8) != 0;
    }

    @Override
    public void registerIcons(IconRegister reg) {
        this.iconFrontActive = reg.registerIcon("tconstruct:smeltery/smeltery_active");
        this.iconFrontInactive = reg.registerIcon("tconstruct:smeltery/smeltery_inactive");
        this.iconBrick = reg.registerIcon("tconstruct:smeltery/seared_brick");
        this.blockIcon = this.iconFrontInactive;
    }

    @Override
    public Icon getIcon(int side, int meta) {
        // In inventory (meta == 0), side 3 shows inactive front
        if (meta == 0) {
            return side == 3 ? this.iconFrontInactive : this.iconBrick;
        }
        int facing = getFacing(meta);
        if (side == facing) {
            return isActiveMeta(meta) ? this.iconFrontActive : this.iconFrontInactive;
        }
        return this.iconBrick;
    }

    @Override
    public TileEntity createNewTileEntity(World world) {
        return new TileSmeltery();
    }

    @Override
    public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, EnumFace face, float dx, float dy, float dz) {
        if (world.isRemote) return true;
        TileEntity te = world.getBlockTileEntity(x, y, z);
        if (!(te instanceof TileSmeltery)) return false;
        TileSmeltery tile = (TileSmeltery) te;
        tile.validateStructureNow();
        if (!tile.structureValid) {
            player.sendChatToPlayer(ChatMessageComponent.createFromText(
                    EnumChatFormatting.RED + "[冶炼炉未成型] " + EnumChatFormatting.YELLOW + tile.structureStatusMsg));
            return true;
        }
        tile.setCustomInvName("TCON2|Smeltery@" + x + "," + y + "," + z);
        player.displayGUIChest(x, y, z, tile);
        if (player instanceof ServerPlayer && player.openContainer instanceof ContainerChest) {
            ServerPlayer sp = (ServerPlayer) player;
            Container old = player.openContainer;
            old.removeCraftingFromCrafters(sp);
            ContainerSmeltery custom = new ContainerSmeltery(player, tile);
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
            if (te instanceof TileSmeltery) {
                TileSmeltery tile = (TileSmeltery) te;
                for (int i = 0; i < tile.getSizeInventory(); i++) {
                    ItemStack st = tile.getStackInSlot(i);
                    if (st != null) {
                        EntityItem ei = new EntityItem(world, x + 0.5, y + 0.5, z + 0.5, st.copy());
                        ei.delayBeforeCanPickup = 10;
                        world.spawnEntityInWorld(ei);
                    }
                }
                for (ItemStack extra : tile.extraCavityItems) {
                    if (extra != null && extra.stackSize > 0) {
                        EntityItem ei = new EntityItem(world, x + 0.5, y + 0.5, z + 0.5, extra.copy());
                        ei.delayBeforeCanPickup = 10;
                        world.spawnEntityInWorld(ei);
                    }
                }
                tile.destroyInventory();
            }
        }
        super.breakBlock(world, x, y, z, blockId, meta);
    }

    @Override
    public int dropBlockAsEntityItem(net.minecraft.BlockBreakInfo info) {
        if (info != null && info.world != null && !info.world.isRemote) {
            EntityItem ei = new EntityItem(info.world, info.drop_x + 0.5, info.drop_y + 0.5, info.drop_z + 0.5,
                    new ItemStack(this, 1, 0));
            ei.delayBeforeCanPickup = 10;
            info.world.spawnEntityInWorld(ei);
            return 1;
        }
        return 0;
    }
}

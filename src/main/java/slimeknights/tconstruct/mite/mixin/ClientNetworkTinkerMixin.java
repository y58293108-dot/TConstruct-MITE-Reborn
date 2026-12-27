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

import net.minecraft.GuiChest;
import net.minecraft.Minecraft;
import net.minecraft.NetClientHandler;
import net.minecraft.Packet100OpenWindow;
import net.minecraft.Packet132TileEntityData;
import net.minecraft.TileEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import slimeknights.tconstruct.mite.client.gui.GuiSmeltery;
import slimeknights.tconstruct.mite.client.gui.GuiTinkerTable;
import slimeknights.tconstruct.mite.common.BlockDryingRack;
import slimeknights.tconstruct.mite.common.ContainerSmeltery;
import slimeknights.tconstruct.mite.common.ContainerTinkerTable;
import slimeknights.tconstruct.mite.common.TileSmeltery;
import slimeknights.tconstruct.mite.common.TileSmelteryPart;
import slimeknights.tconstruct.mite.common.TileTinkerTable;

@Mixin(NetClientHandler.class)
public abstract class ClientNetworkTinkerMixin {
    @Shadow private Minecraft mc;

    @Inject(method = "handleTileEntityData", at = @At("HEAD"), cancellable = true)
    private void tcon2$syncTinkerTiles(Packet132TileEntityData pkt, CallbackInfo ci) {
        if (pkt == null || pkt.actionType != 77 || pkt.data == null || this.mc == null || this.mc.theWorld == null) {
            return;
        }
        TileEntity te = this.mc.theWorld.getBlockTileEntity(pkt.xPosition, pkt.yPosition, pkt.zPosition);
        if (te instanceof TileSmeltery || te instanceof TileSmelteryPart || te instanceof BlockDryingRack.TileDryingRack) {
            te.readFromNBT(pkt.data);
            this.mc.theWorld.markBlockForRenderUpdate(pkt.xPosition, pkt.yPosition, pkt.zPosition);
            ci.cancel();
        }
    }

    @Inject(method = "handleOpenWindow", at = @At("RETURN"))
    private void tcon2$openCustomTinkerGuis(Packet100OpenWindow pkt, CallbackInfo ci) {
        if (pkt == null || pkt.inventoryType != 0 || pkt.windowTitle == null || this.mc == null || this.mc.thePlayer == null) {
            return;
        }
        if (!(this.mc.currentScreen instanceof GuiChest)) return;
        String t = pkt.windowTitle;

        if (t.startsWith("TCON2|T") && t.indexOf('@') == 8) {
            int tableType = t.charAt(7) - '0';
            TileTinkerTable tile = null;
            try {
                String[] p = t.substring(9).split(",");
                int x = Integer.parseInt(p[0]), y = Integer.parseInt(p[1]), z = Integer.parseInt(p[2]);
                if (this.mc.theWorld != null) {
                    TileEntity te = this.mc.theWorld.getBlockTileEntity(x, y, z);
                    if (te instanceof TileTinkerTable) tile = (TileTinkerTable) te;
                }
            } catch (Throwable ignored) {}
            if (tile == null) tile = new TileTinkerTable(tableType);
            tile.tableType = tableType;
            ContainerTinkerTable c = new ContainerTinkerTable(this.mc.thePlayer, tile);
            c.windowId = pkt.windowId;
            this.mc.thePlayer.openContainer = c;
            this.mc.displayGuiScreen(new GuiTinkerTable(c));
        } else if (t.startsWith("TCON2|Smeltery@")) {
            TileSmeltery tile = null;
            try {
                String[] p = t.substring(t.indexOf('@') + 1).split(",");
                int x = Integer.parseInt(p[0]), y = Integer.parseInt(p[1]), z = Integer.parseInt(p[2]);
                if (this.mc.theWorld != null) {
                    TileEntity te = this.mc.theWorld.getBlockTileEntity(x, y, z);
                    if (te instanceof TileSmeltery) tile = (TileSmeltery) te;
                }
            } catch (Throwable ignored) {}
            if (tile == null) tile = new TileSmeltery();
            ContainerSmeltery c = new ContainerSmeltery(this.mc.thePlayer, tile);
            c.windowId = pkt.windowId;
            this.mc.thePlayer.openContainer = c;
            this.mc.displayGuiScreen(new GuiSmeltery(c));
        }
    }
}

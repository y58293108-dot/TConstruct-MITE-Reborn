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
package slimeknights.tconstruct.mite.client;

import net.minecraft.Block;
import net.minecraft.Icon;
import net.minecraft.Item;
import net.minecraft.ItemBlock;
import net.minecraft.ItemRenderer;
import net.minecraft.ItemStack;
import net.minecraft.Minecraft;
import net.minecraft.OpenGlHelper;
import net.minecraft.RenderBlocks;
import net.minecraft.Tessellator;
import net.minecraft.TextureMap;
import net.minecraft.TileEntity;
import net.minecraft.World;
import org.lwjgl.opengl.GL11;
import slimeknights.tconstruct.mite.common.BlockDryingRack;
import slimeknights.tconstruct.mite.common.BlockSmelteryPart;
import slimeknights.tconstruct.mite.common.BlockTinkerTable;
import slimeknights.tconstruct.mite.common.ContainerSmeltery;
import slimeknights.tconstruct.mite.common.IMultiLayerItem;
import slimeknights.tconstruct.mite.common.TinkerContent;
import slimeknights.tconstruct.mite.common.TileSmeltery;
import slimeknights.tconstruct.mite.common.TileSmelteryPart;

import java.util.ArrayList;
import java.util.List;

public final class TinkerBlockRenderHelper {
    private static final RenderBlocks ITEM_BLOCK_RENDERER = new RenderBlocks();

    private TinkerBlockRenderHelper() {}

    // ================= WORLD BLOCK 3D GEOMETRY =================
    public static boolean renderWorldBlock(RenderBlocks rb, Block block, int x, int y, int z) {
        if (block instanceof BlockTinkerTable) {
            boxWorld(rb, block, x, y, z, 0.0, 0.75, 0.0, 1.0, 1.0, 1.0);
            boxWorld(rb, block, x, y, z, 0.0, 0.0, 0.0, 0.25, 0.75, 0.25);
            boxWorld(rb, block, x, y, z, 0.75, 0.0, 0.0, 1.0, 0.75, 0.25);
            boxWorld(rb, block, x, y, z, 0.0, 0.0, 0.75, 0.25, 0.75, 1.0);
            boxWorld(rb, block, x, y, z, 0.75, 0.0, 0.75, 1.0, 0.75, 1.0);
            rb.setRenderBounds(0.0, 0.0, 0.0, 1.0, 1.0, 1.0);
            return true;
        }
        if (block instanceof BlockSmelteryPart) {
            BlockSmelteryPart sp = (BlockSmelteryPart) block;
            if (sp.partType == BlockSmelteryPart.PART_SEARED_TANK) {
                int lavaMb = 0;
                if (rb.blockAccess != null) {
                    TileEntity te = rb.blockAccess.getBlockTileEntity(x, y, z);
                    if (te instanceof TileSmelteryPart) lavaMb = ((TileSmelteryPart) te).lavaMb;
                }
                if (lavaMb > 0 && Block.lavaStill != null) {
                    double frac = Math.min(1.0, lavaMb / (double) TileSmelteryPart.TANK_CAPACITY_MB);
                    double topY = 0.0625 + 0.875 * frac;
                    boxWorld(rb, Block.lavaStill, x, y, z, 0.0625, 0.0625, 0.0625, 0.9375, topY, 0.9375);
                }
                boxWorld(rb, block, x, y, z, 0.0, 0.0, 0.0, 1.0, 1.0, 1.0);
                rb.setRenderBounds(0.0, 0.0, 0.0, 1.0, 1.0, 1.0);
                return true;
            }
            if (sp.partType == BlockSmelteryPart.PART_FAUCET) {
                int meta = rb.blockAccess != null ? rb.blockAccess.getBlockMetadata(x, y, z) : 3;
                renderFaucetBoxes(rb, block, x, y, z, meta, false);
                sp.setBlockBoundsBasedOnStateAndNeighbors(rb.blockAccess, x, y, z);
                return true;
            }
            if (sp.partType == BlockSmelteryPart.PART_CASTING_TABLE) {
                renderCastingTableBoxes(rb, block, x, y, z, false);
                rb.setRenderBounds(0.0, 0.0, 0.0, 1.0, 1.0, 1.0);
                return true;
            }
            if (sp.partType == BlockSmelteryPart.PART_CASTING_BASIN) {
                renderCastingBasinBoxes(rb, block, x, y, z, false);
                rb.setRenderBounds(0.0, 0.0, 0.0, 1.0, 1.0, 1.0);
                return true;
            }
        }
        return false;
    }

    // ================= INVENTORY / HELD 3D ITEM BLOCK GEOMETRY =================
    public static boolean renderItemBlock(RenderBlocks rb, Block block, int meta, float brightness) {
        if (block instanceof BlockTinkerTable) {
            GL11.glPushMatrix();
            GL11.glTranslatef(-0.5f, -0.5f, -0.5f);
            boxItem(rb, block, meta, 0.0, 0.75, 0.0, 1.0, 1.0, 1.0);
            boxItem(rb, block, meta, 0.0, 0.0, 0.0, 0.25, 0.75, 0.25);
            boxItem(rb, block, meta, 0.75, 0.0, 0.0, 1.0, 0.75, 0.25);
            boxItem(rb, block, meta, 0.0, 0.0, 0.75, 0.25, 0.75, 1.0);
            boxItem(rb, block, meta, 0.75, 0.0, 0.75, 1.0, 0.75, 1.0);
            GL11.glPopMatrix();
            rb.setRenderBounds(0.0, 0.0, 0.0, 1.0, 1.0, 1.0);
            return true;
        }
        if (block instanceof BlockSmelteryPart) {
            BlockSmelteryPart sp = (BlockSmelteryPart) block;
            if (sp.partType == BlockSmelteryPart.PART_FAUCET) {
                GL11.glPushMatrix();
                GL11.glTranslatef(-0.5f, -0.5f, -0.5f);
                renderFaucetBoxes(rb, block, 0, 0, 0, 3, true);
                GL11.glPopMatrix();
                rb.setRenderBounds(0.0, 0.0, 0.0, 1.0, 1.0, 1.0);
                return true;
            }
            if (sp.partType == BlockSmelteryPart.PART_CASTING_TABLE) {
                GL11.glPushMatrix();
                GL11.glTranslatef(-0.5f, -0.5f, -0.5f);
                renderCastingTableBoxes(rb, block, 0, 0, 0, true);
                GL11.glPopMatrix();
                rb.setRenderBounds(0.0, 0.0, 0.0, 1.0, 1.0, 1.0);
                return true;
            }
            if (sp.partType == BlockSmelteryPart.PART_CASTING_BASIN) {
                GL11.glPushMatrix();
                GL11.glTranslatef(-0.5f, -0.5f, -0.5f);
                renderCastingBasinBoxes(rb, block, 0, 0, 0, true);
                GL11.glPopMatrix();
                rb.setRenderBounds(0.0, 0.0, 0.0, 1.0, 1.0, 1.0);
                return true;
            }
        }
        return false;
    }

    private static void renderCastingTableBoxes(RenderBlocks rb, Block b, int x, int y, int z, boolean item) {
        emitBox(rb, b, x, y, z, item, 0.0, 0.0, 0.0, 0.25, 0.625, 0.25);
        emitBox(rb, b, x, y, z, item, 0.75, 0.0, 0.0, 1.0, 0.625, 0.25);
        emitBox(rb, b, x, y, z, item, 0.0, 0.0, 0.75, 0.25, 0.625, 1.0);
        emitBox(rb, b, x, y, z, item, 0.75, 0.0, 0.75, 1.0, 0.625, 1.0);
        emitBox(rb, b, x, y, z, item, 0.0, 0.625, 0.0, 1.0, 0.9375, 1.0);
        emitBox(rb, b, x, y, z, item, 0.0, 0.9375, 0.0, 1.0, 1.0, 0.0625);
        emitBox(rb, b, x, y, z, item, 0.0, 0.9375, 0.9375, 1.0, 1.0, 1.0);
        emitBox(rb, b, x, y, z, item, 0.0, 0.9375, 0.0625, 0.0625, 1.0, 0.9375);
        emitBox(rb, b, x, y, z, item, 0.9375, 0.9375, 0.0625, 1.0, 1.0, 0.9375);
    }

    private static void renderCastingBasinBoxes(RenderBlocks rb, Block b, int x, int y, int z, boolean item) {
        emitBox(rb, b, x, y, z, item, 0.0, 0.0, 0.0, 0.25, 0.125, 0.25);
        emitBox(rb, b, x, y, z, item, 0.75, 0.0, 0.0, 1.0, 0.125, 0.25);
        emitBox(rb, b, x, y, z, item, 0.0, 0.0, 0.75, 0.25, 0.125, 1.0);
        emitBox(rb, b, x, y, z, item, 0.75, 0.0, 0.75, 1.0, 0.125, 1.0);
        emitBox(rb, b, x, y, z, item, 0.0, 0.125, 0.0, 1.0, 0.25, 1.0);
        emitBox(rb, b, x, y, z, item, 0.0, 0.25, 0.0, 1.0, 1.0, 0.125);
        emitBox(rb, b, x, y, z, item, 0.0, 0.25, 0.875, 1.0, 1.0, 1.0);
        emitBox(rb, b, x, y, z, item, 0.0, 0.25, 0.125, 0.125, 1.0, 0.875);
        emitBox(rb, b, x, y, z, item, 0.875, 0.25, 0.125, 1.0, 1.0, 0.875);
    }

    private static void renderFaucetBoxes(RenderBlocks rb, Block b, int x, int y, int z, int meta, boolean item) {
        switch (meta) {
            case 2: // Points North (-Z), attached to +Z wall
                emitBox(rb, b, x, y, z, item, 0.25, 0.25, 0.375, 0.75, 0.375, 1.0);
                emitBox(rb, b, x, y, z, item, 0.25, 0.375, 0.375, 0.375, 0.625, 1.0);
                emitBox(rb, b, x, y, z, item, 0.625, 0.375, 0.375, 0.75, 0.625, 1.0);
                break;
            case 4: // Points West (-X), attached to +X wall
                emitBox(rb, b, x, y, z, item, 0.375, 0.25, 0.25, 1.0, 0.375, 0.75);
                emitBox(rb, b, x, y, z, item, 0.375, 0.375, 0.25, 1.0, 0.625, 0.375);
                emitBox(rb, b, x, y, z, item, 0.375, 0.375, 0.625, 1.0, 0.625, 0.75);
                break;
            case 5: // Points East (+X), attached to -X wall
                emitBox(rb, b, x, y, z, item, 0.0, 0.25, 0.25, 0.625, 0.375, 0.75);
                emitBox(rb, b, x, y, z, item, 0.0, 0.375, 0.25, 0.625, 0.625, 0.375);
                emitBox(rb, b, x, y, z, item, 0.0, 0.375, 0.625, 0.625, 0.625, 0.75);
                break;
            default: // 3: Points South (+Z), attached to -Z wall
                emitBox(rb, b, x, y, z, item, 0.25, 0.25, 0.0, 0.75, 0.375, 0.625);
                emitBox(rb, b, x, y, z, item, 0.25, 0.375, 0.0, 0.375, 0.625, 0.625);
                emitBox(rb, b, x, y, z, item, 0.625, 0.375, 0.0, 0.75, 0.625, 0.625);
                break;
        }
    }

    private static void emitBox(RenderBlocks rb, Block b, int x, int y, int z, boolean item,
                                double x0, double y0, double z0, double x1, double y1, double z1) {
        if (item) boxItem(rb, b, 0, x0, y0, z0, x1, y1, z1);
        else boxWorld(rb, b, x, y, z, x0, y0, z0, x1, y1, z1);
    }

    private static void boxWorld(RenderBlocks rb, Block b, int x, int y, int z,
                                 double x0, double y0, double z0, double x1, double y1, double z1) {
        rb.setRenderBounds(x0, y0, z0, x1, y1, z1);
        rb.renderStandardBlock(b, x, y, z);
    }

    private static void boxItem(RenderBlocks rb, Block b, int meta,
                                double x0, double y0, double z0, double x1, double y1, double z1) {
        rb.setRenderBounds(x0, y0, z0, x1, y1, z1);
        Tessellator t = Tessellator.instance;
        t.startDrawingQuads();
        t.setNormal(0.0f, -1.0f, 0.0f);
        rb.renderFaceYNeg(b, 0.0, 0.0, 0.0, b.getIcon(0, meta));
        t.draw();
        t.startDrawingQuads();
        t.setNormal(0.0f, 1.0f, 0.0f);
        rb.renderFaceYPos(b, 0.0, 0.0, 0.0, b.getIcon(1, meta));
        t.draw();
        t.startDrawingQuads();
        t.setNormal(0.0f, 0.0f, -1.0f);
        rb.renderFaceZNeg(b, 0.0, 0.0, 0.0, b.getIcon(2, meta));
        t.draw();
        t.startDrawingQuads();
        t.setNormal(0.0f, 0.0f, 1.0f);
        rb.renderFaceZPos(b, 0.0, 0.0, 0.0, b.getIcon(3, meta));
        t.draw();
        t.startDrawingQuads();
        t.setNormal(-1.0f, 0.0f, 0.0f);
        rb.renderFaceXNeg(b, 0.0, 0.0, 0.0, b.getIcon(4, meta));
        t.draw();
        t.startDrawingQuads();
        t.setNormal(1.0f, 0.0f, 0.0f);
        rb.renderFaceXPos(b, 0.0, 0.0, 0.0, b.getIcon(5, meta));
        t.draw();
    }

    private static int resolveMoltenRgb(int pourColor, String fluid) {
        if ((pourColor & 0xFFFFFF) != 0) return pourColor & 0xFFFFFF;
        if (fluid != null && !fluid.isEmpty()) {
            int code = ContainerSmeltery.encodeFluidKey(fluid);
            if (code >= 0) {
                int c = ContainerSmeltery.decodeFluidColor(code) & 0xFFFFFF;
                if (c != 0) return c;
            }
        }
        return 0xFF7718;
    }

    private static Icon getMoltenStillIcon() {
        if (BlockSmelteryPart.iconMoltenStill != null) return BlockSmelteryPart.iconMoltenStill;
        return Block.lavaStill != null ? Block.lavaStill.getIcon(0, 0) : null;
    }

    private static Icon getMoltenFlowIcon() {
        if (BlockSmelteryPart.iconMoltenFlow != null) return BlockSmelteryPart.iconMoltenFlow;
        if (BlockSmelteryPart.iconMoltenStill != null) return BlockSmelteryPart.iconMoltenStill;
        return Block.lavaMoving != null ? Block.lavaMoving.getIcon(0, 0) : null;
    }

    // ================= TILE ENTITY 3D DYNAMIC OVERLAYS =================
    public static void renderTileOverlay(TileEntity te, double rx, double ry, double rz, float partial) {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc == null || mc.getTextureManager() == null) return;

        if (te instanceof BlockDryingRack.TileDryingRack) {
            BlockDryingRack.TileDryingRack rack = (BlockDryingRack.TileDryingRack) te;
            if (rack.hanging != null) {
                GL11.glPushMatrix();
                GL11.glTranslated(rx + 0.5, ry + 0.42, rz + 0.5);
                GL11.glScalef(0.65f, 0.65f, 0.65f);
                GL11.glTranslatef(-0.5f, -0.5f, 0.0f);
                draw3DItemStack(mc, rack.hanging);
                GL11.glPopMatrix();
            }
            return;
        }

        if (te instanceof TileSmeltery) {
            renderSmelteryPitOverlay(mc, (TileSmeltery) te, rx, ry, rz);
            return;
        }

        if (!(te instanceof TileSmelteryPart)) return;
        TileSmelteryPart sp = (TileSmelteryPart) te;
        int pt = sp.partType;
        if (te.getBlockType() instanceof BlockSmelteryPart) {
            pt = ((BlockSmelteryPart) te.getBlockType()).partType;
        }

        // 0. Seared Tank 2000°C Blazing Lava Golden-Cyan Superheated Core Glow!
        if (pt == BlockSmelteryPart.PART_SEARED_TANK && sp.blazingLavaMb > 0) {
            Icon stillIcon = getMoltenStillIcon();
            double frac = Math.min(1.0, Math.max(0.25, sp.blazingLavaMb / (double) TileSmelteryPart.TANK_CAPACITY_MB));
            double topY = 0.065 + 0.87 * frac;
            GL11.glPushMatrix();
            GL11.glTranslated(rx, ry, rz);
            drawTexturedMoltenBox(mc, stillIcon, 0xFFD54F, 0.058, 0.060, 0.058, 0.942, topY, 0.942, 0.72f, 1.18f, 240);
            drawTexturedMoltenBox(mc, stillIcon, 0x64F0FF, 0.22, 0.10, 0.22, 0.78, Math.max(0.16, topY - 0.04), 0.78, 0.82f, 1.25f, 240);
            GL11.glPopMatrix();
            return;
        }

        // 1. Seared Faucet Animated Molten Pouring Stream + Lip Cascade + Full-Depth Waterfall + Impact Splash!
        if (pt == BlockSmelteryPart.PART_FAUCET && sp.faucetStreamTicks > 0) {
            renderFaucetPouringAnimation(mc, sp, rx, ry, rz, partial);
            return;
        }

        // 2. Casting Table 3D Mold + Solidifying Preview + 2-Phase Rising/Quenching Molten Sheet!
        if (pt == BlockSmelteryPart.PART_CASTING_TABLE) {
            renderCastingTableAnimation(mc, sp, rx, ry, rz, partial);
            return;
        }

        // 3. Casting Basin 3D Block/Item + Solidifying Preview + 2-Phase Rising/Quenching Deep Molten Pool!
        if (pt == BlockSmelteryPart.PART_CASTING_BASIN) {
            renderCastingBasinAnimation(mc, sp, rx, ry, rz, partial);
        }
    }

    private static void renderFaucetPouringAnimation(Minecraft mc, TileSmelteryPart sp,
                                                     double rx, double ry, double rz, float partial) {
        World w = sp.getWorldObj();
        int meta = w != null ? w.getBlockMetadata(sp.xCoord, sp.yCoord, sp.zCoord) : 3;
        int rgb = resolveMoltenRgb(sp.pourColor, sp.pouringFluid);
        Icon flowIcon = getMoltenFlowIcon();
        Icon stillIcon = getMoltenStillIcon();

        // Determine exact live rising liquid surface inside the Casting Table or Casting Basin directly below!
        double targetSurfaceY = -0.10;
        if (w != null) {
            int belowId = w.getBlockId(sp.xCoord, sp.yCoord - 1, sp.zCoord);
            TileEntity belowTe = w.getBlockTileEntity(sp.xCoord, sp.yCoord - 1, sp.zCoord);
            float fillFrac = (belowTe instanceof TileSmelteryPart)
                    ? ((TileSmelteryPart) belowTe).getFillFraction(partial) : 0.0f;
            if (TinkerContent.castingBasin != null && belowId == TinkerContent.castingBasin.blockID) {
                // Basin floor is y_below + 0.251 => local y = -0.749, rising smoothly up to -0.039!
                targetSurfaceY = -1.0 + (0.251 + 0.710 * fillFrac);
            } else if (TinkerContent.castingTable != null && belowId == TinkerContent.castingTable.blockID) {
                // Table recess floor is y_below + 0.938 => local y = -0.062, rising smoothly up to -0.006!
                targetSurfaceY = -1.0 + (0.938 + 0.056 * fillFrac);
            }
        }

        float rem = Math.max(0.05f, sp.faucetStreamTicks - partial);
        float maxT = Math.max(rem, sp.faucetMaxStreamTicks > 0 ? (float) sp.faucetMaxStreamTicks : 36.0f);
        float elapsed = Math.max(0.0f, maxT - rem);
        float time = (w != null ? (w.getTotalWorldTime() & 1023L) : 0L) + partial;

        // Valve opening (first 3.5 ticks) & smooth tapering shutoff (final 6.0 ticks) + organic liquid pulse!
        float horizReach = Math.min(1.0f, elapsed / 1.4f);
        float dropReach = elapsed <= 1.0f ? 0.0f : Math.min(1.0f, (elapsed - 1.0f) / 2.4f);
        float taper = rem < 6.0f ? (0.24f + 0.76f * (rem / 6.0f)) : 1.0f;
        float pulse = 1.0f + 0.045f * (float) Math.sin(time * 0.65f);

        double hw = 0.122 * Math.min(1.0f, 0.35f + 0.65f * taper); // Trough inner half-width (max 0.122 inside 0.375..0.625)
        double hh = (0.045 + 0.115 * taper) * pulse;               // Trough stream thickness above y=0.376
        double vw = (0.066 * taper) * pulse;                       // Falling waterfall half-width

        // Compute non-clipping trough channel & front-lip cascade coordinates for all 4 directions!
        // Notice: Faucet trough floor ends at 0.375 (meta 2/4) or 0.625 (meta 3/5), so placing the waterfall
        // center at 0.325 / 0.675 makes it pour cleanly OVER the front spout mouth without clipping the stone bottom,
        // while staying well inside BOTH Table [0.064..0.936] and Basin [0.126..0.874]!
        double hx0, hx1, hz0, hz1;
        double sx0, sx1, sz0, sz1;
        double splashCx = 0.5, splashCz = 0.5;

        if (meta == 2) { // Attached +Z, pours North (-Z), lip at z = 0.375
            hx0 = 0.5 - hw; hx1 = 0.5 + hw;
            hz1 = 1.0;
            hz0 = 1.0 - (1.0 - (0.325 - vw)) * horizReach;
            splashCx = 0.5; splashCz = 0.325;
            sx0 = 0.5 - vw; sx1 = 0.5 + vw;
            sz0 = splashCz - vw; sz1 = Math.min(0.382, splashCz + vw);
        } else if (meta == 4) { // Attached +X, pours West (-X), lip at x = 0.375
            hz0 = 0.5 - hw; hz1 = 0.5 + hw;
            hx1 = 1.0;
            hx0 = 1.0 - (1.0 - (0.325 - vw)) * horizReach;
            splashCx = 0.325; splashCz = 0.5;
            sx0 = splashCx - vw; sx1 = Math.min(0.382, splashCx + vw);
            sz0 = 0.5 - vw; sz1 = 0.5 + vw;
        } else if (meta == 5) { // Attached -X, pours East (+X), lip at x = 0.625
            hz0 = 0.5 - hw; hz1 = 0.5 + hw;
            hx0 = 0.0;
            hx1 = (0.675 + vw) * horizReach;
            splashCx = 0.675; splashCz = 0.5;
            sx0 = Math.max(0.618, splashCx - vw); sx1 = splashCx + vw;
            sz0 = 0.5 - vw; sz1 = 0.5 + vw;
        } else { // meta == 3: Attached -Z, pours South (+Z), lip at z = 0.625
            hx0 = 0.5 - hw; hx1 = 0.5 + hw;
            hz0 = 0.0;
            hz1 = (0.675 + vw) * horizReach;
            splashCx = 0.5; splashCz = 0.675;
            sx0 = 0.5 - vw; sx1 = 0.5 + vw;
            sz0 = Math.max(0.618, splashCz - vw); sz1 = splashCz + vw;
        }

        GL11.glPushMatrix();
        GL11.glTranslated(rx, ry, rz);

        // A. Horizontal animated molten stream flowing inside the U-channel trough & bending over the spout lip!
        double troughTopY = 0.376 + hh;
        drawTexturedMoltenBox(mc, flowIcon, rgb, hx0, 0.376, hz0, hx1, troughTopY, hz1, 0.96f, 1.20f, 240);

        // B. Vertical animated falling waterfall (split cleanly at y = 0.0 so each segment's height <= 1.0 block for zero UV bleed!)
        if (dropReach > 0.01f) {
            double streamTopY = troughTopY - 0.005;
            double curBottomY = streamTopY - (streamTopY - targetSurfaceY) * dropReach;
            if (curBottomY < 0.0 && streamTopY > 0.0) {
                drawTexturedMoltenBox(mc, flowIcon, rgb, sx0, 0.0, sz0, sx1, streamTopY, sz1, 0.95f, 1.18f, 240);
                drawTexturedMoltenBox(mc, flowIcon, rgb, sx0, curBottomY, sz0, sx1, 0.0, sz1, 0.95f, 1.18f, 240);
            } else {
                drawTexturedMoltenBox(mc, flowIcon, rgb, sx0, curBottomY, sz0, sx1, streamTopY, sz1, 0.95f, 1.18f, 240);
            }

            // C. Bright pulsing molten splash / impact ripple ring right where the waterfall hits the rising molten pool!
            if (dropReach >= 0.96f) {
                double splashR = (0.115 + 0.028 * Math.sin(time * 0.95f)) * taper;
                double rx0 = Math.max(0.132, splashCx - splashR);
                double rx1 = Math.min(0.868, splashCx + splashR);
                double rz0 = Math.max(0.132, splashCz - splashR);
                double rz1 = Math.min(0.868, splashCz + splashR);
                drawTexturedMoltenBox(mc, stillIcon, rgb,
                        rx0, targetSurfaceY - 0.002, rz0,
                        rx1, targetSurfaceY + 0.018 * taper, rz1,
                        0.88f, 1.32f, 240);
            }
        }

        GL11.glPopMatrix();
    }

    private static void renderCastingTableAnimation(Minecraft mc, TileSmelteryPart sp,
                                                    double rx, double ry, double rz, float partial) {
        boolean casting = sp.isCastingInProgress();
        float quench = casting ? sp.getCoolingQuenchFraction(partial) : 0.0f;

        // 1. Existing 3D Cast / Template sitting in the Table recess (fades out only at end if single-use consumed mold)
        if (sp.moldStack != null && !(casting && sp.consumeMoldOnFinish && quench > 0.65f)) {
            GL11.glPushMatrix();
            GL11.glTranslated(rx + 0.5, ry + 0.945, rz + 0.5);
            GL11.glRotatef(90.0f, 1.0f, 0.0f, 0.0f);
            GL11.glScalef(0.78f, 0.78f, 0.60f);
            GL11.glTranslatef(-0.5f, -0.5f, -0.02f);
            draw3DItemStack(mc, sp.moldStack);
            GL11.glPopMatrix();
        }

        // 2. Finished 3D Output OR Solidifying Phase-2 Output emerging inside the cooling molten sheet!
        ItemStack previewOut = sp.outputStack != null ? sp.outputStack
                : (casting && sp.pendingOutput != null && sp.getCastProgress(partial) >= 0.48f ? sp.pendingOutput : null);
        if (previewOut != null) {
            GL11.glPushMatrix();
            GL11.glTranslated(rx + 0.5, ry + 0.962, rz + 0.5);
            GL11.glRotatef(90.0f, 1.0f, 0.0f, 0.0f);
            GL11.glScalef(0.74f, 0.74f, 0.70f);
            GL11.glTranslatef(-0.5f, -0.5f, -0.02f);
            draw3DItemStack(mc, previewOut);
            GL11.glPopMatrix();
        }

        // 3. 2-Phase Animated Molten Metal Sheet: rises smoothly in Phase 1 (0..64%), quenches & solidifies in Phase 2 (64..100%)!
        if (casting) {
            float fill = sp.getFillFraction(partial);
            int rgb = resolveMoltenRgb(sp.pourColor, sp.pouringFluid);
            double settle = 0.005 * quench;
            double topY = 0.939 + 0.055 * fill - settle;
            if (topY > 0.9385) {
                float heatBoost = 1.18f - 0.58f * quench;
                float alpha = 0.94f * (1.0f - 0.86f * quench * quench);
                int light = Math.max(150, Math.round(240.0f - 90.0f * quench));
                GL11.glPushMatrix();
                GL11.glTranslated(rx, ry, rz);
                drawTexturedMoltenBox(mc, getMoltenStillIcon(), rgb, 0.064, 0.938, 0.064, 0.936, topY, 0.936, alpha, heatBoost, light);
                GL11.glPopMatrix();
            }
        }
    }

    private static void renderCastingBasinAnimation(Minecraft mc, TileSmelteryPart sp,
                                                    double rx, double ry, double rz, float partial) {
        boolean casting = sp.isCastingInProgress();
        float quench = casting ? sp.getCoolingQuenchFraction(partial) : 0.0f;

        // 1. Finished Block/Item, Mold Block (e.g. Planks -> Lavawood), or Solidifying Phase-2 Block materializing inside!
        ItemStack show = sp.outputStack != null ? sp.outputStack
                : (casting && sp.pendingOutput != null && sp.getCastProgress(partial) >= 0.48f ? sp.pendingOutput : sp.moldStack);
        if (show != null) {
            float scaleGrow = (sp.outputStack == null && casting && show == sp.pendingOutput)
                    ? (0.85f + 0.15f * quench) : 1.0f;
            GL11.glPushMatrix();
            if (show.getItem() instanceof ItemBlock && show.itemID < Block.blocksList.length && Block.blocksList[show.itemID] != null) {
                GL11.glTranslated(rx + 0.5, ry + 0.60, rz + 0.5);
                float sc = 0.73f * scaleGrow;
                GL11.glScalef(sc, sc, sc);
                mc.getTextureManager().bindTexture(TextureMap.locationBlocksTexture);
                GL11.glColor4f(1.0f, 1.0f, 1.0f, 1.0f);
                ITEM_BLOCK_RENDERER.renderBlockAsItem(Block.blocksList[show.itemID], show.getItemSubtype(), 1.0f);
            } else {
                GL11.glTranslated(rx + 0.5, ry + 0.56, rz + 0.5);
                float sc = 0.68f * scaleGrow;
                GL11.glScalef(sc, sc, sc);
                GL11.glTranslatef(-0.5f, -0.5f, 0.0f);
                draw3DItemStack(mc, show);
            }
            GL11.glPopMatrix();
        }

        // 2. 2-Phase Deep Basin Molten Pool: rises smoothly from floor (0.251) to brim (0.961) in Phase 1, quenches in Phase 2!
        if (casting) {
            float fill = sp.getFillFraction(partial);
            int rgb = resolveMoltenRgb(sp.pourColor, sp.pouringFluid);
            double settle = 0.012 * quench;
            double topY = 0.252 + 0.709 * fill - settle;
            if (topY > 0.2515) {
                float heatBoost = 1.18f - 0.58f * quench;
                float alpha = 0.95f * (1.0f - 0.86f * quench * quench);
                int light = Math.max(150, Math.round(240.0f - 90.0f * quench));
                GL11.glPushMatrix();
                GL11.glTranslated(rx, ry, rz);
                drawTexturedMoltenBox(mc, getMoltenStillIcon(), rgb, 0.126, 0.251, 0.126, 0.874, topY, 0.874, alpha, heatBoost, light);
                GL11.glPopMatrix();
            }
        }
    }

    private static void renderSmelteryPitOverlay(Minecraft mc, TileSmeltery sm, double rx, double ry, double rz) {
        if (!sm.structureValid) return;
        int w = sm.maxWallX - sm.minWallX - 1;
        int d = sm.maxWallZ - sm.minWallZ - 1;
        int hLayers = sm.maxWallY - sm.minWallY;
        if (w <= 0 || d <= 0 || hLayers <= 0) return;

        // 1. Render 3D Ores / Ingots / Blocks sitting inside the Smeltery Pit Grid!
        List<ItemStack> toDraw = new ArrayList<>();
        for (int i = 0; i < 9; i++) {
            if (sm.slots[i] != null && sm.slots[i].stackSize > 0) toDraw.add(sm.slots[i]);
        }
        for (ItemStack ex : sm.extraCavityItems) {
            if (ex != null && ex.stackSize > 0) toDraw.add(ex);
        }
        int maxCells = w * d * hLayers;
        int baseBlockX = sm.minWallX + 1 - sm.xCoord;
        int baseBlockY = sm.minWallY + 1 - sm.yCoord;
        int baseBlockZ = sm.minWallZ + 1 - sm.zCoord;

        for (int idx = 0; idx < toDraw.size() && idx < maxCells; idx++) {
            ItemStack st = toDraw.get(idx);
            int layer = idx / (w * d);
            int rem = idx % (w * d);
            int cx = rem % w;
            int cz = rem / w;
            double px = rx + baseBlockX + cx + 0.5;
            double py = ry + baseBlockY + layer + 0.35;
            double pz = rz + baseBlockZ + cz + 0.5;

            GL11.glPushMatrix();
            if (st.getItem() instanceof ItemBlock && st.itemID < Block.blocksList.length && Block.blocksList[st.itemID] != null) {
                GL11.glTranslated(px, py + 0.08, pz);
                GL11.glScalef(0.58f, 0.58f, 0.58f);
                mc.getTextureManager().bindTexture(TextureMap.locationBlocksTexture);
                GL11.glColor4f(1.0f, 1.0f, 1.0f, 1.0f);
                ITEM_BLOCK_RENDERER.renderBlockAsItem(Block.blocksList[st.itemID], st.getItemSubtype(), 1.0f);
            } else {
                GL11.glTranslated(px, py, pz);
                GL11.glRotatef(90.0f, 1.0f, 0.0f, 0.0f);
                GL11.glScalef(0.62f, 0.62f, 0.62f);
                GL11.glTranslatef(-0.5f, -0.5f, 0.0f);
                draw3DItemStack(mc, st);
            }
            GL11.glPopMatrix();
        }

        // 2. Render 3D Stacked Animated Glowing Molten Metal Fluid Layers Rising Inside the Smeltery Pit!
        if (!sm.fluids.isEmpty()) {
            Icon stillIcon = getMoltenStillIcon();
            double floorY = baseBlockY + 0.005;
            double maxPitH = Math.max(0.95, hLayers - 0.02);
            double curY = floorY;
            int cap = Math.max(1440, sm.maxCapacityMb);

            GL11.glPushMatrix();
            GL11.glTranslated(rx, ry, rz);
            for (TileSmeltery.FluidEntry fe : sm.fluids) {
                if (fe == null || fe.amountMb <= 0) continue;
                double lh = Math.max(0.04, (fe.amountMb / (double) cap) * maxPitH);
                if (curY + lh > floorY + maxPitH) lh = (floorY + maxPitH) - curY;
                if (lh <= 0.003) break;
                int rgb = resolveMoltenRgb(0, fe.fluid);
                // Tile across each 1x1 cell in the w x d pit so 16x16 animated ripples stay crisp 1:1 pixel scale!
                for (int cx = 0; cx < w; cx++) {
                    for (int cz = 0; cz < d; cz++) {
                        double cx0 = baseBlockX + cx + (cx == 0 ? 0.004 : 0.0);
                        double cx1 = baseBlockX + cx + 1.0 - (cx == w - 1 ? 0.004 : 0.0);
                        double cz0 = baseBlockZ + cz + (cz == 0 ? 0.004 : 0.0);
                        double cz1 = baseBlockZ + cz + 1.0 - (cz == d - 1 ? 0.004 : 0.0);
                        drawTexturedMoltenBox(mc, stillIcon, rgb, cx0, curY, cz0, cx1, curY + lh, cz1, 0.90f, 1.12f, 240);
                    }
                }
                curY += lh;
            }
            GL11.glPopMatrix();
        }
    }

    private static void draw3DItemStack(Minecraft mc, ItemStack stack) {
        if (stack == null || stack.getItem() == null) return;
        Item item = stack.getItem();
        mc.getTextureManager().bindTexture(stack.getItemSpriteNumber() == 0
                ? TextureMap.locationBlocksTexture : TextureMap.locationItemsTexture);
        Tessellator tess = Tessellator.instance;
        GL11.glEnable(32826);
        if (item instanceof IMultiLayerItem) {
            IMultiLayerItem multi = (IMultiLayerItem) item;
            int n = multi.getLayerCount(stack);
            for (int i = 0; i < n; i++) {
                Icon ic = multi.getLayerIcon(stack, i);
                if (ic == null) continue;
                int rgb = multi.getLayerColor(stack, i);
                GL11.glColor4f(((rgb >> 16) & 255) / 255.0f, ((rgb >> 8) & 255) / 255.0f, (rgb & 255) / 255.0f, 1.0f);
                ItemRenderer.renderItemIn2D(tess, ic.getMaxU(), ic.getMinV(), ic.getMinU(), ic.getMaxV(),
                        ic.getIconWidth(), ic.getIconHeight(), 0.0625f);
            }
        } else {
            Icon ic = item.getIconFromSubtype(stack.getItemSubtype());
            if (ic != null) {
                int rgb = item.getColorFromItemStack(stack, 0);
                GL11.glColor4f(((rgb >> 16) & 255) / 255.0f, ((rgb >> 8) & 255) / 255.0f, (rgb & 255) / 255.0f, 1.0f);
                ItemRenderer.renderItemIn2D(tess, ic.getMaxU(), ic.getMinV(), ic.getMinU(), ic.getMaxV(),
                        ic.getIconWidth(), ic.getIconHeight(), 0.0625f);
            }
        }
        GL11.glColor4f(1.0f, 1.0f, 1.0f, 1.0f);
        GL11.glDisable(32826);
    }

    private static double clamp01(double v) {
        double f = v - Math.floor(v);
        if (f < 0.001 && v > 0.001) return 1.0;
        return Math.max(0.0, Math.min(1.0, f));
    }

    /**
     * Holy-GL4ES & Neodymium 100% Compatible Textured Fullbright Molten Renderer!
     * Keeps GL_TEXTURE_2D enabled on TextureMap.locationBlocksTexture with animated Tinkers' fluid Icon UVs
     * AND explicit lightmap coordinates (`setLightmapTextureCoords` + `Tessellator.setBrightness`) so GLES 2.0
     * shader conversion never drops untextured quads or darkens glowing molten metal!
     */
    private static void drawTexturedMoltenBox(Minecraft mc, Icon icon, int rgb,
                                              double x0, double y0, double z0,
                                              double x1, double y1, double z1,
                                              float alpha, float heatBoost, int lightCoord) {
        if (icon == null || x1 <= x0 || y1 <= y0 || z1 <= z0 || alpha <= 0.01f) return;

        mc.getTextureManager().bindTexture(TextureMap.locationBlocksTexture);

        float r = Math.min(1.0f, (((rgb >> 16) & 255) / 255.0f) * heatBoost);
        float g = Math.min(1.0f, (((rgb >> 8) & 255) / 255.0f) * heatBoost);
        float b = Math.min(1.0f, ((rgb & 255) / 255.0f) * heatBoost);

        boolean wasTex = GL11.glIsEnabled(GL11.GL_TEXTURE_2D);
        boolean wasLight = GL11.glIsEnabled(GL11.GL_LIGHTING);
        boolean wasBlend = GL11.glIsEnabled(GL11.GL_BLEND);
        boolean wasCull = GL11.glIsEnabled(GL11.GL_CULL_FACE);

        GL11.glEnable(GL11.GL_TEXTURE_2D);
        GL11.glDisable(GL11.GL_LIGHTING);
        GL11.glDisable(GL11.GL_CULL_FACE);
        GL11.glEnable(GL11.GL_BLEND);
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, (float) lightCoord, (float) lightCoord);

        double uMin = icon.getMinU();
        double uSpan = icon.getMaxU() - uMin;
        double vMin = icon.getMinV();
        double vSpan = icon.getMaxV() - vMin;

        // Sub-block proportional UVs strictly clamped inside [minU..maxU] x [minV..maxV] -> zero atlas bleeding!
        double fx0 = Math.max(0.0, Math.min(1.0, x0 - Math.floor(x0)));
        double fx1 = Math.max(fx0 + 0.02, Math.min(1.0, fx0 + (x1 - x0)));
        double fz0 = Math.max(0.0, Math.min(1.0, z0 - Math.floor(z0)));
        double fz1 = Math.max(fz0 + 0.02, Math.min(1.0, fz0 + (z1 - z0)));
        double fy0 = Math.max(0.0, Math.min(1.0, y0 - Math.floor(y0)));
        double fy1 = Math.max(fy0 + 0.02, Math.min(1.0, fy0 + (y1 - y0)));

        double ux0 = uMin + uSpan * fx0, ux1 = uMin + uSpan * fx1;
        double uz0 = uMin + uSpan * fz0, uz1 = uMin + uSpan * fz1;
        double vz0 = vMin + vSpan * fz0, vz1 = vMin + vSpan * fz1;
        double vy0 = vMin + vSpan * fy0, vy1 = vMin + vSpan * fy1;

        int packedLight = ((lightCoord & 255) << 16) | (lightCoord & 255);
        Tessellator t = Tessellator.instance;
        t.startDrawingQuads();
        t.setBrightness(packedLight);

        // Top glowing molten surface (+Y)
        t.setColorRGBA_F(Math.min(1.0f, r * 1.08f), Math.min(1.0f, g * 1.08f), Math.min(1.0f, b * 1.08f), alpha);
        t.addVertexWithUV(x0, y1, z1, ux0, vz1);
        t.addVertexWithUV(x1, y1, z1, ux1, vz1);
        t.addVertexWithUV(x1, y1, z0, ux1, vz0);
        t.addVertexWithUV(x0, y1, z0, ux0, vz0);

        // Bottom (-Y)
        t.setColorRGBA_F(r * 0.80f, g * 0.80f, b * 0.80f, alpha);
        t.addVertexWithUV(x0, y0, z0, ux0, vz0);
        t.addVertexWithUV(x1, y0, z0, ux1, vz0);
        t.addVertexWithUV(x1, y0, z1, ux1, vz1);
        t.addVertexWithUV(x0, y0, z1, ux0, vz1);

        // 4 Vertical Sides (+Z, -Z, -X, +X) with vertical V coordinate so molten_flow_16 flows downward!
        t.setColorRGBA_F(r * 0.95f, g * 0.95f, b * 0.95f, alpha);
        t.addVertexWithUV(x0, y0, z1, ux0, vy1);
        t.addVertexWithUV(x1, y0, z1, ux1, vy1);
        t.addVertexWithUV(x1, y1, z1, ux1, vy0);
        t.addVertexWithUV(x0, y1, z1, ux0, vy0);

        t.addVertexWithUV(x1, y0, z0, ux1, vy1);
        t.addVertexWithUV(x0, y0, z0, ux0, vy1);
        t.addVertexWithUV(x0, y1, z0, ux0, vy0);
        t.addVertexWithUV(x1, y1, z0, ux1, vy0);

        t.addVertexWithUV(x0, y0, z0, uz0, vy1);
        t.addVertexWithUV(x0, y0, z1, uz1, vy1);
        t.addVertexWithUV(x0, y1, z1, uz1, vy0);
        t.addVertexWithUV(x0, y1, z0, uz0, vy0);

        t.addVertexWithUV(x1, y0, z1, uz1, vy1);
        t.addVertexWithUV(x1, y0, z0, uz0, vy1);
        t.addVertexWithUV(x1, y1, z0, uz0, vy0);
        t.addVertexWithUV(x1, y1, z1, uz1, vy0);

        t.draw();

        OpenGlHelper.restorePreviousLightmapTextureCoords();
        GL11.glColor4f(1.0f, 1.0f, 1.0f, 1.0f);
        if (!wasTex) GL11.glDisable(GL11.GL_TEXTURE_2D);
        if (wasLight) GL11.glEnable(GL11.GL_LIGHTING);
        if (wasCull) GL11.glEnable(GL11.GL_CULL_FACE);
        if (!wasBlend) GL11.glDisable(GL11.GL_BLEND);
    }
}

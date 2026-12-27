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

import net.minecraft.Packet250CustomPayload;
import net.minecraft.ServerPlayer;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;

public final class TinkerNetwork {
    public static final String CHANNEL = "TCON2|Act";
    public static final byte ACT_SELECT_INDEX = 1; // Stencil index OR ToolCategory index
    public static final byte ACT_RENAME = 2;
    public static final byte ACT_SMELTERY_CYCLE = 3;
    public static final byte ACT_SMELTERY_CAST = 4; // param 0=table, 1=basin

    private TinkerNetwork() {}

    public static Packet250CustomPayload makeIntPacket(byte act, int val) {
        try {
            ByteArrayOutputStream bos = new ByteArrayOutputStream();
            DataOutputStream dos = new DataOutputStream(bos);
            dos.writeByte(act);
            dos.writeInt(val);
            return new Packet250CustomPayload(CHANNEL, bos.toByteArray());
        } catch (Exception e) {
            return new Packet250CustomPayload(CHANNEL, new byte[]{act});
        }
    }

    public static Packet250CustomPayload makeRenamePacket(String text) {
        try {
            ByteArrayOutputStream bos = new ByteArrayOutputStream();
            DataOutputStream dos = new DataOutputStream(bos);
            dos.writeByte(ACT_RENAME);
            String clean = text == null ? "" : (text.length() > 36 ? text.substring(0, 36) : text);
            dos.writeUTF(clean);
            return new Packet250CustomPayload(CHANNEL, bos.toByteArray());
        } catch (Exception e) {
            return new Packet250CustomPayload(CHANNEL, new byte[]{ACT_RENAME});
        }
    }

    public static void handleServerPacket(ServerPlayer player, byte[] data) {
        if (player == null || data == null || data.length == 0) return;
        try {
            DataInputStream dis = new DataInputStream(new ByteArrayInputStream(data));
            byte act = dis.readByte();
            if (act == ACT_SELECT_INDEX && player.openContainer instanceof ContainerTinkerTable) {
                int idx = dis.readInt();
                ((ContainerTinkerTable) player.openContainer).setSelectedIndex(idx);
            } else if (act == ACT_RENAME && player.openContainer instanceof ContainerTinkerTable) {
                String name = dis.available() > 0 ? dis.readUTF() : "";
                ((ContainerTinkerTable) player.openContainer).setRenameText(name);
            } else if (act == ACT_SMELTERY_CYCLE && player.openContainer instanceof ContainerSmeltery) {
                ((ContainerSmeltery) player.openContainer).cycleFluid();
            } else if (act == ACT_SMELTERY_CAST && player.openContainer instanceof ContainerSmeltery) {
                int mode = dis.readInt();
                ((ContainerSmeltery) player.openContainer).triggerGuiCast(mode == 1);
            }
        } catch (Throwable ignored) {}
    }
}

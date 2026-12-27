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
package slimeknights.tconstruct.mite.client.gui;

import net.minecraft.GuiButton;
import net.minecraft.GuiContainer;
import net.minecraft.Slot;
import org.lwjgl.opengl.GL11;
import slimeknights.tconstruct.mite.common.ContainerSmeltery;
import slimeknights.tconstruct.mite.common.TileSmeltery;
import slimeknights.tconstruct.mite.common.TinkerNetwork;

import java.util.ArrayList;
import java.util.List;

public class GuiSmeltery extends GuiContainer {
    private final ContainerSmeltery smContainer;

    public GuiSmeltery(ContainerSmeltery container) {
        super(container);
        this.smContainer = container;
        this.xSize = 176;
        this.ySize = 166;
    }

    @Override
    @SuppressWarnings("unchecked")
    public void initGui() {
        super.initGui();
        int gx = (this.width - this.xSize) / 2;
        int gy = (this.height - this.ySize) / 2;
        this.buttonList.clear();
        this.buttonList.add(new GuiButton(1, gx + 70, gy + 66, 40, 12, "切换底层"));
        this.buttonList.add(new GuiButton(2, gx + 112, gy + 36, 28, 13, "浇铸台"));
        this.buttonList.add(new GuiButton(3, gx + 142, gy + 36, 28, 13, "铸造盆"));
    }

    @Override
    protected void actionPerformed(GuiButton btn) {
        if (this.mc.getNetHandler() == null) return;
        if (btn.id == 1) {
            this.mc.getNetHandler().addToSendQueue(TinkerNetwork.makeIntPacket(TinkerNetwork.ACT_SMELTERY_CYCLE, 0));
        } else if (btn.id == 2) {
            this.mc.getNetHandler().addToSendQueue(TinkerNetwork.makeIntPacket(TinkerNetwork.ACT_SMELTERY_CAST, 0));
        } else if (btn.id == 3) {
            this.mc.getNetHandler().addToSendQueue(TinkerNetwork.makeIntPacket(TinkerNetwork.ACT_SMELTERY_CAST, 1));
        }
    }

    @Override
    protected void drawGuiContainerForegroundLayer(int mx, int my) {
        int maxCap = Math.max(1440, this.smContainer.syncedMaxCapDiv10 * 10);
        boolean blazing = this.smContainer.syncedBlazingFuelMb > 0;
        String tempTag = blazing ? "2000°C" : (this.smContainer.syncedFuelMb > 0 ? "1000°C" : "冷却");
        int titleCol = this.smContainer.syncedHighTempBlocked != 0 ? 0xFF5555 : (blazing ? 0x40E8FF : 0xFFB74D);
        this.fontRenderer.drawString("冶炼炉(" + this.smContainer.syncedLayers + "层|" + tempTag + ")", 8, 6, titleCol);
        this.fontRenderer.drawString("铸模", 137, 7, 0xCCCCCC);

        int gx = (this.width - this.xSize) / 2;
        int gy = (this.height - this.ySize) / 2;

        // Molten Metal Tank Hover Tooltip
        if (mx >= gx + 72 && mx <= gx + 108 && my >= gy + 18 && my <= gy + 64) {
            List<String> tip = new ArrayList<>();
            int totalMb = 0;
            for (int i = 0; i < this.smContainer.syncedFluidCount && i < 5; i++) totalMb += this.smContainer.syncedFluidAmts[i];
            tip.add("§6[熔融金属储罐] §e" + totalMb + " / " + maxCap + " mB");
            tip.add("§7当前有效高度: §a" + this.smContainer.syncedLayers + " 层 §7(容量 " + (maxCap / 144) + " 锭)");
            if (this.smContainer.syncedHasDrain == 0) {
                tip.add("§c⚠ 未检测到排液口 (需安装排液口方可浇铸)");
            }
            if (this.smContainer.syncedHighTempBlocked != 0) {
                tip.add("§c⚠ 炉温不足 (当前1000°C)：无法合成秘银及以上合金！");
                tip.add("§e▶ 请用【熔岩桶 + 烈焰棒/烈焰粉】合成【炽焱熔岩桶】注入！");
            }
            int cnt = this.smContainer.syncedFluidCount;
            if (cnt <= 0) {
                tip.add("§7空 (矿石享2倍出锭；秘银级及以上合金需2000°C炽焱熔岩)");
            } else {
                for (int i = 0; i < cnt && i < 5; i++) {
                    int code = this.smContainer.syncedFluidMatIds[i];
                    int amt = this.smContainer.syncedFluidAmts[i];
                    String prefix = (i == 0) ? "§a▶ " : "§7• ";
                    tip.add(prefix + ContainerSmeltery.decodeFluidNameCn(code) + ": §e" + amt + " mB §7("
                            + String.format("%.1f", amt / 144.0f) + "锭)");
                }
            }
            appendFuelSummaryLines(tip);
            this.drawHoveringText(tip, mx - gx, my - gy, this.fontRenderer);
        } else if (mx >= gx + 115 && mx <= gx + 133 && my >= gy + 16 && my <= gy + 35) {
            // Fuel Gauge Hover Tooltip
            List<String> tip = new ArrayList<>();
            appendFuelSummaryLines(tip);
            tip.add("§7• 1000°C 普通熔岩: 常规熔矿 & 辉银/精钢/青铜等低中阶合金");
            tip.add("§b• 2000°C 炽焱熔岩: 熔矿提速2倍 & 解锁秘银及以上高阶合金");
            tip.add("§8  (奥利哈刚 / 玛玉灵 / 熔岩钢 / 钴钢 / 泰坦金)");
            this.drawHoveringText(tip, mx - gx, my - gy, this.fontRenderer);
        }
    }

    private void appendFuelSummaryLines(List<String> tip) {
        int totalF = Math.max(0, this.smContainer.syncedFuelMb);
        int blazingF = Math.max(0, Math.min(totalF, this.smContainer.syncedBlazingFuelMb));
        int normalF = Math.max(0, totalF - blazingF);
        if (blazingF > 0) {
            tip.add("§b🔥 当前炉温: 2000°C (炽焱高温 - 可合成全部秘银及以上合金)");
            tip.add("§e炽焱熔岩: §b" + blazingF + " mB §7| 普通熔岩: §6" + normalF + " mB §7(上限 " + TileSmeltery.MAX_FUEL_MB + ")");
        } else {
            tip.add("§c当前炉温: §6" + (totalF > 0 ? "1000°C (普通熔岩)" : "未点火")
                    + " §f(" + totalF + " / " + TileSmeltery.MAX_FUEL_MB + " mB)");
        }
    }

    private void drawHoveringText(List<String> lines, int x, int y, net.minecraft.FontRenderer font) {
        if (lines == null || lines.isEmpty()) return;
        int maxW = 0;
        for (String s : lines) maxW = Math.max(maxW, font.getStringWidth(s));
        int gx = (this.width - this.xSize) / 2;
        int bx = x + 8;
        if (gx + bx + maxW + 6 > this.width) {
            bx = Math.max(4 - gx, this.width - gx - maxW - 8);
        }
        int by = y - 12;
        int bh = lines.size() * 10 + 4;
        drawRect(bx - 3, by - 3, bx + maxW + 3, by + bh, 0xF0100010);
        for (int i = 0; i < lines.size(); i++) {
            font.drawStringWithShadow(lines.get(i), bx, by + i * 10, 0xFFFFFF);
        }
    }

    @Override
    protected void drawGuiContainerBackgroundLayer(float partial, int mx, int my) {
        GL11.glColor4f(1.0f, 1.0f, 1.0f, 1.0f);
        int gx = (this.width - this.xSize) / 2;
        int gy = (this.height - this.ySize) / 2;

        drawRect(gx, gy, gx + this.xSize, gy + this.ySize, 0xEE1A1818);
        drawRect(gx + 2, gy + 2, gx + this.xSize - 2, gy + 79, 0xFF2B2422);
        drawRect(gx + 2, gy + 81, gx + this.xSize - 2, gy + this.ySize - 2, 0xFF222020);

        int tankBorder = this.smContainer.syncedHighTempBlocked != 0 ? 0xFFE53935
                : (this.smContainer.syncedBlazingFuelMb > 0 ? 0xFF4FC3F7 : 0xFF6D5A50);
        drawRect(gx + 71, gy + 17, gx + 109, gy + 65, tankBorder);
        drawRect(gx + 72, gy + 18, gx + 108, gy + 64, 0xFF121010);

        int cnt = Math.min(5, this.smContainer.syncedFluidCount);
        int maxCap = Math.max(1440, this.smContainer.syncedMaxCapDiv10 * 10);
        int curBottom = gy + 64;
        for (int i = 0; i < cnt; i++) {
            int amt = this.smContainer.syncedFluidAmts[i];
            int h = Math.max(3, Math.round((amt * 46.0f) / maxCap));
            int top = Math.max(gy + 18, curBottom - h);
            int rgb = ContainerSmeltery.decodeFluidColor(this.smContainer.syncedFluidMatIds[i]);
            drawRect(gx + 72, top, gx + 108, curBottom, 0xFF000000 | rgb);
            curBottom = top;
            if (curBottom <= gy + 18) break;
        }

        // Fuel Bar (1000°C Ordinary Lava in deep orange-red + 2000°C Blazing Lava in golden-amber with cyan plasma core!)
        int fuelBorder = this.smContainer.syncedBlazingFuelMb > 0 ? 0xFFFFD54F : 0xFF4A3D39;
        drawRect(gx + 115, gy + 16, gx + 133, gy + 35, fuelBorder);
        drawRect(gx + 116, gy + 17, gx + 132, gy + 34, 0xFF121010);
        int totalF = Math.min(TileSmeltery.MAX_FUEL_MB, Math.max(0, this.smContainer.syncedFuelMb));
        int blazingF = Math.min(totalF, Math.max(0, this.smContainer.syncedBlazingFuelMb));
        int fh = Math.round((totalF * 16.0f) / TileSmeltery.MAX_FUEL_MB);
        if (fh > 0) {
            drawRect(gx + 117, gy + 33 - fh, gx + 131, gy + 33, 0xFFFF5722);
        }
        if (blazingF > 0) {
            int bh = Math.max(2, Math.round((blazingF * 16.0f) / TileSmeltery.MAX_FUEL_MB));
            drawRect(gx + 117, gy + 33 - bh, gx + 131, gy + 33, 0xFFFFD54F);
            drawRect(gx + 121, gy + 33 - bh, gx + 127, gy + 33, 0xFF80F4FF);
        }

        for (Object o : this.inventorySlots.inventorySlots) {
            Slot s = (Slot) o;
            int sx = gx + s.xDisplayPosition - 1;
            int sy = gy + s.yDisplayPosition - 1;
            int border = (s.slotNumber == 11) ? 0xFFFF9800
                    : (s.slotNumber == 9 && this.smContainer.syncedBlazingFuelMb > 0 ? 0xFF4FC3F7 : 0xFF5D534F);
            drawRect(sx - 1, sy - 1, sx + 17, sy + 17, border);
            drawRect(sx, sy, sx + 16, sy + 16, 0xFF161313);
        }
    }
}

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

import net.minecraft.Block;
import net.minecraft.GuiButton;
import net.minecraft.GuiContainer;
import net.minecraft.GuiTextField;
import net.minecraft.Item;
import net.minecraft.ItemStack;
import net.minecraft.RenderHelper;
import net.minecraft.Slot;
import org.lwjgl.input.Keyboard;
import org.lwjgl.opengl.GL11;
import slimeknights.tconstruct.mite.api.TinkerAddonApi;
import slimeknights.tconstruct.mite.common.BlockTinkerTable;
import slimeknights.tconstruct.mite.common.ContainerTinkerTable;
import slimeknights.tconstruct.mite.common.ItemTinkerTool;
import slimeknights.tconstruct.mite.common.TinkerContent;
import slimeknights.tconstruct.mite.common.TinkerNetwork;
import slimeknights.tconstruct.mite.common.ToolCategory;
import slimeknights.tconstruct.mite.lib.TinkerMaterials;
import slimeknights.tconstruct.mite.lib.TinkerTraits;
import slimeknights.tconstruct.mite.lib.ToolBuilder;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class GuiTinkerTable extends GuiContainer {
    private final ContainerTinkerTable tableContainer;
    private GuiTextField renameBox;
    private final List<LeftTabEntry> leftEntries = new ArrayList<>();
    private int stencilPage = 0;
    private static final int STENCILS_PER_PAGE = 21; // 3x7 grid on left panel

    private static final class LeftTabEntry {
        final int selectIndex;
        final ItemStack icon;
        final String label;

        LeftTabEntry(int selectIndex, ItemStack icon, String label) {
            this.selectIndex = selectIndex;
            this.icon = icon;
            this.label = label;
        }
    }

    public GuiTinkerTable(ContainerTinkerTable container) {
        super(container);
        this.tableContainer = container;
        this.xSize = 176;
        this.ySize = 166;
    }

    private void rebuildLeftEntries() {
        this.leftEntries.clear();
        if (this.tableContainer == null || this.tableContainer.tile == null) return;
        int type = this.tableContainer.tile.tableType;

        if (type == BlockTinkerTable.TYPE_TOOL_STATION || type == BlockTinkerTable.TYPE_TOOL_FORGE) {
            // Entry 0: Repair & Modify (Anvil icon)
            this.leftEntries.add(new LeftTabEntry(0, new ItemStack(Block.anvil, 1, 0), "修理与强化 / 换件"));
            List<ToolCategory> tools = this.tableContainer.getAvailableTools();
            for (int i = 0; i < tools.size(); i++) {
                ToolCategory cat = tools.get(i);
                Item toolItem = TinkerContent.TOOLS.get(cat);
                int n = cat.requiredParts.length;
                int[] demoMats = new int[n];
                for (int p = 0; p < n; p++) {
                    demoMats[p] = "bow_string".equals(cat.requiredParts[p]) ? TinkerMaterials.STRING
                            : (p == 0 ? TinkerMaterials.IRON : TinkerMaterials.WOOD);
                }
                ItemStack icon = toolItem != null ? ToolBuilder.buildTool(toolItem, cat, demoMats) : new ItemStack(Item.pickaxeIron);
                this.leftEntries.add(new LeftTabEntry(i + 1, icon, cat.cnName));
            }
        } else if (type == BlockTinkerTable.TYPE_STENCIL) {
            for (int i = 0; i < TinkerContent.PART_KEYS.length; i++) {
                ItemStack st = TinkerContent.PARTS[i] != null
                        ? new ItemStack(TinkerContent.PARTS[i], 1, "bow_string".equals(TinkerContent.PART_KEYS[i]) ? TinkerMaterials.STRING : TinkerMaterials.WOOD)
                        : new ItemStack(TinkerContent.stencilPattern, 1, i);
                this.leftEntries.add(new LeftTabEntry(i, st, TinkerContent.PART_CN_NAMES[i] + "模板"));
            }
            List<Item> extra = TinkerAddonApi.getExtraStencils();
            int base = TinkerContent.PART_KEYS.length;
            for (int i = 0; i < extra.size(); i++) {
                Item ex = extra.get(i);
                if (ex != null) {
                    ItemStack st = new ItemStack(ex, 1, 0);
                    this.leftEntries.add(new LeftTabEntry(base + i, st, st.getDisplayName()));
                }
            }
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    public void initGui() {
        super.initGui();
        Keyboard.enableRepeatEvents(true);
        rebuildLeftEntries();
        int gx = (this.width - this.xSize) / 2;
        int gy = (this.height - this.ySize) / 2;
        this.buttonList.clear();

        int type = this.tableContainer.tile.tableType;
        if (type == BlockTinkerTable.TYPE_TOOL_STATION || type == BlockTinkerTable.TYPE_TOOL_FORGE) {
            this.renameBox = new GuiTextField(this.fontRenderer, gx + 78, gy + 6, 66, 12);
            this.renameBox.setMaxStringLength(32);
            this.renameBox.setTextColor(0xFFFFFF);
            this.renameBox.setText(this.tableContainer.renameText == null ? "" : this.tableContainer.renameText);
        }
        if (this.leftEntries.size() > STENCILS_PER_PAGE) {
            int panelX = Math.max(2, gx - 62);
            this.buttonList.add(new GuiButton(10, panelX + 2, gy + 148, 26, 14, "<"));
            this.buttonList.add(new GuiButton(11, panelX + 32, gy + 148, 26, 14, ">"));
        }
        this.buttonList.add(new GuiButton(3, gx + 148, gy + 4, 24, 14, "宝典"));
    }

    @Override
    public void onGuiClosed() {
        super.onGuiClosed();
        Keyboard.enableRepeatEvents(false);
    }

    @Override
    protected void actionPerformed(GuiButton btn) {
        if (btn == null || this.mc == null) return;
        if (btn.id == 3) {
            this.mc.displayGuiScreen(new GuiTinkerBook());
        } else if (btn.id == 10 && !this.leftEntries.isEmpty()) {
            int pages = (this.leftEntries.size() + STENCILS_PER_PAGE - 1) / STENCILS_PER_PAGE;
            this.stencilPage = (this.stencilPage - 1 + pages) % Math.max(1, pages);
        } else if (btn.id == 11 && !this.leftEntries.isEmpty()) {
            int pages = (this.leftEntries.size() + STENCILS_PER_PAGE - 1) / STENCILS_PER_PAGE;
            this.stencilPage = (this.stencilPage + 1) % Math.max(1, pages);
        }
    }

    private void selectLeftEntry(int idx) {
        this.tableContainer.setSelectedIndex(idx);
        if (this.mc != null && this.mc.getNetHandler() != null) {
            this.mc.getNetHandler().addToSendQueue(
                    TinkerNetwork.makeIntPacket(TinkerNetwork.ACT_SELECT_INDEX, idx));
        }
        if (this.mc != null && this.mc.sndManager != null) {
            this.mc.sndManager.playSoundFX("random.click", 0.5f, 1.15f);
        }
    }

    private int getLeftPanelX(int gx) {
        return Math.max(2, gx - 62);
    }

    @Override
    protected void mouseClicked(int mx, int my, int button) {
        if (button == 0 && !this.leftEntries.isEmpty()) {
            int gx = (this.width - this.xSize) / 2;
            int gy = (this.height - this.ySize) / 2;
            int px = getLeftPanelX(gx);
            int py = gy + 18;
            int start = (this.leftEntries.size() > STENCILS_PER_PAGE) ? this.stencilPage * STENCILS_PER_PAGE : 0;
            int end = Math.min(this.leftEntries.size(), start + STENCILS_PER_PAGE);
            for (int i = start; i < end; i++) {
                int local = i - start;
                int bx = px + 3 + (local % 3) * 18;
                int by = py + (local / 3) * 18;
                if (mx >= bx && mx < bx + 18 && my >= by && my < by + 18) {
                    selectLeftEntry(this.leftEntries.get(i).selectIndex);
                    return;
                }
            }
        }
        super.mouseClicked(mx, my, button);
        if (this.renameBox != null) this.renameBox.mouseClicked(mx, my, button);
    }

    @Override
    protected void keyTyped(char ch, int key) {
        if (this.renameBox != null && this.renameBox.textboxKeyTyped(ch, key)) {
            String txt = this.renameBox.getText();
            this.tableContainer.setRenameText(txt);
            if (this.mc != null && this.mc.getNetHandler() != null) {
                this.mc.getNetHandler().addToSendQueue(TinkerNetwork.makeRenamePacket(txt));
            }
            return;
        }
        super.keyTyped(ch, key);
    }

    @Override
    protected void drawGuiContainerForegroundLayer(int mx, int my) {
        if (this.tableContainer == null || this.tableContainer.tile == null) return;
        int type = this.tableContainer.tile.tableType;
        String title = type == 0 ? "模具加工台" : (type == 1 ? "部件制造台" : (type == 2 ? "工具装配台" : "工具锻造台"));
        this.fontRenderer.drawString(title, 8, 6, 0xFFE082);

        if (type == BlockTinkerTable.TYPE_STENCIL && !this.leftEntries.isEmpty()) {
            int cur = Math.floorMod(this.tableContainer.selectedIndex, this.leftEntries.size());
            this.fontRenderer.drawString(this.leftEntries.get(cur).label, 74, 21, 0x80FFB0);
            this.fontRenderer.drawString("放入空白模板", 74, 56, 0xAAAAAA);
        } else if (type == BlockTinkerTable.TYPE_PART_BUILDER) {
            this.fontRenderer.drawString("左:模板 右:材料", 72, 21, 0xCCCCCC);
            this.fontRenderer.drawString("金属需冶炼浇铸", 72, 56, 0x888899);
        } else {
            ToolCategory sel = this.tableContainer.getSelectedToolCategory();
            String modeTitle = sel == null ? "修理 / 强化 / 换件" : sel.cnName;
            this.fontRenderer.drawString(modeTitle, 78, 21, sel == null ? 0xA5D6A7 : 0x80E8FF);
        }

        // Hover tooltip on Left-Side Tool/Stencil Icon Selector Panel!
        if (!this.leftEntries.isEmpty()) {
            int gx = (this.width - this.xSize) / 2;
            int gy = (this.height - this.ySize) / 2;
            int px = getLeftPanelX(gx);
            int py = gy + 18;
            int start = (this.leftEntries.size() > STENCILS_PER_PAGE) ? this.stencilPage * STENCILS_PER_PAGE : 0;
            int end = Math.min(this.leftEntries.size(), start + STENCILS_PER_PAGE);
            for (int i = start; i < end; i++) {
                int local = i - start;
                int bx = px + 3 + (local % 3) * 18;
                int by = py + (local / 3) * 18;
                if (mx >= bx && mx < bx + 18 && my >= by && my < by + 18) {
                    this.func_102021_a(Collections.singletonList(this.leftEntries.get(i).label), mx - gx, my - gy);
                    break;
                }
            }
        }
    }

    @Override
    protected void drawGuiContainerBackgroundLayer(float partial, int mx, int my) {
        GL11.glColor4f(1.0f, 1.0f, 1.0f, 1.0f);
        int gx = (this.width - this.xSize) / 2;
        int gy = (this.height - this.ySize) / 2;

        // 1. Main Center Worktable Window
        drawRect(gx, gy, gx + this.xSize, gy + this.ySize, 0xEE1E1F24);
        drawRect(gx + 2, gy + 2, gx + this.xSize - 2, gy + 78, 0xFF2B2D35);
        drawRect(gx + 2, gy + 80, gx + this.xSize - 2, gy + this.ySize - 2, 0xFF25262C);
        this.fontRenderer.drawString("==>", gx + 96, gy + 39, 0xFFD54F);

        // 2. Authentic Left-Side Tool / Stencil Icon Selector Panel!
        if (!this.leftEntries.isEmpty()) {
            int px = getLeftPanelX(gx);
            int panelH = (this.leftEntries.size() > STENCILS_PER_PAGE) ? 166 : Math.max(76, 22 + ((Math.min(STENCILS_PER_PAGE, this.leftEntries.size()) + 2) / 3) * 18);
            drawRect(px, gy, px + 60, gy + panelH, 0xEE1A1B20);
            drawRect(px + 1, gy + 1, px + 59, gy + panelH - 1, 0xFF282A32);
            String hdr = this.tableContainer.tile.tableType == BlockTinkerTable.TYPE_STENCIL ? "选择模板" : "选择工具";
            this.fontRenderer.drawString(hdr, px + 6, gy + 5, 0xFFE082);

            int start = (this.leftEntries.size() > STENCILS_PER_PAGE) ? this.stencilPage * STENCILS_PER_PAGE : 0;
            int end = Math.min(this.leftEntries.size(), start + STENCILS_PER_PAGE);

            RenderHelper.enableGUIStandardItemLighting();
            GL11.glEnable(32826);
            for (int i = start; i < end; i++) {
                LeftTabEntry e = this.leftEntries.get(i);
                int local = i - start;
                int bx = px + 3 + (local % 3) * 18;
                int by = gy + 18 + (local / 3) * 18;
                boolean sel = this.tableContainer.selectedIndex == e.selectIndex;
                boolean hov = mx >= bx && mx < bx + 18 && my >= by && my < by + 18;
                drawRect(bx, by, bx + 18, by + 18, sel ? 0xFFFFB300 : (hov ? 0xFF7986CB : 0xFF4B4F5C));
                drawRect(bx + 1, by + 1, bx + 17, by + 17, sel ? 0xFF383322 : 0xFF17181D);
                if (e.icon != null && itemRenderer != null) {
                    itemRenderer.renderItemAndEffectIntoGUI(this.fontRenderer, this.mc.getTextureManager(), e.icon, bx + 1, by + 1);
                }
            }
            RenderHelper.disableStandardItemLighting();
            GL11.glDisable(32826);
        }

        // 3. Input & Output Slot Frames + Ghost Required-Part Hints
        ToolCategory selCat = this.tableContainer.getSelectedToolCategory();
        for (Object o : this.inventorySlots.inventorySlots) {
            Slot s = (Slot) o;
            if (s.xDisplayPosition < 0) continue;
            int sx = gx + s.xDisplayPosition - 1;
            int sy = gy + s.yDisplayPosition - 1;
            int border = (s.slotNumber == 6) ? 0xFFFFB300 : 0xFF5A5E6B;
            drawRect(sx - 1, sy - 1, sx + 17, sy + 17, border);
            drawRect(sx, sy, sx + 16, sy + 16, 0xFF16171B);

            // Draw subtle required-part ghost icon inside empty tool assembly slots!
            if (selCat != null && s.slotNumber >= 0 && s.slotNumber < selCat.requiredParts.length && !s.getHasStack()) {
                Item partItem = findPartItemByKey(selCat.requiredParts[s.slotNumber]);
                if (partItem != null && itemRenderer != null) {
                    int ghostMat = "bow_string".equals(selCat.requiredParts[s.slotNumber])
                            ? TinkerMaterials.STRING : TinkerMaterials.STONE;
                    RenderHelper.enableGUIStandardItemLighting();
                    itemRenderer.renderItemAndEffectIntoGUI(this.fontRenderer, this.mc.getTextureManager(),
                            new ItemStack(partItem, 1, ghostMat), sx, sy);
                    RenderHelper.disableStandardItemLighting();
                    GL11.glDisable(GL11.GL_LIGHTING);
                    GL11.glDisable(GL11.GL_DEPTH_TEST);
                    drawRect(sx, sy, sx + 16, sy + 16, 0xAA16171B);
                    GL11.glEnable(GL11.GL_DEPTH_TEST);
                }
            }
        }

        // 4. Right-Side Live Tool Attributes & Assembly Requirements Panel
        int type = this.tableContainer.tile.tableType;
        if ((type == BlockTinkerTable.TYPE_TOOL_STATION || type == BlockTinkerTable.TYPE_TOOL_FORGE)
                && gx + this.xSize + 88 <= this.width) {
            int rx = gx + this.xSize + 2;
            drawRect(rx, gy, rx + 86, gy + 114, 0xEE1A1B20);
            drawRect(rx + 1, gy + 1, rx + 85, gy + 113, 0xFF262830);

            ItemStack preview = this.tableContainer.tile.slots[6];
            if (preview == null && this.tableContainer.tile.slots[0] != null
                    && this.tableContainer.tile.slots[0].getItem() instanceof ItemTinkerTool) {
                preview = this.tableContainer.tile.slots[0];
            }

            if (preview != null && preview.getItem() instanceof ItemTinkerTool) {
                int max = ToolBuilder.getMaxDurability(preview);
                int cur = Math.max(0, max - preview.getItemDamage());
                this.fontRenderer.drawString("工具属性预览", rx + 5, gy + 5, 0xFFE082);
                this.fontRenderer.drawString("耐久 " + cur + "/" + max, rx + 5, gy + 19, 0x81C784);
                this.fontRenderer.drawString("采掘 " + ItemTinkerTool.formatHarvestTier(ToolBuilder.getHarvestLevel(preview)), rx + 5, gy + 31, 0xFFF176);
                this.fontRenderer.drawString("效率 " + String.format("%.1f", ToolBuilder.getMiningSpeed(preview)), rx + 5, gy + 43, 0xE0E0E0);
                this.fontRenderer.drawString("攻击 +" + String.format("%.2f", ToolBuilder.getAttackDamage(preview)), rx + 5, gy + 55, 0xFFAB91);
                int py = gy + 69;
                if (TinkerTraits.hasSilverPower(preview)) {
                    this.fontRenderer.drawString("✦ 银破亡灵免伤", rx + 5, py, 0x80DEEA);
                    py += 12;
                }
                if (TinkerTraits.isSlimeAndAcidImmune(preview)) {
                    this.fontRenderer.drawString("✦ 镍100%免酸蚀", rx + 5, py, 0xA5D6A7);
                    py += 12;
                }
                if (TinkerTraits.hasMagicPower(preview)) {
                    this.fontRenderer.drawString("✦ 秘银魔法破魔", rx + 5, py, 0xCE93D8);
                }
            } else if (selCat != null) {
                this.fontRenderer.drawString(selCat.cnName + " 配方", rx + 5, gy + 5, 0x80E8FF);
                this.fontRenderer.drawString("所需装配部件:", rx + 5, gy + 20, 0xBBBBCC);
                for (int i = 0; i < selCat.requiredParts.length; i++) {
                    this.fontRenderer.drawString((i + 1) + ". " + findPartCnName(selCat.requiredParts[i]),
                            rx + 5, gy + 34 + i * 13, 0xFFFFFF);
                }
            } else {
                this.fontRenderer.drawString("修理与强化", rx + 5, gy + 5, 0xA5D6A7);
                this.fontRenderer.drawString("中格: 匠魂工具", rx + 5, gy + 21, 0xDDDDDD);
                this.fontRenderer.drawString("侧格: 修复主材", rx + 5, gy + 34, 0xBBBBBB);
                this.fontRenderer.drawString("或新部件/强化物", rx + 5, gy + 47, 0xBBBBBB);
            }
        }

        GL11.glColor4f(1.0f, 1.0f, 1.0f, 1.0f);
        if (this.renameBox != null) this.renameBox.drawTextBox();
    }

    private static Item findPartItemByKey(String key) {
        if (TinkerContent.PARTS == null) return null;
        for (int i = 0; i < TinkerContent.PART_KEYS.length; i++) {
            if (TinkerContent.PART_KEYS[i].equals(key)) return TinkerContent.PARTS[i];
        }
        return null;
    }

    private static String findPartCnName(String key) {
        for (int i = 0; i < TinkerContent.PART_KEYS.length; i++) {
            if (TinkerContent.PART_KEYS[i].equals(key)) return TinkerContent.PART_CN_NAMES[i];
        }
        return key;
    }
}

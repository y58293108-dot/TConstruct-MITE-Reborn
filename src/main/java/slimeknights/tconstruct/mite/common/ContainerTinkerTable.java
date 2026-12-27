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

import net.minecraft.Container;
import net.minecraft.EntityPlayer;
import net.minecraft.Item;
import net.minecraft.ItemStack;
import net.minecraft.Slot;
import slimeknights.tconstruct.mite.api.TinkerAddonApi;
import slimeknights.tconstruct.mite.lib.CastTierSystem;
import slimeknights.tconstruct.mite.lib.TinkerMaterial;
import slimeknights.tconstruct.mite.lib.TinkerMaterials;
import slimeknights.tconstruct.mite.lib.ToolBuilder;
import slimeknights.tconstruct.mite.lib.ToolModifiers;

import java.util.ArrayList;
import java.util.List;

public class ContainerTinkerTable extends Container {
    public final TileTinkerTable tile;
    public int selectedIndex = 0; // On Station/Forge: 0 = Repair/Modify, 1..K = ToolCategory from getAvailableTools()
    public String renameText = "";
    private boolean updating = false;
    private final int[] pendingConsume = new int[6];
    private final List<ItemStack> pendingRefunds = new ArrayList<>();

    public ContainerTinkerTable(EntityPlayer player, TileTinkerTable tile) {
        super(player);
        this.tile = tile != null ? tile : new TileTinkerTable(BlockTinkerTable.TYPE_TOOL_STATION);

        for (int i = 0; i < 6; i++) {
            final int slotIdx = i;
            this.addSlotToContainer(new Slot(this.tile, slotIdx, 38, 35) {
                @Override
                public void onSlotChanged() {
                    super.onSlotChanged();
                    evaluateTableOutput();
                }
            });
        }

        // Output Slot 6 (x=124, y=35)
        this.addSlotToContainer(new Slot(this.tile, 6, 124, 35) {
            @Override
            public boolean isItemValid(ItemStack stack) {
                return false;
            }

            @Override
            public void onPickupFromSlot(EntityPlayer p, ItemStack taken) {
                consumeForCraft(p);
                super.onPickupFromSlot(p, taken);
                if (p != null && p.worldObj != null) {
                    p.worldObj.playSoundAtEntity(p, "random.anvil_use", 0.55f, 1.15f);
                }
                evaluateTableOutput();
            }
        });

        // Player Inventory (7..33) & Hotbar (34..42)
        for (int r = 0; r < 3; r++) {
            for (int c = 0; c < 9; c++) {
                this.addSlotToContainer(new Slot(player.inventory, c + r * 9 + 9, 8 + c * 18, 84 + r * 18));
            }
        }
        for (int c = 0; c < 9; c++) {
            this.addSlotToContainer(new Slot(player.inventory, c, 8 + c * 18, 142));
        }

        updateSlotPositions();
        evaluateTableOutput();
    }

    public List<ToolCategory> getAvailableTools() {
        List<ToolCategory> list = new ArrayList<>();
        boolean isForge = this.tile.tableType == BlockTinkerTable.TYPE_TOOL_FORGE;
        for (ToolCategory c : ToolCategory.values()) {
            if (!c.forgeOnly || isForge) {
                list.add(c);
            }
        }
        return list;
    }

    public ToolCategory getSelectedToolCategory() {
        int type = this.tile.tableType;
        if (type != BlockTinkerTable.TYPE_TOOL_STATION && type != BlockTinkerTable.TYPE_TOOL_FORGE) return null;
        if (this.selectedIndex <= 0) return null; // 0 = Repair & Modify mode
        List<ToolCategory> avail = getAvailableTools();
        int idx = this.selectedIndex - 1;
        return (idx >= 0 && idx < avail.size()) ? avail.get(idx) : null;
    }

    public void updateSlotPositions() {
        if (this.inventorySlots == null || this.inventorySlots.size() < 6) return;
        int type = this.tile.tableType;
        int[][] coords;
        if (type == BlockTinkerTable.TYPE_STENCIL) {
            coords = new int[][]{{44, 35}, {-2000, -2000}, {-2000, -2000}, {-2000, -2000}, {-2000, -2000}, {-2000, -2000}};
        } else if (type == BlockTinkerTable.TYPE_PART_BUILDER) {
            coords = new int[][]{{24, 35}, {48, 25}, {48, 45}, {-2000, -2000}, {-2000, -2000}, {-2000, -2000}};
        } else {
            ToolCategory sel = getSelectedToolCategory();
            if (sel == null) {
                // Mode 0: Repair & Modify (center tool + 5 surrounding modifier/repair slots)
                coords = new int[][]{{38, 36}, {16, 18}, {60, 18}, {16, 54}, {60, 54}, {38, 14}};
            } else {
                int n = sel.requiredParts.length;
                if (n == 2) {
                    coords = new int[][]{{38, 24}, {38, 46}, {-2000, -2000}, {-2000, -2000}, {-2000, -2000}, {-2000, -2000}};
                } else if (n == 3) {
                    coords = new int[][]{{38, 17}, {26, 49}, {50, 38}, {-2000, -2000}, {-2000, -2000}, {-2000, -2000}};
                } else {
                    coords = new int[][]{{27, 23}, {49, 23}, {27, 47}, {49, 47}, {-2000, -2000}, {-2000, -2000}};
                }
            }
        }
        for (int i = 0; i < 6; i++) {
            Slot s = (Slot) this.inventorySlots.get(i);
            // If hiding a slot that currently holds an item, keep it visible or return item to player cleanly
            if (coords[i][0] < 0 && s.getHasStack() && this.player != null && !this.player.worldObj.isRemote) {
                ItemStack leftover = s.getStack();
                s.putStack(null);
                if (!this.player.inventory.addItemStackToInventory(leftover)) {
                    this.player.dropPlayerItem(leftover);
                }
            }
            s.xDisplayPosition = coords[i][0];
            s.yDisplayPosition = coords[i][1];
        }
    }

    public int getActiveInputSlotCount() {
        int type = this.tile.tableType;
        if (type == BlockTinkerTable.TYPE_STENCIL) return 1;
        if (type == BlockTinkerTable.TYPE_PART_BUILDER) return 3;
        ToolCategory sel = getSelectedToolCategory();
        return sel == null ? 6 : sel.requiredParts.length;
    }

    public void setSelectedIndex(int idx) {
        this.selectedIndex = Math.max(0, idx);
        updateSlotPositions();
        evaluateTableOutput();
    }

    public void setRenameText(String text) {
        this.renameText = text == null ? "" : text.trim();
        evaluateTableOutput();
    }

    private void dispensePartBuilderRefund(EntityPlayer p, ItemStack refund) {
        if (refund == null || refund.stackSize <= 0) return;
        ItemStack rem = refund.copy();
        if (this.tile != null && this.tile.tableType == BlockTinkerTable.TYPE_PART_BUILDER) {
            // 1. First try merging onto matching stack in Part Builder material slots (Slot 2 first, then Slot 1)
            int[] trySlots = new int[]{2, 1};
            for (int s : trySlots) {
                ItemStack cur = this.tile.slots[s];
                if (cur != null && cur.itemID == rem.itemID && cur.getItemSubtype() == rem.getItemSubtype()
                        && ItemStack.areItemStackTagsEqual(cur, rem)) {
                    int max = cur.getMaxStackSize();
                    int canAdd = Math.min(rem.stackSize, Math.max(0, max - cur.stackSize));
                    if (canAdd > 0) {
                        cur.stackSize += canAdd;
                        rem.stackSize -= canAdd;
                        if (rem.stackSize <= 0) return;
                    }
                }
            }
            // 2. Next try placing into an empty material slot in Part Builder (Slot 2 first, then Slot 1)
            for (int s : trySlots) {
                if (this.tile.slots[s] == null) {
                    this.tile.slots[s] = rem.copy();
                    return;
                }
            }
        }
        // 3. Fallback: put directly into player's inventory, or drop cleanly at player's feet if inventory is full
        if (p != null) {
            if (!p.inventory.addItemStackToInventory(rem) && p.worldObj != null && !p.worldObj.isRemote && rem.stackSize > 0) {
                p.dropPlayerItem(rem);
            }
        }
    }

    private void consumeForCraft(EntityPlayer p) {
        this.updating = true;
        try {
            List<ItemStack> refundsToGive = new ArrayList<>();
            for (ItemStack r : this.pendingRefunds) {
                if (r != null && r.stackSize > 0) refundsToGive.add(r.copy());
            }
            this.pendingRefunds.clear();
            for (int i = 0; i < 6; i++) {
                if (this.pendingConsume[i] > 0 && this.tile.slots[i] != null) {
                    this.tile.decrStackSize(i, this.pendingConsume[i]);
                }
                this.pendingConsume[i] = 0;
            }
            for (ItemStack r : refundsToGive) {
                dispensePartBuilderRefund(p, r);
            }
            if (this.tile != null) this.tile.onInventoryChanged();
        } finally {
            this.updating = false;
        }
    }

    public void evaluateTableOutput() {
        if (this.updating || this.tile == null) return;
        this.updating = true;
        try {
            for (int i = 0; i < 6; i++) this.pendingConsume[i] = 0;
            this.pendingRefunds.clear();
            ItemStack result = computeOutput();
            if (result != null && !this.renameText.isEmpty() && result.getItem() instanceof ItemTinkerTool) {
                result = result.copy();
                result.setItemName(this.renameText);
            }
            this.tile.slots[6] = result;
            this.detectAndSendChanges();
        } finally {
            this.updating = false;
        }
    }

    private ItemStack computeOutput() {
        int type = this.tile.tableType;

        // 1. STENCIL TABLE
        if (type == BlockTinkerTable.TYPE_STENCIL) {
            ItemStack in = this.tile.slots[0];
            if (in == null) return null;
            boolean validBlank = in.getItem() == TinkerContent.blankPattern
                    || (in.getItem() == TinkerContent.stencilPattern)
                    || TinkerAddonApi.getExtraStencils().contains(in.getItem());
            if (!validBlank) return null;

            int baseCount = TinkerContent.PART_KEYS.length;
            List<Item> extra = TinkerAddonApi.getExtraStencils();
            int total = baseCount + extra.size();
            if (total <= 0) return null;
            int choice = Math.floorMod(this.selectedIndex, total);
            this.pendingConsume[0] = 1;
            if (choice < baseCount) {
                return new ItemStack(TinkerContent.stencilPattern, 1, choice);
            } else {
                return new ItemStack(extra.get(choice - baseCount), 1, 0);
            }
        }

        // 2. PART BUILDER
        if (type == BlockTinkerTable.TYPE_PART_BUILDER) {
            ItemStack pat = this.tile.slots[0];
            ItemStack m1 = this.tile.slots[1];
            ItemStack m2 = this.tile.slots[2];
            if (pat == null || (m1 == null && m2 == null)) return null;

            for (TinkerAddonApi.IPartBuilderHandler h : TinkerAddonApi.getPartHandlers()) {
                int[] cOut = new int[3];
                List<ItemStack> rOut = new ArrayList<>();
                ItemStack addonPart = h.tryBuildPartWithRefunds(pat, m1, m2, cOut, rOut);
                if (addonPart != null) {
                    this.pendingConsume[0] = cOut[0];
                    this.pendingConsume[1] = cOut[1];
                    this.pendingConsume[2] = cOut[2];
                    this.pendingRefunds.addAll(rOut);
                    return addonPart;
                }
            }

            // Direct MITE 196 Workbench-Style Cast Forging / Upgrading in Part Builder:
            // Wood Pattern (consumes 1 pattern + 2 ingots) OR Lower-Tier Permanent Cast (consumes 1 old cast + 2 higher-tier ingots)
            // -> Tier-T Permanent Metal Cast!
            if (pat.getItem() == TinkerContent.stencilPattern
                    || (pat.getItem() == TinkerContent.metalCast && pat.getItemSubtype() < TinkerContent.PART_KEYS.length)) {
                ItemStack ingSlot = m1 != null ? m1 : m2;
                int usedIdx = m1 != null ? 1 : 2;
                int targetTier = CastTierSystem.getUpgradeTierFromIngotStack(ingSlot);
                boolean isExistingCast = (pat.getItem() == TinkerContent.metalCast);
                int curTier = isExistingCast ? CastTierSystem.getCastTier(pat) : 0;
                if (targetTier >= CastTierSystem.TIER_COPPER_GOLD && targetTier > curTier && ingSlot.stackSize >= 2) {
                    this.pendingConsume[0] = 1;
                    this.pendingConsume[usedIdx] = 2;
                    return CastTierSystem.createTieredCast(TinkerContent.metalCast, pat.getItemSubtype(), targetTier);
                }
            }

            if (pat.getItem() == TinkerContent.stencilPattern) {
                int pIdx = pat.getItemSubtype();
                if (pIdx < 0 || pIdx >= TinkerContent.PART_KEYS.length) return null;
                String pKey = TinkerContent.PART_KEYS[pIdx];

                if ("bow_string".equals(pKey)) {
                    int s1Silk = (m1 != null && m1.itemID == Item.silk.itemID) ? m1.stackSize : 0;
                    int s2Silk = (m2 != null && m2.itemID == Item.silk.itemID) ? m2.stackSize : 0;
                    if (s1Silk + s2Silk >= 3) {
                        int c1 = Math.min(3, s1Silk);
                        int c2 = 3 - c1;
                        this.pendingConsume[1] = c1;
                        this.pendingConsume[2] = c2;
                        return new ItemStack(TinkerContent.PARTS[pIdx], 1, TinkerMaterials.STRING);
                    }
                    return null;
                }

                int[] match1 = m1 != null ? TinkerMaterials.matchPartBuilderInput(m1) : null;
                int[] match2 = m2 != null ? TinkerMaterials.matchPartBuilderInput(m2) : null;
                if (match1 == null && match2 == null) return null;
                // If both Slot 1 & Slot 2 contain non-null items of DIFFERENT materials, reject mixed materials cleanly
                if (m1 != null && match1 == null) return null;
                if (m2 != null && match2 == null) return null;
                if (match1 != null && match2 != null && match1[0] != match2[0]) return null;

                int matId = match1 != null ? match1[0] : match2[0];
                if (!TinkerMaterials.isPartBuilderAllowed(matId) || !TinkerMaterials.canMaterialMakePart(matId, pKey)) return null;

                int neededUnits = TinkerContent.PART_INGOT_COSTS[pIdx] * 2;
                int avail1 = match1 != null ? m1.stackSize * match1[1] : 0;
                int avail2 = match2 != null ? m2.stackSize * match2[1] : 0;
                if (avail1 + avail2 < neededUnits) return null;

                // Consume smaller-denomination slot FIRST (e.g. refunded Planks [2] / Sticks [1] before Logs [8]!)
                boolean secondFirst = (match1 != null && match2 != null && match2[1] < match1[1]) || (match1 == null);
                int firstSlot = secondFirst ? 2 : 1;
                int secondSlot = secondFirst ? 1 : 2;
                ItemStack firstStack = secondFirst ? m2 : m1;
                ItemStack secondStack = secondFirst ? m1 : m2;
                int firstUnit = secondFirst ? (match2 != null ? match2[1] : 0) : (match1 != null ? match1[1] : 0);
                int secondUnit = secondFirst ? (match1 != null ? match1[1] : 0) : (match2 != null ? match2[1] : 0);

                int remNeed = neededUnits;
                int consumedUnits = 0;
                ItemStack refundSample = null;

                if (firstStack != null && firstUnit > 0 && remNeed > 0) {
                    int take = Math.min(firstStack.stackSize, (remNeed + firstUnit - 1) / firstUnit);
                    this.pendingConsume[firstSlot] = take;
                    int u = take * firstUnit;
                    remNeed -= u;
                    consumedUnits += u;
                    refundSample = firstStack;
                }
                if (secondStack != null && secondUnit > 0 && remNeed > 0) {
                    int take = Math.min(secondStack.stackSize, (remNeed + secondUnit - 1) / secondUnit);
                    this.pendingConsume[secondSlot] = take;
                    int u = take * secondUnit;
                    remNeed -= u;
                    consumedUnits += u;
                    refundSample = secondStack;
                }
                if (remNeed > 0) {
                    this.pendingConsume[1] = 0;
                    this.pendingConsume[2] = 0;
                    return null;
                }

                int excessHalfUnits = consumedUnits - neededUnits;
                if (excessHalfUnits > 0) {
                    this.pendingRefunds.addAll(TinkerMaterials.createPartBuilderRefunds(matId, excessHalfUnits, refundSample));
                }
                return new ItemStack(TinkerContent.PARTS[pIdx], 1, matId);
            }
            return null;
        }

        // 3. TOOL STATION / TOOL FORGE:
        // Case A: Slot 0 holds an existing ItemTinkerTool -> Repair, Part Swap, Modifier, Sharpening Kit, Emboss, or Rename!
        ItemStack center = this.tile.slots[0];
        if (center != null && center.getItem() instanceof ItemTinkerTool) {
            ItemTinkerTool tool = (ItemTinkerTool) center.getItem();
            ItemStack[] extras = new ItemStack[]{this.tile.slots[1], this.tile.slots[2], this.tile.slots[3], this.tile.slots[4], this.tile.slots[5]};
            boolean anyExtra = false;
            for (ItemStack e : extras) if (e != null) anyExtra = true;

            if (!anyExtra) {
                if (!this.renameText.isEmpty() && !this.renameText.equals(center.getDisplayName())) {
                    this.pendingConsume[0] = 1;
                    ItemStack renamed = center.copy();
                    renamed.setItemName(this.renameText);
                    return renamed;
                }
                return null;
            }

            int singleExtraIdx = -1;
            int extraCount = 0;
            for (int i = 0; i < extras.length; i++) {
                if (extras[i] != null) {
                    extraCount++;
                    singleExtraIdx = i;
                }
            }
            if (extraCount == 1 && extras[singleExtraIdx].getItem() instanceof ItemTinkerPart
                    && extras[singleExtraIdx].getItem() != TinkerContent.sharpeningKit
                    && !ToolBuilder.isBroken(center)) {
                ItemTinkerPart newPart = (ItemTinkerPart) extras[singleExtraIdx].getItem();
                String[] req = tool.category.requiredParts;
                for (int pi = 0; pi < req.length; pi++) {
                    if (req[pi].equals(newPart.partKey)) {
                        int[] curMats = ToolBuilder.getPartMaterials(center).clone();
                        int newMatId = ItemTinkerPart.getMaterialId(extras[singleExtraIdx]);
                        if (pi < curMats.length && curMats[pi] != newMatId) {
                            curMats[pi] = newMatId;
                            if (!TinkerMaterials.canAssembleTool(tool.category, curMats)) return null;
                            ItemStack swapped = center.copy();
                            ToolBuilder.getOrCreateData(swapped, tool.category).setIntArray("PartMats", curMats);
                            ToolBuilder.recalculateToolStats(swapped, tool.category);
                            this.pendingConsume[0] = 1;
                            this.pendingConsume[1 + singleExtraIdx] = 1;
                            return swapped;
                        }
                    }
                }
            }

            if (center.getItemDamage() > 0 || ToolBuilder.isBroken(center)) {
                int[] mats = ToolBuilder.getPartMaterials(center);
                int primaryHeadMat = mats.length > 0 ? mats[0] : TinkerMaterials.IRON;
                ItemStack repaired = center.copy();
                boolean repairedAny = false;
                for (int i = 0; i < extras.length; i++) {
                    if (extras[i] == null) continue;
                    int units = TinkerMaterials.getRepairUnits(extras[i], primaryHeadMat);
                    if (units <= 0 && mats.length > 1 && tool.category.partRoles[1] == 0) {
                        units = TinkerMaterials.getRepairUnits(extras[i], mats[1]);
                    }
                    if (units > 0) {
                        int used = 0;
                        while (used < extras[i].stackSize && (repaired.getItemDamage() > 0 || ToolBuilder.isBroken(repaired))) {
                            ToolBuilder.repairTool(repaired, units);
                            used++;
                        }
                        if (used > 0) {
                            this.pendingConsume[1 + i] = used;
                            repairedAny = true;
                        }
                    } else {
                        repairedAny = false;
                        break;
                    }
                }
                if (repairedAny) {
                    this.pendingConsume[0] = 1;
                    return repaired;
                }
                for (int i = 1; i < 6; i++) this.pendingConsume[i] = 0;
            }

            int[] modConsume = new int[5];
            ItemStack modified = ToolModifiers.tryApplyModifier(center, extras, modConsume);
            if (modified != null) {
                this.pendingConsume[0] = 1;
                for (int i = 0; i < 5; i++) this.pendingConsume[1 + i] = modConsume[i];
                return modified;
            }
            return null;
        }

        // Case B: Assembling a Brand-New Modular Tool from 2..4 ItemTinkerParts!
        boolean isForge = (type == BlockTinkerTable.TYPE_TOOL_FORGE);
        ToolCategory preferred = getSelectedToolCategory();
        if (preferred != null) {
            int[] matched = matchPartsToCategory(preferred);
            if (matched != null) return buildFromMatched(preferred, matched);
        }
        for (ToolCategory cat : ToolCategory.values()) {
            if (cat.forgeOnly && !isForge) continue;
            int[] matchedSlots = matchPartsToCategory(cat);
            if (matchedSlots != null) {
                return buildFromMatched(cat, matchedSlots);
            }
        }
        return null;
    }

    private ItemStack buildFromMatched(ToolCategory cat, int[] matchedSlots) {
        int[] partMats = new int[cat.requiredParts.length];
        for (int i = 0; i < cat.requiredParts.length; i++) {
            int sIdx = matchedSlots[i];
            partMats[i] = ItemTinkerPart.getMaterialId(this.tile.slots[sIdx]);
            this.pendingConsume[sIdx] = 1;
        }
        Item toolItem = TinkerContent.TOOLS.get(cat);
        if (toolItem == null || !TinkerMaterials.canAssembleTool(cat, partMats)) {
            for (int i = 0; i < 6; i++) this.pendingConsume[i] = 0;
            this.pendingRefunds.clear();
            return null;
        }
        return ToolBuilder.buildTool(toolItem, cat, partMats);
    }

    private int[] matchPartsToCategory(ToolCategory cat) {
        String[] req = cat.requiredParts;
        int totalPartsInTable = 0;
        for (int i = 0; i < 6; i++) {
            if (this.tile.slots[i] != null) {
                if (!(this.tile.slots[i].getItem() instanceof ItemTinkerPart)) return null;
                totalPartsInTable++;
            }
        }
        if (totalPartsInTable != req.length) return null;

        boolean[] used = new boolean[6];
        int[] map = new int[req.length];
        for (int r = 0; r < req.length; r++) {
            int found = -1;
            for (int s = 0; s < 6; s++) {
                if (!used[s] && this.tile.slots[s] != null) {
                    ItemTinkerPart p = (ItemTinkerPart) this.tile.slots[s].getItem();
                    if (req[r].equals(p.partKey)) {
                        found = s;
                        break;
                    }
                }
            }
            if (found < 0) return null;
            used[found] = true;
            map[r] = found;
        }
        return map;
    }

    @Override
    public boolean canInteractWith(EntityPlayer p) {
        return this.tile != null && this.tile.isUseableByPlayer(p);
    }

    @Override
    public ItemStack transferStackInSlot(EntityPlayer p, int index) {
        if (index < 0 || index >= this.inventorySlots.size()) return null;
        Slot slot = (Slot) this.inventorySlots.get(index);
        if (slot == null || !slot.getHasStack()) return null;
        ItemStack stack = slot.getStack();
        ItemStack copy = stack.copy();

        if (index == 6) {
            if (!this.mergeItemStack(stack, 7, 43, true)) return null;
            slot.onSlotChange(stack, copy);
            slot.onPickupFromSlot(p, stack);
        } else if (index < 6) {
            if (!this.mergeItemStack(stack, 7, 43, false)) return null;
        } else {
            // Auto-switch to Repair & Modify mode if shift-clicking an existing TinkerTool into Station/Forge!
            if ((this.tile.tableType == BlockTinkerTable.TYPE_TOOL_STATION || this.tile.tableType == BlockTinkerTable.TYPE_TOOL_FORGE)
                    && stack.getItem() instanceof ItemTinkerTool && this.selectedIndex != 0) {
                setSelectedIndex(0);
            }
            int maxIn = getActiveInputSlotCount();
            if (!this.mergeItemStack(stack, 0, maxIn, false)) return null;
        }

        if (stack.stackSize == 0) slot.putStack(null);
        else slot.onSlotChanged();
        if (stack.stackSize == copy.stackSize) return null;
        evaluateTableOutput();
        return copy;
    }
}

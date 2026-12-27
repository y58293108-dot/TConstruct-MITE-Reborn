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

import net.minecraft.ChatMessageComponent;
import net.minecraft.Container;
import net.minecraft.EntityPlayer;
import net.minecraft.EnumChatFormatting;
import net.minecraft.ICrafting;
import net.minecraft.ItemStack;
import net.minecraft.Slot;
import slimeknights.tconstruct.mite.lib.TinkerMaterial;
import slimeknights.tconstruct.mite.lib.TinkerMaterials;

public class ContainerSmeltery extends Container {
    public final TileSmeltery tile;
    public int syncedFuelMb = 0;
    public int syncedBlazingFuelMb = 0;
    public int syncedHighTempBlocked = 0;
    public int syncedFluidCount = 0;
    public int syncedLayers = 1;
    public int syncedMaxCapDiv10 = 1296; // * 10 = mB (fits cleanly inside 16-bit signed short progress bar!)
    public int syncedHasDrain = 1;
    public final int[] syncedFluidMatIds = new int[]{-1, -1, -1, -1, -1};
    public final int[] syncedFluidAmts = new int[]{0, 0, 0, 0, 0};

    public static final String[] EXTRA_FLUIDS = new String[]{"stone", "clay", "blood", "purpleslime", "coal", "aluminum", "tin", "fiery_essence", "blazing_lava"};

    public ContainerSmeltery(EntityPlayer player, TileSmeltery tile) {
        super(player);
        this.tile = tile;

        for (int r = 0; r < 3; r++) {
            for (int c = 0; c < 3; c++) {
                this.addSlotToContainer(new Slot(tile, r * 3 + c, 12 + c * 18, 18 + r * 18));
            }
        }
        this.addSlotToContainer(new Slot(tile, 9, 116, 54));
        this.addSlotToContainer(new Slot(tile, 10, 138, 18));
        this.addSlotToContainer(new Slot(tile, 11, 138, 54) {
            @Override
            public boolean isItemValid(ItemStack stack) { return false; }
        });

        for (int r = 0; r < 3; r++) {
            for (int c = 0; c < 9; c++) {
                this.addSlotToContainer(new Slot(player.inventory, c + r * 9 + 9, 8 + c * 18, 84 + r * 18));
            }
        }
        for (int c = 0; c < 9; c++) {
            this.addSlotToContainer(new Slot(player.inventory, c, 8 + c * 18, 142));
        }
    }

    public static int encodeFluidKey(String fluid) {
        TinkerMaterial m = TinkerMaterials.byFluid(fluid);
        if (m != null) return m.id;
        for (int i = 0; i < EXTRA_FLUIDS.length; i++) {
            if (EXTRA_FLUIDS[i].equals(fluid)) return 1000 + i;
        }
        return -1;
    }

    public static String decodeFluidNameCn(int code) {
        if (code >= 0 && code < 1000 && TinkerMaterials.exists(code)) return "熔融" + TinkerMaterials.get(code).cnName;
        if (code >= 1000 && code - 1000 < EXTRA_FLUIDS.length) {
            String k = EXTRA_FLUIDS[code - 1000];
            if ("blazing_lava".equals(k)) return "炽焱熔岩 (2000°C)";
            if ("fiery_essence".equals(k)) return "炽热龙血";
            if ("stone".equals(k)) return "焦黑熔石";
            if ("clay".equals(k)) return "液态粘土";
            if ("blood".equals(k)) return "鲜血";
            if ("purpleslime".equals(k)) return "液态紫史莱姆";
            if ("coal".equals(k)) return "富碳煤液";
            if ("aluminum".equals(k)) return "熔融铝土";
            if ("tin".equals(k)) return "熔融锡石";
        }
        return "未知流体";
    }

    public static int decodeFluidColor(int code) {
        if (code >= 0 && code < 1000 && TinkerMaterials.exists(code)) return TinkerMaterials.get(code).color;
        switch (code - 1000) {
            case 8: return 0xFFD54F;
            case 7: return 0xFF6A00;
            case 0: return 0x555555;
            case 1: return 0xB89478;
            case 2: return 0xAA1111;
            case 3: return 0xA44CD3;
            case 4: return 0x2B2B2B;
            case 5: return 0xDCE6EB;
            case 6: return 0xC3D4DB;
            default: return 0xFF8800;
        }
    }

    @Override
    public void detectAndSendChanges() {
        super.detectAndSendChanges();
        for (Object o : this.crafters) {
            ICrafting ic = (ICrafting) o;
            ic.sendProgressBarUpdate(this, 0, this.tile.fuelMb);
            int cnt = Math.min(5, this.tile.fluids.size());
            ic.sendProgressBarUpdate(this, 1, cnt);
            for (int i = 0; i < 5; i++) {
                int code = i < cnt ? encodeFluidKey(this.tile.fluids.get(i).fluid) : -1;
                int amt = i < cnt ? Math.min(32000, this.tile.fluids.get(i).amountMb) : 0;
                ic.sendProgressBarUpdate(this, 2 + i * 2, code);
                ic.sendProgressBarUpdate(this, 3 + i * 2, amt);
            }
            ic.sendProgressBarUpdate(this, 12, Math.max(1, this.tile.structureLayers));
            ic.sendProgressBarUpdate(this, 13, Math.min(32000, Math.max(144, this.tile.maxCapacityMb / 10)));
            ic.sendProgressBarUpdate(this, 14, this.tile.hasDrain ? 1 : 0);
            ic.sendProgressBarUpdate(this, 15, this.tile.blazingFuelMb);
            ic.sendProgressBarUpdate(this, 16, this.tile.hasPendingHighTempAlloyWithoutBlazing() ? 1 : 0);
        }
    }

    @Override
    public void updateProgressBar(int id, int val) {
        if (id == 0) this.syncedFuelMb = val;
        else if (id == 1) this.syncedFluidCount = val;
        else if (id >= 2 && id < 12) {
            int slot = (id - 2) / 2;
            if ((id - 2) % 2 == 0) this.syncedFluidMatIds[slot] = val;
            else this.syncedFluidAmts[slot] = val;
        } else if (id == 12) this.syncedLayers = val;
        else if (id == 13) this.syncedMaxCapDiv10 = val;
        else if (id == 14) this.syncedHasDrain = val;
        else if (id == 15) this.syncedBlazingFuelMb = val;
        else if (id == 16) this.syncedHighTempBlocked = val;
    }

    public void cycleFluid() {
        this.tile.cycleBottomFluid();
        this.detectAndSendChanges();
    }

    public void triggerGuiCast(boolean basin) {
        this.tile.validateStructureNow();
        if (!this.tile.structureValid) return;
        if (!this.tile.hasDrain) {
            if (this.player != null) {
                this.player.sendChatToPlayer(ChatMessageComponent.createFromText(
                        EnumChatFormatting.RED + "[无法浇铸] 冶炼炉围墙上尚未安装【冶炼炉排液口 (Smeltery Drain)】！"));
            }
            return;
        }
        // Plan cast WITHOUT mutating fluids/molds first, and verify output slot 11 can accept the item!
        TileSmeltery.PlannedCast plan = this.tile.planCast(basin, this.tile.slots[10]);
        if (plan == null) {
            if (this.tile.slots[10] == null && BlockSmelteryPart.tryTriggerAttachedExternalFaucet(this.tile, basin, this.player)) {
                if (this.player != null) {
                    this.player.sendChatToPlayer(ChatMessageComponent.createFromText(
                            EnumChatFormatting.GOLD + "[冶炼炉导流] 已开启外侧浇铸口，正在向下方" + (basin ? "铸造盆" : "浇铸台") + "注入金属液！"));
                }
                this.detectAndSendChanges();
                return;
            }
            String tierReason = this.tile.getCastBlockReason(basin, this.tile.slots[10]);
            if (tierReason != null && this.player != null) {
                this.player.sendChatToPlayer(ChatMessageComponent.createFromText(tierReason));
            }
            return;
        }

        ItemStack existing = this.tile.slots[11];
        if (existing != null) {
            boolean canStack = existing.itemID == plan.output.itemID
                    && existing.getItemSubtype() == plan.output.getItemSubtype()
                    && ItemStack.areItemStackTagsEqual(existing, plan.output)
                    && (existing.stackSize + plan.output.stackSize <= existing.getMaxStackSize());
            if (!canStack) {
                if (this.player != null) {
                    this.player.sendChatToPlayer(ChatMessageComponent.createFromText(
                            EnumChatFormatting.YELLOW + "[输出槽已满] 请先取走成品槽内的物品再继续浇铸！"));
                }
                return;
            }
        }

        ItemStack castOut = this.tile.performQuickCast(basin);
        if (castOut == null) return;
        if (existing == null) {
            this.tile.slots[11] = castOut;
        } else {
            existing.stackSize += castOut.stackSize;
        }
        this.tile.onInventoryChanged();
        this.detectAndSendChanges();
    }

    @Override
    public boolean canInteractWith(EntityPlayer p) {
        return this.tile.isUseableByPlayer(p);
    }

    @Override
    public ItemStack transferStackInSlot(EntityPlayer p, int index) {
        Slot slot = (Slot) this.inventorySlots.get(index);
        if (slot == null || !slot.getHasStack()) return null;
        ItemStack stack = slot.getStack();
        ItemStack copy = stack.copy();

        if (index < 12) {
            if (!this.mergeItemStack(stack, 12, 48, index == 11)) return null;
        } else {
            if (stack.getItem() instanceof ItemTinkerMold) {
                if (!this.mergeItemStack(stack, 10, 11, false)) return null;
            } else if (stack.getItem() instanceof ItemBlazingLavaBucket
                    || (TinkerContent.blazingPyrotheum != null && stack.itemID == TinkerContent.blazingPyrotheum.itemID)
                    || TileSmeltery.getEmptyForLavaBucket(stack.getItem()) != null) {
                if (!this.mergeItemStack(stack, 9, 10, false)) return null;
            } else if (!this.mergeItemStack(stack, 0, 10, false)) {
                return null;
            }
        }
        if (stack.stackSize == 0) slot.putStack(null);
        else slot.onSlotChanged();
        if (stack.stackSize == copy.stackSize) return null;
        return copy;
    }
}

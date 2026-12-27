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

import net.minecraft.AxisAlignedBB;
import net.minecraft.Block;
import net.minecraft.Damage;
import net.minecraft.DamageSource;
import net.minecraft.EntityItem;
import net.minecraft.EntityLivingBase;
import net.minecraft.EntityPlayer;
import net.minecraft.IInventory;
import net.minecraft.Item;
import net.minecraft.ItemStack;
import net.minecraft.NBTTagCompound;
import net.minecraft.NBTTagList;
import net.minecraft.Packet;
import net.minecraft.Packet132TileEntityData;
import net.minecraft.TileEntity;
import slimeknights.tconstruct.mite.api.TinkerAddonApi;
import slimeknights.tconstruct.mite.lib.CastTierSystem;
import slimeknights.tconstruct.mite.lib.TinkerMaterial;
import slimeknights.tconstruct.mite.lib.TinkerMaterials;
import slimeknights.tconstruct.mite.lib.TwilightHardcoreLinkage;

import java.util.ArrayList;
import java.util.List;

public class TileSmeltery extends TileEntity implements IInventory {
    public static final int DEFAULT_CAPACITY_MB = 12960; // 1-layer 3x3 = 9 * 1440 mB (90 ingots)
    public static final int MAX_FUEL_MB = 16000;

    public static final class FluidEntry {
        public String fluid;
        public int amountMb;

        public FluidEntry(String fluid, int amountMb) {
            this.fluid = fluid;
            this.amountMb = amountMb;
        }
    }

    public static final class PlannedCast {
        public final String fluid;
        public final int amountMb;
        public final ItemStack output;
        public final boolean consumeMold;
        public final int coolTicks;
        public final boolean usesLavaFuel;

        public PlannedCast(String fluid, int amountMb, ItemStack output, boolean consumeMold, int coolTicks, boolean usesLavaFuel) {
            this.fluid = fluid;
            this.amountMb = amountMb;
            this.output = output;
            this.consumeMold = consumeMold;
            this.coolTicks = coolTicks;
            this.usesLavaFuel = usesLavaFuel;
        }
    }

    // Slots: 0..8 = 9 Melting inputs, 9 = Lava/Coal/Blaze Fuel, 10 = Casting Mold/Item, 11 = Cast Output
    public final ItemStack[] slots = new ItemStack[12];
    public final int[] meltProgress = new int[9];
    public final List<FluidEntry> fluids = new ArrayList<>();
    public int fuelMb = 0;
    // Portion of fuelMb (0 <= blazingFuelMb <= fuelMb) that is 2000°C Blazing Lava (required for Lv.5+ Mithril & above alloys!)
    public int blazingFuelMb = 0;

    public int getOrdinaryFuelMb() {
        return Math.max(0, this.fuelMb - this.blazingFuelMb);
    }

    public int getCurrentTemperatureC() {
        return this.blazingFuelMb > 0 ? 2000 : (this.fuelMb > 0 ? 1000 : 20);
    }

    /**
     * Adds or upgrades fuel into 2000°C Blazing Lava without ever deadlocking a tank already full of 1000°C ordinary lava!
     */
    public void injectBlazingFuel(int addMb) {
        if (addMb <= 0) return;
        this.fuelMb = Math.min(MAX_FUEL_MB, this.fuelMb + addMb);
        this.blazingFuelMb = Math.min(this.fuelMb, Math.min(MAX_FUEL_MB, this.blazingFuelMb + addMb));
    }

    public boolean canAcceptBlazingFuel(int addMb) {
        return (this.fuelMb + addMb <= MAX_FUEL_MB) || (this.blazingFuelMb + Math.min(500, addMb) <= MAX_FUEL_MB);
    }

    /**
     * Consumes fuel for ordinary ore/ingot melting: burns 1000°C ordinary lava FIRST so precious 2000°C Blazing Lava
     * is preserved for Mithril-tier (Lv.5+) & above alloying!
     */
    public void consumeMeltingFuel(int costMb) {
        if (costMb <= 0 || this.fuelMb <= 0) return;
        int normal = getOrdinaryFuelMb();
        if (normal >= costMb) {
            this.fuelMb -= costMb;
        } else {
            int rem = costMb - normal;
            this.fuelMb = Math.max(0, this.fuelMb - costMb);
            this.blazingFuelMb = Math.max(0, Math.min(this.fuelMb, this.blazingFuelMb - rem));
        }
    }

    public boolean consumeBlazingFuelForHighAlloy(int costMb) {
        if (this.blazingFuelMb < costMb || this.fuelMb < costMb) return false;
        this.blazingFuelMb -= costMb;
        this.fuelMb -= costMb;
        return true;
    }

    /**
     * Returns true when Mithril-tier (Lv.5+) or higher alloy fluids are sitting in the Smeltery tank waiting for 2000°C Blazing Lava!
     */
    public boolean hasPendingHighTempAlloyWithoutBlazing() {
        if (getFluidAmount("mithril") >= 36 && getFluidAmount("gold") >= 72 && getFluidAmount("ancient_metal") >= 36 && this.blazingFuelMb < 15) return true;
        if (getFluidAmount("cobalt") >= 36 && getFluidAmount("ardite") >= 36 && this.blazingFuelMb < 10) return true;
        if (getFluidAmount("iron") >= 72 && getFluidAmount("ardite") >= 36 && getFluidAmount("obsidian") >= 36 && this.blazingFuelMb < 15) return true;
        if (getFluidAmount("adamantium") >= 36 && getFluidAmount("cobalt") >= 36 && getFluidAmount("mithril") >= 36 && this.blazingFuelMb < 20) return true;
        if (getFluidAmount("manyullyn") >= 36 && getFluidAmount("adamantium") >= 36
                && (getFluidAmount("ancient_metal") >= 36 || getFluidAmount("vibranium") >= 36) && this.blazingFuelMb < 25) return true;
        if (TwilightHardcoreLinkage.isHardcoreTwilightLoaded()) {
            if (getFluidAmount("iron") >= 72 && getFluidAmount("fiery_essence") >= 36 && getFluidAmount("obsidian") >= 36 && this.blazingFuelMb < 15) return true;
            if (getFluidAmount("twilight_fiery") >= 36 && getFluidAmount("adamantium") >= 36
                    && (getFluidAmount("mithril") >= 36 || getFluidAmount("ancient_metal") >= 36 || getFluidAmount("manyullyn") >= 36)
                    && this.blazingFuelMb < 25) return true;
        }
        return false;
    }

    // Multi-block structure state (scales dynamically with width * depth * height layers!)
    public boolean structureValid = true; // default true in headless unit tests when worldObj == null
    public int structureLayers = 1;
    public int interiorWidth = 3;
    public int interiorDepth = 3;
    public boolean hasDrain = true;
    public boolean hasTank = false;
    public int maxCapacityMb = DEFAULT_CAPACITY_MB;
    public String structureStatusMsg = "需建造焦黑砖底盘与围墙（内部留空，至少含1个焦黑熔岩储罐）";

    // Bounding box of current valid wall shell (synced to client for 3D molten pool & pit items rendering!)
    public int minWallX, maxWallX, minWallY, maxWallY, minWallZ, maxWallZ;
    // Dynamic extra cavity items when player throws >9 stacks directly into a multi-layer Smeltery pit!
    public final List<ItemStack> extraCavityItems = new ArrayList<>();
    public final List<Integer> extraCavityProgress = new ArrayList<>();

    public void syncToClients() {
        if (this.worldObj != null && !this.worldObj.isRemote) {
            this.worldObj.markBlockForUpdate(this.xCoord, this.yCoord, this.zCoord);
        }
    }

    @Override
    public double getMaxRenderDistanceSquared() {
        return 4096.0D;
    }

    public int getMaxCavityItemCapacity() {
        return Math.max(9, this.interiorWidth * this.interiorDepth * Math.max(1, this.structureLayers));
    }

    /**
     * Inserts a thrown meltable ItemStack into GUI slots 0..8 first, then into extraCavityItems up to the Smeltery's
     * physical internal block volume (width * depth * layers). Mutates incoming stackSize down by absorbed count.
     */
    public int insertMeltableFromThrownStack(ItemStack incoming) {
        if (incoming == null || incoming.stackSize <= 0 || getMeltValue(incoming) == null) return 0;
        int absorbed = 0;
        int maxStack = Math.min(this.getInventoryStackLimit(), incoming.getMaxStackSize());

        // Pass 1: Merge into existing matching GUI slots 0..8
        for (int i = 0; i < 9 && incoming.stackSize > 0; i++) {
            ItemStack cur = this.slots[i];
            if (cur != null && (cur.itemID == incoming.itemID && cur.getItemSubtype() == incoming.getItemSubtype()) && ItemStack.areItemStackTagsEqual(cur, incoming) && cur.stackSize < maxStack) {
                int move = Math.min(incoming.stackSize, maxStack - cur.stackSize);
                if (move > 0) {
                    cur.stackSize += move;
                    incoming.stackSize -= move;
                    absorbed += move;
                }
            }
        }
        // Pass 2: Fill empty GUI slots 0..8
        for (int i = 0; i < 9 && incoming.stackSize > 0; i++) {
            if (this.slots[i] == null) {
                int move = Math.min(incoming.stackSize, maxStack);
                ItemStack copy = incoming.copy();
                copy.stackSize = move;
                this.slots[i] = copy;
                this.meltProgress[i] = 0;
                incoming.stackSize -= move;
                absorbed += move;
            }
        }
        // Pass 3: Merge into existing matching extraCavityItems
        int extraCap = Math.max(0, getMaxCavityItemCapacity() - 9);
        for (int i = 0; i < this.extraCavityItems.size() && incoming.stackSize > 0; i++) {
            ItemStack cur = this.extraCavityItems.get(i);
            if (cur != null && (cur.itemID == incoming.itemID && cur.getItemSubtype() == incoming.getItemSubtype()) && ItemStack.areItemStackTagsEqual(cur, incoming) && cur.stackSize < maxStack) {
                int move = Math.min(incoming.stackSize, maxStack - cur.stackSize);
                if (move > 0) {
                    cur.stackSize += move;
                    incoming.stackSize -= move;
                    absorbed += move;
                }
            }
        }
        // Pass 4: Append new stack to extraCavityItems if Smeltery volume allows
        while (incoming.stackSize > 0 && this.extraCavityItems.size() < extraCap) {
            int move = Math.min(incoming.stackSize, maxStack);
            ItemStack copy = incoming.copy();
            copy.stackSize = move;
            this.extraCavityItems.add(copy);
            this.extraCavityProgress.add(0);
            incoming.stackSize -= move;
            absorbed += move;
        }
        return absorbed;
    }

    private void refillGuiSlotsFromExtraCavity() {
        if (this.extraCavityItems.isEmpty()) return;
        for (int i = 0; i < 9 && !this.extraCavityItems.isEmpty(); i++) {
            if (this.slots[i] == null) {
                this.slots[i] = this.extraCavityItems.remove(0);
                int prog = this.extraCavityProgress.isEmpty() ? 0 : this.extraCavityProgress.remove(0);
                this.meltProgress[i] = prog;
            }
        }
    }

    private boolean absorbDroppedItemsInCavity() {
        if (this.worldObj == null || this.worldObj.isRemote || !this.structureValid) return false;
        if (this.maxWallX - this.minWallX < 2 || this.maxWallZ - this.minWallZ < 2 || this.maxWallY <= this.minWallY) return false;
        AxisAlignedBB intakeBox = AxisAlignedBB.getBoundingBox(
                this.minWallX + 1.0, this.minWallY + 1.0, this.minWallZ + 1.0,
                this.maxWallX, this.maxWallY + 1.35, this.maxWallZ);
        List<?> entities = this.worldObj.getEntitiesWithinAABB(EntityItem.class, intakeBox);
        if (entities == null || entities.isEmpty()) return false;
        boolean changed = false;
        for (Object obj : entities) {
            if (!(obj instanceof EntityItem)) continue;
            EntityItem ei = (EntityItem) obj;
            if (ei.isDead) continue;
            ItemStack st = ei.getEntityItem();
            if (st == null || st.stackSize <= 0) continue;
            // Only absorb meltable ores/metals/blocks — non-meltable dropped tools/gear stay safe!
            int moved = insertMeltableFromThrownStack(st);
            if (moved > 0) {
                changed = true;
                this.worldObj.playSoundEffect(ei.posX, ei.posY, ei.posZ, "random.pop", 0.30f, 1.15f);
                if (st.stackSize <= 0) {
                    ei.setDead();
                } else {
                    ei.setEntityItemStack(st);
                }
            }
        }
        return changed;
    }

    private boolean burnEntitiesInHotCavity() {
        if (this.worldObj == null || this.worldObj.isRemote || !this.structureValid) return false;
        if (this.fuelMb <= 0 && this.fluids.isEmpty()) return false;
        if (this.maxWallX - this.minWallX < 2 || this.maxWallZ - this.minWallZ < 2 || this.maxWallY <= this.minWallY) return false;
        AxisAlignedBB burnBox = AxisAlignedBB.getBoundingBox(
                this.minWallX + 1.0, this.minWallY + 1.0, this.minWallZ + 1.0,
                this.maxWallX, this.maxWallY + 0.5, this.maxWallZ);
        List<?> living = this.worldObj.getEntitiesWithinAABB(EntityLivingBase.class, burnBox);
        if (living == null || living.isEmpty()) return false;
        boolean bled = false;
        for (Object obj : living) {
            if (!(obj instanceof EntityLivingBase)) continue;
            EntityLivingBase elb = (EntityLivingBase) obj;
            if (!elb.isEntityAlive()) continue;
            if (elb instanceof EntityPlayer && ((EntityPlayer) elb).capabilities.disableDamage) continue;
            elb.setFire(3);
            if (elb.attackEntityFrom(new Damage(DamageSource.lava, 2.0f)) != null && this.fuelMb > 0) {
                if (getTotalFluidMb() + 20 <= this.maxCapacityMb) {
                    addFluid("blood", 20);
                    consumeMeltingFuel(5);
                    bled = true;
                }
            }
        }
        return bled;
    }

    public static Item getEmptyForLavaBucket(Item it) {
        if (it == null) return null;
        if (it == Item.bucketCopperLava) return Item.bucketCopperEmpty;
        if (it == Item.bucketSilverLava) return Item.bucketSilverEmpty;
        if (it == Item.bucketGoldLava) return Item.bucketGoldEmpty;
        if (it == Item.bucketIronLava) return Item.bucketIronEmpty;
        if (it == Item.bucketAncientMetalLava) return Item.bucketAncientMetalEmpty;
        if (it == Item.bucketMithrilLava) return Item.bucketMithrilEmpty;
        if (it == Item.bucketAdamantiumLava) return Item.bucketAdamantiumEmpty;
        return null;
    }

    public boolean containsWallBlock(int wx, int wy, int wz) {
        return this.structureValid
                && wx >= this.minWallX && wx <= this.maxWallX
                && wy >= this.minWallY && wy <= this.maxWallY
                && wz >= this.minWallZ && wz <= this.maxWallZ;
    }

    private boolean isSearedFloorBlock(int bid) {
        return TinkerContent.searedBricksBlock != null && bid == TinkerContent.searedBricksBlock.blockID;
    }

    private boolean isValidWallBlock(int wx, int wy, int wz) {
        if (wx == this.xCoord && wy == this.yCoord && wz == this.zCoord) return true;
        int bid = this.worldObj.getBlockId(wx, wy, wz);
        if (bid <= 0) return false;
        if (TinkerContent.searedBricksBlock != null && bid == TinkerContent.searedBricksBlock.blockID) return true;
        if (TinkerContent.searedGlassBlock != null && bid == TinkerContent.searedGlassBlock.blockID) return true;
        if (TinkerContent.searedTank != null && bid == TinkerContent.searedTank.blockID) return true;
        if (TinkerContent.smelteryDrain != null && bid == TinkerContent.smelteryDrain.blockID) return true;
        return false;
    }

    /**
     * Validates authentic Tinkers' Construct rectangular multi-block Smeltery (1x1 up to 7x7 interior, 1..16 vertical layers):
     * - Controller sits on one of the perimeter walls; interior cell immediately behind controller must be air.
     * - Floor (yFloor) beneath interior must be solid Seared Bricks.
     * - Each complete vertical ring of wall blocks above yFloor (with empty interior; 4 corners optional!) adds +1 layer!
     * - Capacity scales linearly: interiorWidth * interiorDepth * layers * 1440 mB (10 ingots per internal block!).
     */
    public void validateStructureNow() {
        if (this.worldObj == null) {
            this.structureValid = true;
            this.maxCapacityMb = DEFAULT_CAPACITY_MB;
            return;
        }
        int meta = this.worldObj.getBlockMetadata(this.xCoord, this.yCoord, this.zCoord);
        int facing = BlockSmelteryController.getFacing(meta);
        // Vector pointing INTO the Smeltery interior (opposite of controller front face)
        int inX = (facing == 4) ? 1 : (facing == 5 ? -1 : 0);
        int inZ = (facing == 2) ? 1 : (facing == 3 ? -1 : 0);

        int startX = this.xCoord + inX;
        int startZ = this.zCoord + inZ;
        if (!this.worldObj.isAirBlock(startX, this.yCoord, startZ)) {
            setInvalidState("控制器正后方内部空间必须留空（请确认控制器正面朝外）");
            updateControllerActiveVisual();
            return;
        }

        // Scan inward air bounds along X and Z at controller Y (up to 7x7 interior)
        int ix0 = startX, ix1 = startX, iz0 = startZ, iz1 = startZ;
        while (ix1 - ix0 < 6 && this.worldObj.isAirBlock(ix0 - 1, this.yCoord, startZ)) ix0--;
        while (ix1 - ix0 < 6 && this.worldObj.isAirBlock(ix1 + 1, this.yCoord, startZ)) ix1++;
        while (iz1 - iz0 < 6 && this.worldObj.isAirBlock(startX, this.yCoord, iz0 - 1)) iz0--;
        while (iz1 - iz0 < 6 && this.worldObj.isAirBlock(startX, this.yCoord, iz1 + 1)) iz1++;

        // Scan downward to find solid Seared Brick floor (up to 16 blocks below controller)
        int floorY = this.yCoord - 1;
        while (floorY > 1 && this.worldObj.isAirBlock(startX, floorY, startZ) && (this.yCoord - floorY) <= 16) {
            floorY--;
        }
        for (int x = ix0; x <= ix1; x++) {
            for (int z = iz0; z <= iz1; z++) {
                if (!isSearedFloorBlock(this.worldObj.getBlockId(x, floorY, z))) {
                    setInvalidState("底部 (" + (ix1 - ix0 + 1) + "x" + (iz1 - iz0 + 1) + ") 必须铺满完整的【焦黑砖块】底盘");
                    updateControllerActiveVisual();
                    return;
                }
            }
        }

        // Count valid vertical layers starting at floorY + 1 up to 16 layers!
        int validLayers = 0;
        boolean foundControllerInWall = false;
        boolean foundDrain = false;
        boolean foundTank = false;

        for (int ly = floorY + 1; ly <= floorY + 16; ly++) {
            // Check interior is completely air on this layer
            boolean airOk = true;
            for (int x = ix0; x <= ix1 && airOk; x++) {
                for (int z = iz0; z <= iz1; z++) {
                    if (!this.worldObj.isAirBlock(x, ly, z)) {
                        airOk = false;
                        break;
                    }
                }
            }
            if (!airOk) break;

            // Check all 4 perimeter walls (excluding 4 optional corners!)
            boolean ringOk = true;
            for (int x = ix0; x <= ix1 && ringOk; x++) {
                if (!isValidWallBlock(x, ly, iz0 - 1) || !isValidWallBlock(x, ly, iz1 + 1)) ringOk = false;
            }
            for (int z = iz0; z <= iz1 && ringOk; z++) {
                if (!isValidWallBlock(ix0 - 1, ly, z) || !isValidWallBlock(ix1 + 1, ly, z)) ringOk = false;
            }
            if (!ringOk) break;

            // Scan components present in this valid ring
            for (int x = ix0; x <= ix1; x++) {
                for (int wz : new int[]{iz0 - 1, iz1 + 1}) {
                    int bid = this.worldObj.getBlockId(x, ly, wz);
                    if (x == this.xCoord && ly == this.yCoord && wz == this.zCoord) foundControllerInWall = true;
                    if (TinkerContent.smelteryDrain != null && bid == TinkerContent.smelteryDrain.blockID) foundDrain = true;
                    if (TinkerContent.searedTank != null && bid == TinkerContent.searedTank.blockID) foundTank = true;
                }
            }
            for (int z = iz0; z <= iz1; z++) {
                for (int wx : new int[]{ix0 - 1, ix1 + 1}) {
                    int bid = this.worldObj.getBlockId(wx, ly, z);
                    if (wx == this.xCoord && ly == this.yCoord && z == this.zCoord) foundControllerInWall = true;
                    if (TinkerContent.smelteryDrain != null && bid == TinkerContent.smelteryDrain.blockID) foundDrain = true;
                    if (TinkerContent.searedTank != null && bid == TinkerContent.searedTank.blockID) foundTank = true;
                }
            }
            validLayers++;
        }

        if (validLayers <= 0 || !foundControllerInWall) {
            setInvalidState("四周焦黑砖围墙不完整，或存在缺口/杂物方块");
            updateControllerActiveVisual();
            return;
        }

        this.structureValid = true;
        this.structureLayers = validLayers;
        this.interiorWidth = ix1 - ix0 + 1;
        this.interiorDepth = iz1 - iz0 + 1;
        this.hasDrain = foundDrain;
        this.hasTank = foundTank;
        this.minWallX = ix0 - 1;
        this.maxWallX = ix1 + 1;
        this.minWallZ = iz0 - 1;
        this.maxWallZ = iz1 + 1;
        this.minWallY = floorY;
        this.maxWallY = floorY + validLayers;
        this.maxCapacityMb = Math.max(1440, this.interiorWidth * this.interiorDepth * this.structureLayers * 1440);
        this.structureStatusMsg = this.interiorWidth + "x" + this.interiorDepth + "x" + this.structureLayers + "层";
        pullFuelFromStructureTanks();
        updateControllerActiveVisual();
        syncToClients();
    }

    private void setInvalidState(String reason) {
        this.structureValid = false;
        this.structureLayers = 0;
        this.hasDrain = false;
        this.hasTank = false;
        this.structureStatusMsg = reason;
        syncToClients();
    }

    public void pullFuelFromStructureTanks() {
        if (this.worldObj == null || !this.structureValid) return;
        if (this.fuelMb >= MAX_FUEL_MB - 500 && this.blazingFuelMb >= MAX_FUEL_MB - 500) return;
        for (int y = this.minWallY + 1; y <= this.maxWallY; y++) {
            for (int x = this.minWallX; x <= this.maxWallX; x++) {
                for (int z = this.minWallZ; z <= this.maxWallZ; z++) {
                    if (TinkerContent.searedTank != null && this.worldObj.getBlockId(x, y, z) == TinkerContent.searedTank.blockID) {
                        TileEntity te = this.worldObj.getBlockTileEntity(x, y, z);
                        if (te instanceof TileSmelteryPart) {
                            TileSmelteryPart tank = (TileSmelteryPart) te;
                            // Pull 2000°C Blazing Lava first (can upgrade ordinary fuel inside controller if controller was full of normal lava!)
                            if (tank.blazingLavaMb > 0 && this.blazingFuelMb < MAX_FUEL_MB) {
                                int moveB = Math.min(tank.blazingLavaMb, MAX_FUEL_MB - this.blazingFuelMb);
                                if (moveB > 0) {
                                    injectBlazingFuel(moveB);
                                    tank.blazingLavaMb -= moveB;
                                    tank.lavaMb = Math.max(tank.blazingLavaMb, tank.lavaMb - moveB);
                                    tank.syncToClients();
                                }
                            }
                            int tankNormal = Math.max(0, tank.lavaMb - tank.blazingLavaMb);
                            if (tankNormal > 0 && this.fuelMb < MAX_FUEL_MB) {
                                int move = Math.min(tankNormal, MAX_FUEL_MB - this.fuelMb);
                                if (move > 0) {
                                    this.fuelMb += move;
                                    tank.lavaMb -= move;
                                    tank.syncToClients();
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    private void updateControllerActiveVisual() {
        if (this.worldObj == null || this.worldObj.isRemote) return;
        int curMeta = this.worldObj.getBlockMetadata(this.xCoord, this.yCoord, this.zCoord);
        int facing = BlockSmelteryController.getFacing(curMeta);
        boolean shouldLight = this.structureValid && this.fuelMb > 0;
        int nextMeta = facing | (shouldLight ? 8 : 0);
        if (curMeta != nextMeta) {
            this.worldObj.setBlockMetadataWithNotify(this.xCoord, this.yCoord, this.zCoord, nextMeta, 3);
        }
    }

    @Override
    public void updateEntity() {
        if (this.worldObj == null || this.worldObj.isRemote) return;
        boolean dirty = false;

        if (this.worldObj.getTotalWorldTime() % 20L == 0L) {
            validateStructureNow();
        }
        if (!this.structureValid) return;

        // 0. Authentic Tinkers' Open-Top Pit Item Intake & Hot Smeltery Blood Smelting!
        if (this.worldObj.getTotalWorldTime() % 4L == 0L) {
            if (absorbDroppedItemsInCavity()) dirty = true;
        }
        if (this.worldObj.getTotalWorldTime() % 20L == 0L) {
            if (burnEntitiesInHotCavity()) dirty = true;
        }
        refillGuiSlotsFromExtraCavity();

        // 1. Refuel slot 9 (Supports 2000°C Blazing Lava Buckets, 2000°C Blazing Pyrotheum, and 1000°C Ordinary Lava/Coal!)
        if (tryConsumeFuelSlot()) {
            dirty = true;
            updateControllerActiveVisual();
        }

        // 2. Melt slots 0..8 (2000°C Blazing Lava doubles melting speed: 25 ticks vs 50 ticks, while burning normal lava first!)
        if (this.fuelMb > 0) {
            int meltTicksRequired = this.blazingFuelMb > 0 ? 25 : 50;
            for (int i = 0; i < 9; i++) {
                ItemStack in = this.slots[i];
                if (in == null) {
                    this.meltProgress[i] = 0;
                    continue;
                }
                TinkerAddonApi.MeltResult mr = getMeltValue(in);
                if (mr == null || getTotalFluidMb() + mr.amountMb > this.maxCapacityMb) {
                    this.meltProgress[i] = 0;
                    continue;
                }
                this.meltProgress[i]++;
                if (this.meltProgress[i] >= meltTicksRequired) {
                    this.meltProgress[i] = 0;
                    addFluid(mr.fluid, mr.amountMb);
                    consumeMeltingFuel(15);
                    this.decrStackSize(i, 1);
                    dirty = true;
                    if (this.fuelMb == 0) updateControllerActiveVisual();
                }
            }
            // Also melt extraCavityItems in parallel inside tall multi-layer Smelteries!
            for (int i = this.extraCavityItems.size() - 1; i >= 0 && this.fuelMb > 0; i--) {
                ItemStack in = this.extraCavityItems.get(i);
                if (in == null || in.stackSize <= 0) {
                    this.extraCavityItems.remove(i);
                    if (i < this.extraCavityProgress.size()) this.extraCavityProgress.remove(i);
                    continue;
                }
                while (this.extraCavityProgress.size() <= i) this.extraCavityProgress.add(0);
                TinkerAddonApi.MeltResult mr = getMeltValue(in);
                if (mr == null || getTotalFluidMb() + mr.amountMb > this.maxCapacityMb) {
                    this.extraCavityProgress.set(i, 0);
                    continue;
                }
                int p = this.extraCavityProgress.get(i) + 1;
                if (p >= meltTicksRequired) {
                    this.extraCavityProgress.set(i, 0);
                    addFluid(mr.fluid, mr.amountMb);
                    consumeMeltingFuel(15);
                    in.stackSize--;
                    if (in.stackSize <= 0) {
                        this.extraCavityItems.remove(i);
                        this.extraCavityProgress.remove(i);
                    }
                    dirty = true;
                    if (this.fuelMb == 0) updateControllerActiveVisual();
                } else {
                    this.extraCavityProgress.set(i, p);
                }
            }
            refillGuiSlotsFromExtraCavity();
        }

        // 3. Automatic Multi-Fluid Alloying (Every 10 ticks: 9 TiC2 Alloys + 5 Custom MITE Special Alloys!)
        if (this.worldObj.getTotalWorldTime() % 10L == 0L && this.fluids.size() >= 2) {
            if (runAlloyingStep()) dirty = true;
        }

        if (dirty) {
            this.onInventoryChanged();
            syncToClients();
        }
    }

    public int getTotalFluidMb() {
        int sum = 0;
        for (FluidEntry e : this.fluids) sum += e.amountMb;
        return sum;
    }

    public int getFluidAmount(String fluid) {
        for (FluidEntry e : this.fluids) {
            if (e.fluid.equals(fluid)) return e.amountMb;
        }
        return 0;
    }

    public void addFluid(String fluid, int mb) {
        if (fluid == null || mb <= 0) return;
        for (FluidEntry e : this.fluids) {
            if (e.fluid.equals(fluid)) {
                e.amountMb += mb;
                return;
            }
        }
        this.fluids.add(new FluidEntry(fluid, mb));
    }

    public boolean drainFluid(String fluid, int mb) {
        for (int i = 0; i < this.fluids.size(); i++) {
            FluidEntry e = this.fluids.get(i);
            if (e.fluid.equals(fluid)) {
                if (e.amountMb < mb) return false;
                e.amountMb -= mb;
                if (e.amountMb <= 0) this.fluids.remove(i);
                syncToClients();
                return true;
            }
        }
        return false;
    }

    public void cycleBottomFluid() {
        if (this.fluids.size() >= 2) {
            FluidEntry first = this.fluids.remove(0);
            this.fluids.add(first);
            this.onInventoryChanged();
            syncToClients();
        }
    }

    /**
     * Processes fuel item placed in Slot 9 (returns true if fuel state changed).
     *   - ItemBlazingLavaBucket (sub 0..6): +4000 mB 2000°C Blazing Lava, returns exact MITE empty metal bucket!
     *   - blazingPyrotheum (炽焱烈焰剂): +2000 mB 2000°C Blazing Lava (or superheats 2000 mB of existing ordinary lava!).
     *   - Vanilla MITE Lava Buckets / Coal / raw Blaze Rod: +4000 / +250 / +1000 mB ordinary 1000°C fuel ONLY.
     */
    public boolean tryConsumeFuelSlot() {
        ItemStack fuelStack = this.slots[9];
        if (fuelStack == null || fuelStack.getItem() == null) return false;
        if (fuelStack.getItem() instanceof ItemBlazingLavaBucket) {
            if (canAcceptBlazingFuel(ItemBlazingLavaBucket.BLAZING_BUCKET_MB)) {
                int sub = fuelStack.getItemSubtype();
                Item emptyMetalB = ItemBlazingLavaBucket.getMiteEmptyBucket(sub);
                injectBlazingFuel(ItemBlazingLavaBucket.BLAZING_BUCKET_MB);
                this.slots[9] = emptyMetalB != null ? new ItemStack(emptyMetalB) : null;
                return true;
            }
            return false;
        }
        if ((TinkerContent.blazingPyrotheum != null && fuelStack.itemID == TinkerContent.blazingPyrotheum.itemID)
                || TwilightHardcoreLinkage.isTwilightFieryCatalyst(fuelStack)) {
            if (canAcceptBlazingFuel(2000)) {
                injectBlazingFuel(2000);
                this.decrStackSize(9, 1);
                return true;
            }
            return false;
        }
        if (this.fuelMb >= MAX_FUEL_MB) return false;
        Item emptyBucket = getEmptyForLavaBucket(fuelStack.getItem());
        if (emptyBucket != null && this.fuelMb + 4000 <= MAX_FUEL_MB) {
            this.fuelMb += 4000;
            this.slots[9] = new ItemStack(emptyBucket);
            return true;
        }
        if (fuelStack.itemID == Item.blazeRod.itemID && this.fuelMb + 1000 <= MAX_FUEL_MB) {
            this.fuelMb += 1000;
            this.decrStackSize(9, 1);
            return true;
        }
        if (fuelStack.itemID == Item.coal.itemID && this.fuelMb + 250 <= MAX_FUEL_MB) {
            this.fuelMb += 250;
            this.decrStackSize(9, 1);
            return true;
        }
        return false;
    }

    public boolean runAlloyingStep() {
        boolean any = false;
        // --- 1. Tier < Lv.5 Alloys (1000°C Ordinary Lava OR 2000°C Blazing Lava) ---
        // Gleaming Silver (辉银 Lv.4, 9.5级): Silver 2 + Copper 1 + Nickel/Iron 1 -> 4 ingots (1000°C OK!)
        if (getFluidAmount("silver") >= 72 && getFluidAmount("copper") >= 36) {
            String third = getFluidAmount("nickel") >= 36 ? "nickel" : (getFluidAmount("iron") >= 36 ? "iron" : null);
            if (third != null) {
                drainFluid("silver", 72);
                drainFluid("copper", 36);
                drainFluid(third, 36);
                addFluid("sterlingsilver", 144);
                any = true;
            }
        }

        // --- 2. Mithril-Tier (Lv.5+) and Above Alloys: STRICTLY REQUIRE 2000°C BLAZING LAVA (`blazingFuelMb`)! ---
        // (a) Orichalcum (奥利哈刚 Lv.5, 10.5级): Mithril 1 + Gold 2 + Ancient Metal 1 -> 3 ingots [Requires 2000°C Blazing Lava!]
        if (getFluidAmount("mithril") >= 36 && getFluidAmount("gold") >= 72 && getFluidAmount("ancient_metal") >= 36
                && consumeBlazingFuelForHighAlloy(15)) {
            drainFluid("mithril", 36);
            drainFluid("gold", 72);
            drainFluid("ancient_metal", 36);
            addFluid("aetherium", 108);
            any = true;
        }
        // (b) Magma Steel (熔岩钢 Lv.5, 10.8级): Iron 2 + Ardite 1 + Obsidian 1 -> 3 ingots [Requires 2000°C Blazing Lava!]
        if (getFluidAmount("iron") >= 72 && getFluidAmount("ardite") >= 36 && getFluidAmount("obsidian") >= 36
                && consumeBlazingFuelForHighAlloy(15)) {
            drainFluid("iron", 72);
            drainFluid("ardite", 36);
            drainFluid("obsidian", 36);
            addFluid("hellsteel", 108);
            any = true;
        }
        // (c) Cobalt Steel (钴钢 Lv.6, 12.0级): Adamantium 1 + Cobalt 1 + Mithril 1 -> 2 ingots [Requires 2000°C Blazing Lava!]
        if (getFluidAmount("adamantium") >= 36 && getFluidAmount("cobalt") >= 36 && getFluidAmount("mithril") >= 36
                && consumeBlazingFuelForHighAlloy(20)) {
            drainFluid("adamantium", 36);
            drainFluid("cobalt", 36);
            drainFluid("mithril", 36);
            addFluid("celestial", 72);
            any = true;
        }
        // (d) Titan Gold (泰坦金 Lv.7, 13.0级 - Pre-Dragon Endgame Alloy!):
        //     Manyullyn 1 + Adamantium 1 + Ancient Metal (or Vibranium) 1 -> 2 ingots [Requires 2000°C Blazing Lava!]
        if (getFluidAmount("manyullyn") >= 36 && getFluidAmount("adamantium") >= 36 && this.blazingFuelMb >= 25) {
            String royalFluid = getFluidAmount("ancient_metal") >= 36 ? "ancient_metal"
                    : (getFluidAmount("vibranium") >= 36 ? "vibranium" : null);
            if (royalFluid != null && consumeBlazingFuelForHighAlloy(25)) {
                drainFluid("manyullyn", 36);
                drainFluid("adamantium", 36);
                drainFluid(royalFluid, 36);
                addFluid("primordial", 72);
                any = true;
            }
        }
        // (e) Manyullyn (玛玉灵 Lv.5): Cobalt 1 + Ardite 1 -> 1 ingot [Requires 2000°C Blazing Lava!]
        if (getFluidAmount("cobalt") >= 36 && getFluidAmount("ardite") >= 36
                && consumeBlazingFuelForHighAlloy(10)) {
            drainFluid("cobalt", 36);
            drainFluid("ardite", 36);
            addFluid("manyullyn", 36);
            any = true;
        }
        // (f) High-Difficulty Special Twilight Forest Exclusive Boss Alloying Routes (2000°C Blazing Lava):
        //     1) Hydra Blood Magma Steel: Iron 2 + Fiery Essence 1 + Obsidian 1 -> Magma Steel 3
        //     2) Fiery Titan Gold: Twilight Fiery 1 + Adamantium 1 + Mithril/Manyullyn/Ancient Metal 1 -> Titan Gold 2
        if (TwilightHardcoreLinkage.isHardcoreTwilightLoaded()) {
            if (getFluidAmount("iron") >= 72 && getFluidAmount("fiery_essence") >= 36 && getFluidAmount("obsidian") >= 36
                    && consumeBlazingFuelForHighAlloy(15)) {
                drainFluid("iron", 72);
                drainFluid("fiery_essence", 36);
                drainFluid("obsidian", 36);
                addFluid("hellsteel", 108);
                any = true;
            }
            if (getFluidAmount("twilight_fiery") >= 36 && getFluidAmount("adamantium") >= 36 && this.blazingFuelMb >= 25) {
                String thirdTw = getFluidAmount("mithril") >= 36 ? "mithril"
                        : (getFluidAmount("manyullyn") >= 36 ? "manyullyn"
                        : (getFluidAmount("ancient_metal") >= 36 ? "ancient_metal" : null));
                if (thirdTw != null && consumeBlazingFuelForHighAlloy(25)) {
                    drainFluid("twilight_fiery", 36);
                    drainFluid("adamantium", 36);
                    drainFluid(thirdTw, 36);
                    addFluid("primordial", 72);
                    any = true;
                }
            }
        }
        if (getFluidAmount("iron") >= 36 && getFluidAmount("purpleslime") >= 62 && getFluidAmount("stone") >= 36) {
            drainFluid("iron", 36);
            drainFluid("purpleslime", 62);
            drainFluid("stone", 36);
            addFluid("knightslime", 36);
            any = true;
        }
        if (getFluidAmount("iron") >= 36 && getFluidAmount("blood") >= 20 && getFluidAmount("clay") >= 36) {
            drainFluid("iron", 36);
            drainFluid("blood", 20);
            drainFluid("clay", 36);
            addFluid("pigiron", 36);
            any = true;
        }
        if (getFluidAmount("copper") >= 36 && getFluidAmount("aluminum") >= 108) {
            drainFluid("copper", 36);
            drainFluid("aluminum", 108);
            addFluid("alubrass", 144);
            any = true;
        }
        if (getFluidAmount("gold") >= 36 && getFluidAmount("silver") >= 36 && getFluidAmount("mithril") < 36) {
            drainFluid("gold", 36);
            drainFluid("silver", 36);
            addFluid("electrum", 72);
            any = true;
        }
        if (getFluidAmount("copper") >= 108 && getFluidAmount("tin") >= 36) {
            drainFluid("copper", 108);
            drainFluid("tin", 36);
            addFluid("bronze", 144);
            any = true;
        }
        if (getFluidAmount("iron") >= 144 && getFluidAmount("fiery_essence") >= 144) {
            drainFluid("iron", 144);
            drainFluid("fiery_essence", 144);
            addFluid("twilight_fiery", 144);
            any = true;
        }
        if (getFluidAmount("iron") >= 36 && getFluidAmount("coal") >= 50) {
            drainFluid("iron", 36);
            drainFluid("coal", 50);
            addFluid("steel", 36);
            any = true;
        }
        return any;
    }

    public static TinkerAddonApi.MeltResult getMeltValue(ItemStack stack) {
        if (stack == null) return null;
        slimeknights.tconstruct.mite.lib.DynamicModMaterialScanner.ensureScanned();
        Item it = stack.getItem();
        int id = stack.itemID;
        Item fBlood = TinkerMaterials.reflectTwilightItem("fiery_blood");
        Item fTears = TinkerMaterials.reflectTwilightItem("fiery_tears");
        if ((fBlood != null && id == fBlood.itemID) || (fTears != null && id == fTears.itemID)) {
            return new TinkerAddonApi.MeltResult("fiery_essence", 144);
        }
        String dynOreFluid = TinkerMaterials.getDynamicFluidForOre(id);
        if (dynOreFluid != null) {
            return new TinkerAddonApi.MeltResult(dynOreFluid, 288);
        }

        if (TinkerContent.oreCobalt != null && id == TinkerContent.oreCobalt.blockID) return new TinkerAddonApi.MeltResult("cobalt", 288);
        if (TinkerContent.oreArdite != null && id == TinkerContent.oreArdite.blockID) return new TinkerAddonApi.MeltResult("ardite", 288);
        if (id == Block.oreCopper.blockID) return new TinkerAddonApi.MeltResult("copper", 288);
        if (id == Block.oreSilver.blockID) return new TinkerAddonApi.MeltResult("silver", 288);
        if (id == Block.oreGold.blockID) return new TinkerAddonApi.MeltResult("gold", 288);
        if (id == Block.oreIron.blockID) return new TinkerAddonApi.MeltResult("iron", 288);
        if (id == Block.oreMithril.blockID) return new TinkerAddonApi.MeltResult("mithril", 288);
        if (id == Block.oreAdamantium.blockID) return new TinkerAddonApi.MeltResult("adamantium", 288);
        if (id == Block.obsidian.blockID) return new TinkerAddonApi.MeltResult("obsidian", 288);
        if (id == Block.cobblestone.blockID || id == Block.stone.blockID) return new TinkerAddonApi.MeltResult("stone", 72);
        if (id == Item.clay.itemID) return new TinkerAddonApi.MeltResult("clay", 144);
        if (id == Item.rottenFlesh.itemID) return new TinkerAddonApi.MeltResult("blood", 40);
        if (id == Item.slimeBall.itemID) return new TinkerAddonApi.MeltResult("purpleslime", 250);
        if (id == Item.coal.itemID) return new TinkerAddonApi.MeltResult("coal", 100);
        if (id == Block.sand.blockID) return new TinkerAddonApi.MeltResult("aluminum", 144);
        if (id == Block.gravel.blockID) return new TinkerAddonApi.MeltResult("tin", 72);

        for (TinkerMaterial m : TinkerMaterials.all()) {
            if (!m.isCastableMetal()) continue;
            int u = TinkerMaterials.getRepairUnits(stack, m.id);
            if (u > 0) return new TinkerAddonApi.MeltResult(m.castFluid, u * 16);
        }

        if (it instanceof ItemTinkerPart) {
            ItemTinkerPart part = (ItemTinkerPart) it;
            TinkerMaterial pm = TinkerMaterials.get(ItemTinkerPart.getMaterialId(stack));
            if (pm.isCastableMetal()) return new TinkerAddonApi.MeltResult(pm.castFluid, part.ingotCost * 144);
        }

        // Standalone MITE-MetalClubs / ItemCudgel melting support (3 ingots + 4 nuggets = 496 mB scaled by remaining durability!)
        if (it instanceof net.minecraft.ItemCudgel) {
            net.minecraft.Material cm = ((net.minecraft.ItemCudgel) it).getToolMaterial();
            String cFluid = null;
            if (cm == net.minecraft.Material.copper) cFluid = "copper";
            else if (cm == net.minecraft.Material.silver) cFluid = "silver";
            else if (cm == net.minecraft.Material.gold) cFluid = "gold";
            else if (cm == net.minecraft.Material.iron) cFluid = "iron";
            else if (cm == net.minecraft.Material.ancient_metal) cFluid = "ancient_metal";
            else if (cm == net.minecraft.Material.mithril) cFluid = "mithril";
            else if (cm == net.minecraft.Material.adamantium) cFluid = "adamantium";
            else if (cm != null) {
                for (TinkerMaterial dm : TinkerMaterials.all()) {
                    ItemStack rep = TinkerMaterials.getRepresentativeItem(dm.id);
                    if (rep != null && rep.getItem() != null && rep.getItem().getMaterialForRepairs() == cm && dm.castFluid != null) {
                        cFluid = dm.castFluid;
                        break;
                    }
                }
            }
            if (cFluid != null) {
                int maxD = Math.max(1, stack.getMaxDamage());
                float ratio = Math.max(0.15f, Math.min(1.0f, (maxD - stack.getItemDamage()) / (float) maxD));
                return new TinkerAddonApi.MeltResult(cFluid, Math.max(72, Math.round(496 * ratio)));
            }
        }
        for (TinkerAddonApi.ISmelteryCastHandler h : TinkerAddonApi.getCastHandlers()) {
            TinkerAddonApi.MeltResult r = h.tryMelt(stack);
            if (r != null) return r;
        }
        return null;
    }

    /**
     * Pure non-mutating cast planner! Computes exact fluid cost, output stack, mold consumption & cool time
     * BEFORE draining any fluid so occupied GUI output slots or busy tables never spill items onto the ground!
     */
    public PlannedCast planCast(boolean basin, ItemStack mold) {
        if (basin && mold != null && mold.itemID == Block.planks.blockID && this.fuelMb >= 250 && TinkerContent.lavawood != null) {
            return new PlannedCast("lava", 250, new ItemStack(TinkerContent.lavawood, 1, 0), true, 60, true);
        }
        if (this.fluids.isEmpty()) return null;
        FluidEntry bottom = this.fluids.get(0);
        String fl = bottom.fluid;
        int avail = bottom.amountMb;

        if (basin) {
            if (mold != null) return null; // Basin block casting requires empty basin (unless planks -> lavawood above)
            if (avail < 1296) return null;
            TinkerMaterial mat = TinkerMaterials.byFluid(fl);
            if (mat == null) return null;
            Block outBlk = getStorageBlockForMaterial(mat.id);
            if (outBlk == null) return null;
            return new PlannedCast(fl, 1296, new ItemStack(outBlk, 1, 0), false, 84, false);
        }

        // 1. Forging MITE 196 Tiered Permanent Metal Cast (Lv.2..Lv.7) by pouring 288 mB (144 mB Alubrass) of ANY Tier-T metal
        //    onto an existing Part template (or Brick/Ingot for Universal Ingot Cast)!
        int forgedTier = CastTierSystem.getForgedCastTierFromFluid(fl);
        int makeCastCost = CastTierSystem.getMakeCastFluidCostMb(fl);
        if (forgedTier >= CastTierSystem.TIER_COPPER_GOLD && avail >= makeCastCost) {
            if (mold != null && mold.getItem() instanceof ItemTinkerPart) {
                int pIdx = ((ItemTinkerPart) mold.getItem()).partIndex;
                ItemStack outCast = CastTierSystem.createTieredCast(TinkerContent.metalCast, pIdx, forgedTier);
                return new PlannedCast(fl, makeCastCost, outCast, true, 56, false);
            }
            if (mold != null && (mold.itemID == Item.ingotIron.itemID || mold.itemID == Item.brick.itemID
                    || (TinkerContent.searedBrickItem != null && mold.itemID == TinkerContent.searedBrickItem.itemID))) {
                ItemStack ingotCast = CastTierSystem.createTieredCast(TinkerContent.metalCast, TinkerContent.PART_KEYS.length, forgedTier);
                return new PlannedCast(fl, makeCastCost, ingotCast, true, 56, false);
            }
        }

        // 2. Addon Table Casts (e.g. Construct's Armory Clay & Permanent Armor Casts!)
        if (mold != null) {
            for (TinkerAddonApi.ISmelteryCastHandler h : TinkerAddonApi.getCastHandlers()) {
                TinkerAddonApi.CastResult cr = h.tryTableCast(fl, avail, mold);
                if (cr != null && avail >= cr.amountMb) {
                    return new PlannedCast(fl, cr.amountMb, cr.output.copy(), cr.consumeMold, Math.max(56, cr.coolingTicks), false);
                }
            }
        }

        // 3. TConstruct 2 Clay Cast (Lv.2 single-use) / MITE 196 Tiered Permanent Metal Cast (Lv.2..Lv.7) -> Tool Part or Ingot!
        //    Enforces MITE 196 Workbench Rule: castTier >= requiredMaterialTier allows direct pouring!
        TinkerMaterial mat = TinkerMaterials.byFluid(fl);
        if (mat != null && mat.id != TinkerMaterials.STONE && mold != null && mold.getItem() instanceof ItemTinkerMold) {
            ItemTinkerMold tm = (ItemTinkerMold) mold.getItem();
            if (tm.kind == ItemTinkerMold.KIND_CLAY_CAST || tm.kind == ItemTinkerMold.KIND_METAL_CAST) {
                int sub = mold.getItemSubtype();
                boolean isClay = (tm.kind == ItemTinkerMold.KIND_CLAY_CAST);
                boolean isIngotCast = (sub == TinkerContent.PART_KEYS.length);
                int effectiveTier = isClay ? CastTierSystem.TIER_COPPER_GOLD : CastTierSystem.getCastTier(mold);
                if (CastTierSystem.canCastFluidWithTier(effectiveTier, fl, isIngotCast)) {
                    if (sub >= 0 && sub < TinkerContent.PART_KEYS.length) {
                        int need = TinkerContent.PART_INGOT_COSTS[sub] * 144;
                        if (avail >= need) {
                            return new PlannedCast(fl, need, new ItemStack(TinkerContent.PARTS[sub], 1, mat.id), isClay, 56, false);
                        }
                    } else if (isIngotCast && avail >= 144) {
                        ItemStack ingot = TinkerMaterials.getRepresentativeItem(mat.id);
                        if (ingot != null) {
                            return new PlannedCast(fl, 144, new ItemStack(ingot.getItem(), 1, ingot.getItemSubtype()), isClay, 48, false);
                        }
                    }
                }
            }
        }

        // 4. Molten Clay poured onto a Part -> Single-Use Clay Cast!
        if ("clay".equals(fl) && avail >= 288 && mold != null && mold.getItem() instanceof ItemTinkerPart) {
            int pIdx = ((ItemTinkerPart) mold.getItem()).partIndex;
            return new PlannedCast(fl, 288, new ItemStack(TinkerContent.clayCast, 1, pIdx), false, 48, false);
        }

        // 5. Empty mold slot -> only Seared Stone -> Seared Brick (144 mB); metal ingots require Ingot Cast!
        if (mold == null && "stone".equals(fl) && avail >= 144 && TinkerContent.searedBrickItem != null) {
            return new PlannedCast(fl, 144, new ItemStack(TinkerContent.searedBrickItem, 1, 0), false, 48, false);
        }
        return null;
    }

    /**
     * Returns an exact MITE 196 Cast Tier mismatch diagnostic string if casting failed specifically because
     * the placed Cast's tier is lower than the bottom molten metal's required tier; null otherwise.
     */
    public String getCastBlockReason(boolean basin, ItemStack mold) {
        if (basin || mold == null || this.fluids.isEmpty()) return null;
        String fl = this.fluids.get(0).fluid;
        if (mold.getItem() instanceof ItemTinkerMold) {
            ItemTinkerMold tm = (ItemTinkerMold) mold.getItem();
            if (tm.kind == ItemTinkerMold.KIND_CLAY_CAST || tm.kind == ItemTinkerMold.KIND_METAL_CAST) {
                int sub = mold.getItemSubtype();
                boolean isIngot = (sub == TinkerContent.PART_KEYS.length);
                boolean isClay = (tm.kind == ItemTinkerMold.KIND_CLAY_CAST);
                int effTier = isClay ? CastTierSystem.TIER_COPPER_GOLD : CastTierSystem.getCastTier(mold);
                if (!CastTierSystem.canCastFluidWithTier(effTier, fl, isIngot)) {
                    return CastTierSystem.formatTierMismatchReason(effTier, isClay, fl);
                }
            }
        }
        // Also check addon casts (e.g. ConArm Armor Casts) via NBT CastTier / clay_cast unlocalized name!
        String unloc = mold.getItem().getUnlocalizedName();
        if (unloc != null && unloc.contains("conarm.") && unloc.endsWith("_cast")) {
            boolean isClay = unloc.endsWith("_clay_cast");
            int effTier = isClay ? CastTierSystem.TIER_COPPER_GOLD : CastTierSystem.getCastTier(mold);
            if (!CastTierSystem.canCastFluidWithTier(effTier, fl, false)) {
                return CastTierSystem.formatTierMismatchReason(effTier, isClay, fl);
            }
        }
        return null;
    }

    /** Executes immediate cast (used by GUI button when valid Drain exists & output slot can hold result, and by unit tests). */
    public ItemStack performQuickCast(boolean basin) {
        PlannedCast plan = planCast(basin, this.slots[10]);
        if (plan == null) return null;
        if (plan.usesLavaFuel) {
            consumeMeltingFuel(plan.amountMb);
        } else {
            drainFluid(plan.fluid, plan.amountMb);
        }
        if (plan.consumeMold) {
            this.decrStackSize(10, 1);
        }
        return plan.output;
    }

    public static Block getStorageBlockForMaterial(int matId) {
        return TinkerMaterials.getStorageBlock(matId);
    }

    @Override public int getSizeInventory() { return this.slots.length; }
    @Override public ItemStack getStackInSlot(int idx) { return (idx >= 0 && idx < this.slots.length) ? this.slots[idx] : null; }

    @Override
    public ItemStack decrStackSize(int idx, int count) {
        if (idx < 0 || idx >= this.slots.length || this.slots[idx] == null) return null;
        if (this.slots[idx].stackSize <= count) {
            ItemStack s = this.slots[idx];
            this.slots[idx] = null;
            this.onInventoryChanged();
            return s;
        }
        ItemStack s = this.slots[idx].splitStack(count);
        if (this.slots[idx].stackSize == 0) this.slots[idx] = null;
        this.onInventoryChanged();
        return s;
    }

    @Override
    public ItemStack getStackInSlotOnClosing(int idx) {
        if (idx < 0 || idx >= this.slots.length || this.slots[idx] == null) return null;
        ItemStack s = this.slots[idx];
        this.slots[idx] = null;
        return s;
    }

    @Override
    public void setInventorySlotContents(int idx, ItemStack stack) {
        if (idx < 0 || idx >= this.slots.length) return;
        this.slots[idx] = stack;
        if (stack != null && stack.stackSize > this.getInventoryStackLimit()) {
            stack.stackSize = this.getInventoryStackLimit();
        }
        this.onInventoryChanged();
    }

    @Override public String getUnlocalizedInvName() { return "container.tconstruct.smeltery"; }
    @Override public int getInventoryStackLimit() { return 64; }

    @Override
    public boolean isUseableByPlayer(EntityPlayer player) {
        if (this.worldObj == null) return true;
        if (!this.structureValid) return false;
        if (this.worldObj.getBlockTileEntity(this.xCoord, this.yCoord, this.zCoord) != this) return false;
        return player.getDistanceSq(this.xCoord + 0.5, this.yCoord + 0.5, this.zCoord + 0.5) <= 64.0;
    }

    @Override public void openChest() {}
    @Override public void closeChest() {}
    @Override public boolean isItemValidForSlot(int idx, ItemStack stack) { return idx != 11; }

    @Override
    public void destroyInventory() {
        for (int i = 0; i < this.slots.length; i++) this.slots[i] = null;
        this.extraCavityItems.clear();
        this.extraCavityProgress.clear();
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
        this.fuelMb = nbt.getInteger("FuelMb");
        this.blazingFuelMb = Math.max(0, Math.min(this.fuelMb, nbt.getInteger("BlazingFuelMb")));
        if (nbt.hasKey("StructValid")) {
            this.structureValid = nbt.getBoolean("StructValid");
            this.minWallX = nbt.getInteger("MinWX");
            this.maxWallX = nbt.getInteger("MaxWX");
            this.minWallY = nbt.getInteger("MinWY");
            this.maxWallY = nbt.getInteger("MaxWY");
            this.minWallZ = nbt.getInteger("MinWZ");
            this.maxWallZ = nbt.getInteger("MaxWZ");
            this.interiorWidth = Math.max(1, this.maxWallX - this.minWallX - 1);
            this.interiorDepth = Math.max(1, this.maxWallZ - this.minWallZ - 1);
        }
        this.structureLayers = Math.max(1, nbt.getInteger("Layers"));
        this.maxCapacityMb = Math.max(1440, nbt.getInteger("MaxCap"));
        if (!nbt.hasKey("MaxCap")) this.maxCapacityMb = DEFAULT_CAPACITY_MB;
        NBTTagList list = nbt.getTagList("Items");
        for (int i = 0; i < this.slots.length; i++) this.slots[i] = null;
        for (int i = 0; i < list.tagCount(); i++) {
            NBTTagCompound tag = (NBTTagCompound) list.tagAt(i);
            int s = tag.getByte("Slot") & 255;
            if (s < this.slots.length) this.slots[s] = ItemStack.loadItemStackFromNBT(tag);
        }
        this.fluids.clear();
        NBTTagList flList = nbt.getTagList("Fluids");
        for (int i = 0; i < flList.tagCount(); i++) {
            NBTTagCompound fTag = (NBTTagCompound) flList.tagAt(i);
            String fk = fTag.getString("Fluid");
            int amt = fTag.getInteger("Amt");
            if (!fk.isEmpty() && amt > 0) this.fluids.add(new FluidEntry(fk, amt));
        }
        this.extraCavityItems.clear();
        this.extraCavityProgress.clear();
        if (nbt.hasKey("CavityItems")) {
            NBTTagList cList = nbt.getTagList("CavityItems");
            for (int i = 0; i < cList.tagCount(); i++) {
                NBTTagCompound cTag = (NBTTagCompound) cList.tagAt(i);
                ItemStack st = ItemStack.loadItemStackFromNBT(cTag);
                if (st != null && st.stackSize > 0) {
                    this.extraCavityItems.add(st);
                    this.extraCavityProgress.add(cTag.getInteger("Prog"));
                }
            }
        }
    }

    @Override
    public void writeToNBT(NBTTagCompound nbt) {
        super.writeToNBT(nbt);
        nbt.setInteger("FuelMb", this.fuelMb);
        nbt.setInteger("BlazingFuelMb", Math.max(0, Math.min(this.fuelMb, this.blazingFuelMb)));
        nbt.setBoolean("StructValid", this.structureValid);
        nbt.setInteger("MinWX", this.minWallX);
        nbt.setInteger("MaxWX", this.maxWallX);
        nbt.setInteger("MinWY", this.minWallY);
        nbt.setInteger("MaxWY", this.maxWallY);
        nbt.setInteger("MinWZ", this.minWallZ);
        nbt.setInteger("MaxWZ", this.maxWallZ);
        nbt.setInteger("Layers", this.structureLayers);
        nbt.setInteger("MaxCap", this.maxCapacityMb);
        NBTTagList list = new NBTTagList();
        for (int i = 0; i < this.slots.length; i++) {
            if (this.slots[i] != null) {
                NBTTagCompound tag = new NBTTagCompound();
                tag.setByte("Slot", (byte) i);
                this.slots[i].writeToNBT(tag);
                list.appendTag(tag);
            }
        }
        nbt.setTag("Items", list);
        NBTTagList flList = new NBTTagList();
        for (FluidEntry e : this.fluids) {
            NBTTagCompound fTag = new NBTTagCompound();
            fTag.setString("Fluid", e.fluid);
            fTag.setInteger("Amt", e.amountMb);
            flList.appendTag(fTag);
        }
        nbt.setTag("Fluids", flList);
        NBTTagList cList = new NBTTagList();
        for (int i = 0; i < this.extraCavityItems.size(); i++) {
            ItemStack st = this.extraCavityItems.get(i);
            if (st != null && st.stackSize > 0) {
                NBTTagCompound cTag = new NBTTagCompound();
                st.writeToNBT(cTag);
                cTag.setInteger("Prog", i < this.extraCavityProgress.size() ? this.extraCavityProgress.get(i) : 0);
                cList.appendTag(cTag);
            }
        }
        nbt.setTag("CavityItems", cList);
    }
}

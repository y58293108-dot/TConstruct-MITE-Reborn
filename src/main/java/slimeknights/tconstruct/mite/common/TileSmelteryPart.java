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

import net.minecraft.EnumParticle;
import net.minecraft.ItemStack;
import net.minecraft.NBTTagCompound;
import net.minecraft.Packet;
import net.minecraft.Packet132TileEntityData;
import net.minecraft.TileEntity;

public class TileSmelteryPart extends TileEntity {
    public static final float POUR_PHASE_FRACTION = 0.64f;
    public int partType = 0;

    // Seared Tank state (0..4000 mB per tank!)
    public static final int TANK_CAPACITY_MB = 4000;
    public int lavaMb = 0;
    public int blazingLavaMb = 0;

    // Casting Table / Casting Basin / Faucet state
    public ItemStack moldStack = null;    // Mold or template item sitting visibly on table/basin
    public ItemStack outputStack = null;  // Cooled finished product sitting visibly on table/basin
    public ItemStack pendingOutput = null;
    public boolean consumeMoldOnFinish = false;
    public String pouringFluid = "";
    public int pourColor = 0xFF8800;
    public int coolTicks = 0;
    public int maxCoolTicks = 0;

    // Faucet visual stream timer (client+server synced)
    public int faucetStreamTicks = 0;
    public int faucetMaxStreamTicks = 0;

    public TileSmelteryPart() {}

    public TileSmelteryPart(int partType) {
        this.partType = partType;
    }

    @Override
    public double getMaxRenderDistanceSquared() {
        return 4096.0D;
    }

    public void syncToClients() {
        this.onInventoryChanged();
        if (this.worldObj != null) {
            this.worldObj.markBlockForUpdate(this.xCoord, this.yCoord, this.zCoord);
        }
    }

    @Override
    public void updateEntity() {
        if (this.worldObj == null) return;

        if (this.faucetStreamTicks > 0) {
            this.faucetStreamTicks--;
            if (this.worldObj.isRemote) {
                if (this.faucetStreamTicks % 8 == 0) {
                    double ox = (this.worldObj.rand.nextDouble() - 0.5) * 0.14;
                    double oz = (this.worldObj.rand.nextDouble() - 0.5) * 0.14;
                    this.worldObj.spawnParticle(EnumParticle.smoke, this.xCoord + 0.5 + ox, this.yCoord + 0.40, this.zCoord + 0.5 + oz, 0.0, 0.015, 0.0);
                }
                if (this.faucetStreamTicks % 15 == 4) {
                    this.worldObj.spawnParticle(EnumParticle.lava, this.xCoord + 0.5, this.yCoord + 0.34, this.zCoord + 0.5, 0.0, 0.0, 0.0);
                }
            }
            if (this.faucetStreamTicks == 0) {
                this.faucetMaxStreamTicks = 0;
            }
        }

        if (this.maxCoolTicks > 0 && this.coolTicks < this.maxCoolTicks) {
            this.coolTicks++;
            if (this.worldObj.isRemote) {
                float prog = this.coolTicks / (float) this.maxCoolTicks;
                int pt = this.partType;
                if (this.getBlockType() instanceof BlockSmelteryPart) {
                    pt = ((BlockSmelteryPart) this.getBlockType()).partType;
                }
                boolean isBasin = (pt == BlockSmelteryPart.PART_CASTING_BASIN);
                double surfY = isBasin
                        ? (this.yCoord + 0.28 + 0.68 * Math.min(1.0f, prog / POUR_PHASE_FRACTION))
                        : (this.yCoord + 1.01);
                if (prog <= POUR_PHASE_FRACTION) {
                    if (this.coolTicks % 7 == 0) {
                        double rx = this.xCoord + 0.30 + this.worldObj.rand.nextDouble() * 0.40;
                        double rz = this.zCoord + 0.30 + this.worldObj.rand.nextDouble() * 0.40;
                        this.worldObj.spawnParticle(EnumParticle.smoke, rx, surfY, rz, 0.0, 0.02, 0.0);
                    }
                } else {
                    if (this.coolTicks % 4 == 0) {
                        double rx = this.xCoord + 0.22 + this.worldObj.rand.nextDouble() * 0.56;
                        double rz = this.zCoord + 0.22 + this.worldObj.rand.nextDouble() * 0.56;
                        this.worldObj.spawnParticle(EnumParticle.smoke, rx, surfY, rz, 0.0, 0.035, 0.0);
                    }
                    if (this.coolTicks >= this.maxCoolTicks) {
                        for (int i = 0; i < 4; i++) {
                            double rx = this.xCoord + 0.25 + this.worldObj.rand.nextDouble() * 0.50;
                            double rz = this.zCoord + 0.25 + this.worldObj.rand.nextDouble() * 0.50;
                            this.worldObj.spawnParticle(EnumParticle.smoke, rx, surfY + 0.02, rz, 0.0, 0.05, 0.0);
                        }
                    }
                }
            } else if (this.coolTicks >= this.maxCoolTicks) {
                if (this.consumeMoldOnFinish) {
                    this.moldStack = null;
                }
                this.outputStack = this.pendingOutput;
                this.pendingOutput = null;
                this.pouringFluid = "";
                this.coolTicks = 0;
                this.maxCoolTicks = 0;
                this.consumeMoldOnFinish = false;
                this.worldObj.playSoundEffect(this.xCoord + 0.5, this.yCoord + 0.5, this.zCoord + 0.5, "random.fizz", 0.65f, 1.35f);
                syncToClients();
            }
        }
    }

    public boolean isCastingInProgress() {
        return this.maxCoolTicks > 0 && this.coolTicks < this.maxCoolTicks;
    }

    public float getCastProgress(float partial) {
        if (this.maxCoolTicks <= 0) return 0.0f;
        return Math.max(0.0f, Math.min(1.0f, (this.coolTicks + partial) / (float) this.maxCoolTicks));
    }

    /** Phase 1 (0%..64%): Molten metal fills the Casting Table recess or Casting Basin cavity from 0.0 -> 1.0. */
    public float getFillFraction(float partial) {
        if (!isCastingInProgress()) return 0.0f;
        float p = getCastProgress(partial);
        return Math.max(0.0f, Math.min(1.0f, p / POUR_PHASE_FRACTION));
    }

    /** Phase 2 (64%..100%): Full molten metal cools, darkens, and solidifies around the 3D cast output from 0.0 -> 1.0. */
    public float getCoolingQuenchFraction(float partial) {
        if (!isCastingInProgress()) return 0.0f;
        float p = getCastProgress(partial);
        if (p <= POUR_PHASE_FRACTION) return 0.0f;
        return Math.max(0.0f, Math.min(1.0f, (p - POUR_PHASE_FRACTION) / (1.0f - POUR_PHASE_FRACTION)));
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
        this.partType = nbt.getInteger("PartType");
        this.lavaMb = nbt.getInteger("LavaMb");
        this.blazingLavaMb = Math.max(0, Math.min(this.lavaMb, nbt.getInteger("BlazingLavaMb")));
        this.moldStack = nbt.hasKey("Mold") ? ItemStack.loadItemStackFromNBT(nbt.getCompoundTag("Mold")) : null;
        this.outputStack = nbt.hasKey("Out") ? ItemStack.loadItemStackFromNBT(nbt.getCompoundTag("Out")) : null;
        this.pendingOutput = nbt.hasKey("Pend") ? ItemStack.loadItemStackFromNBT(nbt.getCompoundTag("Pend")) : null;
        this.consumeMoldOnFinish = nbt.getBoolean("ConsumeMold");
        this.pouringFluid = nbt.getString("Fluid");
        this.pourColor = nbt.getInteger("PourColor");
        this.coolTicks = nbt.getInteger("CoolTicks");
        this.maxCoolTicks = nbt.getInteger("MaxCoolTicks");
        this.faucetStreamTicks = nbt.getInteger("FaucetTicks");
        this.faucetMaxStreamTicks = nbt.hasKey("FaucetMaxTicks")
                ? nbt.getInteger("FaucetMaxTicks")
                : (this.faucetStreamTicks > 0 ? Math.max(this.faucetStreamTicks, 36) : 0);
    }

    @Override
    public void writeToNBT(NBTTagCompound nbt) {
        super.writeToNBT(nbt);
        nbt.setInteger("PartType", this.partType);
        nbt.setInteger("LavaMb", this.lavaMb);
        nbt.setInteger("BlazingLavaMb", Math.max(0, Math.min(this.lavaMb, this.blazingLavaMb)));
        if (this.moldStack != null) {
            NBTTagCompound m = new NBTTagCompound();
            this.moldStack.writeToNBT(m);
            nbt.setCompoundTag("Mold", m);
        }
        if (this.outputStack != null) {
            NBTTagCompound o = new NBTTagCompound();
            this.outputStack.writeToNBT(o);
            nbt.setCompoundTag("Out", o);
        }
        if (this.pendingOutput != null) {
            NBTTagCompound p = new NBTTagCompound();
            this.pendingOutput.writeToNBT(p);
            nbt.setCompoundTag("Pend", p);
        }
        nbt.setBoolean("ConsumeMold", this.consumeMoldOnFinish);
        nbt.setString("Fluid", this.pouringFluid == null ? "" : this.pouringFluid);
        nbt.setInteger("PourColor", this.pourColor);
        nbt.setInteger("CoolTicks", this.coolTicks);
        nbt.setInteger("MaxCoolTicks", this.maxCoolTicks);
        nbt.setInteger("FaucetTicks", this.faucetStreamTicks);
        nbt.setInteger("FaucetMaxTicks", this.faucetMaxStreamTicks);
    }
}

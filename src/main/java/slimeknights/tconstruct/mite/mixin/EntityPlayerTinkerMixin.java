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

import net.minecraft.Block;
import net.minecraft.EnchantmentHelper;
import net.minecraft.Entity;
import net.minecraft.EntityLivingBase;
import net.minecraft.EntityPlayer;
import net.minecraft.EntitySkeleton;
import net.minecraft.EntitySlime;
import net.minecraft.EnumLevelBonus;
import net.minecraft.ItemStack;
import net.minecraft.Material;
import net.minecraft.NBTTagCompound;
import slimeknights.tconstruct.mite.common.ITinkerPlayer;
import net.minecraft.Potion;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import slimeknights.tconstruct.mite.common.ItemTinkerGadget;
import slimeknights.tconstruct.mite.common.ItemTinkerTool;
import slimeknights.tconstruct.mite.common.ToolCategory;
import slimeknights.tconstruct.mite.lib.TinkerTraits;
import slimeknights.tconstruct.mite.lib.ToolBuilder;

@Mixin(EntityPlayer.class)
public abstract class EntityPlayerTinkerMixin extends EntityLivingBase implements ITinkerPlayer {
    public EntityPlayerTinkerMixin() {
        super(null);
    }

    @Unique private double tcon2$pendingBounceVel = 0.0;
    @Unique private boolean tcon2$givenStarterBook = false;

    @Override
    public boolean tcon2$hasReceivedBook() {
        return this.tcon2$givenStarterBook;
    }

    @Override
    public void tcon2$setReceivedBook(boolean v) {
        this.tcon2$givenStarterBook = v;
    }

    @Inject(method = "writeEntityToNBT", at = @At("TAIL"))
    private void tcon2$saveBookFlag(NBTTagCompound nbt, CallbackInfo ci) {
        if (nbt != null) nbt.setBoolean("tcon2_given_book", this.tcon2$givenStarterBook);
    }

    @Inject(method = "readEntityFromNBT", at = @At("TAIL"))
    private void tcon2$loadBookFlag(NBTTagCompound nbt, CallbackInfo ci) {
        if (nbt != null && nbt.getBoolean("tcon2_given_book")) this.tcon2$givenStarterBook = true;
    }
    @Shadow public abstract ItemStack getHeldItemStack();
    @Shadow public abstract boolean hasFoodEnergy();
    @Shadow public abstract float getLevelModifier(EnumLevelBonus kind);

    @Inject(method = "getCurrentPlayerStrVsBlock", at = @At("HEAD"), cancellable = true)
    private void tcon2$perStackMiningSpeedAndHarvestTier(int x, int y, int z, boolean applyHeld,
                                                          CallbackInfoReturnable<Float> cir) {
        if (!applyHeld || this.worldObj == null) return;
        ItemStack held = this.getHeldItemStack();
        if (held == null || !(held.getItem() instanceof ItemTinkerTool)) return;

        if (ToolBuilder.isBroken(held)) {
            cir.setReturnValue(0.0f);
            return;
        }

        Block block = Block.blocksList[this.worldObj.getBlockId(x, y, z)];
        if (block == null) {
            cir.setReturnValue(0.0f);
            return;
        }
        float hardness = this.worldObj.getBlockHardness(x, y, z);
        if (hardness == 0.0f) {
            cir.setReturnValue(1.0f);
            return;
        }

        ItemTinkerTool tool = (ItemTinkerTool) held.getItem();
        int meta = this.worldObj.getBlockMetadata(x, y, z);
        int reqTier = block.getMinHarvestLevel(meta);
        int toolTier = ToolBuilder.getHarvestLevel(held);

        if (!tool.category.isEffectiveOn(block)) {
            if (block.blockMaterial.requiresTool(block, meta)) {
                cir.setReturnValue(0.0f);
                return;
            }
            cir.setReturnValue(1.0f);
            return;
        }

        if (toolTier < reqTier) {
            cir.setReturnValue(0.0f);
            return;
        }

        float speed = ToolBuilder.getMiningSpeed(held);
        // Stonebound bonus: faster as tool wears down
        if (ToolBuilder.hasTrait(held, "stonebound")) {
            speed += Math.min(4.5f, (float) Math.log1p(held.getItemDamage()) * 0.65f);
        }
        // Unnatural bonus: faster above required harvest tier
        if (ToolBuilder.hasTrait(held, "unnatural") && toolTier > reqTier) {
            speed += (toolTier - reqTier) * 1.5f;
        }
        // Petramor: faster on stone + 12% chance to absorb rock durability
        if (ToolBuilder.hasTrait(held, "petramor") && block.blockMaterial == Material.stone) {
            speed *= 1.15f;
        }
        // Hellish / Momentum
        if (ToolBuilder.hasTrait(held, "momentum")) speed *= 1.12f;

        if (this.isPotionActive(Potion.digSpeed)) {
            speed *= 1.0f + (this.getActivePotionEffect(Potion.digSpeed).getAmplifier() + 1) * 0.2f;
        }
        if (this.isPotionActive(Potion.digSlowdown)) {
            speed *= 1.0f - (this.getActivePotionEffect(Potion.digSlowdown).getAmplifier() + 1) * 0.2f;
        }
        if (this.isInsideOfMaterial(Material.water)) {
            if (ToolBuilder.hasTrait(held, "aquadynamic")) {
                speed *= 1.25f;
            } else if (!EnchantmentHelper.getAquaAffinityModifier(this)) {
                speed /= 5.0f;
            }
        }
        if (!this.onGround && !ToolBuilder.hasTrait(held, "aquadynamic")) {
            speed /= 5.0f;
        }
        if (!this.hasFoodEnergy()) {
            speed /= 5.0f;
        }
        speed *= (1.0f + this.getLevelModifier(EnumLevelBonus.HARVESTING));
        cir.setReturnValue(Math.max(0.0f, speed));
    }

    @Inject(method = "calcRawMeleeDamageVs(Lnet/minecraft/Entity;ZZ)F", at = @At("RETURN"), cancellable = true)
    private void tcon2$applyMiteSilverNickelAndBluntBonuses(Entity target, boolean crit, boolean inLiquid,
                                                             CallbackInfoReturnable<Float> cir) {
        ItemStack held = this.getHeldItemStack();
        if (held == null || !(held.getItem() instanceof ItemTinkerTool) || ToolBuilder.isBroken(held) || target == null) return;
        float dmg = cir.getReturnValue();
        if (dmg <= 0.0f) return;

        ItemTinkerTool tool = (ItemTinkerTool) held.getItem();
        if (target instanceof EntityLivingBase) {
            EntityLivingBase elb = (EntityLivingBase) target;
            // 1. MITE Silver Component Undead Multiplier (1.40x for Silver, 1.60x for Sterling Silver Holy Eclipse!)
            if (TinkerTraits.hasSilverPower(held) && elb.isEntityUndead()) {
                dmg *= ToolBuilder.hasTrait(held, "holy_eclipse") ? 1.60f : 1.40f;
            }
            // 2. Nickel / Sterling Silver / Primordial Anti-Slime & Ooze Multiplier (+40%!)
            String cls = elb.getClass().getSimpleName();
            if (TinkerTraits.isSlimeAndAcidImmune(held)
                    && (elb instanceof EntitySlime || cls.contains("Slime") || cls.contains("Ooze")
                    || cls.contains("Gelatinous") || cls.contains("Blob") || cls.contains("Pudding"))) {
                dmg *= 1.40f;
            }
            // 3. Hammer blunt bonus against Skeletons (authentic MITE Warhammer mechanic!)
            if (tool.category == ToolCategory.HAMMER && elb instanceof EntitySkeleton) {
                dmg *= 1.75f;
            }
        }
        cir.setReturnValue(dmg);
    }

    @Inject(method = "attackTargetEntityWithCurrentItem", at = @At("TAIL"))
    private void tcon2$postMeleeTraitHooks(Entity target, CallbackInfo ci) {
        if (this.worldObj == null || this.worldObj.isRemote || target == null) return;
        ItemStack held = this.getHeldItemStack();
        if (held != null && held.getItem() instanceof ItemTinkerTool && !ToolBuilder.isBroken(held)) {
            TinkerTraits.onToolHitEntity(held, (EntityPlayer) (Object) this, target, ToolBuilder.getAttackDamage(held));
        }
    }

    @ModifyVariable(method = "addHungerServerSide", at = @At("HEAD"), argsOnly = true)
    private float tcon2$reduceMiteHungerExhaustion(float hunger) {
        if (hunger <= 0.0f) return hunger;
        ItemStack held = this.getHeldItemStack();
        if (held != null && held.getItem() instanceof ItemTinkerTool && !ToolBuilder.isBroken(held)) {
            if (ToolBuilder.hasTrait(held, "astral_conduit")) return hunger * 0.65f; // -35% hunger drain!
            if (ToolBuilder.hasTrait(held, "mithril_arcana")) return hunger * 0.75f; // -25% hunger drain!
            if (ToolBuilder.hasTrait(held, "itf_warm_fur")) return hunger * 0.80f;
        }
        return hunger;
    }

    @Inject(method = "onUpdate", at = @At("HEAD"))
    private void tcon2$slimeBootsBounceAndZeroFall(CallbackInfo ci) {
        EntityPlayer self = (EntityPlayer) (Object) this;
        ItemStack boots = self.inventory != null ? self.inventory.armorInventory[0] : null;
        if (boots != null && boots.getItem() instanceof ItemTinkerGadget.ItemSlimeBoots) {
            if (!self.onGround && self.motionY < -0.42 && !self.isSneaking()) {
                this.tcon2$pendingBounceVel = -self.motionY * 0.82;
            }
            self.fallDistance = 0.0f;
            if (self.onGround && this.tcon2$pendingBounceVel > 0.0) {
                double bv = this.tcon2$pendingBounceVel;
                this.tcon2$pendingBounceVel = 0.0;
                if (bv > 0.28 && !self.isSneaking()) {
                    self.motionY = Math.min(1.35, bv);
                    self.isAirBorne = true;
                    self.worldObj.playSoundAtEntity(self, "mob.slime.small", 0.8f, 1.05f);
                }
            }
        }
    }

    @Override
    public boolean canSilkHarvestBlock(Block block, int metadata) {
        ItemStack held = this.getHeldItemStack();
        if (held != null && held.getItem() instanceof ItemTinkerTool) {
            if (block == null || ToolBuilder.isBroken(held) || !block.canSilkHarvest(metadata)) return false;
            boolean hasSilk = ToolBuilder.getModifierLevel(held, "silktouch") > 0 || ToolBuilder.hasTrait(held, "squeaky");
            if (!hasSilk) return false;
            ItemTinkerTool tool = (ItemTinkerTool) held.getItem();
            return tool.category.isEffectiveOn(block) && ToolBuilder.getHarvestLevel(held) >= block.getMinHarvestLevel(metadata);
        }
        return super.canSilkHarvestBlock(block, metadata);
    }
}

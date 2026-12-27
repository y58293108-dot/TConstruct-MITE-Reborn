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

import com.google.common.collect.HashMultimap;
import com.google.common.collect.Multimap;
import net.minecraft.AttributeModifier;
import net.minecraft.DamageSource;
import net.minecraft.Enchantment;
import net.minecraft.EntityLivingBase;
import net.minecraft.NBTBase;
import net.minecraft.NBTTagList;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import slimeknights.tconstruct.mite.lib.TinkerEnchantmentBan;
import net.minecraft.Item;
import net.minecraft.ItemDamageResult;
import net.minecraft.ItemStack;
import net.minecraft.SharedMonsterAttributes;
import net.minecraft.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import slimeknights.tconstruct.mite.common.ItemTinkerPart;
import slimeknights.tconstruct.mite.common.ItemTinkerTool;
import slimeknights.tconstruct.mite.lib.TinkerMaterials;
import slimeknights.tconstruct.mite.lib.TinkerTraits;
import slimeknights.tconstruct.mite.lib.ToolBuilder;

import java.util.UUID;

@Mixin(ItemStack.class)
public abstract class ItemStackTinkerMixin {
    private static final UUID TCON2_ATTACK_UUID = UUID.fromString("cb3f55d3-645c-4f38-a497-9c13a33db5cf");

    @Shadow public abstract Item getItem();

    @Inject(method = "isHarmedByPepsin", at = @At("HEAD"), cancellable = true)
    private void tcon2$slimePepsinImmunity(CallbackInfoReturnable<Boolean> cir) {
        ItemStack self = (ItemStack) (Object) this;
        if (self.getItem() instanceof ItemTinkerTool && TinkerTraits.isSlimeAndAcidImmune(self)) {
            cir.setReturnValue(false);
        } else if (self.getItem() instanceof ItemTinkerPart) {
            int mid = ItemTinkerPart.getMaterialId(self);
            if (mid == TinkerMaterials.NICKEL || mid == TinkerMaterials.STERLINGSILVER || mid == TinkerMaterials.PRIMORDIAL) {
                cir.setReturnValue(false);
            }
        }
    }

    @Inject(method = "isHarmedByAcid", at = @At("HEAD"), cancellable = true)
    private void tcon2$slimeAcidImmunity(CallbackInfoReturnable<Boolean> cir) {
        ItemStack self = (ItemStack) (Object) this;
        if (self.getItem() instanceof ItemTinkerTool && TinkerTraits.isSlimeAndAcidImmune(self)) {
            cir.setReturnValue(false);
        } else if (self.getItem() instanceof ItemTinkerPart) {
            int mid = ItemTinkerPart.getMaterialId(self);
            if (mid == TinkerMaterials.NICKEL || mid == TinkerMaterials.STERLINGSILVER || mid == TinkerMaterials.PRIMORDIAL) {
                cir.setReturnValue(false);
            }
        }
    }

    @Inject(method = "isHarmedByFire", at = @At("HEAD"), cancellable = true)
    private void tcon2$fireImmunity(CallbackInfoReturnable<Boolean> cir) {
        ItemStack self = (ItemStack) (Object) this;
        if (self.getItem() instanceof ItemTinkerTool && TinkerTraits.isLavaAndFireImmune(self)) {
            cir.setReturnValue(false);
        }
    }

    @Inject(method = "isHarmedByLava", at = @At("HEAD"), cancellable = true)
    private void tcon2$lavaImmunity(CallbackInfoReturnable<Boolean> cir) {
        ItemStack self = (ItemStack) (Object) this;
        if (self.getItem() instanceof ItemTinkerTool && TinkerTraits.isLavaAndFireImmune(self)) {
            cir.setReturnValue(false);
        }
    }

    @Inject(method = "getMaxDamage", at = @At("HEAD"), cancellable = true)
    private void tcon2$dynamicMaxDurability(CallbackInfoReturnable<Integer> cir) {
        ItemStack self = (ItemStack) (Object) this;
        if (self.getItem() instanceof ItemTinkerTool) {
            cir.setReturnValue(ToolBuilder.getMaxDurability(self));
        }
    }

    @Inject(method = "isItemStackDamageable", at = @At("HEAD"), cancellable = true)
    private void tcon2$alwaysDamageableForBar(CallbackInfoReturnable<Boolean> cir) {
        if (this.getItem() instanceof ItemTinkerTool) {
            cir.setReturnValue(true);
        }
    }

    @Inject(method = "tryDamageItem(Lnet/minecraft/DamageSource;ILnet/minecraft/EntityLivingBase;)Lnet/minecraft/ItemDamageResult;",
            at = @At("HEAD"), cancellable = true)
    private void tcon2$interceptCorrosionAndEnvironmentalDamage(DamageSource src, int dmg, EntityLivingBase owner,
                                                                 CallbackInfoReturnable<ItemDamageResult> cir) {
        ItemStack self = (ItemStack) (Object) this;
        if (!(self.getItem() instanceof ItemTinkerTool)) return;
        if (src != null && (src == DamageSource.pepsin || src == DamageSource.acid) && TinkerTraits.isSlimeAndAcidImmune(self)) {
            cir.setReturnValue(null);
            return;
        }
        ItemTinkerTool.damageTinkerTool(self, owner != null ? owner.worldObj : null, owner, Math.max(1, dmg));
        cir.setReturnValue(null);
    }

    @Inject(method = "tryDamageItem(Lnet/minecraft/World;IZ)Lnet/minecraft/ItemDamageResult;",
            at = @At("HEAD"), cancellable = true)
    private void tcon2$neverDestroyTinkerToolOnBreak(World world, int dmg, boolean allowDestroy,
                                                      CallbackInfoReturnable<ItemDamageResult> cir) {
        ItemStack self = (ItemStack) (Object) this;
        if (self.getItem() instanceof ItemTinkerTool) {
            ItemTinkerTool.damageTinkerTool(self, world, null, Math.max(1, dmg));
            cir.setReturnValue(null);
        }
    }

    @Inject(method = "getAttributeModifiers", at = @At("HEAD"), cancellable = true)
    @SuppressWarnings({"unchecked", "rawtypes"})
    private void tcon2$dynamicAttackDamageAttribute(CallbackInfoReturnable<Multimap> cir) {
        ItemStack self = (ItemStack) (Object) this;
        if (self.getItem() instanceof ItemTinkerTool) {
            Multimap map = HashMultimap.create();
            double atk = ToolBuilder.isBroken(self) ? 0.5 : ToolBuilder.getAttackDamage(self);
            map.put(SharedMonsterAttributes.attackDamage.getAttributeUnlocalizedName(),
                    new AttributeModifier(TCON2_ATTACK_UUID, "TConstruct2 Tool Modifier", atk, 0));
            cir.setReturnValue(map);
        }
    }

    @Inject(method = "isEnchantable", at = @At("HEAD"), cancellable = true)
    private void tcon2$neverEnchantable(CallbackInfoReturnable<Boolean> cir) {
        if (TinkerEnchantmentBan.isUnenchantableTinkerItem(this.getItem())) {
            cir.setReturnValue(false);
        }
    }

    @Inject(method = "addEnchantment", at = @At("HEAD"), cancellable = true)
    private void tcon2$neverAddVanillaEnchantment(Enchantment ench, int level, CallbackInfo ci) {
        ItemStack self = (ItemStack) (Object) this;
        if (TinkerEnchantmentBan.isUnenchantableTinkerStack(self)) {
            TinkerEnchantmentBan.stripVanillaEnchantTags(self);
            ci.cancel();
        }
    }

    @Inject(method = "isItemEnchanted", at = @At("HEAD"), cancellable = true)
    private void tcon2$neverReportVanillaEnchanted(CallbackInfoReturnable<Boolean> cir) {
        ItemStack self = (ItemStack) (Object) this;
        if (TinkerEnchantmentBan.isUnenchantableTinkerStack(self)) {
            TinkerEnchantmentBan.stripVanillaEnchantTags(self);
            cir.setReturnValue(false);
        }
    }

    @Inject(method = "getEnchantmentTagList", at = @At("HEAD"), cancellable = true)
    private void tcon2$neverExposeVanillaEnchantTagList(CallbackInfoReturnable<NBTTagList> cir) {
        ItemStack self = (ItemStack) (Object) this;
        if (TinkerEnchantmentBan.isUnenchantableTinkerStack(self)) {
            TinkerEnchantmentBan.stripVanillaEnchantTags(self);
            cir.setReturnValue(null);
        }
    }

    @Inject(method = "setTagInfo", at = @At("HEAD"), cancellable = true)
    private void tcon2$blockEnchTagWrite(String key, NBTBase value, CallbackInfo ci) {
        if (("ench".equals(key) || "StoredEnchantments".equals(key))
                && TinkerEnchantmentBan.isUnenchantableTinkerItem(this.getItem())) {
            ci.cancel();
        }
    }
}

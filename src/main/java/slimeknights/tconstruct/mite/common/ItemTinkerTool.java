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
import net.minecraft.BlockBreakInfo;
import net.minecraft.BlockLog;
import net.minecraft.CreativeTabs;
import net.minecraft.Damage;
import net.minecraft.DamageSource;
import net.minecraft.Entity;
import net.minecraft.EntityArrow;
import net.minecraft.EntityItem;
import net.minecraft.EntityLivingBase;
import net.minecraft.EntityPlayer;
import net.minecraft.EntitySheep;
import net.minecraft.EntitySkeleton;
import net.minecraft.EnumChatFormatting;
import net.minecraft.EnumItemInUseAction;
import net.minecraft.Icon;
import net.minecraft.IconRegister;
import net.minecraft.Item;
import net.minecraft.ItemArrow;
import net.minecraft.ItemStack;
import net.minecraft.Material;
import net.minecraft.AABBIntercept;
import net.minecraft.RaycastCollision;
import net.minecraft.NBTTagCompound;
import net.minecraft.Potion;
import net.minecraft.PotionEffect;
import net.minecraft.ServerPlayer;
import net.minecraft.Slot;
import net.minecraft.Vec3;
import net.minecraft.World;
import slimeknights.tconstruct.mite.lib.TinkerMaterial;
import slimeknights.tconstruct.mite.lib.TinkerMaterials;
import slimeknights.tconstruct.mite.lib.TinkerTraits;
import slimeknights.tconstruct.mite.lib.ToolBuilder;
import slimeknights.tconstruct.mite.lib.ToolModifiers;

import java.util.List;

public class ItemTinkerTool extends Item implements IMultiLayerItem {
    public final ToolCategory category;
    private Icon[] layerIcons;
    private Icon[] layerMetalIcons;
    private Icon[] layerSpecIcons;
    private Icon brokenIcon;
    private Icon brokenMetalIcon;
    private Icon brokenSpecIcon;
    private static final ThreadLocal<Boolean> AOE_MINING = ThreadLocal.withInitial(() -> Boolean.FALSE);

    public ItemTinkerTool(int id, ToolCategory category) {
        super(id, category.layerIcons[0], 1);
        this.category = category;
        this.setMaterial(Material.iron);
        this.setCraftingDifficultyAsComponent(1.0f);
        this.setMaxStackSize(1);
        this.setFull3D();
        // Authentic MITE 196 ItemTool reach alignment (MITE ItemTool.<init> sets 0.75f on all tools/swords!):
        if (category == ToolCategory.CLEAVER || category == ToolCategory.BATTLEAXE
                || category == ToolCategory.SCYTHE || category == ToolCategory.HAMMER
                || category == ToolCategory.LONGSWORD) {
            this.setReachBonus(0.85f);
        } else if (category.isBowOrRanged()) {
            this.setReachBonus(0.50f);
        } else {
            this.setReachBonus(0.75f);
        }
        this.setUnlocalizedName("tconstruct.tool." + category.key);
        this.setCreativeTab(TinkerCreativeTabs.toolsTab());
    }

    /**
     * Authentic MITE 196 Bare-Hand Recoil Immunity:
     * Vanilla MITE `Item.preventsHandDamage()` only checks `this instanceof ItemTool || stick || bone`.
     * Returning `true` ensures `EntityLiving.onMeleeAttacked` NEVER inflicts 12.5% zombie / 100% slime-blaze
     * bare-hand recoil (`DamageSource.setHandDamage()`) and `canOnlyPerformWeakStrike()` treats the player as armed!
     */
    @Override
    public boolean preventsHandDamage() {
        return true;
    }

    @Override
    public boolean isEffectiveAgainstBlock(Block block, int meta) {
        return block != null && this.category.isEffectiveOn(block);
    }

    @Override
    public int getItemEnchantability() {
        return 0;
    }

    @Override
    public boolean isRepairable() {
        return false;
    }

    @Override
    public boolean hasQuality() {
        return false;
    }

    @Override
    public boolean hasEffect(ItemStack stack) {
        return false;
    }

    public boolean canTinkerWeaponBlock() {
        return this.category == ToolCategory.CLUB
                || this.category == ToolCategory.BROADSWORD
                || this.category == ToolCategory.CLEAVER;
    }

    @Override
    public int getMaxItemUseDuration(ItemStack stack) {
        return canTinkerWeaponBlock() ? 72000 : super.getMaxItemUseDuration(stack);
    }

    @Override
    public EnumItemInUseAction getItemInUseAction(ItemStack stack, EntityPlayer player) {
        if (canTinkerWeaponBlock() && stack != null && !ToolBuilder.isBroken(stack)) {
            return EnumItemInUseAction.BLOCK;
        }
        return super.getItemInUseAction(stack, player);
    }

    @Override
    public void registerIcons(IconRegister reg) {
        int n = this.category.layerIcons.length;
        this.layerIcons = new Icon[n];
        this.layerMetalIcons = new Icon[n];
        this.layerSpecIcons = new Icon[n];
        for (int i = 0; i < n; i++) {
            String p = this.category.layerIcons[i];
            this.layerIcons[i] = reg.registerIcon(p);
            this.layerMetalIcons[i] = reg.registerIcon(p + "_metal");
            this.layerSpecIcons[i] = reg.registerIcon(p + "_spec");
        }
        this.brokenIcon = reg.registerIcon(this.category.brokenLayerIcon);
        this.brokenMetalIcon = reg.registerIcon(this.category.brokenLayerIcon + "_metal");
        this.brokenSpecIcon = reg.registerIcon(this.category.brokenLayerIcon + "_spec");
        this.itemIcon = this.layerIcons[0];
    }

    private TinkerMaterial resolveLayerMat(ItemStack stack, int layer) {
        int[] mats = ToolBuilder.getPartMaterials(stack);
        if (mats.length == 0 || layer < 0 || layer >= this.category.layerPartIndices.length) return null;
        int pIdx = this.category.layerPartIndices[layer];
        if (pIdx < 0 || pIdx >= mats.length) return null;
        return TinkerMaterials.get(mats[pIdx]);
    }

    @Override
    public int getLayerCount(ItemStack stack) {
        return this.layerIcons == null ? 0 : this.layerIcons.length;
    }

    @Override
    public Icon getLayerIcon(ItemStack stack, int layer) {
        if (this.layerIcons == null || layer < 0 || layer >= this.layerIcons.length) return this.itemIcon;
        TinkerMaterial m = resolveLayerMat(stack, layer);
        boolean metal = m != null && m.hasMetallicSheen();
        if (layer == this.category.brokenLayerIndex && ToolBuilder.isBroken(stack)) {
            if (metal && this.brokenMetalIcon != null) return this.brokenMetalIcon;
            if (this.brokenIcon != null) return this.brokenIcon;
        }
        if (metal && this.layerMetalIcons != null && this.layerMetalIcons[layer] != null) {
            return this.layerMetalIcons[layer];
        }
        return this.layerIcons[layer];
    }

    @Override
    public int getLayerColor(ItemStack stack, int layer) {
        TinkerMaterial m = resolveLayerMat(stack, layer);
        return m != null ? m.color : 0xFFFFFF;
    }

    @Override
    public Icon getSpecularIcon(ItemStack stack, int layer) {
        if (this.layerSpecIcons == null || layer < 0 || layer >= this.layerSpecIcons.length) return null;
        TinkerMaterial m = resolveLayerMat(stack, layer);
        if (m == null || !m.hasMetallicSheen()) return null;
        if (layer == this.category.brokenLayerIndex && ToolBuilder.isBroken(stack)) {
            return this.brokenSpecIcon;
        }
        return this.layerSpecIcons[layer];
    }

    @Override
    public int getSpecularColor(ItemStack stack, int layer) {
        TinkerMaterial m = resolveLayerMat(stack, layer);
        return m != null ? m.specularColor : 0xFFFFFF;
    }

    @Override
    public String getItemDisplayName(ItemStack stack) {
        int[] mats = ToolBuilder.getPartMaterials(stack);
        String prefix = mats.length > 0 ? TinkerMaterials.get(mats[0]).cnName : "铁";
        String suffix = ToolBuilder.isBroken(stack) ? " [已损坏]" : "";
        return prefix + this.category.cnName + suffix;
    }

    @Override
    public float getStrVsBlock(Block block, int meta) {
        return this.category.isEffectiveOn(block) ? 4.0f : 1.0f;
    }

    public static void damageTinkerTool(ItemStack stack, World world, EntityLivingBase user, int rawUse) {
        if (stack == null || !(stack.getItem() instanceof ItemTinkerTool) || ToolBuilder.isBroken(stack)) return;
        if (user instanceof EntityPlayer && ((EntityPlayer) user).capabilities.isCreativeMode) return;
        int actual = TinkerTraits.modifyDurabilityUse(stack, world, rawUse);
        if (actual <= 0) return;
        int max = ToolBuilder.getMaxDurability(stack);
        int next = stack.getItemDamage() + actual;
        if (next >= max) {
            stack.setItemDamage(max);
            ToolBuilder.setBroken(stack, true);
            if (world != null && user != null) {
                world.playSoundAtEntity(user, "random.break", 0.9f, 0.9f);
            }
        } else {
            stack.setItemDamage(next);
        }
    }

    @Override
    public boolean hitEntity(ItemStack stack, EntityLivingBase victim, EntityLivingBase attacker) {
        if (ToolBuilder.isBroken(stack)) return false;
        World world = attacker.worldObj;

        // Category active melee bonuses
        if (!world.isRemote && attacker instanceof EntityPlayer) {
            EntityPlayer player = (EntityPlayer) attacker;
            if (this.category == ToolCategory.RAPIER) {
                // Rapier ignores 50% armor via piercing true damage
                float pierce = Math.max(1.5f, ToolBuilder.getAttackDamage(stack) * 0.45f);
                DamageSource ds = DamageSource.causePlayerDamage(player).setMagicAspect();
                if (TinkerTraits.hasSilverPower(stack)) ds.setSilverAspect();
                victim.hurtResistantTime = 0;
                victim.attackEntityFrom(new Damage(ds, pierce));
            } else if (this.category == ToolCategory.CLUB) {
                // Heavy Blunt Crushing (棍棒钝击破骨与震甲): +35% vs Skeletons/Bone & +2.0f concussive armor shock + knockback!
                float bluntExtra = 0.0f;
                if (victim instanceof EntitySkeleton) {
                    bluntExtra += Math.max(1.5f, ToolBuilder.getAttackDamage(stack) * 0.25f);
                }
                if (victim.isWearingArmor()) {
                    bluntExtra += 1.0f;
                }
                if (bluntExtra > 0.0f) {
                    DamageSource ds = DamageSource.causePlayerDamage(player);
                    if (TinkerTraits.hasSilverPower(stack)) ds.setSilverAspect();
                    if (TinkerTraits.hasMagicPower(stack)) ds.setMagicAspect();
                    victim.hurtResistantTime = 0;
                    victim.attackEntityFrom(new Damage(ds, bluntExtra));
                }
                double dx = victim.posX - player.posX;
                double dz = victim.posZ - player.posZ;
                double len = Math.max(0.1, Math.sqrt(dx * dx + dz * dz));
                victim.motionX += (dx / len) * 0.42;
                victim.motionY += 0.16;
                victim.motionZ += (dz / len) * 0.42;
                victim.addPotionEffect(new PotionEffect(Potion.moveSlowdown.id, 35, 0));
            } else if (this.category == ToolCategory.FRYPAN) {
                double dx = victim.posX - player.posX;
                double dz = victim.posZ - player.posZ;
                double len = Math.max(0.1, Math.sqrt(dx * dx + dz * dz));
                victim.motionX += (dx / len) * 0.95;
                victim.motionY += 0.35;
                victim.motionZ += (dz / len) * 0.95;
                victim.addPotionEffect(new PotionEffect(Potion.moveSlowdown.id, 50, 2));
                world.playSoundAtEntity(victim, "random.anvil_land", 0.55f, 1.45f);
            } else if (this.category == ToolCategory.SCYTHE) {
                // 3x3 AOE Scythe sweep (inherits Silver & Magic aspects!)
                List<?> nearby = world.getEntitiesWithinAABB(EntityLivingBase.class, victim.boundingBox.expand(2.2, 1.0, 2.2));
                float sweepDmg = Math.max(2.0f, ToolBuilder.getAttackDamage(stack) * 0.65f);
                for (Object o : nearby) {
                    EntityLivingBase elb = (EntityLivingBase) o;
                    if (elb != player && elb != victim && elb.isEntityAlive()) {
                        DamageSource ds = DamageSource.causePlayerDamage(player);
                        if (TinkerTraits.hasSilverPower(stack)) ds.setSilverAspect();
                        if (TinkerTraits.hasMagicPower(stack)) ds.setMagicAspect();
                        elb.attackEntityFrom(new Damage(ds, sweepDmg));
                    }
                }
            } else if (this.category == ToolCategory.CLEAVER && !victim.isEntityAlive()) {
                // Cleaver extra beheading chance (+20% + 10% per Beheading mod)
                int beh = 2 + ToolBuilder.getModifierLevel(stack, "beheading");
                if (world.rand.nextInt(10) < beh) {
                    int skullMeta = victim instanceof EntitySkeleton ? (((EntitySkeleton) victim).getSkeletonType() == 1 ? 1 : 0) : 2;
                    world.spawnEntityInWorld(new EntityItem(world, victim.posX, victim.posY + 0.5, victim.posZ,
                            new ItemStack(Item.skull, 1, skullMeta)));
                }
            }
            int xpMult = ToolBuilder.hasTrait(stack, "astral_conduit") ? 3 : 2;
            ToolBuilder.addToolXP(stack, xpMult);
        }

        damageTinkerTool(stack, world, attacker, 1);
        return true;
    }

    @Override
    public boolean onBlockDestroyed(BlockBreakInfo info) {
        if (info == null || info.world == null || info.world.isRemote) return false;
        EntityPlayer player = info.getResponsiblePlayer();
        ItemStack stack = info.getHarvesterItemStack();
        if (player == null || stack == null || ToolBuilder.isBroken(stack)) return false;

        int bx = info.drop_x;
        int by = info.drop_y;
        int bz = info.drop_z;
        // Note: BlockBreakInfo x/y/z can also be obtained if drop_x==0; let's check stonebound bonus & AOE
        if (ToolBuilder.hasTrait(stack, "tasty") && info.world.rand.nextInt(28) == 0) {
            player.getFoodStats().addNutrition(1);
        }

        int xpGain = ToolBuilder.hasTrait(stack, "astral_conduit") ? 2 : 1;
        ToolBuilder.addToolXP(stack, xpGain);
        damageTinkerTool(stack, info.world, player, 1);

        if (!AOE_MINING.get() && !player.isSneaking() && !ToolBuilder.isBroken(stack) && player instanceof ServerPlayer) {
            ServerPlayer sp = (ServerPlayer) player;
            AOE_MINING.set(Boolean.TRUE);
            try {
                if (this.category.isAoe3x3Miner() && this.category.isEffectiveOn(info.block)) {
                    mineAoe3x3(info.world, sp, stack, bx, by, bz);
                } else if (this.category == ToolCategory.LUMBERAXE && info.block instanceof BlockLog) {
                    fellWholeTree(info.world, sp, stack, bx, by, bz);
                } else if ((this.category == ToolCategory.SCYTHE || this.category == ToolCategory.KAMA)
                        && this.category.isEffectiveOn(info.block)) {
                    harvestPlantsAoe(info.world, sp, stack, bx, by, bz, this.category == ToolCategory.SCYTHE ? 2 : 1);
                }
            } finally {
                AOE_MINING.set(Boolean.FALSE);
            }
        }
        return true;
    }

    private void mineAoe3x3(World world, ServerPlayer sp, ItemStack stack, int cx, int cy, int cz) {
        int rx = 1 + ToolBuilder.getModifierLevel(stack, "expander_w");
        int ry = 1 + ToolBuilder.getModifierLevel(stack, "expander_h");
        Vec3 look = sp.getLookVec();
        boolean verticalFace = Math.abs(look.yCoord) < 0.68;
        boolean northSouth = Math.abs(look.zCoord) >= Math.abs(look.xCoord);
        int toolLvl = ToolBuilder.getHarvestLevel(stack);

        for (int a = -rx; a <= rx; a++) {
            for (int b = -ry; b <= ry; b++) {
                if (a == 0 && b == 0) continue;
                if (ToolBuilder.isBroken(stack)) return;
                int tx = cx, ty = cy, tz = cz;
                if (!verticalFace) {
                    tx += a;
                    tz += b;
                } else if (northSouth) {
                    tx += a;
                    ty += b;
                } else {
                    tz += a;
                    ty += b;
                }
                Block blk = world.getBlock(tx, ty, tz);
                if (blk == null || !this.category.isEffectiveOn(blk) || world.getBlockTileEntity(tx, ty, tz) != null) continue;
                int meta = world.getBlockMetadata(tx, ty, tz);
                if (toolLvl < blk.getMinHarvestLevel(meta)) continue;
                float hard = world.getBlockHardness(tx, ty, tz);
                if (hard < 0.0f || hard > 60.0f) continue;
                sp.theItemInWorldManager.tryHarvestBlock(tx, ty, tz);
            }
        }
    }

    private void fellWholeTree(World world, ServerPlayer sp, ItemStack stack, int cx, int cy, int cz) {
        int felled = 0;
        for (int dy = 0; dy <= 22 && felled < 28 && !ToolBuilder.isBroken(stack); dy++) {
            for (int dx = -1; dx <= 1; dx++) {
                for (int dz = -1; dz <= 1; dz++) {
                    if (dx == 0 && dy == 0 && dz == 0) continue;
                    int tx = cx + dx, ty = cy + dy, tz = cz + dz;
                    Block blk = world.getBlock(tx, ty, tz);
                    if (blk instanceof BlockLog) {
                        sp.theItemInWorldManager.tryHarvestBlock(tx, ty, tz);
                        felled++;
                    }
                }
            }
        }
    }

    private void harvestPlantsAoe(World world, ServerPlayer sp, ItemStack stack, int cx, int cy, int cz, int rad) {
        for (int dx = -rad; dx <= rad; dx++) {
            for (int dz = -rad; dz <= rad; dz++) {
                if (dx == 0 && dz == 0) continue;
                if (ToolBuilder.isBroken(stack)) return;
                Block blk = world.getBlock(cx + dx, cy, cz + dz);
                if (blk != null && this.category.isEffectiveOn(blk)) {
                    sp.theItemInWorldManager.tryHarvestBlock(cx + dx, cy, cz + dz);
                }
            }
        }
    }

    @Override
    public boolean onItemRightClick(EntityPlayer player, float partialTick, boolean ctrlDown) {
        ItemStack stack = player.getHeldItemStack();
        if (stack == null || ToolBuilder.isBroken(stack)) return false;
        World world = player.worldObj;

        // 1. LONGSWORD Lunge
        if (this.category == ToolCategory.LONGSWORD) {
            Vec3 look = player.getLookVec();
            player.motionX += look.xCoord * 0.95;
            player.motionY = Math.max(player.motionY + 0.25, 0.32);
            player.motionZ += look.zCoord * 0.95;
            player.fallDistance = 0.0f;
            world.playSoundAtEntity(player, "random.bow", 0.7f, 1.3f);
            return true;
        }
        // 2. RAPIER Backstep Dodge
        if (this.category == ToolCategory.RAPIER) {
            if (player.onGround) {
                Vec3 look = player.getLookVec();
                player.motionX -= look.xCoord * 0.75;
                player.motionY = 0.26;
                player.motionZ -= look.zCoord * 0.75;
                world.playSoundAtEntity(player, "random.bow", 0.6f, 1.5f);
            }
            return true;
        }
        // 3. BATTLEAXE Berserk Burst
        if (this.category == ToolCategory.BATTLEAXE) {
            if (!world.isRemote) {
                player.addPotionEffect(new PotionEffect(Potion.moveSpeed.id, 100, 1));
                player.addPotionEffect(new PotionEffect(Potion.damageBoost.id, 100, 0));
                damageTinkerTool(stack, world, player, 2);
                world.playSoundAtEntity(player, "mob.enderdragon.growl", 0.35f, 1.6f);
            }
            return true;
        }
        // 4. BATTLESIGN Guard Shield Stance
        if (this.category == ToolCategory.BATTLESIGN) {
            if (!world.isRemote) {
                player.addPotionEffect(new PotionEffect(Potion.resistance.id, 60, 1));
            }
            return true;
        }
        // 5. KAMA Sheep Shearing
        if (this.category == ToolCategory.KAMA) {
            if (!world.isRemote) {
                List<?> sheepList = world.getEntitiesWithinAABB(EntitySheep.class, player.boundingBox.expand(2.5, 1.5, 2.5));
                for (Object o : sheepList) {
                    EntitySheep sh = (EntitySheep) o;
                    if (!sh.getSheared() && !sh.isChild()) {
                        sh.setSheared(true);
                        int cnt = 1 + world.rand.nextInt(3);
                        for (int i = 0; i < cnt; i++) {
                            world.spawnEntityInWorld(new EntityItem(world, sh.posX, sh.posY + 0.5, sh.posZ,
                                    new ItemStack(Block.cloth, 1, sh.getFleeceColor())));
                        }
                        damageTinkerTool(stack, world, player, 1);
                        world.playSoundAtEntity(sh, "mob.sheep.shear", 1.0f, 1.0f);
                        return true;
                    }
                }
            }
        }
        // 6. MATTOCK Hoe Tilling
        if (this.category == ToolCategory.MATTOCK) {
            RaycastCollision mop = ItemTinkerGadget.raytraceFromPlayer(world, player, 4.5);
            if (mop != null && mop.isBlock() && !world.isRemote) {
                int bx = mop.block_hit_x, by = mop.block_hit_y, bz = mop.block_hit_z;
                int id = world.getBlockId(bx, by, bz);
                if ((id == Block.grass.blockID || id == Block.dirt.blockID) && world.isAirBlock(bx, by + 1, bz)) {
                    world.setBlock(bx, by, bz, Block.tilledField.blockID, 0, 3);
                    world.playSoundEffect(bx + 0.5, by + 0.5, bz + 0.5, "step.gravel", 0.8f, 1.0f);
                    damageTinkerTool(stack, world, player, 1);
                    return true;
                }
            }
        }
        // 7. SHURIKEN 4-Blade Ranged Throw (carries Silver/Magic/Custom Alloy traits!)
        if (this.category == ToolCategory.SHURIKEN) {
            if (!world.isRemote) {
                fireShurikenRaycast(world, player, stack);
            }
            return true;
        }
        // 8. SHORTBOW, LONGBOW & CROSSBOW Ranged Arrow Shot
        if (this.category.isBowOrRanged()) {
            NBTTagCompound d = ToolBuilder.getOrCreateData(stack, this.category);
            if (this.category == ToolCategory.CROSSBOW && !d.getBoolean("CrossbowLoaded")) {
                if (!world.isRemote) {
                    d.setBoolean("CrossbowLoaded", true);
                    world.playSoundAtEntity(player, "random.click", 0.8f, 0.85f);
                }
                return true;
            }
            if (!world.isRemote) {
                if (fireTinkerBowArrow(world, player, stack)) {
                    if (this.category == ToolCategory.CROSSBOW) d.setBoolean("CrossbowLoaded", false);
                }
            }
            return true;
        }
        // 9. CLUB, BROADSWORD & CLEAVER Authentic MITE Right-Click Weapon Blocking!
        if (canTinkerWeaponBlock()) {
            return player.setHeldItemInUse();
        }
        return false;
    }

    private void fireShurikenRaycast(World world, EntityPlayer player, ItemStack stack) {
        double range = 20.0;
        Vec3 start = world.getWorldVec3Pool().getVecFromPool(player.posX, player.posY + 1.62 - player.yOffset, player.posZ);
        Vec3 look = player.getLookVec();
        Vec3 end = start.addVector(look.xCoord * range, look.yCoord * range, look.zCoord * range);
        RaycastCollision blockHit = world.getBlockCollisionForSelection(start, end, false);
        double maxDist = (blockHit != null && blockHit.position_hit != null) ? blockHit.position_hit.distanceTo(start) : range;

        AxisAlignedBB box = player.boundingBox.addCoord(look.xCoord * maxDist, look.yCoord * maxDist, look.zCoord * maxDist).expand(1.0, 1.0, 1.0);
        List<?> entities = world.getEntitiesWithinAABBExcludingEntity(player, box);
        EntityLivingBase best = null;
        double bestDist = maxDist;
        for (Object o : entities) {
            if (!(o instanceof EntityLivingBase)) continue;
            EntityLivingBase e = (EntityLivingBase) o;
            if (!e.canBeCollidedWith() || !e.isEntityAlive()) continue;
            AABBIntercept hit = e.boundingBox.expand(0.45, 0.45, 0.45).calculateIntercept(world, start, end);
            if (hit != null && hit.position_hit != null) {
                double d = start.distanceTo(hit.position_hit);
                if (d < bestDist) {
                    bestDist = d;
                    best = e;
                }
            }
        }

        world.playSoundAtEntity(player, "random.bow", 0.85f, 1.45f);
        damageTinkerTool(stack, world, player, 1);

        if (best != null) {
            float dmg = Math.max(3.0f, ToolBuilder.getAttackDamage(stack));
            if (TinkerTraits.hasSilverPower(stack) && best.isEntityUndead()) {
                dmg *= ToolBuilder.hasTrait(stack, "holy_eclipse") ? 1.6f : 1.4f;
            }
            DamageSource ds = DamageSource.causePlayerDamage(player);
            if (TinkerTraits.hasSilverPower(stack)) ds.setSilverAspect();
            if (TinkerTraits.hasMagicPower(stack)) ds.setMagicAspect();
            best.hurtResistantTime = 0;
            best.attackEntityFrom(new Damage(ds, dmg));
            TinkerTraits.onToolHitEntity(stack, player, best, dmg);
            ToolBuilder.addToolXP(stack, 2);
        }
    }

    private boolean fireTinkerBowArrow(World world, EntityPlayer player, ItemStack bowStack) {
        ItemArrow arrowType = null;
        int arrowSlot = -1;
        ItemArrow[] miteArrows = new ItemArrow[]{
                Item.arrowAdamantium, Item.arrowMithril, Item.arrowAncientMetal, Item.arrowIron,
                Item.arrowSilver, Item.arrowCopper, Item.arrowGold, Item.arrowObsidian, Item.arrowFlint, Item.arrowRustedIron
        };
        if (!player.capabilities.isCreativeMode) {
            outer:
            for (int i = 0; i < player.inventory.mainInventory.length; i++) {
                ItemStack inv = player.inventory.mainInventory[i];
                if (inv != null && inv.getItem() instanceof ItemArrow) {
                    arrowType = (ItemArrow) inv.getItem();
                    arrowSlot = i;
                    break outer;
                }
            }
            if (arrowType == null) return false;
            player.inventory.decrStackSize(arrowSlot, 1);
        } else {
            arrowType = miteArrows[3]; // arrowIron
        }

        // Authentic MITE Silver assembly: if bow has ANY Silver / Sterling Silver / Primordial part, upgrade arrow to Silver Aspect!
        if (TinkerTraits.hasSilverPower(bowStack)) {
            arrowType = Item.arrowSilver;
        } else if (TinkerTraits.hasMagicPower(bowStack) && arrowType == Item.arrowFlint) {
            arrowType = Item.arrowMithril;
        }

        int[] mats = ToolBuilder.getPartMaterials(bowStack);
        TinkerMaterial limb = mats.length > 0 ? TinkerMaterials.get(mats[0]) : TinkerMaterials.get(TinkerMaterials.WOOD);
        float vel = (this.category == ToolCategory.CROSSBOW ? 2.4f : (this.category == ToolCategory.LONGBOW ? 2.2f : 1.75f)) * limb.bowRangeMult;
        EntityArrow entityArrow = new EntityArrow(world, player, vel, arrowType, player.capabilities.isCreativeMode);
        double bonusDmg = entityArrow.getDamage() + (limb.bowBonusDamage * 0.45) + (ToolBuilder.getModifierLevel(bowStack, "sharpness") * 0.5);
        entityArrow.setDamage(bonusDmg);
        if (ToolBuilder.getModifierLevel(bowStack, "fiery") > 0 || ToolBuilder.hasTrait(bowStack, "hellfire_leech")) {
            entityArrow.setFire(100);
        }
        if (player.capabilities.isCreativeMode) entityArrow.canBePickedUp = 2;
        world.spawnEntityInWorld(entityArrow);
        world.playSoundAtEntity(player, "random.bow", 1.0f, 1.0f);
        damageTinkerTool(bowStack, world, player, 1);
        ToolBuilder.addToolXP(bowStack, 2);
        return true;
    }

    @Override
    public void onUpdate(ItemStack stack, World world, Entity entity, int slot, boolean isHeld) {
        if (world.isRemote || !(entity instanceof EntityPlayer) || stack == null) return;
        slimeknights.tconstruct.mite.lib.TinkerEnchantmentBan.stripVanillaEnchantTags(stack);
        EntityPlayer player = (EntityPlayer) entity;
        long time = world.getTotalWorldTime();

        // Ecological passive self-repair
        if (time % 160L == 0L && (ToolBuilder.hasTrait(stack, "ecological") || ToolBuilder.hasTrait(stack, "twilight_vitalroot") || ToolBuilder.hasTrait(stack, "twilight_synergy")) && stack.getItemDamage() > 0) {
            ToolBuilder.repairTool(stack, 1);
        }
        // Mending Moss passive XP-fueled repair
        int moss = ToolBuilder.getModifierLevel(stack, "mending_moss");
        if (moss > 0 && time % (140L / moss) == 0L && stack.getItemDamage() > 0 && player.experience > 0) {
            stack.setItemDamage(Math.max(0, stack.getItemDamage() - 1));
            if (stack.getItemDamage() < ToolBuilder.getMaxDurability(stack)) ToolBuilder.setBroken(stack, false);
        }
        // Holy Eclipse (辉银) passive Darkness/Weakness cleanse when held
        if (isHeld && time % 40L == 0L && ToolBuilder.hasTrait(stack, "holy_eclipse")) {
            player.removePotionEffect(Potion.blindness.id);
            player.removePotionEffect(Potion.weakness.id);
        }
        // ITF Ice Chunk Nether cooling
        if (isHeld && time % 80L == 0L && (ToolBuilder.hasTrait(stack, "itf_permafrost") || ToolBuilder.hasTrait(stack, "twilight_chill_aura")) && player.isBurning()) {
            player.extinguish();
        }
    }

    @Override
    @SuppressWarnings({"unchecked", "rawtypes"})
    public void getSubItems(int itemId, CreativeTabs tab, List list) {
        int n = this.category.requiredParts.length;
        // Authentic MITE 196: Wooden tools ONLY exist for Club (`木棍棒`) and Shovel (`木铲`) (plus Shortbow)!
        if (this.category == ToolCategory.CLUB || this.category == ToolCategory.SHOVEL || this.category == ToolCategory.SHORTBOW) {
            int[] woodParts = new int[n];
            for (int i = 0; i < n; i++) {
                woodParts[i] = "bow_string".equals(this.category.requiredParts[i]) ? TinkerMaterials.STRING : TinkerMaterials.WOOD;
            }
            ItemStack woodTool = ToolBuilder.buildTool(this, this.category, woodParts);
            if (woodTool != null) list.add(woodTool);
        }
        int[][] presets = new int[][]{
                {TinkerMaterials.FLINT, TinkerMaterials.WOOD},
                {TinkerMaterials.IRON, TinkerMaterials.WOOD},
                {TinkerMaterials.SILVER, TinkerMaterials.NICKEL},
                {TinkerMaterials.MITHRIL, TinkerMaterials.OBSIDIAN},
                {TinkerMaterials.MANYULLYN, TinkerMaterials.COBALT},
                {TinkerMaterials.STERLINGSILVER, TinkerMaterials.AETHERIUM},
                {TinkerMaterials.HELLSTEEL, TinkerMaterials.CELESTIAL},
                {TinkerMaterials.PRIMORDIAL, TinkerMaterials.VIBRANIUM}
        };
        for (int[] pair : presets) {
            if (!TinkerMaterials.isAvailable(pair[0]) || !TinkerMaterials.isAvailable(pair[1])) continue;
            int[] parts = new int[n];
            for (int i = 0; i < n; i++) {
                String req = this.category.requiredParts[i];
                if ("bow_string".equals(req)) {
                    parts[i] = TinkerMaterials.STRING;
                } else {
                    int cand = (i == 0) ? pair[0] : pair[1];
                    parts[i] = TinkerMaterials.canMaterialMakePart(cand, req) ? cand : pair[0];
                }
            }
            ItemStack built = ToolBuilder.buildTool(this, this.category, parts);
            if (built != null) list.add(built);
        }
    }

    @Override
    @SuppressWarnings({"unchecked", "rawtypes"})
    public void addInformation(ItemStack stack, EntityPlayer player, List info, boolean adv, Slot slot) {
        NBTTagCompound d = ToolBuilder.getOrCreateData(stack, this.category);
        int max = ToolBuilder.getMaxDurability(stack);
        int cur = Math.max(0, max - stack.getItemDamage());
        boolean broken = ToolBuilder.isBroken(stack);

        if (broken) {
            info.add(EnumChatFormatting.RED + "[已损坏 - 用顶端主材修复]");
        }
        info.add((broken ? EnumChatFormatting.RED : EnumChatFormatting.GREEN)
                + "耐久: " + cur + "/" + max
                + EnumChatFormatting.GRAY + " | 强化槽: " + EnumChatFormatting.AQUA + d.getInteger("FreeModifiers"));
        info.add(EnumChatFormatting.YELLOW + "采掘: " + formatHarvestTier(ToolBuilder.getHarvestLevel(stack))
                + EnumChatFormatting.WHITE + " | 效率: " + String.format("%.1f", ToolBuilder.getMiningSpeed(stack)));
        int lvl = d.getInteger("ToolLevel");
        info.add(EnumChatFormatting.WHITE + "攻击: +" + String.format("%.2f", ToolBuilder.getAttackDamage(stack))
                + EnumChatFormatting.GOLD + " | Lv." + lvl + "(" + d.getInteger("ToolXP") + "/" + ToolBuilder.getXpForNextLevel(lvl) + ")");

        if (this.category == ToolCategory.CROSSBOW) {
            info.add(d.getBoolean("CrossbowLoaded") ? (EnumChatFormatting.GREEN + "状态: 已上膛 (右键发射)")
                    : (EnumChatFormatting.YELLOW + "状态: 未上膛 (右键上膛)"));
        }

        // Compact MITE Assembly Effect Badges (<= 19 chars, zero screen-edge overflow!)
        if (TinkerTraits.hasSilverPower(stack)) {
            info.add(EnumChatFormatting.AQUA + "✦ 银破邪: 穿尸妖/暗影免伤");
        }
        if (TinkerTraits.isSlimeAndAcidImmune(stack)) {
            info.add(EnumChatFormatting.GREEN + "✦ 镍镀层: 100%免史莱姆酸蚀");
        }
        if (TinkerTraits.hasMagicPower(stack)) {
            info.add(EnumChatFormatting.LIGHT_PURPLE + "✦ 秘银破魔: 斩软泥怪/省饥饿");
        }

        int[] mats = ToolBuilder.getPartMaterials(stack);
        if (mats.length > 0) {
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < mats.length; i++) {
                if (i > 0) sb.append("+");
                sb.append(TinkerMaterials.get(mats[i]).cnName);
            }
            TinkerTooltipHelper.addWrapped(info, EnumChatFormatting.GRAY + "部件: " + EnumChatFormatting.WHITE,
                    EnumChatFormatting.WHITE + "  ", sb.toString(), 16);
        }

        List<String> traitIds = ToolBuilder.getTraits(stack);
        if (!TinkerTooltipHelper.isShiftDownSafe()) {
            if (!traitIds.isEmpty()) {
                StringBuilder tsb = new StringBuilder();
                for (int i = 0; i < traitIds.size(); i++) {
                    TinkerTraits.TraitDef td = TinkerTraits.get(traitIds.get(i));
                    if (td != null) {
                        if (tsb.length() > 0) tsb.append(" · ");
                        tsb.append(td.cnName);
                    }
                }
                TinkerTooltipHelper.addWrapped(info, EnumChatFormatting.GOLD + "特性: ", EnumChatFormatting.GOLD + "  ", tsb.toString(), 16);
            }
            if (d.hasKey("Modifiers")) {
                NBTTagCompound mods = d.getCompoundTag("Modifiers");
                for (ToolModifiers.ModDef md : ToolModifiers.all()) {
                    int ml = mods.getInteger(md.id);
                    if (ml > 0) {
                        info.add(EnumChatFormatting.AQUA + "▲ " + md.cnName + " Lv." + ml);
                    }
                }
            }
            if (!traitIds.isEmpty()) {
                info.add(EnumChatFormatting.DARK_GRAY + "[按住 Shift 查看特性详情]");
            }
        } else {
            for (String tid : traitIds) {
                TinkerTraits.TraitDef td = TinkerTraits.get(tid);
                if (td != null) {
                    info.add(EnumChatFormatting.GOLD + "• " + td.cnName);
                    TinkerTooltipHelper.addWrapped(info, EnumChatFormatting.GRAY + "  ", EnumChatFormatting.GRAY + "  ", td.cnDesc, 19);
                }
            }
            if (d.hasKey("Modifiers")) {
                NBTTagCompound mods = d.getCompoundTag("Modifiers");
                for (ToolModifiers.ModDef md : ToolModifiers.all()) {
                    int ml = mods.getInteger(md.id);
                    if (ml > 0) {
                        info.add(EnumChatFormatting.AQUA + "▲ " + md.cnName + " Lv." + ml);
                    }
                }
            }
        }
    }

    public static String formatHarvestTier(int tier) {
        switch (tier) {
            case 0: return "0(木)";
            case 1: return "1(燧石)";
            case 2: return "2(铜/银/金)";
            case 3: return "3(铁/远古)";
            case 4: return "4(秘银)";
            case 5: return "5(艾德曼)";
            default: return tier + "(泰坦/振金)";
        }
    }
}

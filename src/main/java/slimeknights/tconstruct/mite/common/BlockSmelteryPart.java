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

import net.minecraft.BlockConstants;
import net.minecraft.BlockContainer;
import net.minecraft.ChatMessageComponent;
import net.minecraft.Entity;
import net.minecraft.EntityItem;
import net.minecraft.EntityPlayer;
import net.minecraft.EnumChatFormatting;
import net.minecraft.EnumFace;
import net.minecraft.IBlockAccess;
import net.minecraft.Icon;
import net.minecraft.IconRegister;
import net.minecraft.Item;
import net.minecraft.ItemStack;
import net.minecraft.Material;
import net.minecraft.MathHelper;
import net.minecraft.NBTTagCompound;
import net.minecraft.TileEntity;
import net.minecraft.World;

public class BlockSmelteryPart extends BlockContainer {
    public static final int PART_SEARED_TANK = 0;
    public static final int PART_DRAIN = 1;
    public static final int PART_FAUCET = 2;
    public static final int PART_CASTING_TABLE = 3;
    public static final int PART_CASTING_BASIN = 4;

    public static Icon iconMoltenStill;
    public static Icon iconMoltenFlow;

    public final int partType;
    public Icon iconTop;
    public Icon iconSide;
    public Icon iconBottom;
    public Icon iconBack;

    public BlockSmelteryPart(int id, int partType, String key) {
        // setNeverHidesAdjacentFaces on Tank, Faucet, Table, Basin prevents ANY X-ray culling into ground or walls!
        super(id, Material.stone, partType == PART_DRAIN ? new BlockConstants() : new BlockConstants().setNeverHidesAdjacentFaces());
        this.partType = partType;
        this.setUnlocalizedName("tconstruct." + key);
        this.setTextureName("tconstruct:smeltery/seared_brick");
        this.setHardness(3.0f);
        this.setResistance(12.0f);
        this.setCreativeTab(TinkerCreativeTabs.generalTab());
        if (partType == PART_FAUCET) {
            this.setBlockBoundsForAllThreads(0.25, 0.25, 0.25, 0.75, 0.625, 0.75);
        }
    }

    @Override
    public TileEntity createNewTileEntity(World world) {
        return new TileSmelteryPart(this.partType);
    }

    @Override
    public boolean isValidMetadata(int meta) {
        return meta >= 0 && meta <= 5;
    }

    @Override
    public String getMetadataNotes() {
        return "0..5=facing";
    }

    @Override
    public ItemStack createStackedBlock(int meta) {
        return new ItemStack(this, 1, 0);
    }

    @Override
    public boolean isStandardFormCube(boolean[] is_standard_form_cube, int metadata) {
        // Only Drain is a solid opaque wall block; Tank (glass window), Faucet, Casting Table & Casting Basin are non-opaque 3D geometry!
        return this.partType == PART_DRAIN;
    }

    @Override
    public int getMetadataForPlacement(World world, int x, int y, int z, ItemStack stack, Entity entity,
                                       EnumFace face, float dx, float dy, float dz) {
        if (this.partType == PART_FAUCET && face != null) {
            // Faucet attaches to the horizontal block face clicked (2=North, 3=South, 4=West, 5=East)
            int ord = face.ordinal();
            if (ord >= 2 && ord <= 5) return ord;
        }
        if ((this.partType == PART_DRAIN || this.partType == PART_FAUCET) && entity != null) {
            int h = MathHelper.floor_double((double) (entity.rotationYaw * 4.0f / 360.0f) + 0.5) & 3;
            switch (h) {
                case 0: return 2;
                case 1: return 5;
                case 2: return 3;
                default: return 4;
            }
        }
        return 0;
    }

    @Override
    public void setBlockBoundsBasedOnStateAndNeighbors(IBlockAccess access, int x, int y, int z) {
        if (this.partType == PART_FAUCET) {
            int meta = access != null ? access.getBlockMetadata(x, y, z) : 3;
            switch (meta) {
                case 2: // Points North (-Z), attached to South wall (+Z)
                    this.setBlockBoundsForCurrentThread(0.25, 0.25, 0.375, 0.75, 0.625, 1.0);
                    break;
                case 3: // Points South (+Z), attached to North wall (-Z)
                    this.setBlockBoundsForCurrentThread(0.25, 0.25, 0.0, 0.75, 0.625, 0.625);
                    break;
                case 4: // Points West (-X), attached to East wall (+X)
                    this.setBlockBoundsForCurrentThread(0.375, 0.25, 0.25, 1.0, 0.625, 0.75);
                    break;
                case 5: // Points East (+X), attached to West wall (-X)
                    this.setBlockBoundsForCurrentThread(0.0, 0.25, 0.25, 0.625, 0.625, 0.75);
                    break;
                default:
                    this.setBlockBoundsForCurrentThread(0.25, 0.25, 0.25, 0.75, 0.625, 0.75);
                    break;
            }
        } else {
            this.setBlockBoundsForCurrentThread(0.0, 0.0, 0.0, 1.0, 1.0, 1.0);
        }
    }

    @Override
    public void setBlockBoundsForItemRender(int itemDamage) {
        if (this.partType == PART_FAUCET) {
            this.setBlockBoundsForCurrentThread(0.25, 0.25, 0.1875, 0.75, 0.625, 0.8125);
        } else {
            this.setBlockBoundsForCurrentThread(0.0, 0.0, 0.0, 1.0, 1.0, 1.0);
        }
    }

    @Override
    public void registerIcons(IconRegister reg) {
        if (iconMoltenStill == null || this.partType == PART_FAUCET) {
            iconMoltenStill = reg.registerIcon("tconstruct:fluids/molten_metal");
            iconMoltenFlow = reg.registerIcon("tconstruct:fluids/molten_flow_16");
        }
        if (this.partType == PART_SEARED_TANK) {
            this.iconTop = reg.registerIcon("tconstruct:smeltery/seared_tank_top");
            this.iconSide = reg.registerIcon("tconstruct:smeltery/seared_tank_side");
            this.iconBottom = this.iconTop;
            this.iconBack = this.iconSide;
        } else if (this.partType == PART_DRAIN) {
            this.iconTop = reg.registerIcon("tconstruct:smeltery/seared_brick");
            this.iconSide = reg.registerIcon("tconstruct:smeltery/drain_front");
            this.iconBack = reg.registerIcon("tconstruct:smeltery/drain_back");
            this.iconBottom = this.iconTop;
        } else if (this.partType == PART_FAUCET) {
            this.iconTop = reg.registerIcon("tconstruct:smeltery/faucet");
            this.iconSide = this.iconTop;
            this.iconBottom = this.iconTop;
            this.iconBack = this.iconTop;
        } else if (this.partType == PART_CASTING_TABLE) {
            this.iconTop = reg.registerIcon("tconstruct:smeltery/castingtable_top");
            this.iconSide = reg.registerIcon("tconstruct:smeltery/castingtable_side");
            this.iconBottom = reg.registerIcon("tconstruct:smeltery/castingtable_bottom");
            this.iconBack = this.iconSide;
        } else {
            this.iconTop = reg.registerIcon("tconstruct:smeltery/blockcast_top");
            this.iconSide = reg.registerIcon("tconstruct:smeltery/blockcast_side");
            this.iconBottom = reg.registerIcon("tconstruct:smeltery/blockcast_bottom");
            this.iconBack = this.iconSide;
        }
        this.blockIcon = this.iconSide;
    }

    @Override
    public Icon getIcon(int side, int meta) {
        if (this.partType == PART_DRAIN) {
            if (meta == 0) return side == 3 ? this.iconSide : (side == 2 ? this.iconBack : this.iconTop);
            int facing = (meta >= 2 && meta <= 5) ? meta : 3;
            int opp = (facing == 2) ? 3 : (facing == 3 ? 2 : (facing == 4 ? 5 : 4));
            if (side == facing) return this.iconSide;
            if (side == opp) return this.iconBack;
            return this.iconTop;
        }
        if (side == 1) return this.iconTop;
        if (side == 0) return this.iconBottom;
        return this.iconSide;
    }

    @Override
    public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, EnumFace face, float dx, float dy, float dz) {
        if (world.isRemote) return true;
        TileEntity rawTe = world.getBlockTileEntity(x, y, z);
        TileSmelteryPart partTe = (rawTe instanceof TileSmelteryPart) ? (TileSmelteryPart) rawTe : null;
        if (partTe != null) partTe.partType = this.partType;

        // 1. Seared Tank: pour 2000°C Blazing Lava Bucket, Blazing Pyrotheum, or 1000°C Ordinary Lava Bucket into Tank!
        if (this.partType == PART_SEARED_TANK && partTe != null) {
            ItemStack held = player.getHeldItemStack();
            TileSmeltery sm = findConnectedSmeltery(world, x, y, z);
            if (held != null && held.getItem() instanceof ItemBlazingLavaBucket) {
                boolean canTank = (partTe.blazingLavaMb < TileSmelteryPart.TANK_CAPACITY_MB);
                boolean canSm = (sm != null && sm.canAcceptBlazingFuel(ItemBlazingLavaBucket.BLAZING_BUCKET_MB));
                if (canTank || canSm) {
                    int sub = held.getItemSubtype();
                    Item emptyMetalB = ItemBlazingLavaBucket.getMiteEmptyBucket(sub);
                    if (sm != null && sm.structureValid) {
                        sm.injectBlazingFuel(ItemBlazingLavaBucket.BLAZING_BUCKET_MB);
                        sm.syncToClients();
                        partTe.lavaMb = Math.max(partTe.lavaMb, 2000);
                        partTe.blazingLavaMb = Math.max(partTe.blazingLavaMb, 2000);
                    } else {
                        partTe.lavaMb = TileSmelteryPart.TANK_CAPACITY_MB;
                        partTe.blazingLavaMb = TileSmelteryPart.TANK_CAPACITY_MB;
                    }
                    partTe.syncToClients();
                    if (!player.capabilities.isCreativeMode && emptyMetalB != null) {
                        player.inventory.setInventorySlotContents(player.inventory.currentItem, new ItemStack(emptyMetalB));
                    }
                    world.playSoundEffect(x + 0.5, y + 0.5, z + 0.5, "mob.blaze.breathe", 0.75f, 1.15f);
                    world.playSoundEffect(x + 0.5, y + 0.5, z + 0.5, "liquid.lavapop", 0.8f, 1.25f);
                    player.sendChatToPlayer(ChatMessageComponent.createFromText(
                            EnumChatFormatting.AQUA + "[焦黑熔岩储罐] 🔥 已注入 2000°C【炽焱熔岩】(+4000 mB)！已解锁秘银级及以上高阶合金合成！"));
                } else {
                    player.sendChatToPlayer(ChatMessageComponent.createFromText(
                            EnumChatFormatting.YELLOW + "[焦黑熔岩储罐] 当前 2000°C 炽焱熔岩储量已满！"));
                }
                return true;
            }
            if (held != null && ((TinkerContent.blazingPyrotheum != null && held.itemID == TinkerContent.blazingPyrotheum.itemID)
                    || slimeknights.tconstruct.mite.lib.TwilightHardcoreLinkage.isTwilightFieryCatalyst(held))) {
                boolean canTank = (partTe.blazingLavaMb < TileSmelteryPart.TANK_CAPACITY_MB);
                boolean canSm = (sm != null && sm.canAcceptBlazingFuel(2000));
                if (canTank || canSm) {
                    if (sm != null && sm.structureValid) {
                        sm.injectBlazingFuel(2000);
                        sm.syncToClients();
                        partTe.lavaMb = Math.max(partTe.lavaMb, 2000);
                        partTe.blazingLavaMb = Math.max(partTe.blazingLavaMb, 2000);
                    } else {
                        partTe.lavaMb = Math.min(TileSmelteryPart.TANK_CAPACITY_MB, partTe.lavaMb + 2000);
                        partTe.blazingLavaMb = Math.min(partTe.lavaMb, partTe.blazingLavaMb + 2000);
                    }
                    partTe.syncToClients();
                    if (!player.capabilities.isCreativeMode) {
                        held.stackSize--;
                        if (held.stackSize <= 0) player.inventory.setInventorySlotContents(player.inventory.currentItem, null);
                    }
                    world.playSoundEffect(x + 0.5, y + 0.5, z + 0.5, "mob.blaze.breathe", 0.7f, 1.2f);
                    player.sendChatToPlayer(ChatMessageComponent.createFromText(
                            EnumChatFormatting.AQUA + "[焦黑熔岩储罐] 🔥 已投入炽焱烈焰剂 (+2000 mB 2000°C 炽焱熔岩)！"));
                } else {
                    player.sendChatToPlayer(ChatMessageComponent.createFromText(
                            EnumChatFormatting.YELLOW + "[焦黑熔岩储罐] 当前 2000°C 炽焱熔岩储量已满！"));
                }
                return true;
            }
            Item emptyB = held != null ? TileSmeltery.getEmptyForLavaBucket(held.getItem()) : null;
            if (emptyB != null) {
                if (partTe.lavaMb + 1000 <= TileSmelteryPart.TANK_CAPACITY_MB) {
                    partTe.lavaMb = Math.min(TileSmelteryPart.TANK_CAPACITY_MB, partTe.lavaMb + 2000);
                    partTe.syncToClients();
                    if (sm != null) sm.pullFuelFromStructureTanks();
                    if (!player.capabilities.isCreativeMode) {
                        player.inventory.setInventorySlotContents(player.inventory.currentItem, new ItemStack(emptyB));
                    }
                    world.playSoundEffect(x + 0.5, y + 0.5, z + 0.5, "liquid.lavapop", 0.7f, 1.0f);
                    player.sendChatToPlayer(ChatMessageComponent.createFromText(
                            EnumChatFormatting.GOLD + "[焦黑熔岩储罐] 已注入普通熔岩 (1000°C)！提示：合成秘银级及以上合金需使用【炽焱熔岩桶 (2000°C)】"));
                } else {
                    player.sendChatToPlayer(ChatMessageComponent.createFromText(
                            EnumChatFormatting.YELLOW + "[焦黑熔岩储罐] 当前普通熔岩已满 (" + partTe.lavaMb + " mB)！可手持【炽焱熔岩桶】直接升级为2000°C高温！"));
                }
                return true;
            }
            int curTemp = (sm != null && sm.blazingFuelMb > 0) || partTe.blazingLavaMb > 0 ? 2000 : 1000;
            player.sendChatToPlayer(ChatMessageComponent.createFromText(
                    EnumChatFormatting.GOLD + "[焦黑熔岩储罐] 当前炉温: " + (curTemp == 2000 ? EnumChatFormatting.AQUA + "2000°C (炽焱熔岩)" : "1000°C (普通熔岩)")
                            + EnumChatFormatting.GOLD + " | 手持熔岩桶或【炽焱熔岩桶】右键注入"));
            return true;
        }

        // 2. Casting Table / Casting Basin: place or retrieve 3D visible Mold / Finished Cast Item!
        if ((this.partType == PART_CASTING_TABLE || this.partType == PART_CASTING_BASIN) && partTe != null) {
            if (partTe.isCastingInProgress()) {
                int pct = Math.min(99, (int) (partTe.getCastProgress(0) * 100));
                String phase = pct < 64 ? "[正在注入金属液] " : "[正在淬火凝固] ";
                player.sendChatToPlayer(ChatMessageComponent.createFromText(
                        EnumChatFormatting.GOLD + phase + pct + "%..."));
                return true;
            }
            // First priority: pick up finished cast product sitting on table/basin!
            if (partTe.outputStack != null) {
                ItemStack out = partTe.outputStack;
                partTe.outputStack = null;
                partTe.syncToClients();
                if (!player.inventory.addItemStackToInventory(out)) {
                    player.dropPlayerItem(out);
                }
                world.playSoundAtEntity(player, "random.pop", 0.4f, 1.2f);
                return true;
            }
            ItemStack held = player.getHeldItemStack();
            // Second priority: empty hand (or sneaking) removes existing mold from table/basin
            if (partTe.moldStack != null && (held == null || player.isSneaking())) {
                ItemStack m = partTe.moldStack;
                partTe.moldStack = null;
                partTe.syncToClients();
                if (!player.inventory.addItemStackToInventory(m)) {
                    player.dropPlayerItem(m);
                }
                world.playSoundAtEntity(player, "random.pop", 0.4f, 1.0f);
                return true;
            }
            // Third priority: place held mold / template part / block onto Casting Table or Basin!
            if (partTe.moldStack == null && held != null) {
                partTe.moldStack = new ItemStack(held.getItem(), 1, held.getItemSubtype());
                if (held.hasTagCompound()) {
                    partTe.moldStack.setTagCompound((NBTTagCompound) held.getTagCompound().copy());
                }
                if (!player.capabilities.isCreativeMode) {
                    held.stackSize--;
                    if (held.stackSize <= 0) player.inventory.setInventorySlotContents(player.inventory.currentItem, null);
                }
                partTe.syncToClients();
                world.playSoundEffect(x + 0.5, y + 0.8, z + 0.5, "step.stone", 0.6f, 1.2f);
                return true;
            }
            return true;
        }

        // 3. Touch-friendly Smeltery Drain shortcut: if player taps Drain around an attached Faucet (and is not holding a Faucet to place), forward to Faucet!
        if (this.partType == PART_DRAIN) {
            ItemStack held = player != null ? player.getHeldItemStack() : null;
            if (held != null && TinkerContent.searedFaucet != null && held.itemID == TinkerContent.searedFaucet.blockID) {
                return false; // Let ItemBlock place the Faucet onto the Drain face!
            }
            if (TinkerContent.searedFaucet != null) {
                int[][] dirs = new int[][]{{0, -1}, {0, 1}, {-1, 0}, {1, 0}};
                if (face != null) {
                    int ord = face.ordinal();
                    int fx = x + (ord == 4 ? -1 : (ord == 5 ? 1 : 0));
                    int fz = z + (ord == 2 ? -1 : (ord == 3 ? 1 : 0));
                    if ((fx != x || fz != z) && world.getBlockId(fx, y, fz) == TinkerContent.searedFaucet.blockID) {
                        return tryActivateFaucetAt(world, fx, y, fz, player, false);
                    }
                }
                for (int[] d : dirs) {
                    int fx = x + d[0], fz = z + d[1];
                    if (world.getBlockId(fx, y, fz) == TinkerContent.searedFaucet.blockID) {
                        return tryActivateFaucetAt(world, fx, y, fz, player, false);
                    }
                }
            }
            if (player != null) {
                player.sendChatToPlayer(ChatMessageComponent.createFromText(
                        EnumChatFormatting.YELLOW + "[冶炼炉排液口] 请在排液口外侧安装【焦黑浇铸口】，并在下方放置浇铸台或铸造盆后右键导流浇铸！"));
            }
            return true;
        }

        // 4. Seared Faucet: must be attached to a Smeltery Drain on a valid formed Smeltery, pouring into Table/Basin below!
        if (this.partType == PART_FAUCET && partTe != null) {
            return tryActivateFaucetAt(world, x, y, z, player, false);
        }
        return false;
    }

    public static boolean tryActivateFaucetAt(World world, int x, int y, int z, EntityPlayer player, boolean quietIfInvalid) {
        if (world == null || world.isRemote) return false;
        TileEntity rawTe = world.getBlockTileEntity(x, y, z);
        if (!(rawTe instanceof TileSmelteryPart)) return false;
        TileSmelteryPart partTe = (TileSmelteryPart) rawTe;
        partTe.partType = PART_FAUCET;

        int meta = world.getBlockMetadata(x, y, z);
        int backX = x + (meta == 4 ? 1 : (meta == 5 ? -1 : 0));
        int backZ = z + (meta == 2 ? 1 : (meta == 3 ? -1 : 0));
        int backId = world.getBlockId(backX, y, backZ);
        if (TinkerContent.smelteryDrain == null || backId != TinkerContent.smelteryDrain.blockID) {
            boolean foundDrain = false;
            int[][] dirs = new int[][]{{0, 1, 2}, {0, -1, 3}, {1, 0, 4}, {-1, 0, 5}};
            for (int[] d : dirs) {
                if (TinkerContent.smelteryDrain != null && world.getBlockId(x + d[0], y, z + d[1]) == TinkerContent.smelteryDrain.blockID) {
                    backX = x + d[0];
                    backZ = z + d[1];
                    world.setBlockMetadataWithNotify(x, y, z, d[2], 3);
                    foundDrain = true;
                    break;
                }
            }
            if (!foundDrain) {
                if (!quietIfInvalid && player != null) {
                    player.sendChatToPlayer(ChatMessageComponent.createFromText(
                            EnumChatFormatting.RED + "[浇铸口] 必须安装在【冶炼炉排液口 (Smeltery Drain)】外侧才能导流金属液！"));
                }
                return !quietIfInvalid;
            }
        }

        TileSmeltery sm = findSmelteryOwningWallBlock(world, backX, y, backZ);
        if (sm == null || !sm.structureValid) {
            if (!quietIfInvalid && player != null) {
                player.sendChatToPlayer(ChatMessageComponent.createFromText(
                        EnumChatFormatting.RED + "[浇铸口] 所连接的排液口未接入已成型的多方块冶炼炉！"));
            }
            return !quietIfInvalid;
        }

        int belowId = world.getBlockId(x, y - 1, z);
        boolean isTable = TinkerContent.castingTable != null && belowId == TinkerContent.castingTable.blockID;
        boolean isBasin = TinkerContent.castingBasin != null && belowId == TinkerContent.castingBasin.blockID;
        TileEntity belowTe = world.getBlockTileEntity(x, y - 1, z);
        if ((!isTable && !isBasin) || !(belowTe instanceof TileSmelteryPart)) {
            if (!quietIfInvalid && player != null) {
                player.sendChatToPlayer(ChatMessageComponent.createFromText(
                        EnumChatFormatting.YELLOW + "[浇铸口] 下方未放置【焦黑浇铸台】或【焦黑铸造盆】！"));
            }
            return !quietIfInvalid;
        }
        TileSmelteryPart target = (TileSmelteryPart) belowTe;
        target.partType = isBasin ? PART_CASTING_BASIN : PART_CASTING_TABLE;

        if (partTe.faucetStreamTicks > 0 || target.isCastingInProgress()) {
            if (!quietIfInvalid && player != null) {
                int pct = Math.min(99, (int) (target.getCastProgress(0) * 100));
                player.sendChatToPlayer(ChatMessageComponent.createFromText(
                        EnumChatFormatting.GOLD + "[正在导流浇铸中] 当前进度 " + pct + "%，请稍候凝固完成！"));
            }
            return !quietIfInvalid;
        }
        if (target.outputStack != null) {
            if (!quietIfInvalid && player != null) {
                player.sendChatToPlayer(ChatMessageComponent.createFromText(
                        EnumChatFormatting.YELLOW + "[浇铸提示] 请先右键取走下方浇铸台/铸造盆上已凝固的成品！"));
            }
            return !quietIfInvalid;
        }

        TileSmeltery.PlannedCast plan = sm.planCast(isBasin, target.moldStack);
        if (plan == null) {
            if (!quietIfInvalid && player != null) {
                String tierReason = sm.getCastBlockReason(isBasin, target.moldStack);
                player.sendChatToPlayer(ChatMessageComponent.createFromText(
                        tierReason != null ? tierReason : (EnumChatFormatting.YELLOW + "[无法浇铸] 冶炼炉底层金属液不足，或与下方铸模不匹配！")));
            }
            return !quietIfInvalid;
        }

        // Execute 2-Phase Pour! Phase 1 (0..64%) pours animated liquid stream & fills Table/Basin; Phase 2 (64..100%) quenches & solidifies!
        if (plan.usesLavaFuel) {
            sm.consumeMeltingFuel(plan.amountMb);
        } else {
            sm.drainFluid(plan.fluid, plan.amountMb);
        }
        sm.onInventoryChanged();
        sm.syncToClients();

        int fluidCode = ContainerSmeltery.encodeFluidKey(plan.fluid);
        int rgb = fluidCode >= 0 ? ContainerSmeltery.decodeFluidColor(fluidCode) : 0xFF7718;
        if (rgb == 0) rgb = 0xFF7718;
        int streamTicks = Math.max(16, Math.round(plan.coolTicks * TileSmelteryPart.POUR_PHASE_FRACTION));

        partTe.pouringFluid = plan.fluid;
        partTe.pourColor = rgb;
        partTe.faucetStreamTicks = streamTicks;
        partTe.faucetMaxStreamTicks = streamTicks;
        partTe.syncToClients();

        target.pendingOutput = plan.output.copy();
        target.consumeMoldOnFinish = plan.consumeMold;
        target.pouringFluid = plan.fluid;
        target.pourColor = rgb;
        target.coolTicks = 0;
        target.maxCoolTicks = plan.coolTicks;
        target.syncToClients();

        world.playSoundEffect(x + 0.5, y + 0.5, z + 0.5, "liquid.lava", 0.65f, 1.15f);
        return true;
    }

    /** Scans a formed Smeltery's wall blocks for an attached external Faucet above a Casting Table/Basin and starts its 3D pour! */
    public static boolean tryTriggerAttachedExternalFaucet(TileSmeltery sm, boolean wantBasin, EntityPlayer player) {
        World w = sm != null ? sm.getWorldObj() : null;
        if (sm == null || w == null || w.isRemote || !sm.structureValid) return false;
        if (TinkerContent.smelteryDrain == null || TinkerContent.searedFaucet == null) return false;
        int targetBelowId = wantBasin
                ? (TinkerContent.castingBasin != null ? TinkerContent.castingBasin.blockID : -1)
                : (TinkerContent.castingTable != null ? TinkerContent.castingTable.blockID : -1);
        if (targetBelowId <= 0) return false;

        int[][] dirs = new int[][]{{0, -1}, {0, 1}, {-1, 0}, {1, 0}};
        for (int wy = sm.minWallY + 1; wy <= sm.maxWallY; wy++) {
            for (int wx = sm.minWallX; wx <= sm.maxWallX; wx++) {
                for (int wz = sm.minWallZ; wz <= sm.maxWallZ; wz++) {
                    if (wx > sm.minWallX && wx < sm.maxWallX && wz > sm.minWallZ && wz < sm.maxWallZ) continue;
                    if (w.getBlockId(wx, wy, wz) != TinkerContent.smelteryDrain.blockID) continue;
                    for (int[] d : dirs) {
                        int fx = wx + d[0], fz = wz + d[1];
                        if (w.getBlockId(fx, wy, fz) == TinkerContent.searedFaucet.blockID
                                && w.getBlockId(fx, wy - 1, fz) == targetBelowId) {
                            if (tryActivateFaucetAt(w, fx, wy, fz, player, true)) {
                                return true;
                            }
                        }
                    }
                }
            }
        }
        return false;
    }

    @Override
    public void breakBlock(World world, int x, int y, int z, int blockId, int meta) {
        if (!world.isRemote) {
            TileEntity te = world.getBlockTileEntity(x, y, z);
            if (te instanceof TileSmelteryPart) {
                TileSmelteryPart p = (TileSmelteryPart) te;
                if (p.moldStack != null) {
                    world.spawnEntityInWorld(new EntityItem(world, x + 0.5, y + 0.5, z + 0.5, p.moldStack.copy()));
                }
                if (p.outputStack != null) {
                    world.spawnEntityInWorld(new EntityItem(world, x + 0.5, y + 0.5, z + 0.5, p.outputStack.copy()));
                }
            }
        }
        super.breakBlock(world, x, y, z, blockId, meta);
    }

    @Override
    public int dropBlockAsEntityItem(net.minecraft.BlockBreakInfo info) {
        if (info != null && info.world != null && !info.world.isRemote) {
            EntityItem ei = new EntityItem(info.world, info.drop_x + 0.5, info.drop_y + 0.5, info.drop_z + 0.5,
                    new ItemStack(this, 1, 0));
            ei.delayBeforeCanPickup = 10;
            info.world.spawnEntityInWorld(ei);
            return 1;
        }
        return 0;
    }

    public static TileSmeltery findSmelteryOwningWallBlock(World world, int wx, int wy, int wz) {
        for (int dx = -7; dx <= 7; dx++) {
            for (int dy = -16; dy <= 4; dy++) {
                for (int dz = -7; dz <= 7; dz++) {
                    TileEntity te = world.getBlockTileEntity(wx + dx, wy + dy, wz + dz);
                    if (te instanceof TileSmeltery) {
                        TileSmeltery sm = (TileSmeltery) te;
                        sm.validateStructureNow();
                        if (sm.structureValid && sm.containsWallBlock(wx, wy, wz)) {
                            return sm;
                        }
                    }
                }
            }
        }
        return null;
    }

    private static TileSmeltery findConnectedSmeltery(World world, int x, int y, int z) {
        TileSmeltery exact = findSmelteryOwningWallBlock(world, x, y, z);
        if (exact != null) return exact;
        for (int dx = -5; dx <= 5; dx++) {
            for (int dy = -5; dy <= 5; dy++) {
                for (int dz = -5; dz <= 5; dz++) {
                    TileEntity te = world.getBlockTileEntity(x + dx, y + dy, z + dz);
                    if (te instanceof TileSmeltery) return (TileSmeltery) te;
                }
            }
        }
        return null;
    }
}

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
package slimeknights.tconstruct.mite.lib;

import net.minecraft.Damage;
import net.minecraft.DamageSource;
import net.minecraft.Entity;
import net.minecraft.EntityItem;
import net.minecraft.EntityLivingBase;
import net.minecraft.EntityPlayer;
import net.minecraft.EntitySlime;
import net.minecraft.Item;
import net.minecraft.ItemStack;
import net.minecraft.NBTTagCompound;
import net.minecraft.Potion;
import net.minecraft.PotionEffect;
import net.minecraft.World;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class TinkerTraits {
    public static final class TraitDef {
        public final String id;
        public final String cnName;
        public final String enName;
        public final String cnDesc;
        public final int color;

        public TraitDef(String id, String cnName, String enName, String cnDesc, int color) {
            this.id = id;
            this.cnName = cnName;
            this.enName = enName;
            this.cnDesc = cnDesc;
            this.color = color;
        }
    }

    private static final Map<String, TraitDef> DEFS = new LinkedHashMap<>();

    static {
        // Classic TiC 2.13.0.183 Traits
        reg("ecological", "生态", "Ecological", "自然再生：手持或携带时随时间缓慢自我修复耐久", 0x74B72E);
        reg("cheapskate", "吝啬", "Cheapskate", "石质头部：初始最大耐久略降，但极易修补", 0x999999);
        reg("cheap", "廉价", "Cheap", "简易修补：每次维修额外恢复 25% 耐久度", 0xAAAAAA);
        reg("crude1", "粗犷 I", "Crude I", "对无护甲怪物造成 +10% 额外伤害", 0x787878);
        reg("crude2", "粗犷 II", "Crude II", "对无护甲怪物造成 +20% 额外伤害", 0x666666);
        reg("prickly", "扎手", "Prickly", "仙人掌尖刺：近战附带无视护甲的穿刺流血真伤", 0x00A10F);
        reg("splintering", "裂骨", "Splintering", "连续攻击同一目标时骨裂层数叠加，伤害逐次提升", 0xEDE6BF);
        reg("fractured", "骨刺", "Fractured", "锋利骨片使基础面板攻击力额外 +1.5", 0xE5DEC9);
        reg("duritos", "坚韧不拔", "Duritae", "损耗耐久时有 35% 概率免除消耗", 0x7E3FF2);
        reg("jagged", "锯齿", "Jagged", "工具磨损越严重，崩裂的锯齿提供的额外伤害越高！", 0x7ED6C1);
        reg("aquadynamic", "水动力", "Aquadynamic", "水下与雨天挖掘速度大幅提升，抵消水下减速", 0x4FC3F7);
        reg("alien", "异界演化", "Alien", "末地能量随时间缓慢永久增加工具耐久、效率或攻击！", 0xE0D89B);
        reg("enderference", "末影干扰", "Enderference", "命中末影生物5秒内封锁其瞬移能力", 0x5C9C84);
        reg("writable1", "书写 I", "Writable I", "纸质部件：额外 +1 强化槽位", 0xF5F5F5);
        reg("writable2", "书写 II", "Writable II", "纸质主头：额外 +2 强化槽位", 0xFFFFFF);
        reg("squeaky", "吱吱响", "Squeaky", "柔韧海绵：赋予精准采集 (Silk Touch)，但近战攻击降为0", 0xCACA4E);
        reg("autosmelt", "自动熔炼", "Autosmelt", "挖掘矿石/原木直接产出熔炼成品金属锭或木炭，攻击点燃目标", 0xFF6A00);
        reg("slimey_green", "绿黏滑", "Slimey", "高弹性粘液缓冲，挖掘打怪小概率分裂小史莱姆", 0x82C873);
        reg("slimey_blue", "蓝黏滑", "Blue Slimey", "命中敌人施加黏液迟缓效果", 0x74C8C7);
        reg("crumbling", "碎裂", "Crumbling", "对泥土、木头等无需高阶镐的软方块挖掘速度额外 +50%", 0xAC65E8);
        reg("unnatural", "非自然", "Unnatural", "工具挖掘等级每高出方块需求 1 级，挖掘速度额外 +2.0", 0xC47DFF);
        reg("superheat", "过热", "Superheat", "攻击处于燃烧状态的目标额外造成 +35% 暴击伤害", 0xFF960D);
        reg("flammable", "炽燃", "Flammable", "近战命中自动点燃目标 4 秒", 0xFF7B24);
        reg("aridiculous", "炽热适应", "Aridiculous", "在下界与沙漠炎热群系挖掘速度与伤害提升 20%", 0xD85A38);
        reg("hellish", "炼狱", "Hellish", "对所有非下界主世界生物额外造成 +3.0 炼狱伤害", 0xB84F4F);
        reg("momentum", "动量", "Momentum", "连续挖掘方块时积累动量，最高提升 +40% 挖掘速度", 0x2882D4);
        reg("lightweight", "轻巧", "Lightweight", "轻量化钴材：基础挖掘效率与挥击响应 +10%", 0x4CA3F5);
        reg("stonebound", "石缚", "Stonebound", "工具已损耐久越多，吸收的石缚挖掘速度加成越高", 0xD14210);
        reg("petramor", "嗜石", "Petramor", "挖掘岩石时有 20% 概率吸收石质恢复 2 点耐久", 0xE56A28);
        reg("insatiable", "饕餮", "Insatiable", "玛玉灵战意：连续战斗叠层最高额外 +6.0 近战伤害", 0xA93DF5);
        reg("coldblooded", "冷血", "Cold-Blooded", "对满生命值目标发起首击时伤害暴增 +50%！", 0xC66BFF);
        reg("baconlicious", "培根飘香", "Baconlicious", "挖矿或攻击时偶有美味熟猪排掉落", 0xF0A8A4);
        reg("tasty", "美味", "Tasty", "极度饥饿时自动消耗少量耐久补充饱食度", 0xF5B5B2);
        reg("relentless", "铸金省材", "Relentless", "铝黄铜精铸：维修恢复耐久效率提升 40%", 0xECBC54);
        reg("dense", "致密", "Dense", "剩余耐久越低，免除耐久消耗的概率越高", 0xE3BD68);
        reg("sharp", "锋锐流血", "Sharp", "精钢利刃：命中令敌人陷入流血状态持续扣血", 0xA7A7A7);
        reg("stiff", "坚挺格挡", "Stiff", "武器格挡时减免更多冲击伤害", 0x8F8F8F);
        reg("shocking", "伏打电击", "Shocking", "移动与挖掘蓄积电荷，满电攻击释放雷击爆发", 0xE8DB6B);
        reg("magnetic1", "磁性 I", "Magnetic I", "挖块或攻击时激发磁场，自动吸附周围3.5格掉落物", 0xCCCCCC);
        reg("magnetic2", "磁性 II", "Magnetic II", "强力磁场：自动吸附周围5.5格战利品", 0xE5E5E5);
        reg("established", "博学多识", "Well-Established", "MITE铜韵：挖矿与杀敌有概率额外掉落经验球", 0xED9F07);

        // --- MITE / MITE-ITE / MITE-ITF-Reborn Deep Per-Part Assembly Traits ---
        reg("holy_silver", "神圣银锋", "Holy Silver", "【MITE银部件装配特效】任意部件含银即赋予原生银属性(破暗影/尸妖物理免疫)并对全体亡灵造成1.3x~1.5x神圣重创！", 0xD8F0F8);
        reg("golden_grace", "皇家金辉", "Golden Grace", "MITE金件：额外增加 +1 强化槽位", 0xFDF55F);
        reg("ancient_relic", "远古传承", "Ancient Heritage", "MITE远古金属：经验获取+25%，主头额外+1强化槽", 0xC8B575);
        reg("mithril_arcane", "秘银破魔", "Mithril Arcane", "【MITE秘银装配特效】赋予原生魔法属性(可直接斩杀物理免疫的软泥怪Ooze！)，且挥击挖掘饥饿度消耗降低25%！", 0x7CE3F7);
        reg("adamant_edge", "艾德曼神锋", "Adamant Edge", "【MITE艾德曼特效】免疫岩浆与酸液，无视敌人30%护甲，耐久消耗降低35%", 0xB83248);
        reg("nickel_slimeproof", "镍金抗蚀", "Nickel Slime-Proof", "【ITF镍部件装配特效】只要装配任意1个镍部件，整把工具100%免疫史莱姆/软泥怪/凝胶怪胃蛋白酶与酸液侵蚀，且对史莱姆系增伤40%！", 0xB8C4B8);
        reg("tungsten_heavy", "重钨炽击", "Tungsten Impact", "ITF钨金：免疫岩浆焚毁，攻击附带强力击退与火焰灼烧", 0x6A7585);
        reg("uru_thunder", "神铸雷鸣", "Uru Mjolnir", "ITF乌鲁：破魔属性+暴击引动雷霆轰击，主头额外+1强化槽", 0x9B88C4);
        reg("vibranium_kinetic", "振金共振", "Vibranium Resonance", "ITE振金：免疫一切腐蚀，每第4次命中爆发范围动能冲击波，主头+2强化槽", 0x9B59FF);
        reg("sacred_purge", "破邪圣光", "Sacred Exorcism", "ITF神圣远古金属：自带银属性破亡灵，击杀亡灵生物恢复2点生命值", 0xF2DC8C);
        reg("resonant_echo", "谐振回响", "Resonant Echo", "ITF伪振金：命中偶发声波震荡追加额外伤害", 0x8A63D2);
        reg("warm_grip", "御寒握柄", "Warm Grip", "ITF狼皮手柄：在寒冷群系挖掘与战斗降低饥饿度损耗", 0xB5ACA0);
        reg("frostbite_edge", "凛霜冻伤", "Frostbite", "ITF寒冰：命中冻结敌人施加迟缓II，对烈焰人/岩浆怪造成双倍伤害", 0x9FD8FF);

        // --- 5 Custom MITE Special Smeltery Alloys Traits (自创特殊合金特效!) ---
        reg("eclipse_silver", "辉银净蚀", "Eclipse Purge", "【自创合金·辉银】完美融合银破亡灵/暗影(1.6倍神圣伤害)与镍100%免史莱姆酸蚀！命中时自动驱散自身失明与虚弱诅咒！", 0xD2ECFF);
        reg("astral_conduit", "奥术亲和", "Astral Conduit", "【自创合金·奥利哈刚】装配任意1个部件即直接+2强化槽、赋予破魔属性(杀软泥怪)、挖掘饥饿消耗降低35%，经验+30%！", 0x62F4E8);
        reg("hellfire_leech", "熔火淬炼", "Hellfire Leech", "【自创合金·熔岩钢】自带矿石自动熔炼出锭 + 近战点燃吸血(吸取造成伤害20%恢复生命)！", 0xFF4538);
        reg("dimensional_rend", "引力破甲", "Dimensional Rend", "【自创合金·钴钢】挖矿掉落物跨空间直接吸入玩家背包(绝不掉岩浆) + 封锁瞬移 + 近战25%无视护甲真伤！", 0x6E8BFF);
        reg("singularity_core", "泰坦重击", "Singularity Overload", "【自创终局合金·泰坦金】免疫酸蚀/岩浆 + 50%不掉耐久 + 银/魔双破界，每4击引爆【重击冲击】范围真伤并回血回饱食！", 0xFF66E5);
        // --- 6 Twilight Forest (暮色森林) Native Assembly Traits ---
        reg("twilight_vitalroot", "暮色生机", "Vital Root", "【铁木】暮色森林生命共鸣：加快工具自然回耐久，采掘额外提升掉落与击退", 0x83764B);
        reg("twilight_synergy", "锋叶灵韵", "Synergy", "【钢叶】快捷栏携带钢叶时无消耗自动滋养修复耐久，对无甲与森林怪物增伤25%", 0x5E9648);
        reg("twilight_stalwart", "幻影破甲", "Stalwart", "【骑士金属】剑类对无甲目标+3.0伤害，斧/镐/锤对穿甲目标造成+3.0破甲重创", 0xA3B391);
        reg("twilight_twilit_flame", "炽血熔炎", "Twilit Flame", "【炽铁】九头蛇炽血：挖矿原生自动熔炼(享时运)，近战点燃敌人15秒并增伤35%", 0xFF8C1A);
        reg("twilight_precipitate", "蛇影疾风", "Precipitate", "【娜迦鳞片】生命越低挥击与拉弓越迅捷，命中获得短暂疾风移速爆发", 0x3E742B);
        reg("twilight_chill_aura", "极寒霜拥", "Chill Aura", "【雪怪毛皮】命中冻结目标施加迟缓II，手持时自动扑灭自身火焰", 0x7BA4E0);
    }

    private static void reg(String id, String cn, String en, String desc, int col) {
        DEFS.put(id, new TraitDef(id, cn, en, desc, col));
    }

    public static TraitDef get(String id) {
        return DEFS.get(id);
    }

    public static Map<String, TraitDef> all() {
        return DEFS;
    }

    public static boolean hasSilverPower(ItemStack stack) {
        if (stack == null || ToolBuilder.isBroken(stack)) return false;
        List<String> tr = ToolBuilder.getTraits(stack);
        return tr.contains("holy_silver") || tr.contains("eclipse_silver")
                || tr.contains("sacred_purge") || tr.contains("singularity_core");
    }

    public static boolean hasMagicPower(ItemStack stack) {
        if (stack == null || ToolBuilder.isBroken(stack)) return false;
        List<String> tr = ToolBuilder.getTraits(stack);
        return tr.contains("mithril_arcane") || tr.contains("astral_conduit")
                || tr.contains("uru_thunder") || tr.contains("dimensional_rend")
                || tr.contains("singularity_core");
    }

    public static boolean isSlimeAndAcidImmune(ItemStack stack) {
        if (stack == null) return false;
        List<String> tr = ToolBuilder.getTraits(stack);
        return tr.contains("nickel_slimeproof") || tr.contains("eclipse_silver")
                || tr.contains("adamant_edge") || tr.contains("vibranium_kinetic")
                || tr.contains("singularity_core");
    }

    public static boolean isLavaAndFireImmune(ItemStack stack) {
        if (stack == null) return false;
        List<String> tr = ToolBuilder.getTraits(stack);
        return tr.contains("adamant_edge") || tr.contains("tungsten_heavy")
                || tr.contains("uru_thunder") || tr.contains("vibranium_kinetic")
                || tr.contains("hellfire_leech") || tr.contains("singularity_core");
    }

    /** Dynamic durability damage reduction across Reinforced & Material Traits. */
    public static int modifyDurabilityUse(ItemStack stack, World world, int amount) {
        if (amount <= 0 || stack == null) return 0;
        int reinf = ToolBuilder.getModifierLevel(stack, "reinforced");
        if (reinf >= 5) return 0; // Unbreakable!
        if (reinf > 0 && world != null && world.rand.nextFloat() < reinf * 0.20f) return 0;

        List<String> tr = ToolBuilder.getTraits(stack);
        if (world != null) {
            if (tr.contains("singularity_core") && world.rand.nextFloat() < 0.50f) return 0;
            if (tr.contains("duritos") && world.rand.nextFloat() < 0.35f) return 0;
            if (tr.contains("adamant_edge") && world.rand.nextFloat() < 0.35f) return 0;
            if (tr.contains("dense")) {
                float missing = (float) stack.getItemDamage() / (float) Math.max(1, ToolBuilder.getMaxDurability(stack));
                if (world.rand.nextFloat() < missing * 0.65f) return 0;
            }
        }
        return amount;
    }

    /** Extra melee damage & on-hit assembly trait effects! */
    public static void onToolHitEntity(ItemStack stack, EntityPlayer attacker, Entity target, float baseDamage) {
        if (stack == null || ToolBuilder.isBroken(stack) || attacker == null || attacker.worldObj.isRemote) return;
        if (!(target instanceof EntityLivingBase)) return;
        EntityLivingBase victim = (EntityLivingBase) target;
        List<String> tr = ToolBuilder.getTraits(stack);
        World world = attacker.worldObj;

        float bonusTrueOrExtra = 0.0f;

        // High-Difficulty Special Twilight Forest Linkage: +15% Boss Barrier Piercing Damage vs all 8+1 Twilight Bosses!
        if (TwilightHardcoreLinkage.isHardcoreTwilightLoaded() && TwilightHardcoreLinkage.isTwilightBossEntity(victim)) {
            if (tr.contains("eclipse_silver") || tr.contains("astral_conduit") || tr.contains("hellfire_leech")
                    || tr.contains("dimensional_rend") || tr.contains("singularity_core") || tr.contains("twilight_twilit_flame")) {
                bonusTrueOrExtra += Math.max(2.0f, baseDamage * 0.15f);
            }
        }

        // Nickel anti-slime bonus (+40% vs EntitySlime / Ooze / GelatinousCube)
        String clsName = victim.getClass().getSimpleName();
        if (tr.contains("nickel_slimeproof") && (victim instanceof EntitySlime || clsName.contains("Cubic") || clsName.contains("Ooze") || clsName.contains("Blob") || clsName.contains("Gelatinous"))) {
            bonusTrueOrExtra += Math.max(3.0f, baseDamage * 0.40f);
        }

        // Eclipse Silver (辉银): cleanses Blindness & Weakness + extra holy damage on undead
        if (tr.contains("eclipse_silver")) {
            attacker.removePotionEffect(Potion.blindness.id);
            attacker.removePotionEffect(Potion.weakness.id);
            if (victim.isEntityUndead()) {
                bonusTrueOrExtra += Math.max(3.5f, baseDamage * 0.35f);
                victim.addPotionEffect(new PotionEffect(Potion.weakness.id, 100, 1));
            }
        } else if (tr.contains("holy_silver") && victim.isEntityUndead()) {
            victim.addPotionEffect(new PotionEffect(Potion.weakness.id, 80, 0));
        }

        // Cold-blooded (+50% on full-HP targets)
        if (tr.contains("coldblooded") && victim.getHealth() >= victim.getMaxHealth() - 0.5f) {
            bonusTrueOrExtra += baseDamage * 0.45f;
        }
        // Superheat (+35% on burning targets)
        if (tr.contains("superheat") && victim.isBurning()) {
            bonusTrueOrExtra += baseDamage * 0.35f;
        }
        // Hellish (+3 vs non-Nether mobs)
        if (tr.contains("hellish") && victim.isHarmedByFire()) {
            bonusTrueOrExtra += 3.0f;
        }
        // Frostbite (+100% vs fire/nether mobs + Slowness II)
        if (tr.contains("frostbite_edge")) {
            victim.addPotionEffect(new PotionEffect(Potion.moveSlowdown.id, 70, 1));
            if (!victim.isHarmedByFire()) bonusTrueOrExtra += Math.max(4.0f, baseDamage * 0.6f);
        }
        // Prickly / Sharp / Adamant / Celestial Armor-Piercing
        if (tr.contains("prickly")) {
            bonusTrueOrExtra += 1.5f;
        }
        if (tr.contains("sharp")) {
            victim.addPotionEffect(new PotionEffect(Potion.poison.id, 60, 0));
        }
        if (tr.contains("dimensional_rend")) {
            bonusTrueOrExtra += Math.max(2.5f, baseDamage * 0.25f);
                        victim.addPotionEffect(new PotionEffect(Potion.moveSlowdown.id, 40, 0));
        }

        // Flammable / Autosmelt / Fiery / Hellfire Leech
        int fieryLvl = ToolBuilder.getModifierLevel(stack, "fiery");
        if (fieryLvl > 0 || tr.contains("flammable") || tr.contains("autosmelt") || tr.contains("hellfire_leech") || tr.contains("tungsten_heavy")) {
            victim.setFire(3 + fieryLvl * 3);
        }

        // Hellfire Leech (熔岩钢) & Necrotic Bone modifier life steal!
        int necLvl = ToolBuilder.getModifierLevel(stack, "necrotic");
        float heal = 0.0f;
        if (tr.contains("hellfire_leech")) heal += Math.max(1.0f, baseDamage * 0.20f);
        if (necLvl > 0) heal += necLvl * 1.0f;
        if (heal > 0.0f) {
            attacker.heal(heal);
        }

        // Webbed / Blue Slimey slow
        if (tr.contains("slimey_blue") || ToolBuilder.getModifierLevel(stack, "webbed") > 0) {
            victim.addPotionEffect(new PotionEffect(Potion.moveSlowdown.id, 60, 1));
        }

        // Singularity Core (泰坦金) & Vibranium Kinetic: Every 4th hit unleashes AOE shockwave!
        if (tr.contains("singularity_core") || tr.contains("vibranium_kinetic")) {
            NBTTagCompound d = ToolBuilder.getData(stack);
            if (d != null) {
                int combo = d.getInteger("StarCombo") + 1;
                if (combo >= 4) {
                    d.setInteger("StarCombo", 0);
                    float aoeDmg = tr.contains("singularity_core") ? 8.0f : 5.0f;
                    List<?> near = world.getEntitiesWithinAABB(EntityLivingBase.class, victim.boundingBox.expand(3.5, 2.0, 3.5));
                    for (Object o : near) {
                        EntityLivingBase elb = (EntityLivingBase) o;
                        if (elb != attacker && elb.isEntityAlive()) {
                            elb.attackEntityFrom(new Damage(DamageSource.magic, aoeDmg));
                        }
                    }
                    if (tr.contains("singularity_core")) {
                        attacker.heal(2.0f);
                        attacker.getFoodStats().addNutrition(1);
                    }
                } else {
                    d.setInteger("StarCombo", combo);
                }
            }
        }

                // Twilight Forest combat traits (Knightmetal Stalwart, Fiery Twilit Flame, Steeleaf Synergy, Naga Precipitate, Yeti Chill)
        if (tr.contains("twilight_stalwart")) {
            boolean hasArmor = victim.isWearingArmor();
            boolean isSword = stack.getItem() instanceof slimeknights.tconstruct.mite.common.ItemTinkerTool
                    && (((slimeknights.tconstruct.mite.common.ItemTinkerTool) stack.getItem()).category == slimeknights.tconstruct.mite.common.ToolCategory.BROADSWORD
                    || ((slimeknights.tconstruct.mite.common.ItemTinkerTool) stack.getItem()).category == slimeknights.tconstruct.mite.common.ToolCategory.LONGSWORD
                    || ((slimeknights.tconstruct.mite.common.ItemTinkerTool) stack.getItem()).category == slimeknights.tconstruct.mite.common.ToolCategory.RAPIER
                    || ((slimeknights.tconstruct.mite.common.ItemTinkerTool) stack.getItem()).category == slimeknights.tconstruct.mite.common.ToolCategory.CLEAVER);
            if ((isSword && !hasArmor) || (!isSword && hasArmor)) {
                bonusTrueOrExtra += 3.0f;
            }
        }
        if (tr.contains("twilight_twilit_flame")) {
            victim.setFire(15);
            if (victim.isHarmedByFire()) {
                bonusTrueOrExtra += Math.max(2.0f, baseDamage * 0.30f);
            }
        }
        if (tr.contains("twilight_synergy") && !victim.isWearingArmor()) {
            bonusTrueOrExtra += Math.max(1.5f, baseDamage * 0.25f);
        }
        if (tr.contains("twilight_precipitate")) {
            attacker.addPotionEffect(new PotionEffect(Potion.moveSpeed.id, 60, 0));
        }
        if (tr.contains("twilight_chill_aura")) {
            victim.addPotionEffect(new PotionEffect(Potion.moveSlowdown.id, 100, 1));
        }

        // Uru Thunder / Shocking critical lightning strike
        if ((tr.contains("uru_thunder") || tr.contains("shocking")) && world.rand.nextFloat() < 0.28f) {
            bonusTrueOrExtra += 4.5f;
        }

        // Smite & Bane of Arthropods modifiers
        int smite = ToolBuilder.getModifierLevel(stack, "smite");
        if (smite > 0 && victim.isEntityUndead()) bonusTrueOrExtra += smite * 2.5f;

        if (bonusTrueOrExtra > 0.0f && victim.isEntityAlive()) {
            DamageSource extraSrc = DamageSource.magic;
            if (hasSilverPower(stack)) extraSrc = DamageSource.causePlayerDamage(attacker).setSilverAspect().setMagicAspect();
            victim.attackEntityFrom(new Damage(extraSrc, bonusTrueOrExtra));
        }

        // Sacred Purge undead kill heal
        if (tr.contains("sacred_purge") && victim.isEntityUndead() && victim.getHealth() <= 0.0f) {
            attacker.heal(2.0f);
        }

        // Magnetic loot pull
        if (tr.contains("magnetic1") || tr.contains("magnetic2")) {
            double r = tr.contains("magnetic2") ? 5.5 : 3.5;
            List<?> drops = world.getEntitiesWithinAABB(EntityItem.class, attacker.boundingBox.expand(r, r, r));
            for (Object o : drops) {
                EntityItem ei = (EntityItem) o;
                ei.motionX += (attacker.posX - ei.posX) * 0.2;
                ei.motionY += (attacker.posY + 0.5 - ei.posY) * 0.2;
                ei.motionZ += (attacker.posZ - ei.posZ) * 0.2;
            }
        }
    }
}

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

import net.minecraft.GuiButton;
import net.minecraft.GuiScreen;
import slimeknights.tconstruct.mite.lib.TinkerMaterial;
import slimeknights.tconstruct.mite.lib.TinkerMaterials;
import slimeknights.tconstruct.mite.lib.TwilightHardcoreLinkage;
import slimeknights.tconstruct.mite.lib.ToolModifiers;

import java.util.List;

public class GuiTinkerBook extends GuiScreen {
    private int tab = 0;
    private int page = 0;

    @Override
    @SuppressWarnings("unchecked")
    public void initGui() {
        int bx = (this.width - 256) / 2;
        int by = (this.height - 182) / 2;
        this.buttonList.clear();
        String[] tabs = new String[]{"装配机制", "MITE银/镍", "5大原创合金", "全44种材料", "18种强化", "MIT版权"};
        for (int i = 0; i < tabs.length; i++) {
            this.buttonList.add(new GuiButton(10 + i, bx + 4 + i * 41, by - 16, 40, 15, tabs[i]));
        }
        this.buttonList.add(new GuiButton(1, bx + 12, by + 158, 48, 16, "< 上页"));
        this.buttonList.add(new GuiButton(2, bx + 196, by + 158, 48, 16, "下页 >"));
    }

    @Override
    protected void actionPerformed(GuiButton btn) {
        if (btn.id >= 10 && btn.id < 16) {
            this.tab = btn.id - 10;
            this.page = 0;
        } else if (btn.id == 1 && this.page > 0) {
            this.page--;
        } else if (btn.id == 2) {
            this.page++;
        }
    }

    @Override
    public boolean doesGuiPauseGame() {
        return false;
    }

    @Override
    public void drawScreen(int mx, int my, float partial) {
        this.drawDefaultBackground();
        int bx = (this.width - 256) / 2;
        int by = (this.height - 182) / 2;

        drawRect(bx, by, bx + 256, by + 182, 0xF2261E18);
        drawRect(bx + 4, by + 4, bx + 252, by + 178, 0xFFF5E9D0);

        if (this.tab == 0) {
            this.fontRenderer.drawString("《材料与你》- 匠魂2 (2.13.0.183) 模块化装配总览", bx + 14, by + 12, 0x5D3A1A);
            String[] lines = new String[]{
                    "1. 【模具加工台】: 放入空白模具，切换雕刻26种工具模具或护甲模具。",
                    "2. 【部件制造台】: 用木模具直接加工木/石/燧石/骨/仙人掌/冰块/狼皮部件。",
                    "3. 【多液体合金冶炼炉】: 水泥烧成焦黑砖合成控制器；金属矿石享 2倍 双倍产率！",
                    "   🔥 秘银级及以上合金需用【熔岩桶+烈焰棒/烈焰粉】合成2000°C【炽焱熔岩桶】催化！",
                    "4. 【工具装配台 / 工具锻造台】: 组装全部 21 种模块化工具与武器：",
                    "   • 采掘: 镐、铲、手斧、鹤嘴锄、短镰、3x3大锤、3x3开掘铲、整树伐木斧、3x3镰刀",
                    "   • 武器: 棍棒(棒身+手柄+绑定结,+0.75触及/破骨格挡)、阔剑、长剑、西洋剑、煎锅、劈刀、战斧",
                    "   • 远程: 四刃手里剑(继承全部部件特性!)、短弓、重箭长弓、上膛十字弩",
                    "5. 原版附魔100%禁用！所有强化均通过工具装配台/锻造台槽位自由改装，永不爆碎！"
            };
            for (int i = 0; i < lines.length; i++) {
                this.fontRenderer.drawString(lines[i], bx + 14, by + 30 + i * 13, 0x2B1E12);
            }
        } else if (this.tab == 1) {
            this.fontRenderer.drawString("MITE / ITE / ITF 深度部件装配效果 (任意1个部件即生效!)", bx + 14, by + 12, 0x7B1FA2);
            String[] lines = new String[]{
                    "★ 【银 (Silver) 部件装配 — 亡灵与暗影克星】:",
                    "  无论作为剑刃、镐头、手柄、护手还是绑定结，只要整把工具含任意1个银部件，",
                    "  攻击即原生附加 MITE 银质伤害属性 (setSilverAspect)，直接击穿【尸妖 Wight】",
                    "  与【暗影 Shadow】物理免疫，并对全体亡灵造成 1.4倍 克制重创与虚弱！",
                    "★ 【镍 (Nickel - ITF) 部件装配 — 100%史莱姆免受侵蚀】:",
                    "  只要装配任意1个镍部件（哪怕仅是镍手柄或镍绑定结），整把工具/武器/护甲",
                    "  将 100% 完全免疫 MITE 史莱姆、凝胶怪、软泥怪、黑布丁的胃蛋白酶与强酸腐蚀！",
                    "★ 【秘银 (Mithril) 部件装配 — 破魔斩软泥怪 & 降饥饿】:",
                    "  原生附加 MITE 魔法属性 (setMagicAspect)，物理攻击直接击杀软泥怪，并降25%饥饿！",
                    "★ 另有振金(ITE)、钨/乌鲁/神圣远古金属/狼皮/冰块(ITF)全材料专属装配词条！"
            };
            for (int i = 0; i < lines.length; i++) {
                this.fontRenderer.drawString(lines[i], bx + 14, by + 28 + i * 13, 0x222222);
            }
        } else if (this.tab == 2) {
            this.fontRenderer.drawString("5大特殊合金 (辉银1000°C普通熔岩；秘银及以上需2000°C炽焱熔岩!)", bx + 14, by + 12, 0xB71C1C);
            String[] lines = new String[]{
                    "1. 【辉银】(银2 + 铜1 + 镍/铁1 -> 4锭) [辉银净蚀]:",
                    "   完美融合银与镍！1.6倍破除亡灵/暗影/尸妖免疫 + 100%免史莱姆酸蚀 + 净化失明虚弱。",
                    "2. 【奥利哈刚】(秘银1 + 金2 + 远古金属1 -> 3锭) [奥术亲和]:",
                    "   任意单部件即额外赋予 +2 免费强化槽！附带魔法破软泥怪、-35%饥饿消耗、+30%经验。",
                    "3. 【熔岩钢】(铁2 + 阿迪特1 + 黑曜石1 -> 3锭) [熔火淬炼]:",
                    "   采掘矿石原生自动熔炼出锭(兼容时运增产！) + 近战点燃并汲取 20% 伤害恢复生命。",
                    "4. 【钴钢】(艾德曼1 + 钴1 + 秘银1 -> 2锭) [引力破甲]:",
                    "   挖矿掉落物跨空间直达脚下零延迟入包(防岩浆烧毁！) + 禁锢末影瞬移 + 25%穿甲真伤。",
                    "5. 【泰坦金】(屠龙前毕业: 玛玉灵1 + 艾德曼1 + 远古金属1 -> 2锭) [泰坦重击]:",
                    TwilightHardcoreLinkage.isHardcoreTwilightLoaded()
                            ? "   [高难暮色联动已激活] 15级满面板(胸甲5.00/阔剑15/耐久8192) + 暮色首领+15%破障增伤！"
                            : "   13级毕业面板(胸甲4.33/阔剑13/6级采掘)、免酸免岩浆、银魔双破，每4击爆发重击真伤！"
            };
            for (int i = 0; i < lines.length; i++) {
                this.fontRenderer.drawString(lines[i], bx + 14, by + 28 + i * 13, 0x221815);
            }
        } else if (this.tab == 3) {
            List<TinkerMaterial> mats = TinkerMaterials.all();
            int perPage = 8;
            int maxP = Math.max(0, (mats.size() - 2) / perPage);
            if (this.page > maxP) this.page = maxP;
            this.fontRenderer.drawString("全材料属性图鉴 (第 " + (this.page + 1) + "/" + (maxP + 1) + " 页)", bx + 14, by + 12, 0x3E2723);
            int start = this.page * perPage;
            for (int i = 0; i < perPage && start + i < mats.size() - 1; i++) {
                TinkerMaterial m = mats.get(start + i);
                String row = "[" + m.cnName + "] 等级:" + m.miteHarvestLevel + " 耐久:" + m.headDurability
                        + " 效率:" + m.miningSpeed + " 攻:" + m.attackDamage + " 手柄:x" + m.handleModifier;
                this.fontRenderer.drawString(row, bx + 14, by + 30 + i * 15, 0x1E1E1E);
            }
        } else if (this.tab == 4) {
            List<ToolModifiers.ModDef> mods = ToolModifiers.all();
            int perPage = 8;
            int maxP = Math.max(0, (mods.size() - 1) / perPage);
            if (this.page > maxP) this.page = maxP;
            this.fontRenderer.drawString("匠魂2 强化改装大全 (第 " + (this.page + 1) + "/" + (maxP + 1) + " 页)", bx + 14, by + 12, 0x0D47A1);
            int start = this.page * perPage;
            for (int i = 0; i < perPage && start + i < mods.size(); i++) {
                ToolModifiers.ModDef md = mods.get(start + i);
                this.fontRenderer.drawString("• " + md.cnName + " (满级" + md.maxLevel + "): " + md.cnDesc,
                        bx + 14, by + 30 + i * 15, 0x1E1E1E);
            }
        } else {
            this.fontRenderer.drawString("开源许可证与版权声明 (MIT License)", bx + 14, by + 12, 0x3E2723);
            String[] lines = new String[]{
                    "Original Mod: Tinkers' Construct 1.12.2-2.13.0.183 & Mantle 1.3.3.55",
                    "Copyright (c) SlimeKnights:",
                    "  boni, KnightMiner, mDiyo, fuj1n, ProgWML6, Sunstrike, Pillbox, Alexbegt",
                    "License: MIT License (https://opensource.org/licenses/MIT)",
                    "",
                    "本模组为匠魂2 (TConstruct) 独立本体 MITE 1.6.4 FishModLoader 3.4 完整移植版，",
                    "与匠魂护甲附属 (Construct's Armory, LGPL-3.0) 严格分包独立安装运行。",
                    "本模组开源仓库: github.com/y58293108-dot/TConstruct-MITE-Reborn",
                    "配套匠魂护甲库: github.com/y58293108-dot/ConstructsArmory-MITE-Reborn"
            };
            for (int i = 0; i < lines.length; i++) {
                this.fontRenderer.drawString(lines[i], bx + 14, by + 32 + i * 14, 0x222222);
            }
        }
        super.drawScreen(mx, my, partial);
    }
}

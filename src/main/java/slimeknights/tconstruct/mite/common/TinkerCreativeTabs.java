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

import net.minecraft.CreativeTabs;

public final class TinkerCreativeTabs {
    private static CreativeTabs tabBlocksAndSmeltery;
    private static CreativeTabs tabToolsAndParts;
    private static boolean initialized = false;

    private TinkerCreativeTabs() {}

    private static synchronized void ensureInit() {
        if (initialized) return;
        initialized = true;
        try {
            Class.forName("huix.glacier.api.extension.creativetab.GlacierCreativeTabs");
            tabBlocksAndSmeltery = GlacierTabImpl.createGeneralTab();
            tabToolsAndParts = GlacierTabImpl.createToolsTab();
        } catch (Throwable ignored) {
            tabBlocksAndSmeltery = CreativeTabs.tabBlock;
            tabToolsAndParts = CreativeTabs.tabTools;
        }
    }

    public static CreativeTabs generalTab() {
        ensureInit();
        return tabBlocksAndSmeltery != null ? tabBlocksAndSmeltery : CreativeTabs.tabBlock;
    }

    public static CreativeTabs toolsTab() {
        ensureInit();
        return tabToolsAndParts != null ? tabToolsAndParts : CreativeTabs.tabTools;
    }

    private static final class GlacierTabImpl extends huix.glacier.api.extension.creativetab.GlacierCreativeTabs {
        private final boolean isToolTab;

        private GlacierTabImpl(String key, boolean isToolTab) {
            super(key);
            this.isToolTab = isToolTab;
        }

        static CreativeTabs createGeneralTab() {
            return new GlacierTabImpl("tconstruct_general", false);
        }

        static CreativeTabs createToolsTab() {
            return new GlacierTabImpl("tconstruct_tools", true);
        }

        @Override
        public String getTranslatedTabLabel() {
            return this.isToolTab ? "匠魂：工具与部件" : "匠魂：方块与冶炼";
        }

        @Override
        public net.minecraft.Item getTabIconItem() {
            if (this.isToolTab) {
                ItemTinkerTool pick = TinkerContent.TOOLS.get(ToolCategory.PICKAXE);
                if (pick != null) return pick;
            } else if (TinkerContent.smelteryController != null) {
                net.minecraft.Item ib = net.minecraft.Item.itemsList[TinkerContent.smelteryController.blockID];
                if (ib != null) return ib;
            }
            return net.minecraft.Item.ingotIron;
        }

        @Override
        public int getTabIconItemIndex() {
            return getTabIconItem().itemID;
        }
    }
}

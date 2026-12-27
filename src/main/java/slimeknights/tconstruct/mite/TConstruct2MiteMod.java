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
package slimeknights.tconstruct.mite;

import net.fabricmc.api.ModInitializer;
import net.xiaoyu233.fml.ModResourceManager;
import net.xiaoyu233.fml.reload.event.MITEEvents;
import slimeknights.tconstruct.mite.common.TinkerContent;

public final class TConstruct2MiteMod implements ModInitializer {
    @Override
    public void onInitialize() {
        ModResourceManager.addResourcePackDomain("tconstruct");
        MITEEvents.MITE_EVENT_BUS.register(new TinkerContent());
        System.out.println("[Tinkers' Construct 2 MITE] Initialized TConstruct 2.13.0.183 standalone FML 3.4 port (Copyright SlimeKnights, MIT License) with MITE Silver/Nickel/Mithril assembly effects, ITE/ITF support & 5 Custom Smeltery Alloys.");
    }
}

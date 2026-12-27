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
package port.tconstruct.game;

import net.minecraft.Item;

/**
 * Legacy bytecode-verifier compatibility bridge for `port.twilight.testing.DimensionTest`
 * (invoked at startup by `BlockRegistrationDiagnostic` during `Block.validate()`).
 * Never instantiates any Item ID.
 */
public class PortItem extends Item {
    public final String displayName;

    public PortItem(int id, String tex, String displayName) {
        super(id, tex, 1);
        this.displayName = displayName;
    }
}

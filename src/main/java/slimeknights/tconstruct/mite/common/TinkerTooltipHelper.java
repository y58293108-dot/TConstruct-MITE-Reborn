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

import java.util.List;

public final class TinkerTooltipHelper {
    private TinkerTooltipHelper() {}

    public static boolean isShiftDownSafe() {
        try {
            return org.lwjgl.input.Keyboard.isKeyDown(42) || org.lwjgl.input.Keyboard.isKeyDown(54);
        } catch (Throwable ignored) {
            return false;
        }
    }

    /**
     * Wraps Chinese/mixed text into compact lines of at most maxChars visible characters
     * so tooltips NEVER clip off the left edge of the Minecraft screen!
     */
    @SuppressWarnings({"unchecked", "rawtypes"})
    public static void addWrapped(List info, String colorPrefix, String contPrefix, String text, int maxChars) {
        if (text == null || text.isEmpty()) return;
        int len = text.length();
        if (len <= maxChars) {
            info.add(colorPrefix + text);
            return;
        }
        int pos = 0;
        boolean first = true;
        while (pos < len) {
            int end = Math.min(len, pos + (first ? maxChars : maxChars + 2));
            info.add((first ? colorPrefix : contPrefix) + text.substring(pos, end));
            pos = end;
            first = false;
        }
    }
}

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
package slimeknights.tconstruct.mite.api;

import net.minecraft.Item;
import net.minecraft.ItemStack;
import slimeknights.tconstruct.mite.lib.TinkerMaterial;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class TinkerAddonApi {
    public interface ISmelteryCastHandler {
        CastResult tryTableCast(String fluid, int availableMb, ItemStack tableMold);
        MeltResult tryMelt(ItemStack stack);
    }

    public interface IPartBuilderHandler {
        ItemStack tryBuildPart(ItemStack patternStack, ItemStack mat1, ItemStack mat2, int[] consumeOut);

        default ItemStack tryBuildPartWithRefunds(ItemStack patternStack, ItemStack mat1, ItemStack mat2, int[] consumeOut, List<ItemStack> refundOut) {
            return tryBuildPart(patternStack, mat1, mat2, consumeOut);
        }
    }

    public interface IDynamicMaterialListener {
        void onDynamicMaterialRegistered(TinkerMaterial mat);
    }

    public static final class CastResult {
        public final String fluid;
        public final int amountMb;
        public final ItemStack output;
        public final boolean consumeMold;
        public final int coolingTicks;

        public CastResult(String fluid, int amountMb, ItemStack output, boolean consumeMold, int coolingTicks) {
            this.fluid = fluid;
            this.amountMb = amountMb;
            this.output = output;
            this.consumeMold = consumeMold;
            this.coolingTicks = coolingTicks;
        }
    }

    public static final class MeltResult {
        public final String fluid;
        public final int amountMb;

        public MeltResult(String fluid, int amountMb) {
            this.fluid = fluid;
            this.amountMb = amountMb;
        }
    }

    private static final List<ISmelteryCastHandler> CAST_HANDLERS = new ArrayList<>();
    private static final List<IPartBuilderHandler> PART_HANDLERS = new ArrayList<>();
    private static final List<Item> EXTRA_STENCILS = new ArrayList<>();
    private static final List<IDynamicMaterialListener> DYNAMIC_MAT_LISTENERS = new ArrayList<>();

    private TinkerAddonApi() {}

    public static void registerSmelteryHandler(ISmelteryCastHandler handler) {
        if (handler != null && !CAST_HANDLERS.contains(handler)) CAST_HANDLERS.add(handler);
    }

    public static void registerPartBuilderHandler(IPartBuilderHandler handler) {
        if (handler != null && !PART_HANDLERS.contains(handler)) PART_HANDLERS.add(handler);
    }

    public static void registerStencilOutput(Item stencilItem) {
        if (stencilItem != null && !EXTRA_STENCILS.contains(stencilItem)) EXTRA_STENCILS.add(stencilItem);
    }

    public static void registerDynamicMaterialListener(IDynamicMaterialListener listener) {
        if (listener != null && !DYNAMIC_MAT_LISTENERS.contains(listener)) {
            DYNAMIC_MAT_LISTENERS.add(listener);
        }
    }

    public static void notifyDynamicMaterial(TinkerMaterial mat) {
        for (IDynamicMaterialListener l : DYNAMIC_MAT_LISTENERS) {
            try {
                l.onDynamicMaterialRegistered(mat);
            } catch (Throwable ignored) {}
        }
    }

    public static List<ISmelteryCastHandler> getCastHandlers() {
        return Collections.unmodifiableList(CAST_HANDLERS);
    }

    public static List<IPartBuilderHandler> getPartHandlers() {
        return Collections.unmodifiableList(PART_HANDLERS);
    }

    public static List<Item> getExtraStencils() {
        return Collections.unmodifiableList(EXTRA_STENCILS);
    }
}

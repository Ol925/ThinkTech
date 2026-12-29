package com.OL925.ThinkTech.common.block;

import com.OL925.ThinkTech.common.init.ThTList;

public enum LiquidDistributorTier {
    STEEL_SIEVE(0, 1.0, 1, "steel_sieve", ThTList.steelSieveDistributor),
    STAINLESS_STEEL_TROUGH(1, 1.5, 2, "stainless_steel_trough", ThTList.stainlessSteelTroughDistributor),
    TITANIUM_SPRAY(2, 2.0, 4, "titanium_spray", ThTList.titaniumSprayDistributor),
    PRECISION_MICROPORE(3, 3.0, 8, "precision_micropore", ThTList.precisionMicroporeDistributor);

    private static final LiquidDistributorTier[] BY_META = new LiquidDistributorTier[16];

    static {
        for (LiquidDistributorTier tier : values()) BY_META[tier.meta] = tier;
    }

    public final int meta;
    public final double speedMultiplier;
    public final int parallelMultiplier;
    public final ThTList casing;
    final String texture;

    LiquidDistributorTier(int meta, double speed, int parallel, String design, ThTList casing) {
        this.meta = meta;
        this.speedMultiplier = speed;
        this.parallelMultiplier = parallel;
        this.texture = "thinktech:liquid_distributor_" + design;
        this.casing = casing;
    }

    public static LiquidDistributorTier fromMeta(int meta) {
        return meta >= 0 && meta < BY_META.length ? BY_META[meta] : null;
    }
}

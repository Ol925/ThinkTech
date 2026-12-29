package com.OL925.ThinkTech.common.block;

import com.OL925.ThinkTech.common.init.ThTList;

public enum HeatExchangerTier {
    BRONZE(0, 1.0, "bronze", ThTList.bronzeTubeBundle),
    CUPRONICKEL(1, 1.5, "cupronickel", ThTList.cupronickelTubeBundle),
    STAINLESS_STEEL(2, 2.0, "stainless_steel", ThTList.stainlessSteelTubeBundle),
    TITANIUM(3, 3.0, "titanium", ThTList.titaniumTubeBundle);

    private static final HeatExchangerTier[] BY_META = new HeatExchangerTier[16];

    static {
        for (HeatExchangerTier tier : values()) BY_META[tier.meta] = tier;
    }

    public final int meta;
    public final double speedMultiplier;
    public final ThTList casing;
    final String texture;

    HeatExchangerTier(int meta, double speedMultiplier, String material, ThTList casing) {
        this.meta = meta;
        this.speedMultiplier = speedMultiplier;
        this.texture = "thinktech:tube_bundle_" + material;
        this.casing = casing;
    }

    public static HeatExchangerTier fromMeta(int meta) {
        return meta >= 0 && meta < BY_META.length ? BY_META[meta] : null;
    }
}

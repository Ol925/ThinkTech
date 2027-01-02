package com.OL925.ThinkTech.common.block;

import java.util.Arrays;

import com.OL925.ThinkTech.common.init.ThTList;

public enum StageComponent {
    BASIC_DRIVE(0, Kind.DRIVE, 1, ThTList.linearDrive),
    IRONLESS_DRIVE(2, Kind.DRIVE, 2, ThTList.ironlessLinearDrive),
    LIQUID_COOLED_DRIVE(4, Kind.DRIVE, 3, ThTList.liquidCooledLinearDrive),
    GUIDE_RAIL(6, Kind.RAIL, 0, ThTList.precisionGuideRail),
    INTERFEROMETER(8, Kind.INTERFEROMETER, 1, ThTList.laserInterferometer),
    PRECISION_INTERFEROMETER(12, Kind.INTERFEROMETER, 2, ThTList.precisionLaserInterferometer);

    public enum Kind {
        DRIVE("drive"), RAIL("rail"), INTERFEROMETER("interferometer");

        final String key;

        Kind(String key) {
            this.key = key;
        }
    }

    // Items use the first metadata value of each range. The other values store orientation in the world.
    private static final StageComponent[] BY_META = new StageComponent[16];

    static {
        for (StageComponent part : values()) {
            Arrays.fill(BY_META, part.meta, part.meta + part.orientations(), part);
        }
    }

    public final int meta;
    public final Kind kind;
    public final int tier;
    public final ThTList casing;

    StageComponent(int meta, Kind kind, int tier, ThTList casing) {
        this.meta = meta;
        this.kind = kind;
        this.tier = tier;
        this.casing = casing;
    }

    int orientations() {
        return kind == Kind.INTERFEROMETER ? 4 : 2;
    }

    public static StageComponent fromMeta(int meta) {
        return meta >= 0 && meta < BY_META.length ? BY_META[meta] : null;
    }
}

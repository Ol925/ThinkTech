package com.OL925.ThinkTech.common.item;

import static com.OL925.ThinkTech.common.init.ThTList.*;

import com.OL925.ThinkTech.common.MTE.ExposureCycle;
import com.OL925.ThinkTech.common.init.ThTList;

/** Each reusable product layout has three separate, stackable mask items. */
public enum MaskLayout {
    TRANSISTOR("transistor", TRANSISTOR_LAYOUT, TRANSISTOR_MASK_D1, TRANSISTOR_MASK_D2, TRANSISTOR_MASK_D3,
        TRANSISTOR_WAFER_D1, TRANSISTOR_WAFER_D2, TRANSISTOR_WAFER_D3),
    DIODE("diode", DIODE_LAYOUT, DIODE_MASK_D1, DIODE_MASK_D2, DIODE_MASK_D3,
        DIODE_WAFER_D1, DIODE_WAFER_D2, DIODE_WAFER_D3),
    MIXED("mixed", MIXED_LAYOUT, MIXED_MASK_D1, MIXED_MASK_D2, MIXED_MASK_D3,
        MIXED_WAFER_D1, MIXED_WAFER_D2, MIXED_WAFER_D3);

    private final String key;
    public final ThTList data;
    public final ThTList d1, d2, d3;
    private final ThTList[] wafers;

    MaskLayout(String key, ThTList data, ThTList d1, ThTList d2, ThTList d3,
        ThTList wafer1, ThTList wafer2, ThTList wafer3) {
        this.key = key;
        this.data = data;
        this.d1 = d1;
        this.d2 = d2;
        this.d3 = d3;
        wafers = new ThTList[] { wafer1, wafer2, wafer3 };
    }

    public ThTList mask(int density) {
        return switch (density) {
            case 1 -> d1;
            case 2 -> d2;
            case 3 -> d3;
            default -> throw new IllegalArgumentException("Invalid mask density");
        };
    }

    public ThTList wafer(int density) {
        return wafers[density - 1];
    }

    // Each zone has 8x8, 12x12 or 16x16 cells. A 4:1 cell covers nine area units (2 per transistor, 1 per diode).
    private static int cells(int density) {
        int side = 4 * (density + 1);
        return ExposureCycle.ZONES * side * side;
    }

    public int transistors(int density) {
        return switch (this) {
            case TRANSISTOR -> cells(density) * 9 / 2;
            case DIODE -> 0;
            case MIXED -> cells(density) * 4;
        };
    }

    public int diodes(int density) {
        return switch (this) {
            case TRANSISTOR -> 0;
            case DIODE -> cells(density) * 9;
            case MIXED -> cells(density);
        };
    }

    public void registerItems() {
        data.set(new MachinePart(key + "Layout", "layout_" + key));
        for (int density = 1; density <= wafers.length; density++) {
            mask(density).set(new MachinePart(key + "MaskD" + density, "mask_" + key + "_d" + density));
            wafer(density).set(new MachinePart(key + "WaferD" + density, "wafer_" + key + "_d" + density));
        }
    }
}

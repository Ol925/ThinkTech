package com.OL925.ThinkTech.common.MTE;

import static gregtech.api.enums.TierEU.RECIPE_IV;

/** A single wafer's immutable schedule. The server and client use the same field boundaries. */
public final class ExposureCycle {
    public static final int GRID = 8;
    public static final int HANDLING = 20;
    public static final int RETICLE_SETUP = 80;
    public static final int ZONES = GRID * GRID;

    public final int code;
    public final int columns, rows, fields;
    public final int loadStart, start, stepTicks, flashTicks, end, duration;
    public final long peakEUt;

    public static ExposureCycle plan(int objective, int drive, int sensor, int lamp, long voltage, boolean sameMask) {
        int boost = 0;
        while (boost < lamp - 1 && voltage >= (RECIPE_IV << (2 * (boost + 1)))) boost++;
        return new ExposureCycle(objective | drive << 2 | sensor << 4 | boost << 6 | (sameMask ? 256 : 0));
    }

    // Snapshot the installed optics, drive, metrology, actual illumination boost and setup flag for chunk reloads.
    public ExposureCycle(int code) {
        this.code = code;
        int objective = code & 3;
        int drive = (code >> 2) & 3;
        int sensor = (code >> 4) & 3;
        int boost = (code >> 6) & 3;
        columns = objective >= 2 ? GRID / 2 : GRID;
        rows = objective >= 3 ? GRID / 2 : GRID;
        fields = columns * rows;
        loadStart = (code & 256) == 0 ? RETICLE_SETUP : 0;
        start = loadStart + HANDLING + (sensor == 2 ? 20 : 40);
        stepTicks = 10 - 2 * drive;
        // A wider field distributes fixed lamp power across more zones. Only the step count falls.
        flashTicks = (12 >> boost) * (ZONES / fields);
        peakEUt = RECIPE_IV << (2 * boost);
        end = start + fields * flashTicks + (fields - 1) * stepTicks;
        duration = end + HANDLING;
    }

    public boolean exposing(int tick) {
        return tick >= start && tick < end && (tick - start) % (flashTicks + stepTicks) < flashTicks;
    }

    public long powerAt(int tick) {
        return exposing(tick) ? peakEUt : RECIPE_IV;
    }
}

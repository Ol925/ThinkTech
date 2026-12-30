package com.OL925.ThinkTech.common.block;

import static com.OL925.ThinkTech.common.block.CoaterComponent.Kind.*;

import net.minecraft.util.StatCollector;

import com.OL925.ThinkTech.common.init.ThTList;

public enum CoaterComponent {
    // T1 retains its original block and metadata for existing machines.
    DIFFUSION(PUMP, 1, 100, ThTCasings0.VACUUM_PUMP, ThTList.diffusionPumpAssembly),
    RESISTIVE(SOURCE, 1, 4, ThTCasings0.EVAPORATION_SOURCE, ThTList.resistiveEvaporationSource),
    COPPER(COOLING, 1, 1, ThTCasings0.COOLING_ROLLER, ThTList.copperCoolingRoller),

    TURBOMOLECULAR(PUMP, 2, 90, 0, ThTList.turbomolecularPumpAssembly),
    INDUCTION(SOURCE, 2, 8, 1, ThTList.inductionEvaporationSource),
    SILVER(COOLING, 2, 1.25, 2, ThTList.silverCoolingRoller),

    CRYOGENIC(PUMP, 3, 80, 3, ThTList.cryogenicPumpAssembly),
    ELECTRON_BEAM(SOURCE, 3, 16, 4, ThTList.electronBeamEvaporationSource),
    DIAMOND(COOLING, 3, 1.6, 5, ThTList.diamondCoolingRoller),

    ION_GETTER(PUMP, 4, 70, 6, ThTList.ionGetterPumpAssembly),
    MULTI_BEAM(SOURCE, 4, 32, 7, ThTList.multiBeamEvaporationSource),
    MICROCHANNEL(COOLING, 4, 2, 8, ThTList.microchannelCoolingRoller);

    public enum Kind {
        PUMP("pump"), SOURCE("source"), COOLING("cooling");

        public final String channel;

        Kind(String channel) {
            this.channel = channel;
        }
    }

    private static final CoaterComponent[] BASE = new CoaterComponent[16];
    static final CoaterComponent[] UPGRADES = new CoaterComponent[9];

    static {
        for (CoaterComponent part : values()) {
            (part.tier == 1 ? BASE : UPGRADES)[part.meta] = part;
        }
    }

    public final Kind kind;
    public final int tier;
    // Pump: EU/t percentage. Source: parallel limit. Roller: speed multiplier.
    public final double rating;
    public final int meta;
    public final ThTList casing;

    CoaterComponent(Kind kind, int tier, double rating, int meta, ThTList casing) {
        this.kind = kind;
        this.tier = tier;
        this.rating = rating;
        this.meta = meta;
        this.casing = casing;
    }

    public static CoaterComponent fromMeta(boolean base, int meta) {
        CoaterComponent[] parts = base ? BASE : UPGRADES;
        return meta >= 0 && meta < parts.length ? parts[meta] : null;
    }

    public String description() {
        return StatCollector.translateToLocalFormatted("thinktech.coater." + kind.channel, tier,
            rating == (int) rating ? Integer.toString((int) rating) : Double.toString(rating));
    }
}

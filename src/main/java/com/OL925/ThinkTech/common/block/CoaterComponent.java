package com.OL925.ThinkTech.common.block;

import static com.OL925.ThinkTech.common.block.CoaterComponent.Kind.*;
import static com.OL925.ThinkTech.common.init.ThTBlockLoader.coaterCasings;
import static com.OL925.ThinkTech.common.init.ThTBlockLoader.thtCasings0;
import static com.gtnewhorizon.structurelib.structure.StructureUtility.ofBlocksTiered;
import static com.gtnewhorizon.structurelib.structure.StructureUtility.withChannel;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Function;

import net.minecraft.block.Block;
import net.minecraft.util.StatCollector;

import org.apache.commons.lang3.tuple.Pair;

import com.OL925.ThinkTech.common.init.ThTList;
import com.gtnewhorizon.structurelib.structure.IStructureElement;

public enum CoaterComponent {
    // T1 retains its original block and metadata for existing machines.
    DIFFUSION(PUMP, 1, 100, ThTCasings0.VACUUM_PUMP, ThTList.diffusionPumpAssembly),
    RESISTIVE(SOURCE, 1, 4, ThTCasings0.EVAPORATION_SOURCE, ThTList.resistiveEvaporationSource),
    COPPER(COOLING, 1, 1, ThTCasings0.COOLING_ROLLER, ThTList.copperCoolingRoller),

    TURBOMOLECULAR(PUMP, 2, 90, 0, ThTList.turbomolecularPumpAssembly),
    INDUCTION(SOURCE, 2, 8, 1, ThTList.inductionEvaporationSource),
    SILVER(COOLING, 2, 2, 2, ThTList.silverCoolingRoller),

    CRYOGENIC(PUMP, 3, 80, 3, ThTList.cryogenicPumpAssembly),
    ELECTRON_BEAM(SOURCE, 3, 16, 4, ThTList.electronBeamEvaporationSource),
    DIAMOND(COOLING, 3, 4, 5, ThTList.diamondCoolingRoller),

    ION_GETTER(PUMP, 4, 70, 6, ThTList.ionGetterPumpAssembly),
    MULTI_BEAM(SOURCE, 4, 32, 7, ThTList.multiBeamEvaporationSource),
    MICROCHANNEL(COOLING, 4, 8, 8, ThTList.microchannelCoolingRoller);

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

    public static <T> IStructureElement<T> component(Kind kind, BiConsumer<T, CoaterComponent> setter,
        Function<T, CoaterComponent> getter) {
        List<Pair<Block, Integer>> tiers = new ArrayList<>();
        for (CoaterComponent part : values()) {
            if (part.kind == kind) tiers.add(Pair.of(part.tier == 1 ? thtCasings0 : coaterCasings, part.meta));
        }
        return withChannel(kind.channel, ofBlocksTiered((block, meta) -> {
            if (block != thtCasings0 && block != coaterCasings) return null;
            CoaterComponent part = fromMeta(block == thtCasings0, meta);
            return part != null && part.kind == kind ? part : null;
        }, tiers, null, setter, getter));
    }

    public static double coolingSpeed(int tier) {
        return switch (tier) {
            case 2 -> SILVER.rating;
            case 3 -> DIAMOND.rating;
            case 4 -> MICROCHANNEL.rating;
            default -> COPPER.rating;
        };
    }

    public String description() {
        return StatCollector.translateToLocalFormatted("thinktech.coater." + kind.channel, tier,
            rating == (int) rating ? Integer.toString((int) rating) : Double.toString(rating));
    }
}

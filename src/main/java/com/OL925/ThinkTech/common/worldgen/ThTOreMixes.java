package com.OL925.ThinkTech.common.worldgen;

import static com.OL925.ThinkTech.common.Material.ThTMaterial.methaneClathrate;
import static galacticgreg.api.enums.DimensionDef.DimNames.OW;

import gregtech.common.OreMixBuilder;

public final class ThTOreMixes {

    private ThTOreMixes() {}

    public static OreMixBuilder methaneClathrateVein() {
        return new OreMixBuilder().name("ore.mix.methaneclathrate")
            .enableInDim(OW)
            .heightRange(10, 45)
            .weight(20)
            .density(5)
            .size(24)
            .primary(methaneClathrate)
            .secondary(methaneClathrate)
            .inBetween(methaneClathrate)
            .sporadic(methaneClathrate);
    }
}

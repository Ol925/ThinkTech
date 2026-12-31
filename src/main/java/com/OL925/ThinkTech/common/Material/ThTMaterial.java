package com.OL925.ThinkTech.common.Material;

import static bartworks.util.BWUtil.subscriptNumbers;

import org.apache.commons.lang3.tuple.Pair;

import bartworks.system.material.Werkstoff;
import gregtech.api.enums.Materials;
import gregtech.api.enums.OrePrefixes;
import gregtech.api.enums.TextureSet;

public class ThTMaterial implements Runnable {

    protected static final int OffsetID = 18100;

    public static final Werkstoff alkaneWaterMixture = new Werkstoff(
        new short[] { 178, 176, 176 },
        "AlkaneWaterMixture",
        subscriptNumbers("CH4·xH2O"),
        new Werkstoff.Stats(),
        Werkstoff.Types.MIXTURE,
        new Werkstoff.GenerationFeatures().disable()
            .addCells(),
        OffsetID,
        TextureSet.SET_FLUID);

    public static final Werkstoff trinitrotoluene = new Werkstoff(
        new short[] { 191, 104, 50 },
        "2,4,6-trinitrotoluene",
        subscriptNumbers("C7H5N3O6"),
        new Werkstoff.Stats().setMeltingPoint(354),
        Werkstoff.Types.MATERIAL,
        new Werkstoff.GenerationFeatures().disable()
            .onlyDust()
            .addMolten(),
        OffsetID + 1,
        TextureSet.SET_RUBY);

    public static final Werkstoff leadAzide = new Werkstoff(
        new short[] { 233, 238, 232 },
        "LeadAzide",
        subscriptNumbers("Pb(N3)2"),
        new Werkstoff.Stats().setMeltingPoint(350),
        Werkstoff.Types.MATERIAL,
        new Werkstoff.GenerationFeatures().disable()
            .onlyDust(),
        OffsetID + 2,
        TextureSet.SET_DULL);
    // 季戊四醇四硝酸酯(PETN)
    public static final Werkstoff PETN = new Werkstoff(
        new short[] { 221, 221, 221 },
        "PETN",
        subscriptNumbers("C5H8N4O12"),
        new Werkstoff.Stats().setMeltingPoint(139),
        Werkstoff.Types.MATERIAL,
        new Werkstoff.GenerationFeatures().disable()
            .onlyDust()
            .addMolten(),
        OffsetID + 3,
        TextureSet.SET_RUBY);
    // 环四亚甲基四硝胺(奥克托今)
    public static final Werkstoff HMX = new Werkstoff(
        new short[] { 226, 226, 228 },
        "HMX",
        subscriptNumbers("C4H8N8O8"),
        new Werkstoff.Stats().setMeltingPoint(275),
        Werkstoff.Types.MATERIAL,
        new Werkstoff.GenerationFeatures().disable()
            .onlyDust()
            .addMolten(),
        OffsetID + 4,
        TextureSet.SET_RUBY);
    // CL-20
    public static final Werkstoff HNIW = new Werkstoff(
        new short[] { 230, 230, 230 },
        "HNIW",
        subscriptNumbers("C6N12H6O12"),
        new Werkstoff.Stats().setMeltingPoint(275),
        Werkstoff.Types.MATERIAL,
        new Werkstoff.GenerationFeatures().disable()
            .onlyDust()
            .addMolten(),
        OffsetID + 5,
        TextureSet.SET_RUBY);
    //HMT(乌洛托品)
    public static final Werkstoff HMT = new Werkstoff(
        new short[] { 230, 230, 230 },
        "HMT",
        subscriptNumbers("C6H12N4"),
        new Werkstoff.Stats().setMeltingPoint(280),
        Werkstoff.Types.MATERIAL,
        new Werkstoff.GenerationFeatures().disable()
            .onlyDust()
            .addMolten(),
        OffsetID + 6,
        TextureSet.SET_RUBY);
    //乙二醛
    public static final Werkstoff ethanedial = new Werkstoff(
        new short[] { 182, 186, 44 },
        "Ethanedial",
        subscriptNumbers("C2H2O2"),
        new Werkstoff.Stats(),
        Werkstoff.Types.MIXTURE,
        new Werkstoff.GenerationFeatures().disable()
            .addCells(),
        OffsetID + 7,
        TextureSet.SET_FLUID);
    //苄胺
    public static final Werkstoff phenylmethanamine = new Werkstoff(
        new short[] { 178, 176, 176 },
        "Phenylmethanamine",
        subscriptNumbers("C6H5CH2NH2"),
        new Werkstoff.Stats(),
        Werkstoff.Types.MIXTURE,
        new Werkstoff.GenerationFeatures().disable()
            .addCells(),
        OffsetID + 8,
        TextureSet.SET_FLUID);
    //苯甲醛
    public static final Werkstoff benzaldehyd = new Werkstoff(
        new short[] { 178, 176, 176 },
        "Benzaldehyd",
        subscriptNumbers("C7H6O"),
        new Werkstoff.Stats(),
        Werkstoff.Types.MIXTURE,
        new Werkstoff.GenerationFeatures().disable()
            .addCells(),
        OffsetID + 9,
        TextureSet.SET_FLUID);
    //五氯化磷
    public static final Werkstoff pentachloride = new Werkstoff(
        new short[] { 190, 196, 70 },
        "Pentachloride",
        subscriptNumbers("PCl5"),
        new Werkstoff.Stats().setMeltingPoint(440),
        Werkstoff.Types.MATERIAL,
        new Werkstoff.GenerationFeatures().disable()
            .onlyDust()
            .addMolten(),
        OffsetID + 10,
        TextureSet.SET_RUBY);
    //叠氮化钠
    public static final Werkstoff sodiumAzide = new Werkstoff(
        new short[] { 221, 221, 221 },
        "SodiumAzide",
        subscriptNumbers("NaN3"),
        new Werkstoff.Stats().setMeltingPoint(548),
        Werkstoff.Types.MATERIAL,
        new Werkstoff.GenerationFeatures().disable()
            .onlyDust()
            .addMolten(),
        OffsetID + 11,
        TextureSet.SET_DULL);
    //预培养维生细菌液
    public static final Werkstoff PreculturedBacterialSolution = new Werkstoff(
        new short[] { 254, 243, 97 },
        "PreculturedBacterialSolution",
        subscriptNumbers("???"),
        new Werkstoff.Stats(),
        Werkstoff.Types.MIXTURE,
        new Werkstoff.GenerationFeatures().disable()
            .addCells(),
        OffsetID + 12,
        TextureSet.SET_FLUID);
    //预培养维生冷藏细菌液
    public static final Werkstoff FreezedPreculturedBacterialSolution = new Werkstoff(
        new short[] { 232, 228, 186 },
        "FreezedPreculturedBacterialSolution",
        subscriptNumbers("???"),
        new Werkstoff.Stats(),
        Werkstoff.Types.MIXTURE,
        new Werkstoff.GenerationFeatures().disable()
            .addCells(),
        OffsetID + 13,
        TextureSet.SET_FLUID);
    //待处理浓缩菌泥
    public static final Werkstoff RawBioSludge = new Werkstoff(
        new short[] { 8, 57, 1 },
        "RawBioSludge",
        subscriptNumbers("???"),
        new Werkstoff.Stats(),
        Werkstoff.Types.MIXTURE,
        new Werkstoff.GenerationFeatures().disable()
            .addCells(),
        OffsetID + 14,
        TextureSet.SET_FLUID);
    //二氧化硒
    public static final Werkstoff seleniumDioxide = new Werkstoff(
        new short[] { 211, 204, 204 },
        "seleniumDioxide",
        subscriptNumbers("SeO2"),
        new Werkstoff.Stats().setMeltingPoint(456),
        Werkstoff.Types.MATERIAL,
        new Werkstoff.GenerationFeatures().disable()
            .onlyDust()
            .addMolten(),
        OffsetID + 15,
        TextureSet.SET_DULL);
    //营养液
    public static final Werkstoff nutrientSolution = new Werkstoff(
        new short[] { 86, 115, 79 },
        "nutrientSolution",
        subscriptNumbers("???"),
        new Werkstoff.Stats(),
        Werkstoff.Types.MIXTURE,
        new Werkstoff.GenerationFeatures().disable()
            .addCells(),
        OffsetID + 16,
        TextureSet.SET_FLUID);
    //光刻胶
    public static final Werkstoff Photoresist = new Werkstoff(
        new short[] { 156, 238, 220 },
        "Photoresist",
        subscriptNumbers("???"),
        new Werkstoff.Stats(),
        Werkstoff.Types.MIXTURE,
        new Werkstoff.GenerationFeatures().disable()
            .addCells(),
        OffsetID + 17,
        TextureSet.SET_FLUID);

    //三相萃取铟溶液
    public static final Werkstoff Sxcqyry = new Werkstoff(
            new short[] { 12, 72, 82 },
            "Sxcqyry",
            subscriptNumbers("??In??"),
            new Werkstoff.Stats(),
            Werkstoff.Types.MIXTURE,
            new Werkstoff.GenerationFeatures().disable()
                    .addCells(),
            OffsetID + 18,
            TextureSet.SET_FLUID);

    //低浓度萃取液
    public static final Werkstoff Dndcq = new Werkstoff(
            new short[] { 180, 194, 197 },
            "Dndcq",
            subscriptNumbers("???"),
            new Werkstoff.Stats(),
            Werkstoff.Types.MIXTURE,
            new Werkstoff.GenerationFeatures().disable()
                    .addCells(),
            OffsetID + 19,
            TextureSet.SET_FLUID);

    // Keep the default ore and dust families. addGems() would also generate metalworking parts.
    public static final Werkstoff methaneClathrate = new Werkstoff(
        new short[] { 154, 220, 255 },
        "Methane Clathrate",
        "CH₄·5.75H₂O",
        new Werkstoff.Stats(),
        Werkstoff.Types.COMPOUND,
        new Werkstoff.GenerationFeatures().addPrefix(OrePrefixes.gem)
            .addPrefix(OrePrefixes.gemChipped)
            .addPrefix(OrePrefixes.gemFlawed)
            .addPrefix(OrePrefixes.gemFlawless)
            .addPrefix(OrePrefixes.gemExquisite)
            .addPrefix(OrePrefixes.lens)
            .addPrefix(OrePrefixes.block),
        OffsetID + 20,
        TextureSet.SET_DIAMOND,
        Pair.of(Materials.Methane, 4),
        Pair.of(Materials.Water, 23));

    public static final Werkstoff chlorideBrine = brine(21, "chlorideBrine", 148, 220, 196);
    public static final Werkstoff sulfateBrine = brine(22, "sulfateBrine", 114, 200, 232);
    public static final Werkstoff carbonateBrine = brine(23, "carbonateBrine", 234, 165, 172);
    public static final Werkstoff concentratedChlorideBrine = brine(24, "concentratedChlorideBrine", 73, 176, 142);
    public static final Werkstoff concentratedSulfateBrine = brine(25, "concentratedSulfateBrine", 51, 144, 196);
    public static final Werkstoff concentratedCarbonateBrine = brine(26, "concentratedCarbonateBrine", 199, 98, 115);
    public static final Werkstoff chlorideBittern = brine(27, "chlorideBittern", 39, 124, 94);
    public static final Werkstoff sulfateBittern = brine(28, "sulfateBittern", 32, 90, 151);
    public static final Werkstoff carbonateBittern = brine(29, "carbonateBittern", 152, 55, 87);

    public static final Werkstoff potassiumSulfate = new Werkstoff(
        new short[] { 238, 230, 244 },
        "Potassium Sulfate",
        subscriptNumbers("K2SO4"),
        new Werkstoff.Stats().setElektrolysis(true),
        Werkstoff.Types.COMPOUND,
        new Werkstoff.GenerationFeatures().disable().onlyDust(),
        OffsetID + 30,
        TextureSet.SET_DULL,
        Pair.of(Materials.Potassium, 2),
        Pair.of(Materials.Sulfur, 1),
        Pair.of(Materials.Oxygen, 4));

    public static final Werkstoff debrominatedChlorideBittern = brine(31, "debrominatedChlorideBittern", 83, 152, 126);
    public static final Werkstoff debrominatedSulfateBittern = brine(32, "debrominatedSulfateBittern", 78, 123, 177);
    public static final Werkstoff rareAlkaliMetalConcentrate = brine(33, "rareAlkaliMetalConcentrate", 184, 160, 216);
    public static final Werkstoff enrichedCaesiumSolution = brine(34, "enrichedCaesiumSolution", 140, 171, 224);
    public static final Werkstoff rubidiumMotherLiquor = brine(35, "rubidiumMotherLiquor", 162, 85, 128);
    public static final Werkstoff enrichedRubidiumSolution = brine(36, "enrichedRubidiumSolution", 231, 103, 113);

    public static final Werkstoff caesiumChloride = alkaliChloride(37, "Caesium Chloride", Materials.Caesium,
        new short[] { 221, 234, 252 });
    public static final Werkstoff rubidiumChloride = alkaliChloride(38, "Rubidium Chloride", Materials.Rubidium,
        new short[] { 255, 222, 225 });

    public static final Werkstoff caesiumSorbent = new Werkstoff(
        new short[] { 47, 74, 128 },
        "Caesium Sorbent",
        "Fe/C",
        new Werkstoff.Stats(),
        Werkstoff.Types.MATERIAL,
        new Werkstoff.GenerationFeatures().disable().onlyDust(),
        OffsetID + 39,
        TextureSet.SET_DULL);

    public static final Werkstoff rubidiumSorbent = new Werkstoff(
        new short[] { 141, 63, 76 },
        "Rubidium Sorbent",
        "Ni/C",
        new Werkstoff.Stats(),
        Werkstoff.Types.MATERIAL,
        new Werkstoff.GenerationFeatures().disable().onlyDust(),
        OffsetID + 40,
        TextureSet.SET_DULL);

    public static final Werkstoff caesiumFormateDrillingFluid = new Werkstoff(
        new short[] { 164, 196, 218 },
        "caesiumFormateDrillingFluid",
        "HCOOCs(aq)",
        new Werkstoff.Stats(),
        Werkstoff.Types.MIXTURE,
        new Werkstoff.GenerationFeatures().disable().addCells(),
        OffsetID + 41,
        TextureSet.SET_FLUID);

    public static final Werkstoff hexagonalBoronNitride = new Werkstoff(
        new short[] { 242, 246, 255 },
        "Hexagonal Boron Nitride",
        "h-BN",
        new Werkstoff.Stats(),
        Werkstoff.Types.COMPOUND,
        new Werkstoff.GenerationFeatures().disable().onlyDust(),
        OffsetID + 42,
        TextureSet.SET_DULL,
        Pair.of(Materials.Boron, 1),
        Pair.of(Materials.Nitrogen, 1));

    public static final Werkstoff titaniumDiboride = new Werkstoff(
        new short[] { 80, 83, 101 },
        "Titanium Diboride",
        subscriptNumbers("TiB2"),
        new Werkstoff.Stats(),
        Werkstoff.Types.COMPOUND,
        new Werkstoff.GenerationFeatures().disable().onlyDust(),
        OffsetID + 43,
        TextureSet.SET_METALLIC,
        Pair.of(Materials.Titanium, 1),
        Pair.of(Materials.Boron, 2));

    public static final Werkstoff compositeCeramic = new Werkstoff(
        new short[] { 151, 158, 181 },
        "Composite Ceramic",
        "2BN·" + subscriptNumbers("TiB2"),
        new Werkstoff.Stats(),
        Werkstoff.Types.MIXTURE,
        new Werkstoff.GenerationFeatures().disable().onlyDust(),
        OffsetID + 44,
        TextureSet.SET_DULL,
        Pair.of(hexagonalBoronNitride, 2),
        Pair.of(titaniumDiboride, 1));

    public static final Werkstoff polypropylene = createPolypropylene();

    // The crucible supplies only the melt. Quenching determines the ribbon's microstructure.
    public static final Werkstoff feSiB = melt(46, "FeSiB", "Fe13SiB2", 1500, new short[] { 221, 130, 62 });
    public static final Werkstoff feSiBCuNb = melt(47, "FeSiBCuNb", "Fe47Si8B6CuNb2", 1550,
        new short[] { 208, 167, 107 });
    public static final Werkstoff coFeSiB = melt(48, "CoFeSiB", "Co11FeSi2B2", 1600, new short[] { 132, 153, 229 });

    private static Werkstoff melt(int id, String name, String formula, int temperature, short[] color) {
        return new Werkstoff(color, name, subscriptNumbers(formula), new Werkstoff.Stats().setMeltingPoint(temperature),
            Werkstoff.Types.MATERIAL, new Werkstoff.GenerationFeatures().disable().addMolten(), OffsetID + id,
            TextureSet.SET_METALLIC);
    }

    private static Werkstoff createPolypropylene() {
        Werkstoff.Stats stats = new Werkstoff.Stats().setMeltingPoint(438);
        stats.setDurMod(0); // 塑料板材不生成工具配方。
        return new Werkstoff(
            new short[] { 207, 238, 231 },
            "Polypropylene",
            subscriptNumbers("(C3H6)n"),
            stats,
            Werkstoff.Types.MATERIAL,
            // BartWorks 的锭、板加工还会用到粒、块以及长短杆。
            new Werkstoff.GenerationFeatures().onlyDust()
                .addMolten()
                .addPrefix(OrePrefixes.ingot)
                .addPrefix(OrePrefixes.nugget)
                .addPrefix(OrePrefixes.block)
                .addPrefix(OrePrefixes.plate)
                .addPrefix(OrePrefixes.foil)
                .addPrefix(OrePrefixes.stick)
                .addPrefix(OrePrefixes.stickLong),
            OffsetID + 45,
            TextureSet.SET_DULL,
            Pair.of(Materials.Carbon, 3),
            Pair.of(Materials.Hydrogen, 6));
    }

    private static Werkstoff alkaliChloride(int id, String name, Materials metal, short[] color) {
        return new Werkstoff(
            color,
            name,
            "",
            new Werkstoff.Stats().setElektrolysis(true),
            Werkstoff.Types.COMPOUND,
            new Werkstoff.GenerationFeatures().disable().onlyDust(),
            OffsetID + id,
            TextureSet.SET_DULL,
            Pair.of(metal, 1),
            Pair.of(Materials.Chlorine, 1));
    }

    private static Werkstoff brine(int id, String name, int red, int green, int blue) {
        return new Werkstoff(
            new short[] { (short) red, (short) green, (short) blue },
            name,
            "???",
            new Werkstoff.Stats(),
            Werkstoff.Types.MIXTURE,
            new Werkstoff.GenerationFeatures().disable().addCells(),
            OffsetID + id,
            TextureSet.SET_FLUID);
    }

    @Override
    public void run() {}
}

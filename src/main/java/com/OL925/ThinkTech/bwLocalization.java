package com.OL925.ThinkTech;

import static gregtech.api.util.GTLanguageManager.addStringLocalization;
import static net.minecraft.util.StatCollector.translateToLocalFormatted;

public class bwLocalization {

    public void loader() {
        // Material & Molten (BW + fluid keys)
        String[] akey1 = new String[] { "bw.werkstoff.18101.name", "fluid.molten.2,4,6-trinitrotoluene",
            "bw.werkstoff.18102.name",
            "bw.werkstoff.18103.name", "fluid.molten.petn",
            "bw.werkstoff.18104.name", "fluid.molten.hmx",
            "bw.werkstoff.18105.name", "fluid.molten.hniw",
            "bw.werkstoff.18106.name", "fluid.molten.hmt",
            "bw.werkstoff.18110.name", "fluid.molten.pentachloride",
            "bw.werkstoff.18111.name", "fluid.molten.sodiumazide",
            "bw.werkstoff.18115.name", "fluid.molten.seleniumdioxide",
            "bw.werkstoff.18130.name",
            "bw.werkstoff.18137.name", "bw.werkstoff.18138.name",
            "bw.werkstoff.18139.name", "bw.werkstoff.18140.name",
            "bw.werkstoff.18142.name", "bw.werkstoff.18143.name", "bw.werkstoff.18144.name",
            "bw.werkstoff.18145.name", "fluid.molten.polypropylene",
            "bw.werkstoff.18146.name", "fluid.molten.fesib",
            "bw.werkstoff.18147.name", "fluid.molten.fesibcunb",
            "bw.werkstoff.18148.name", "fluid.molten.cofesib"};
        String[] aenglish1 = new String[] { "item.2,4,6-trinitrotoluene.name", "item.2,4,6-trinitrotoluene.name",
            "item.leadAzide.name",
            "item.PETN.name","item.PETN.name",
            "item.HMX.name","item.HMX.name",
            "item.cl20.name","item.cl20.name",
            "item.HMT.name","item.HMT.name",
            "item.pentachloride.name","item.pentachloride.name",
            "item.sodiumAzide.name", "item.sodiumAzide.name",
            "item.seleniumDioxide.name","item.seleniumDioxide.name",
            "item.potassiumSulfate.name",
            "Material.caesiumchloride", "Material.rubidiumchloride",
            "Material.caesiumsorbent", "Material.rubidiumsorbent",
            "Material.hexagonalboronnitride", "Material.titaniumdiboride", "Material.compositeceramic",
            "Material.polypropylene", "fluid.molten.polypropylene",
            "Material.fesib", "fluid.molten.fesib",
            "Material.fesibcunb", "fluid.molten.fesibcunb",
            "Material.cofesib", "fluid.molten.cofesib"};
        for (int i = 0; i < akey1.length; i++) {
            addStringLocalization(akey1[i], translateToLocalFormatted(aenglish1[i]));
        }
        // fluid (BW + fluid keys)
        String[] akey2 = new String[] {
            "bw.werkstoff.18100.name","fluid.alkanewatermixture",
            "bw.werkstoff.18107.name","fluid.ethanedial",
            "bw.werkstoff.18108.name","fluid.phenylmethanamine",
            "bw.werkstoff.18109.name","fluid.benzaldehyd",
            "bw.werkstoff.18112.name","fluid.preculturedbacterialsolution",
            "bw.werkstoff.18113.name","fluid.freezedpreculturedbacterialsolution",
            "bw.werkstoff.18114.name","fluid.rawbiosludge",
            "bw.werkstoff.18116.name","fluid.nutrientsolution",
            "bw.werkstoff.18117.name","fluid.photoresist",
            "bw.werkstoff.18118.name","fluid.sxcqyry",
            "bw.werkstoff.18119.name","fluid.dndcq",
            "bw.werkstoff.18121.name","fluid.chloridebrine",
            "bw.werkstoff.18122.name","fluid.sulfatebrine",
            "bw.werkstoff.18123.name","fluid.carbonatebrine",
            "bw.werkstoff.18124.name","fluid.concentratedchloridebrine",
            "bw.werkstoff.18125.name","fluid.concentratedsulfatebrine",
            "bw.werkstoff.18126.name","fluid.concentratedcarbonatebrine",
            "bw.werkstoff.18127.name","fluid.chloridebittern",
            "bw.werkstoff.18128.name","fluid.sulfatebittern",
            "bw.werkstoff.18129.name","fluid.carbonatebittern",
            "bw.werkstoff.18131.name","fluid.debrominatedchloridebittern",
            "bw.werkstoff.18132.name","fluid.debrominatedsulfatebittern",
            "bw.werkstoff.18133.name","fluid.rarealkalimetalconcentrate",
            "bw.werkstoff.18134.name","fluid.enrichedcaesiumsolution",
            "bw.werkstoff.18135.name","fluid.rubidiummotherliquor",
            "bw.werkstoff.18136.name","fluid.enrichedrubidiumsolution",
            "bw.werkstoff.18141.name","fluid.caesiumformatedrillingfluid"};
        String[] aenglish2 = new String[] {
            "fluid.AlkaneWaterMixture.name", "fluid.AlkaneWaterMixture.name",
            "fluid.Ethanedial.name","fluid.Ethanedial.name",
            "fluid.Phenylmethanamine.name","fluid.Phenylmethanamine.name",
            "fluid.Benzaldehyd.name","fluid.Benzaldehyd.name",
            "fluid.PreculturedBacterialSolution.name","fluid.PreculturedBacterialSolution.name",
            "fluid.FreezedPreculturedBacterialSolution.name","fluid.FreezedPreculturedBacterialSolution.name",
            "fluid.RawBioSludge","fluid.RawBioSludge",
            "fluid.nutrientSolution","fluid.nutrientSolution",
            "fluid.Photoresist","fluid.Photoresist",
            "fluid.Sxcqyry","fluid.Sxcqyry",
            "fluid.Dndcq","fluid.Dndcq",
            "fluid.chlorideBrine","fluid.chlorideBrine",
            "fluid.sulfateBrine","fluid.sulfateBrine",
            "fluid.carbonateBrine","fluid.carbonateBrine",
            "fluid.concentratedChlorideBrine","fluid.concentratedChlorideBrine",
            "fluid.concentratedSulfateBrine","fluid.concentratedSulfateBrine",
            "fluid.concentratedCarbonateBrine","fluid.concentratedCarbonateBrine",
            "Material.chloridebittern","Material.chloridebittern",
            "Material.sulfatebittern","Material.sulfatebittern",
            "Material.carbonatebittern","Material.carbonatebittern",
            "Material.debrominatedchloridebittern","Material.debrominatedchloridebittern",
            "Material.debrominatedsulfatebittern","Material.debrominatedsulfatebittern",
            "Material.rarealkalimetalconcentrate","Material.rarealkalimetalconcentrate",
            "Material.enrichedcaesiumsolution","Material.enrichedcaesiumsolution",
            "Material.rubidiummotherliquor","Material.rubidiummotherliquor",
            "Material.enrichedrubidiumsolution","Material.enrichedrubidiumsolution",
            "Material.caesiumformatedrillingfluid","Material.caesiumformatedrillingfluid"};
        for (int i = 0; i < akey2.length; i++) {
            addStringLocalization(akey2[i], translateToLocalFormatted(aenglish2[i]));
        }

        String methaneClathrate = translateToLocalFormatted("item.methaneClathrate.name");
        addStringLocalization("bw.werkstoff.18120.name", methaneClathrate);
        addStringLocalization("Material.methaneclathrate", methaneClathrate);

        // MIXTURE 类型流体 Material.* 键（Werkstoff 实际使用的显示名 key）
        addStringLocalization("Material.alkanewatermixture", translateToLocalFormatted("fluid.AlkaneWaterMixture.name"));
        addStringLocalization("Material.ethanedial", translateToLocalFormatted("fluid.Ethanedial.name"));
        addStringLocalization("Material.phenylmethanamine", translateToLocalFormatted("fluid.Phenylmethanamine.name"));
        addStringLocalization("Material.benzaldehyd", translateToLocalFormatted("fluid.Benzaldehyd.name"));
        addStringLocalization("Material.preculturedbacterialsolution", translateToLocalFormatted("fluid.PreculturedBacterialSolution.name"));
        addStringLocalization("Material.freezedpreculturedbacterialsolution", translateToLocalFormatted("fluid.FreezedPreculturedBacterialSolution.name"));
        addStringLocalization("Material.rawbiosludge", translateToLocalFormatted("fluid.RawBioSludge"));
        addStringLocalization("Material.nutrientsolution", translateToLocalFormatted("fluid.nutrientSolution"));
        addStringLocalization("Material.photoresist", translateToLocalFormatted("fluid.Photoresist"));
        addStringLocalization("Material.sxcqyry", translateToLocalFormatted("fluid.Sxcqyry"));
        addStringLocalization("Material.dndcq", translateToLocalFormatted("fluid.Dndcq"));
        addStringLocalization("Material.chloridebrine", translateToLocalFormatted("fluid.chlorideBrine"));
        addStringLocalization("Material.sulfatebrine", translateToLocalFormatted("fluid.sulfateBrine"));
        addStringLocalization("Material.carbonatebrine", translateToLocalFormatted("fluid.carbonateBrine"));
        addStringLocalization("Material.concentratedchloridebrine", translateToLocalFormatted("fluid.concentratedChlorideBrine"));
        addStringLocalization("Material.concentratedsulfatebrine", translateToLocalFormatted("fluid.concentratedSulfateBrine"));
        addStringLocalization("Material.concentratedcarbonatebrine", translateToLocalFormatted("fluid.concentratedCarbonateBrine"));
        addStringLocalization("Material.potassiumsulfate", translateToLocalFormatted("item.potassiumSulfate.name"));

        // MATERIAL 类型材料 Material.* 键
        addStringLocalization("Material.2,4,6-trinitrotoluene", translateToLocalFormatted("item.2,4,6-trinitrotoluene.name"));
        addStringLocalization("Material.leadazide", translateToLocalFormatted("item.leadAzide.name"));
        addStringLocalization("Material.petn", translateToLocalFormatted("item.PETN.name"));
        addStringLocalization("Material.hmx", translateToLocalFormatted("item.HMX.name"));
        addStringLocalization("Material.hniw", translateToLocalFormatted("item.cl20.name"));
        addStringLocalization("Material.hmt", translateToLocalFormatted("item.HMT.name"));
        addStringLocalization("Material.pentachloride", translateToLocalFormatted("item.pentachloride.name"));
        addStringLocalization("Material.sodiumazide", translateToLocalFormatted("item.sodiumAzide.name"));
        addStringLocalization("Material.seleniumdioxide", translateToLocalFormatted("item.seleniumDioxide.name"));
    }
}

package com.OL925.ThinkTech.common.init;

import com.OL925.ThinkTech.common.item.*;

public class ThTItemLoader {

    public static void init() {
        ThTList.BRIQUETTE.set(new Briquette());
        ThTList.HALF_BRIQUETTE.set(new HalfBriquette());
        ThTList.METHANE_CLATHRATE.set(new MethaneClathrate());
        ThTList.SUPEROREO.set(new superOreo());
        ThTList.CRYSTALLINESUBSTRATE.set(new crystallineSubstrate());
        ThTList.CHIPTIER1.set(new HighComputingCowerChipTier1());
        ThTList.CHIPTIER2.set(new HighComputingCowerChipTier2());
        ThTList.CHIPTIER3.set(new HighComputingCowerChipTier3());
        ThTList.CHIPTIER4.set(new HighComputingCowerChipTier4());
        ThTList.IRON_CATALYST.set(new IronCatalyst());
        ThTList.PROTEIN_BLOCK.set(new ProteinBlock());
        ThTList.PWAFER.set(new pWafer());
        ThTList.CORRUGATED_TITANIUM_TUBE.set(new CorrugatedTitaniumTube());
        ThTList.TITANIUM_SPRAY_NOZZLE.set(new DistributorPart("titaniumSprayNozzle", "titanium_spray_nozzle"));
        ThTList.PRECISION_MICROPORE_PLATE.set(new DistributorPart("precisionMicroporePlate", "precision_micropore_plate"));
    }
}

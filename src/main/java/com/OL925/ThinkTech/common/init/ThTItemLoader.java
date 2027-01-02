package com.OL925.ThinkTech.common.init;

import com.OL925.ThinkTech.common.item.*;

public class ThTItemLoader {

    public static void init() {
        ThTList.BRIQUETTE.set(new Briquette());
        ThTList.HALF_BRIQUETTE.set(new HalfBriquette());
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
        ThTList.TITANIUM_SPRAY_NOZZLE.set(new MachinePart("titaniumSprayNozzle", "titanium_spray_nozzle"));
        ThTList.PRECISION_MICROPORE_PLATE.set(new MachinePart("precisionMicroporePlate", "precision_micropore_plate"));
        ThTList.COMPOSITE_CERAMIC_BLANK.set(new MachinePart("compositeCeramicBlank", "composite_ceramic_blank"));
        ThTList.CERAMIC_EVAPORATION_BOAT.set(new MachinePart("ceramicEvaporationBoat", "ceramic_evaporation_boat"));
        ThTList.TITANIUM_POLYMERIZATION_CATALYST
            .set(new MachinePart("titaniumPolymerizationCatalyst", "titanium_polymerization_catalyst"));
        ThTList.CPP_FILM_ROLL.set(new MachinePart("cppFilmRoll", "cpp_film_roll"));
        ThTList.BOPP_FILM_ROLL.set(new MachinePart("boppFilmRoll", "bopp_film_roll"));
        ThTList.ALUMINIZED_BOPP_FILM_ROLL.set(new MachinePart("aluminizedBoppFilmRoll", "aluminized_bopp_film_roll"));
        ThTList.FILM_CAPACITOR_CORE.set(new MachinePart("filmCapacitorCore", "film_capacitor_core"));
        ThTList.PBI_FILM_ROLL.set(new MachinePart("pbiFilmRoll", "pbi_film_roll"));
        ThTList.METALLIZED_PBI_FILM_ROLL.set(new MachinePart("metallizedPbiFilmRoll", "metallized_pbi_film_roll"));
        ThTList.ADVANCED_CAPACITOR_CORE.set(new MachinePart("advancedCapacitorCore", "advanced_capacitor_core"));
        ThTList.BORON_NITRIDE_FILM_ROLL.set(new MachinePart("boronNitrideFilmRoll", "boron_nitride_film_roll"));
        ThTList.DRACONIUM_FILM_ROLL.set(new MachinePart("draconiumFilmRoll", "draconium_film_roll"));
        ThTList.OPTICAL_CAPACITOR_CORE.set(new MachinePart("opticalCapacitorCore", "optical_capacitor_core"));
        ThTList.FESIB_RIBBON.set(new MachinePart("fesibRibbon", "fesib_ribbon"));
        ThTList.FESIBCUNB_RIBBON.set(new MachinePart("fesibcunbRibbon", "fesibcunb_ribbon"));
        ThTList.COFESIB_RIBBON.set(new MachinePart("cofesibRibbon", "cofesib_ribbon"));
        ThTList.AMORPHOUS_CORE_BLANK.set(new MachinePart("amorphousCoreBlank", "amorphous_core_blank"));
        ThTList.NANOCRYSTALLINE_CORE_BLANK.set(new MachinePart("nanocrystallineCoreBlank", "nanocrystalline_core_blank"));
        ThTList.AMORPHOUS_CORE.set(new MachinePart("amorphousCore", "amorphous_core"));
        ThTList.NANOCRYSTALLINE_CORE.set(new MachinePart("nanocrystallineCore", "nanocrystalline_core"));
        ThTList.MAGNETIC_SHIELD.set(new MachinePart("magneticShield", "magnetic_shield"));
        ThTList.MASK_BLANK.set(new MachinePart("maskBlank", "mask_blank"));
        for (MaskLayout layout : MaskLayout.values()) layout.registerItems();
        ThTList.TRANSISTOR_DIE_STRIP.set(new MachinePart("transistorDieStrip", "transistor_die_strip"));
        ThTList.DIODE_DIE_STRIP.set(new MachinePart("diodeDieStrip", "diode_die_strip"));
        ThTList.TRANSISTOR_DIE_REEL.set(new MachinePart("transistorDieReel", "transistor_die_reel"));
        ThTList.DIODE_DIE_REEL.set(new MachinePart("diodeDieReel", "diode_die_reel"));
    }
}

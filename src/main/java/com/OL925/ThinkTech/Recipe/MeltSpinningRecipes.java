package com.OL925.ThinkTech.Recipe;

import static com.OL925.ThinkTech.common.init.ThTList.*;
import static gregtech.api.enums.TierEU.*;
import static gregtech.api.util.GTRecipeConstants.COIL_HEAT;

import net.minecraft.item.ItemStack;
import net.minecraftforge.fluids.FluidStack;

import com.OL925.ThinkTech.common.Material.ThTMaterial;
import com.OL925.ThinkTech.common.init.ThTList;

import bartworks.system.material.Werkstoff;
import goodgenerator.items.GGMaterial;
import gregtech.api.enums.GTValues;
import gregtech.api.enums.ItemList;
import gregtech.api.enums.Materials;
import gregtech.api.enums.OrePrefixes;
import gregtech.api.recipe.RecipeMaps;
import gregtech.api.util.GTModHandler;
import gregtech.api.util.GTOreDictUnificator;

public final class MeltSpinningRecipes {
    public static final int ROLLS_PER_BATCH = 16;
    private static final int MELT_PER_BATCH = ROLLS_PER_BATCH * 144;

    private MeltSpinningRecipes() {}

    public static void register() {
        GTValues.RA.stdBuilder()
            .itemInputs(ThTMaterial.hexagonalBoronNitride.get(OrePrefixes.dust, 8),
                GTOreDictUnificator.get(OrePrefixes.plate, Materials.Titanium, 4),
                GTOreDictUnificator.get(OrePrefixes.pipeSmall, Materials.Titanium, 2),
                ItemList.Electric_Piston_EV.get(1), ItemList.Sensor_EV.get(1))
            .fluidInputs(Materials.SolderingAlloy.getMolten(144))
            .itemOutputs(slitNozzle.get(1))
            .duration(20 * 20).eut(RECIPE_EV).addTo(RecipeMaps.assemblerRecipes);

        GTValues.RA.stdBuilder()
            .itemInputs(ItemList.Hull_EV.get(1), ItemList.Electric_Motor_EV.get(2), ItemList.Electric_Pump_EV.get(2),
                ItemList.Sensor_EV.get(2), GTOreDictUnificator.get(OrePrefixes.circuit, Materials.EV, 4),
                copperCoolingRoller.get(1))
            .fluidInputs(Materials.SolderingAlloy.getMolten(576))
            .itemOutputs(MeltSpinner.get(1))
            .duration(20 * 30).eut(RECIPE_EV).addTo(RecipeMaps.assemblerRecipes);

        smelt(ThTMaterial.feSiB, 1, 4, 17, 40, Materials.Iron.getDust(13), Materials.Silicon.getDust(1),
            Materials.Boron.getDust(2));
        smelt(ThTMaterial.feSiBCuNb, 4, 5, 18, 256, Materials.Iron.getDust(47), Materials.Silicon.getDust(8),
            Materials.Boron.getDust(6), Materials.Copper.getDust(1), Materials.Niobium.getDust(2));
        smelt(ThTMaterial.coFeSiB, 1, 5, 19, 64, Materials.Cobalt.getDust(11), Materials.Iron.getDust(1),
            Materials.Silicon.getDust(2), Materials.Boron.getDust(2));

        spin(ThTMaterial.feSiB, FESIB_RIBBON, 1, RECIPE_EV);
        spin(ThTMaterial.feSiBCuNb, FESIBCUNB_RIBBON, 1, RECIPE_IV);
        spin(ThTMaterial.coFeSiB, COFESIB_RIBBON, 2, RECIPE_LuV);

        windAndAnneal(FESIB_RIBBON, AMORPHOUS_CORE_BLANK, AMORPHOUS_CORE, RECIPE_HV, RECIPE_HV,
            Materials.Nitrogen.getGas(1_024), 700);
        windAndAnneal(FESIBCUNB_RIBBON, NANOCRYSTALLINE_CORE_BLANK, NANOCRYSTALLINE_CORE, RECIPE_EV, RECIPE_IV,
            Materials.Argon.getGas(1_024), 850);
        GTValues.RA.stdBuilder()
            .itemInputs(COFESIB_RIBBON.get(16))
            .fluidInputs(GTModHandler.getDistilledWater(256))
            .itemOutputs(MAGNETIC_SHIELD.get(64))
            .duration(20 * 8).eut(RECIPE_IV).addTo(RecipeMaps.cutterRecipes);

        // Each set of wound cores or slit shields supplies a tray of 64 inductors.
        assemble(ItemList.Circuit_Parts_InductorSMD, 3, RECIPE_HV, Materials.Polyethylene.getMolten(18),
            AMORPHOUS_CORE.get(1), GTOreDictUnificator.get(OrePrefixes.wireFine, Materials.ConductiveIron, 4));
        assemble(ItemList.Circuit_Parts_InductorASMD, 6, RECIPE_EV, Materials.Polybenzimidazole.getMolten(144),
            NANOCRYSTALLINE_CORE.get(1), GTOreDictUnificator.get(OrePrefixes.wireFine, Materials.HSSE, 8),
            GTOreDictUnificator.get(OrePrefixes.bolt, Materials.TungstenSteel, 1));
        assemble(ItemList.Circuit_Parts_InductorXSMD, 9, RECIPE_ZPM, Materials.Xenoxene.getFluid(72),
            MAGNETIC_SHIELD.get(1), GGMaterial.hikarium.get(OrePrefixes.foil, 1),
            GGMaterial.artheriumSn.get(OrePrefixes.foil, 1),
            GTOreDictUnificator.get(OrePrefixes.wireGt01, Materials.SuperconductorLuV, 1));
    }

    private static void smelt(Werkstoff alloy, int batches, int tier, int circuit, int seconds, ItemStack... powders) {
        GTValues.RA.stdBuilder()
            .itemInputs(powders).circuit(circuit)
            .fluidOutputs(alloy.getMolten(batches * MELT_PER_BATCH))
            .specialValue(tier).duration(20 * seconds).eut(30).addTo(ThTRecipeMap.Crucible);
    }

    private static void spin(Werkstoff alloy, ThTList ribbon, int tier, long eut) {
        GTValues.RA.stdBuilder()
            .fluidInputs(alloy.getMolten(MELT_PER_BATCH))
            .itemOutputs(ribbon.get(ROLLS_PER_BATCH))
            .specialValue(tier).duration(160).eut(eut).addTo(ThTRecipeMap.MeltSpinner);
    }

    private static void windAndAnneal(ThTList ribbon, ThTList blank, ThTList core, long windingEUt, long annealingEUt,
        FluidStack atmosphere, int temperature) {
        GTValues.RA.stdBuilder()
            .itemInputs(ribbon.get(16)).circuit(2)
            .itemOutputs(blank.get(64))
            .duration(20 * 8).eut(windingEUt).addTo(RecipeMaps.benderRecipes);
        GTValues.RA.stdBuilder()
            .itemInputs(blank.get(64)).fluidInputs(atmosphere)
            .itemOutputs(core.get(64)).metadata(COIL_HEAT, temperature)
            .duration(20 * 16).eut(annealingEUt).addTo(RecipeMaps.blastFurnaceRecipes);
    }

    private static void assemble(ItemList inductor, int circuit, long eut, FluidStack polymer, ItemStack... parts) {
        GTValues.RA.stdBuilder()
            .itemInputs(parts).circuit(circuit).fluidInputs(polymer)
            .itemOutputs(inductor.get(64))
            .duration(20 * 4).eut(eut).addTo(RecipeMaps.assemblerRecipes);
    }
}

package com.OL925.ThinkTech.Recipe;

import static com.OL925.ThinkTech.common.init.ThTList.*;
import static gregtech.api.enums.TierEU.*;
import static gregtech.api.util.GTOreDictUnificator.get;

import gregtech.api.enums.GTValues;
import gregtech.api.enums.ItemList;
import gregtech.api.enums.Materials;
import gregtech.api.enums.OrePrefixes;
import gregtech.api.objects.OreDictItemStack;
import gregtech.api.recipe.RecipeMaps;
import gtPlusPlus.core.material.MaterialsAlloy;

public final class StageComponentRecipes {

    private StageComponentRecipes() {}

    public static void register() {
        GTValues.RA.stdBuilder()
            .itemInputs(
                get(OrePrefixes.frameGt, Materials.StainlessSteel, 2),
                get(OrePrefixes.plate, Materials.Titanium, 4),
                CORRUGATED_TITANIUM_TUBE.get(2),
                get(OrePrefixes.spring, Materials.Steel, 4),
                new OreDictItemStack("plateAnySyntheticRubber", 4))
            .fluidInputs(Materials.Nitrogen.getGas(1_000))
            .itemOutputs(vibrationIsolationMount.get(2))
            .duration(20 * 15).eut(RECIPE_EV).addTo(RecipeMaps.assemblerRecipes);

        GTValues.RA.stdBuilder()
            .itemInputs(
                get(OrePrefixes.plate, Materials.GraniteBlack, 1),
                get(OrePrefixes.frameGt, Materials.StainlessSteel, 1),
                get(OrePrefixes.plate, Materials.Invar, 2),
                get(OrePrefixes.screw, Materials.Titanium, 4))
            .fluidInputs(Materials.Epoxid.getMolten(72))
            .itemOutputs(precisionStageBase.get(1))
            .duration(20 * 5).eut(RECIPE_EV).addTo(RecipeMaps.assemblerRecipes);

        GTValues.RA.stdBuilder()
            .itemInputs(
                get(OrePrefixes.stickLong, Materials.Titanium, 4),
                get(OrePrefixes.plate, Materials.StainlessSteel, 4),
                get(OrePrefixes.screw, Materials.Titanium, 4),
                get(OrePrefixes.ring, Materials.Polytetrafluoroethylene, 4))
            .fluidInputs(Materials.Lubricant.getFluid(250))
            .itemOutputs(precisionGuideRail.get(2))
            .duration(20 * 10).eut(RECIPE_EV).addTo(RecipeMaps.assemblerRecipes);

        GTValues.RA.stdBuilder()
            .itemInputs(
                get(OrePrefixes.frameGt, Materials.Titanium, 1),
                ItemList.Electric_Motor_IV.get(1),
                get(OrePrefixes.stick, Materials.NeodymiumMagnetic, 2),
                get(OrePrefixes.wireGt01, Materials.AnnealedCopper, 16),
                AMORPHOUS_CORE.get(1),
                get(OrePrefixes.circuit, Materials.IV, 1))
            .fluidInputs(Materials.SolderingAlloy.getMolten(288))
            .itemOutputs(linearDrive.get(1))
            .duration(20 * 20).eut(RECIPE_IV).addTo(RecipeMaps.assemblerRecipes);

        GTValues.RA.stdBuilder()
            .itemInputs(
                linearDrive.get(1),
                ItemList.Electric_Motor_LuV.get(1),
                get(OrePrefixes.stick, Materials.SamariumMagnetic, 2),
                get(OrePrefixes.wireFine, Materials.Silver, 32),
                MAGNETIC_SHIELD.get(2),
                get(OrePrefixes.circuit, Materials.LuV, 1))
            .fluidInputs(MaterialsAlloy.INDALLOY_140.getFluidStack(288))
            .itemOutputs(ironlessLinearDrive.get(1))
            .duration(20 * 30).eut(RECIPE_LuV).addTo(RecipeMaps.assemblerRecipes);

        GTValues.RA.stdBuilder()
            .itemInputs(
                ironlessLinearDrive.get(1),
                ItemList.Electric_Pump_ZPM.get(1),
                CORRUGATED_TITANIUM_TUBE.get(4),
                PRECISION_MICROPORE_PLATE.get(2),
                get(OrePrefixes.wireFine, Materials.Europium, 32),
                get(OrePrefixes.circuit, Materials.ZPM, 1))
            .fluidInputs(MaterialsAlloy.INDALLOY_140.getFluidStack(576))
            .itemOutputs(liquidCooledLinearDrive.get(1))
            .duration(20 * 40).eut(RECIPE_ZPM).addTo(RecipeMaps.assemblerRecipes);

        GTValues.RA.stdBuilder()
            .itemInputs(
                vacuumEquipmentCasing.get(1),
                ItemList.Emitter_IV.get(1),
                ItemList.Sensor_IV.get(1),
                get(OrePrefixes.lens, Materials.Glass, 2),
                get(OrePrefixes.foil, Materials.Gold, 4),
                get(OrePrefixes.circuit, Materials.IV, 1))
            .fluidInputs(Materials.SolderingAlloy.getMolten(288))
            .itemOutputs(laserInterferometer.get(1))
            .duration(20 * 20).eut(RECIPE_IV).addTo(RecipeMaps.assemblerRecipes);

        GTValues.RA.stdBuilder()
            .itemInputs(
                laserInterferometer.get(1),
                ItemList.Emitter_LuV.get(1),
                ItemList.Sensor_LuV.get(1),
                get(OrePrefixes.lens, Materials.Diamond, 2),
                get(OrePrefixes.foil, Materials.Platinum, 4),
                get(OrePrefixes.circuit, Materials.LuV, 1))
            .fluidInputs(MaterialsAlloy.INDALLOY_140.getFluidStack(288))
            .itemOutputs(precisionLaserInterferometer.get(1))
            .duration(20 * 30).eut(RECIPE_LuV).addTo(RecipeMaps.assemblerRecipes);
    }
}
